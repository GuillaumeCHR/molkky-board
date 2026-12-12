package com.yogistudio.molkkyboard.core.scoring

import com.yogistudio.molkkyboard.core.model.GameConfig
import com.yogistudio.molkkyboard.core.model.GameModeRef
import com.yogistudio.molkkyboard.core.model.PlayerId
import com.yogistudio.molkkyboard.core.model.TeamId
import com.yogistudio.molkkyboard.core.model.TeamLineup
import com.yogistudio.molkkyboard.core.model.isStandard
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Duel mölkkout : `SCORING_SPEC.md` § 21 (cas U1 à U11). */
class DuelMolkkoutTest {
    private val duel = GameConfig.Classic.copy(gameMode = GameModeRef.Molkkout)

    private fun drawn(starter: TeamId = A, teams: List<TeamLineup> = soloTeams()): SetState =
        reduce(start(duel, teams).getOrThrow(), Draw(nextId(), DrawResult.Starter(starter))).getOrThrow()

    /** Équipe et joueur de chaque lancer, en jouant [count] lancers sans quille. */
    private fun order(state: SetState, count: Int): List<Pair<TeamId, PlayerId>> {
        var s = state
        return List(count) {
            val turn = s.turn!! to s.currentPlayer!!
            s = s.play()
            turn
        }
    }

    @Test
    fun `U1 exactement deux equipes, regles sans option`() {
        assertEquals(ScoringError.INVALID_CONFIG, start(duel, soloTeams(3)).errorOrNull())
        assertEquals(ScoringError.INVALID_CONFIG, start(duel.copy(missLimit = 2), soloTeams()).errorOrNull())
        assertEquals(DuelMolkkoutMode, start(duel, soloTeams()).getOrThrow().mode)
        assertFalse(DuelMolkkoutMode.hasScoreCurve)
        assertNull(scoreSeries(duel, soloTeams(), emptyList()))
        assertFalse(duel.isStandard)
    }

    @Test
    fun `U2 rien avant le tirage, un seul tirage`() {
        val initial = start(duel, soloTeams()).getOrThrow()
        assertNull(DuelMolkkoutMode.starter(initial))
        assertNull(DuelMolkkoutMode.nextTeam(initial))
        assertEquals(ScoringError.INVALID_EVENT, reduce(initial, throwOf(6)).errorOrNull())
        assertEquals(ScoringError.INVALID_EVENT, reduce(initial, Fault(nextId(), FaultKind.TRESPASS)).errorOrNull())
        assertEquals(
            ScoringError.INVALID_EVENT,
            reduce(initial, Draw(nextId(), DrawResult.Pins(mapOf(A to 4, B to 6)))).errorOrNull(),
        )
        assertEquals(
            ScoringError.INVALID_EVENT,
            reduce(initial, Draw(nextId(), DrawResult.Starter(C))).errorOrNull(),
        )
        assertEquals(ScoringError.INVALID_EVENT, reduce(drawn(), Draw(nextId(), DrawResult.Starter(B))).errorOrNull())
        assertTrue(reduce(initial, Abandon(nextId())) is Outcome.Ok)
    }

    @Test
    fun `U3 tirage B commence, joueurs seuls`() {
        val state = drawn(B)
        assertEquals(B, DuelMolkkoutMode.starter(state))
        assertEquals(3, DuelMolkkoutMode.regularThrows(state))
        assertEquals(listOf(B, A, A, B, B, A), order(state, 6).map { it.first })
    }

    @Test
    fun `U4 equipes de deux, A commence`() {
        val teams = listOf(lineup(A, alice, arthur), lineup(B, bruno, bea))
        val turns = order(drawn(A, teams), 8)
        assertEquals(listOf(A, B, B, A, A, B, B, A), turns.map { it.first })
        assertEquals(
            listOf(alice, bruno, bea, arthur, alice, bruno, bea, arthur),
            turns.map { it.second },
        )
    }

    @Test
    fun `U4 bis equipes de tailles differentes, la plus grande fixe le nombre de lancers`() {
        val teams = listOf(lineup(A, alice), lineup(B, bruno, bea, benoit))
        val state = drawn(A, teams)
        assertEquals(3, DuelMolkkoutMode.regularThrows(state))
        assertEquals(3, DuelMolkkoutMode.extraThrows(state))
        assertEquals(listOf(alice, alice, alice), order(state, 6).filter { it.first == A }.map { it.second })
        assertEquals(0, DuelMolkkoutMode.extraRound(state))
    }

    @Test
    fun `U5 decompte habituel, un zero n'est pas un rate`() {
        assertEquals(12, drawn().play(12).score(A))
        assertEquals(2, drawn().play(6, 4).score(A))
        val missed = drawn().play().play().play()
        assertEquals(0, missed.misses(B))
        assertFalse(missed.teams.any { it.eliminated })
    }

