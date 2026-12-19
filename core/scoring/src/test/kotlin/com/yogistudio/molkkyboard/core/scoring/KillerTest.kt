package com.yogistudio.molkkyboard.core.scoring

import com.yogistudio.molkkyboard.core.model.GameConfig
import com.yogistudio.molkkyboard.core.model.GameModeRef
import com.yogistudio.molkkyboard.core.model.KillerOptions
import com.yogistudio.molkkyboard.core.model.PlayerId
import com.yogistudio.molkkyboard.core.model.TeamId
import com.yogistudio.molkkyboard.core.model.isStandard
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Killer : `SCORING_SPEC.md` § 22 (cas Z1 à Z17). A a la quille 5, B la 7, C la 9. */
class KillerTest {
    private val killer = config()
    private val allPins = mapOf(A to 5, B to 7, C to 9)

    private fun config(lives: Int = 3, selfHit: Boolean = true) =
        GameConfig.Classic.copy(gameMode = GameModeRef.Killer, killer = KillerOptions(lives, selfHit))

    private fun draw(pins: Map<TeamId, Int>) = Draw(nextId(), DrawResult.Pins(pins))

    private fun drawn(count: Int = 3, config: GameConfig = killer): SetState =
        reduce(
            start(config, soloTeams(count)).getOrThrow(),
            draw(allPins.entries.take(count).associate { it.toPair() }),
        ).getOrThrow()

    private fun SetState.armed(team: TeamId): SetState =
        copy(
            teams =
                teams.map {
                    if (it.id == team) it.copy(modeState = KillerMode.killerState(it)!!.copy(killer = true)) else it
                },
        )

    private fun SetState.killer(team: TeamId) = KillerMode.killerState(team(team)!!)!!

    private fun SetState.lives() = teams.map { it.score }

    @Test
    fun `Z1 douze equipes au plus, options bornees, tirage complet et sans doublon`() {
        val crowd = List(13) { lineup(TeamId("T$it"), PlayerId("P$it")) }
        assertEquals(ScoringError.INVALID_CONFIG, start(killer, crowd).errorOrNull())
        assertTrue(start(killer, crowd.take(12)) is Outcome.Ok)
        listOf(
            config(lives = 0),
            config(lives = 6),
            killer.copy(missLimit = 2),
            killer.copy(targetScore = 40),
        ).forEach {
            assertEquals(ScoringError.INVALID_CONFIG, start(it, soloTeams()).errorOrNull(), it.toString())
        }
        val initial = start(killer, soloTeams(3)).getOrThrow()
        assertEquals(KillerMode, initial.mode)
        listOf(
            draw(mapOf(A to 5, B to 7)),
            draw(mapOf(A to 5, B to 7, C to 7)),
            draw(mapOf(A to 5, B to 7, C to 13)),
            draw(allPins + (TeamId("D") to 1)),
            Draw(nextId(), DrawResult.Starter(A)),
        ).forEach { assertEquals(ScoringError.INVALID_EVENT, reduce(initial, it).errorOrNull(), it.toString()) }
        assertEquals(ScoringError.INVALID_EVENT, reduce(drawn(), draw(allPins)).errorOrNull())
    }

    @Test
    fun `Z1 bis vies de depart, hors records, sans courbe`() {
        assertEquals(listOf(3, 3, 3), drawn().lives())
        assertEquals(listOf(5, 5), drawn(2, config(lives = 5)).lives())
        assertFalse(killer.isStandard)
        assertNull(scoreSeries(killer, soloTeams(), emptyList()))
    }

    @Test
    fun `Z2 aucun lancer avant le tirage`() {
        val initial = start(killer, soloTeams()).getOrThrow()
        assertFalse(KillerMode.isDrawn(initial))
        listOf(throwOf(5), Fault(nextId(), FaultKind.TRESPASS), wrongTeam(B, bruno, 6)).forEach {
            assertEquals(ScoringError.INVALID_EVENT, reduce(initial, it).errorOrNull(), it.toString())
        }
        assertTrue(reduce(initial, Abandon(nextId())) is Outcome.Ok)
        assertTrue(reduce(initial, Reorder(nextId(), listOf(B, A))) is Outcome.Ok)
    }

    @Test
    fun `Z3 sa propre quille rend tueur`() {
        val after = drawn().play(5)
        assertTrue(after.killer(A).killer)
        assertEquals(listOf(3, 3, 3), after.lives())
        assertEquals(B, after.turn)
    }

    @Test
    fun `Z4 le lancer qui arme ne tue pas`() {
        val after = drawn().play(5, 7)
        assertTrue(after.killer(A).killer)
        assertEquals(listOf(3, 3, 3), after.lives())
        assertEquals(0, after.killer(A).taken)
    }

    @Test
    fun `Z5 un tueur retire une vie a chaque quille adverse tombee`() {
        val after = drawn().armed(A).play(7, 9)
        assertEquals(listOf(3, 2, 2), after.lives())
        assertEquals(2, after.killer(A).taken)
    }

    @Test
    fun `Z5 bis sans etre tueur, rien ne se passe`() {
        val after = drawn().play(7, 9)
        assertEquals(listOf(3, 3, 3), after.lives())
        assertFalse(after.killer(A).killer)
    }

    @Test
    fun `Z6 un tueur se blesse sur sa quille, sauf option`() {
        assertEquals(listOf(2, 2, 3), drawn().armed(A).play(5, 7).lives())
        assertEquals(listOf(3, 2, 3), drawn(config = config(selfHit = false)).armed(A).play(5, 7).lives())
    }

