package com.yogistudio.molkkyboard.core.scoring

import com.yogistudio.molkkyboard.core.model.GameConfig
import com.yogistudio.molkkyboard.core.model.GameModeRef
import com.yogistudio.molkkyboard.core.model.PlayerId
import com.yogistudio.molkkyboard.core.model.TeamId
import com.yogistudio.molkkyboard.core.model.TeamLineup
import com.yogistudio.molkkyboard.core.model.isClassicMode
import com.yogistudio.molkkyboard.core.model.isStandard
import kotlinx.serialization.json.Json
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Socle des modes de jeu (`MODES_AUDIT.md`, étape A, `SCORING_SPEC.md` § 19). Les modes de test ci-dessous ne sont
 * pas publiés : ils vérifient que le moteur sait porter des vies, des éliminations multiples, un autre classement,
 * une saisie imposée et un tirage au sort, sans rien changer au mode classique.
 */
class GameModeTest {
    private val d = TeamId("D")
    private val denis = PlayerId("Denis")

    // --- Mode enregistré avec la partie (A-1) ---

    @Test
    fun `M1 la configuration par defaut est le mode classique`() {
        assertEquals(GameModeRef.Classic, GameConfig().gameMode)
        assertTrue(GameConfig.Classic.isClassicMode)
        assertEquals(
            listOf(GameModeRef.Classic, GameModeRef.SuddenDeath, GameModeRef.Molkkout, GameModeRef.Killer),
            GameModes.supported,
        )
        assertEquals(ClassicMode, GameModes.resolve(GameModeRef.Classic))
        assertEquals(ClassicMode, newSet().mode)
    }

    @Test
    fun `M2 une partie classique s'ecrit comme avant (le mode n'apparait pas dans le JSON)`() {
        assertEquals("{}", Json.encodeToString(GameConfig.Classic))
        assertEquals(GameConfig.Classic, Json.decodeFromString<GameConfig>("{}"))
    }

    @Test
    fun `M3 un mode inconnu, ou une version plus recente, est refuse au lieu d'etre joue en classique`() {
        for (ref in listOf(GameModeRef("inconnu"), GameModeRef("classic", version = 2))) {
            val config = GameConfig(gameMode = ref)
            assertEquals(ScoringError.UNKNOWN_MODE, start(config, soloTeams()).errorOrNull())
            assertEquals(ScoringError.UNKNOWN_MODE, replay(config, soloTeams(), emptyList()).errorOrNull())
            assertFalse(config.isClassicMode)
            assertFalse(config.isStandard)
        }
    }

    @Test
    fun `M4 un mode qui refuse la configuration empeche la manche de demarrer`() {
        val picky =
            object : GameMode by ClassicMode {
                override fun accepts(config: GameConfig, teams: Int) = false
            }
        assertEquals(ScoringError.INVALID_CONFIG, start(GameConfig.Classic, soloTeams(), picky).errorOrNull())
    }

    // --- Tirage au sort (A-5) ---

    @Test
    fun `M5 le mode classique refuse un tirage, qui reste dans le journal brut comme rejete`() {
        val draw = Draw(nextId(), DrawResult.Starter(B))
        assertEquals(ScoringError.INVALID_EVENT, reduce(newSet(), draw).errorOrNull())
        val result = replay(GameConfig.Classic, soloTeams(), listOf(draw)).getOrThrow()
        assertEquals(listOf(Rejection(draw, ScoringError.INVALID_EVENT)), result.rejected)
    }

    @Test
    fun `M6 aller-retour JSON des tirages`() {
        val draws: List<SetEvent> =
            listOf(
                Draw(EventId("1"), DrawResult.Pins(mapOf(A to 7, B to 12))),
                Draw(EventId("2"), DrawResult.Starter(B)),
            )
        assertEquals(draws, Json.decodeFromString<List<SetEvent>>(Json.encodeToString(draws)))
        assertEquals(
            """{"type":"draw","id":"2","result":{"type":"starter","team":"B"}}""",
            Json.encodeToString(draws[1]),
        )
    }

