package com.yogistudio.molkkyboard.core.scoring

import com.yogistudio.molkkyboard.core.model.GameConfig
import com.yogistudio.molkkyboard.core.model.GameModeRef
import com.yogistudio.molkkyboard.core.model.MissPenalty
import com.yogistudio.molkkyboard.core.model.TeamOverride
import com.yogistudio.molkkyboard.core.model.isStandard
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Mort subite : `SCORING_SPEC.md` § 20 (cas D1 à D9). */
class SuddenDeathTest {
    private val sudden = GameConfig.Classic.copy(gameMode = GameModeRef.SuddenDeath)

    private fun set(config: GameConfig = sudden, teams: Int = 2) = start(config, soloTeams(teams)).getOrThrow()

    @Test
    fun `D1 atteindre 50 exactement fait gagner`() {
        val after = set().given(A, 45).play(5)
        assertEquals(SuddenDeathMode, after.mode)
        assertEquals(listOf(A, B), after.ranking)
        assertEquals(50, after.score(A))
    }

    @Test
    fun `D2 depasser elimine sans toucher au score, a trois equipes on continue`() {
        val after = set(teams = 3).given(A, 45, misses = 2).play(9)
        val a = after.team(A)!!
        assertTrue(a.eliminated)
        assertEquals(45, a.score)
        assertEquals(listOf(A), after.eliminationOrder)
        assertEquals(B, after.turn)
        assertEquals(SetStatus.IN_PROGRESS, after.status)
    }

    @Test
    fun `D3 a deux equipes, le depassement fait gagner l'autre`() {
        val after = set().given(A, 45).play(9)
        assertEquals(SetStatus.FINISHED, after.status)
        assertEquals(listOf(B, A), after.ranking)
    }

    @Test
    fun `D4 avec un seul rate autorise, le premier rate elimine`() {
        val after = set(sudden.copy(missLimit = 1), teams = 3).play()
        assertTrue(after.team(A)!!.eliminated)
    }

    @Test
    fun `D5 configurations refusees`() {
        val refused =
            listOf(
                sudden.copy(missLimit = 4),
                sudden.copy(missLimit = 0),
                sudden.copy(targetScore = 40),
                sudden.copy(onMissLimit = MissPenalty.Nothing),
                sudden.copy(catchUpReset = true),
                sudden.copy(teamOverrides = mapOf(A to TeamOverride(startScore = 10))),
            )
        refused.forEach { assertEquals(ScoringError.INVALID_CONFIG, start(it, soloTeams()).errorOrNull()) }
        // Acceptées : 1 à 3 ratés, avec ou sans IMO ; le réglage du dépassement est sans objet.
        listOf(
            sudden.copy(missLimit = 2),
            GameConfig.ImoTournament.copy(gameMode = GameModeRef.SuddenDeath, missLimit = 1),
            sudden.copy(overshoot = com.yogistudio.molkkyboard.core.model.Overshoot.Bounce),
        ).forEach { assertTrue(start(it, soloTeams()) is Outcome.Ok, it.toString()) }
    }

    @Test
    fun `D6 corriger le lancer qui depassait annule l'elimination`() {
        val overshoot = throwOf(9)
        val log =
            listOf(throwOf(12), throwOf(1), throwOf(12), throwOf(1), throwOf(12), throwOf(1), throwOf(9), throwOf(1)) +
                overshoot
        // A : 12 + 12 + 12 + 9 = 45, puis 9 → dépassé ; B ne fait que des 1.
        val eliminated = replay(sudden, soloTeams(), log).getOrThrow()
        assertTrue(eliminated.state.team(A)!!.eliminated)
        assertEquals(listOf(B, A), eliminated.state.ranking)
        val fixed = replay(sudden, soloTeams(), log + Correct(nextId(), overshoot.id, Throw(nextId(), pins(5))))
        assertEquals(listOf(A, B), fixed.getOrThrow().state.ranking)
        assertFalse(
            fixed
                .getOrThrow()
                .state
                .team(A)!!
                .eliminated,
        )
    }

    @Test
    fun `D7 la regle des 37 du reglement IMO s'applique comme en classique`() {
        val imo = GameConfig.ImoTournament.copy(gameMode = GameModeRef.SuddenDeath)
        val after = reduce(set(imo).given(A, 40), Fault(nextId(), FaultKind.TRESPASS)).getOrThrow()
        assertEquals(25, after.score(A))
    }

    @Test
    fun `D8 eliminations par depassement puis par les rates`() {
        val after =
            set(teams = 3)
                .given(B, 45)
                .given(A, misses = 2)
                .turnOf(B)
                .play(9)
                .play(1)
                .play()
        assertEquals(listOf(B, A), after.eliminationOrder)
        assertEquals(listOf(C, A, B), after.ranking)
    }

    @Test
    fun `D9 une partie en Mort subite n'est jamais standard, et la tension commence a 39`() {
        assertFalse(sudden.isStandard)
        assertFalse(SuddenDeathMode.canOvershoot(sudden, set().given(A, 38).team(A)!!))
        assertTrue(SuddenDeathMode.canOvershoot(sudden, set().given(A, 39).team(A)!!))
    }
}