    @Test
    fun `Z7 une quille neutre ne fait rien et n'est pas un rate`() {
        val after = drawn().given(A, misses = 2).armed(A).play(3)
        assertEquals(listOf(3, 3, 3), after.lives())
        assertEquals(0, after.misses(A))
    }

    @Test
    fun `Z8 trois rates coutent une vie`() {
        val before = drawn().given(A, misses = 1).play()
        assertEquals(2, before.misses(A))
        val after = drawn().given(A, misses = 2).play()
        assertEquals(listOf(2, 3, 3), after.lives())
        assertEquals(0, after.misses(A))
        // Une faute compte comme un raté.
        assertEquals(2, drawn().given(A, misses = 2).fault(FaultKind.TRESPASS).score(A))
        // La dernière vie perdue par les ratés élimine.
        val out = drawn().given(A, score = 1, misses = 2).play()
        assertTrue(out.team(A)!!.eliminated)
        assertEquals(SetStatus.IN_PROGRESS, out.status)
    }

    @Test
    fun `Z9 a zero vie l'equipe est eliminee et sa quille devient neutre`() {
        val after = drawn().armed(A).given(B, score = 1).play(7)
        assertTrue(after.team(B)!!.eliminated)
        assertEquals(0, after.score(B))
        assertEquals(C, after.turn)
        val later = after.play(3).play(7)
        assertEquals(listOf(3, 0, 3), later.lives())
        assertEquals(1, later.killer(A).taken)
    }

    @Test
    fun `Z10 le dernier en vie gagne, classement par elimination inverse`() {
        val after =
            drawn()
                .armed(A)
                .given(B, score = 1)
                .given(C, score = 1)
                .play(7)
                .play(3)
                .play(9)
        assertEquals(SetStatus.FINISHED, after.status)
        assertEquals(listOf(A, C, B), after.ranking)
    }

    @Test
    fun `Z11 coup double fatal, l'adversaire gagne`() {
        val after =
            drawn(2)
                .armed(A)
                .given(A, score = 1)
                .given(B, score = 1)
                .play(5, 7)
        assertEquals(listOf(B, A), after.ranking)
        assertTrue(after.team(A)!!.eliminated)
        assertFalse(after.team(B)!!.eliminated)
        assertEquals(1, after.score(B))
    }

    @Test
    fun `Z12 corriger le lancer qui arme rend les vies retirees ensuite`() {
        val arming = throwOf(5)
        val log = listOf(draw(allPins.filterKeys { it != C }), arming, throwOf(3), throwOf(7))
        val before = replay(killer, soloTeams(), log).getOrThrow().state
        assertEquals(listOf(3, 2), before.lives())
        val after = replay(killer, soloTeams(), log + Correct(nextId(), arming.id, throwOf(6))).getOrThrow().state
        assertEquals(listOf(3, 3), after.lives())
        assertFalse(after.killer(A).killer)
    }

    @Test
    fun `Z13 pas de nouveau participant, mais un joueur rejoint une equipe`() {
        val state = drawn()
        val zoe = PlayerId("Zoé")
        assertEquals(
            ScoringError.INVALID_EVENT,
            reduce(state, AddPlayer(nextId(), zoe, TeamId("D"))).errorOrNull(),
        )
        val joined = reduce(state, AddPlayer(nextId(), zoe, A)).getOrThrow()
        assertEquals(listOf(alice, zoe), joined.team(A)!!.players)
        assertEquals(5, joined.killer(A).pin)
        assertEquals(
            listOf(true, true, false, false),
            GameModes.all.map { it.acceptsNewcomers },
        )
    }

    @Test
    fun `Z14 la quille d'une equipe partie devient neutre, le dernier gagne`() {
        val left = reduce(drawn().armed(A), RemovePlayer(nextId(), bruno)).getOrThrow()
        assertEquals(listOf(3, 3, 3), left.play(7).lives())
        val alone = reduce(left, RemovePlayer(nextId(), chloe)).getOrThrow()
        assertEquals(A, alone.winner)
    }

    @Test
    fun `Z15 equipes restantes classees par vies`() {
        val teams = drawn().given(B, score = 1).given(C, score = 2).teams
        assertEquals(listOf(A, C, B), teams.sortedWith(KillerMode.ranking).map { it.id })
    }

    @Test
    fun `Z16 le pave rapide est refuse`() {
        val quick = Throw(nextId(), ThrowResult.Points(7, PointsKind.SCORE))
        assertEquals(ScoringError.INPUT_NOT_ALLOWED, reduce(drawn(), quick).errorOrNull())
    }

    @Test
    fun `Z17 tout le monde tombe du meme lancer, le dernier dans l'ordre de passage gagne`() {
        val after =
            drawn()
                .armed(A)
                .given(A, score = 1)
                .given(B, score = 1)
                .given(C, score = 1)
                .play(5, 7, 9)
        assertEquals(listOf(C, B, A), after.ranking)
        // Le dernier en vie peut perdre une vie s'il lui en reste.
        val spared =
            drawn(2)
                .armed(A)
                .given(A, score = 1)
                .play(5, 7)
        assertEquals(listOf(0, 2), spared.lives())
        assertEquals(B, spared.winner)
    }

    @Test
    fun `quille et tueur n'existent que dans ce mode`() {
        assertNull(KillerMode.killerState(newSet().team(A)!!))
    }
}