    @Test
    fun `M7 un tirage accepte par le mode est rejoue tel quel, et une correction ne le refait pas`() {
        val draw = Draw(nextId(), DrawResult.Starter(B))
        val first = throwOf(3)
        val initial = start(GameConfig.Classic, soloTeams(), Lives).getOrThrow()
        val log = listOf(draw, first, Correct(nextId(), first.id, Throw(nextId(), pins(5))))
        val result = replay(initial, log)
        assertEquals(listOf(draw, first), result.effectiveLog.map { if (it is Throw) first else it })
        // B a commencé (tirage), A est au tour ; le tirage n'a pas bougé malgré la correction.
        assertEquals(A, result.state.turn)
        assertEquals(1, result.state.lives(A))
        assertTrue(result.rejected.isEmpty())
    }

    @Test
    fun `M7b un tirage peut etre corrige par un autre tirage, explicitement`() {
        val draw = Draw(nextId(), DrawResult.Starter(B))
        val initial = start(GameConfig.Classic, soloTeams(), Lives).getOrThrow()
        val fixed = Correct(nextId(), draw.id, Draw(nextId(), DrawResult.Starter(A)))
        val result = replay(initial, listOf(draw, fixed))
        assertEquals(listOf(Draw(draw.id, DrawResult.Starter(A))), result.effectiveLog)
        assertEquals(A, result.state.turn)
        assertEquals(
            ScoringError.INVALID_EVENT,
            reduce(initial, Draw(nextId(), DrawResult.Pins(mapOf(A to 1, B to 2)))).errorOrNull(),
        )
    }

    @Test
    fun `M7c une faute passe par le mode, sans effet propre, et compte comme un rate`() {
        val set = start(GameConfig.Classic, soloTeams(), Lives).getOrThrow()
        val after = reduce(set, Fault(nextId(), FaultKind.TRESPASS)).getOrThrow()
        assertEquals(1, after.lives(A))
        assertEquals(B, after.turn)
    }

    // --- Saisie exigée (A-7) ---

    @Test
    fun `M8 un mode a quilles refuse le pave rapide, y compris pour une faute de mauvaise equipe`() {
        val set = start(GameConfig.Classic, soloTeams(), Lives).getOrThrow()
        val quick = ThrowResult.Points(7, PointsKind.SCORE)
        assertEquals(ScoringError.INPUT_NOT_ALLOWED, reduce(set, Throw(nextId(), quick)).errorOrNull())
        assertEquals(ScoringError.INPUT_NOT_ALLOWED, reduce(set, WrongTeam(nextId(), B, bruno, quick)).errorOrNull())
        // Une saisie invalide reste invalide, avant même la question du mode de saisie.
        assertEquals(ScoringError.INVALID_PIN, reduce(set, throwOf(13)).errorOrNull())
        assertEquals(InputRequirement.ANY, ClassicMode.input)
        assertTrue(ClassicMode.hasScoreCurve)
        assertFalse(Lives.hasScoreCurve)
    }

    // --- État propre au mode, éliminations multiples, classement (A-2, A-3, A-4) ---

    @Test
    fun `M9 chaque equipe recoit l'etat initial du mode, retardataire compris`() {
        val set = start(GameConfig.Classic, soloTeams(), Lives).getOrThrow()
        assertEquals(listOf(2, 2), set.teams.map { set.lives(it.id) })
        assertNull(newSet().team(A)!!.modeState)
        val late = reduce(set, AddPlayer(nextId(), chloe, C)).getOrThrow()
        assertEquals(2, late.lives(C))
    }

    @Test
    fun `M10 le mode recoit le lancer brut et peut toucher plusieurs adversaires a la fois`() {
        val set = start(GameConfig.Classic, soloTeams(3), Lives).getOrThrow().withLives(B, 1)
        val after = set.play(4, 9)
        assertEquals(listOf(2, 0, 1), after.teams.map { after.lives(it.id) })
        assertEquals(listOf(B), after.eliminationOrder)
        assertEquals(C, after.turn)
        assertEquals(SetStatus.IN_PROGRESS, after.status)
    }

    @Test
    fun `M11 un rate passe par le mode, et la derniere equipe en lice gagne`() {
        val set = start(GameConfig.Classic, soloTeams(), Lives).getOrThrow().withLives(A, 1)
        val after = set.play()
        assertTrue(after.team(A)!!.eliminated)
        assertEquals(SetStatus.FINISHED, after.status)
        assertEquals(listOf(B, A), after.ranking)
    }

