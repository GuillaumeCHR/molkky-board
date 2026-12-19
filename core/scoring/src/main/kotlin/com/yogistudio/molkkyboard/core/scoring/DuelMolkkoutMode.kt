package com.yogistudio.molkkyboard.core.scoring

import com.yogistudio.molkkyboard.core.model.GameConfig
import com.yogistudio.molkkyboard.core.model.GameModeRef
import com.yogistudio.molkkyboard.core.model.TeamId

/**
 * Duel mölkkout (`RULES_MODES.md` § 2, `SCORING_SPEC.md` § 21) : deux équipes, les cinq quilles 4, 6, 8, 10 et 12
 * relevées à leur place après chaque lancer, un nombre fixe de lancers par équipe dans l'ordre `A B B A A B…` ; le
 * plus gros total gagne, et chaque joueur relance une fois tant que l'égalité dure. Le total est [TeamState.score],
 * les lancers faits [TeamState.turns] ; l'équipe qui commence est tirée au sort ([DrawResult.Starter]).
 */
@Suppress("TooManyFunctions") // La stratégie GameMode, plus quelques lectures de l'état du duel pour l'écran.
object DuelMolkkoutMode : GameMode {
    override val ref: GameModeRef = GameModeRef.Molkkout

    override val hasScoreCurve: Boolean = false

    override val acceptsNewcomers: Boolean = false

    /** Points possibles au pavé rapide : 0, 1 à 5 quilles, ou une seule des quilles 6, 8, 10, 12. */
    val quickPadValues: Set<Int> = (0..MOLKKOUT_PINS.size).toSet() + MOLKKOUT_PINS

    /** Équipe qui commence le duel (posé par le tirage au sort). */
    data class DuelState(
        val starts: Boolean,
    ) : ModeState

    /** Règles officielles sans option, exactement deux équipes. */
    override fun accepts(config: GameConfig, teams: Int): Boolean =
        teams == 2 && config.copy(gameMode = GameModeRef.Classic) == GameConfig.Classic

    override fun checkEvent(state: SetState, event: PlayEvent): ScoringError? =
        when (event) {
            is AddPlayer, is RemovePlayer, is Reorder, is WrongTeam -> ScoringError.INVALID_EVENT
            is Throw, is Fault -> ScoringError.INVALID_EVENT.takeIf { starter(state) == null }
            is Draw, is Abandon -> null
        }

    override fun checkResult(result: ThrowResult): ScoringError? =
        when (result) {
            is ThrowResult.Pins -> validatePins(result.pins) { it in MOLKKOUT_PINS }
            is ThrowResult.Points -> ScoringError.INVALID_POINTS.takeUnless { result.value in quickPadValues }
        }

    override fun applyDraw(state: SetState, draw: Draw): Outcome<SetState> {
        val result = draw.result
        if (result !is DrawResult.Starter || state.team(result.team) == null || starter(state) != null) {
            return Outcome.Err(ScoringError.INVALID_EVENT)
        }
        val teams = state.teams.map { it.copy(modeState = DuelState(starts = it.id == result.team)) }
        return Outcome.Ok(state.copy(teams = teams, turn = result.team))
    }

    /** Les points s'ajoutent au total ; un 0 n'est pas un raté. */
    override fun applyThrow(state: SetState, thrower: TeamState, result: ThrowResult): List<TeamState> =
        state.teams.replacing(thrower.copy(score = thrower.score + result.points))

    override fun afterMiss(config: GameConfig, team: TeamState): TeamState = team

    override fun hasWon(config: GameConfig, team: TeamState): Boolean = false

    override fun nextTeam(state: SetState): TeamId? {
        val starter = starter(state) ?: return null
        val other = state.teams.first { it.id != starter }.id
        val inRound = position(state)
        return if ((inRound + 1) / 2 % 2 == 0) starter else other
    }

    override fun decidedWinner(state: SetState): TeamId? {
        val (a, b) = state.teams
        if (!endOfRound(state)) return null
        return when {
            a.score > b.score -> a.id
            b.score > a.score -> b.id
            else -> null
        }
    }

    /** Lancers réglementaires de chaque équipe : 3 seul, 2 chacun à deux, 1 chacun à partir de trois. */
    fun regularThrows(state: SetState): Int {
        val (a, b) = state.teams.map { MolkkoutState.regularThrows(it.players.size) }
        return maxOf(a, b)
    }

    /** Lancers de chaque équipe dans un tour supplémentaire : un par joueur. */
    fun extraThrows(state: SetState): Int {
        val (a, b) = state.teams.map { it.players.size }
        return maxOf(a, b)
    }

    /** Tour supplémentaire en cours (0 = série réglementaire). */
    fun extraRound(state: SetState): Int {
        val regular = regularThrows(state)
        val done = state.teams.sumOf { it.turns } / 2
        return if (done < regular) 0 else 1 + (done - regular) / extraThrows(state)
    }

    /** Équipe qui commence, nulle avant le tirage au sort. */
    fun starter(state: SetState): TeamId? = state.teams.firstOrNull { (it.modeState as? DuelState)?.starts == true }?.id

    /** Lancers déjà faits dans le tour en cours (série réglementaire ou tour supplémentaire). */
    private fun position(state: SetState): Int {
        val total = state.teams.sumOf { it.turns }
        val regular = 2 * regularThrows(state)
        return if (total < regular) total else (total - regular) % (2 * extraThrows(state))
    }

    /** Fin de la série réglementaire ou d'un tour supplémentaire (les deux équipes ont alors autant lancé). */
    private fun endOfRound(state: SetState): Boolean = state.teams.sumOf { it.turns } > 0 && position(state) == 0
}