    @Test
    fun `U6 quilles et pave limites aux cinq quilles`() {
        val state = drawn()
        assertEquals(ScoringError.INVALID_PIN, reduce(state, throwOf(7)).errorOrNull())
        val quick = { value: Int -> Throw(nextId(), ThrowResult.Points(value, PointsKind.SCORE)) }
        assertEquals(ScoringError.INVALID_POINTS, reduce(state, quick(7)).errorOrNull())
        assertEquals(ScoringError.INVALID_POINTS, reduce(state, quick(11)).errorOrNull())
        assertEquals(3, reduce(state, quick(3)).getOrThrow().score(A))
        assertEquals(10, reduce(state, quick(10)).getOrThrow().score(A))
    }

    @Test
    fun `U7 le plus gros total gagne a la fin des lancers`() {
        // A B B A A B : A 12, 6, 2 = 20 ; B 4, 6, 4 = 14.
        val after =
            drawn()
                .play(12)
                .play(4)
                .play(6)
                .play(6)
                .play(4, 8)
                .play(4)
        assertEquals(SetStatus.FINISHED, after.status)
        assertEquals(listOf(A, B), after.ranking)
        assertEquals(20, after.score(A))
        assertEquals(14, after.score(B))
    }

    @Test
    fun `U7 bis la decision tombe sur le dernier lancer, pas avant`() {
        val almost =
            drawn()
                .play(12)
                .play(4)
                .play(6)
                .play(6)
                .play(12)
        assertEquals(SetStatus.IN_PROGRESS, almost.status)
        assertEquals(B, almost.turn)
    }

    @Test
    fun `U8 egalite, tour supplementaire jusqu'au departage`() {
        // 18–18 après la série : A 12, 6, 0 ; B 6, 12, 0.
        val tied =
            drawn()
                .play(12)
                .play(6)
                .play(12)
                .play(6)
                .play()
                .play()
        assertEquals(SetStatus.IN_PROGRESS, tied.status)
        assertEquals(1, DuelMolkkoutMode.extraRound(tied))
        assertEquals(A, tied.turn)
        // Tour supplémentaire : A 4, B 4 → toujours égalité ; puis A 0, B 6 → B gagne.
        val stillTied = tied.play(4).play(4)
        assertEquals(SetStatus.IN_PROGRESS, stillTied.status)
        assertEquals(2, DuelMolkkoutMode.extraRound(stillTied))
        val after = stillTied.play().play(6)
        assertEquals(listOf(B, A), after.ranking)
    }

    @Test
    fun `U9 une correction qui supprime l'egalite designe le vainqueur a la fin des lancers reglementaires`() {
        val draw = Draw(nextId(), DrawResult.Starter(A))
        val lastOfA = throwOf()
        val log = listOf(draw, throwOf(12), throwOf(6), throwOf(12), throwOf(6), lastOfA, throwOf())
        val tied = replay(duel, soloTeams(), log).getOrThrow()
        assertEquals(SetStatus.IN_PROGRESS, tied.state.status)
        val fix = Correct(nextId(), lastOfA.id, throwOf(8))
        val corrected = replay(duel, soloTeams(), log + fix).getOrThrow()
        assertEquals(SetStatus.FINISHED, corrected.state.status)
        assertEquals(listOf(A, B), corrected.state.ranking)
        // Avec un lancer du tour supplémentaire déjà joué, il deviendrait postérieur à la fin : refusé (§ 8 U8).
        val extra = replay(duel, soloTeams(), log + throwOf(4) + fix).getOrThrow()
        assertEquals(ScoringError.CORRECTION_INVALIDATES_LOG, extra.rejected.single().error)
    }

    @Test
    fun `U10 pas de gestion des joueurs pendant un duel`() {
        val state = drawn()
        listOf(
            AddPlayer(nextId(), PlayerId("Zoé"), A),
            AddPlayer(nextId(), PlayerId("Zoé"), C),
            RemovePlayer(nextId(), alice),
            Reorder(nextId(), listOf(B, A)),
            wrongTeam(B, bruno, 6),
        ).forEach { assertEquals(ScoringError.INVALID_EVENT, reduce(state, it).errorOrNull(), it.toString()) }
    }

    @Test
    fun `U11 une faute est un lancer perdu a zero, sans autre effet`() {
        val after = drawn().fault(FaultKind.TRESPASS)
        assertEquals(0, after.score(A))
        assertEquals(0, after.misses(A))
        assertEquals(1, after.team(A)!!.turns)
        assertEquals(B, after.turn)
        // Une faute sur le dernier lancer décide aussi du duel.
        val decided =
            drawn()
                .play(12)
                .play(4)
                .play(6)
                .play(6)
                .play(4)
                .fault(FaultKind.DROPPED)
        assertEquals(listOf(A, B), decided.ranking)
    }
}