    @Test
    fun `M12 plusieurs eliminations d'un coup sont enregistrees le lanceur d'abord, puis dans l'ordre de passage`() {
        val teams = soloTeams(3) + TeamLineup(d, listOf(denis))
        val set =
            start(GameConfig.Classic, teams, Lives)
                .getOrThrow()
                .withLives(A, 1)
                .withLives(B, 1)
                .withLives(C, 1)
                .withLives(d, 3)
        // La quille 12 seule est un boomerang dans ce mode de test : tout le monde perd une vie, le lanceur compris.
        val after = set.play(12)
        assertEquals(listOf(A, B, C), after.eliminationOrder)
        assertEquals(SetStatus.FINISHED, after.status)
        assertEquals(listOf(d, C, B, A), after.ranking)
    }

    @Test
    fun `M13 le classement final des equipes restantes suit le critere du mode`() {
        val lowestFirst =
            object : GameMode by ClassicMode {
                override val ranking: Comparator<TeamState> = compareBy { it.score }
            }
        val set =
            start(GameConfig.Classic, soloTeams(3), lowestFirst)
                .getOrThrow()
                .given(A, score = 48)
                .given(B, score = 10)
                .given(C, score = 20)
        assertEquals(listOf(A, B, C), set.play(2).ranking)
        // Mode classique : score décroissant.
        assertEquals(
            listOf(A, C, B),
            newSet(teams = soloTeams(3))
                .given(A, 48)
                .given(B, 10)
                .given(C, 20)
                .play(2)
                .ranking,
        )
    }

    @Test
    fun `M14 le mode classique est inchange par le passage a la strategie de mode`() {
        // Victoire, dépassement, raté, élimination : les mêmes états que la suite de `SCORING_SPEC.md`.
        assertEquals(
            listOf(A),
            newSet()
                .given(A, 45)
                .play(5)
                .ranking
                .take(1),
        )
        assertEquals(25, newSet().given(A, 45).play(9).score(A))
        assertEquals(1, newSet().play().misses(A))
        assertTrue(
            newSet()
                .given(A, misses = 2)
                .play()
                .team(A)!!
                .eliminated,
        )
    }

    // --- Mode de test : des vies ---

    /**
     * Chaque équipe a 2 vies. Un lancer réussi retire une vie à chaque adversaire en lice, la quille 12 seule en
     * retire aussi une au lanceur ; un raté coûte une vie. À 0 vie, l'équipe est éliminée ; la dernière gagne.
     */
    private object Lives : GameMode {
        override val ref = GameModeRef("test-lives")
        override val input = InputRequirement.PINS
        override val hasScoreCurve = false
        override val ranking: Comparator<TeamState> = compareByDescending { it.lives }

        override fun initialState(config: GameConfig): ModeState = LivesState(2)

        override fun applyThrow(state: SetState, thrower: TeamState, result: ThrowResult): List<TeamState> {
            if (result.points == 0) return state.teams.replacing(afterMiss(state.config, thrower))
            val boomerang = result is ThrowResult.Pins && result.pins == listOf(12)
            return state.teams.map {
                when {
                    it.id == thrower.id -> if (boomerang) thrower.loseLife() else thrower
                    it.active -> it.loseLife()
                    else -> it
                }
            }
        }

        override fun afterMiss(config: GameConfig, team: TeamState): TeamState = team.loseLife()

        override fun hasWon(config: GameConfig, team: TeamState): Boolean = false

        override fun applyDraw(state: SetState, draw: Draw): Outcome<SetState> =
            when (val result = draw.result) {
                is DrawResult.Starter -> Outcome.Ok(state.copy(turn = result.team))
                is DrawResult.Pins -> Outcome.Err(ScoringError.INVALID_EVENT)
            }

        private fun TeamState.loseLife(): TeamState {
            val left = lives - 1
            return copy(modeState = LivesState(left), eliminated = left <= 0)
        }
    }
}

private data class LivesState(
    val lives: Int,
) : ModeState

private val TeamState.lives: Int get() = (modeState as LivesState).lives

private fun SetState.lives(team: TeamId): Int = team(team)!!.lives

private fun SetState.withLives(team: TeamId, lives: Int): SetState =
    copy(teams = teams.replacing(team(team)!!.copy(modeState = LivesState(lives))))
