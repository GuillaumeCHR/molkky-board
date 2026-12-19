package com.yogistudio.molkkyboard.core.scoring

import com.yogistudio.molkkyboard.core.model.GameConfig
import com.yogistudio.molkkyboard.core.model.MissPenalty
import com.yogistudio.molkkyboard.core.model.Overshoot
import com.yogistudio.molkkyboard.core.model.TeamId
import com.yogistudio.molkkyboard.core.model.TeamLineup
import com.yogistudio.molkkyboard.core.model.startScoreFor
import com.yogistudio.molkkyboard.core.model.targetFor

/**
 * Crée l'état initial d'une manche ; l'ordre de [teams] est l'ordre de passage. Le mode de jeu est celui de la
 * configuration : inconnu de cette version de l'app, la manche est refusée ([ScoringError.UNKNOWN_MODE]).
 */
fun start(config: GameConfig, teams: List<TeamLineup>): Outcome<SetState> {
    val mode = GameModes.resolve(config.gameMode) ?: return Outcome.Err(ScoringError.UNKNOWN_MODE)
    return start(config, teams, mode)
}

/** Démarre une manche avec un [mode] donné (les tests y passent des modes qui ne sont pas publiés). */
internal fun start(config: GameConfig, teams: List<TeamLineup>, mode: GameMode): Outcome<SetState> {
    val allPlayers = teams.flatMap { it.players }
    val error =
        when {
            !config.isValidFor(teams.map { it.id }) || !mode.accepts(config, teams.size) -> ScoringError.INVALID_CONFIG
            teams.size < 2 -> ScoringError.NOT_ENOUGH_TEAMS
            teams.any { it.players.isEmpty() } -> ScoringError.EMPTY_TEAM
            teams.map { it.id }.toSet().size != teams.size -> ScoringError.DUPLICATE_TEAM
            allPlayers.toSet().size != allPlayers.size -> ScoringError.PLAYER_IN_MULTIPLE_TEAMS
            else -> null
        }
    if (error != null) return Outcome.Err(error)
    val states =
        teams.map {
            TeamState(
                id = it.id,
                players = it.players,
                score = mode.initialScore(config, it.id),
                modeState = mode.initialState(config),
            )
        }
    return Outcome.Ok(SetState(config = config, teams = states, turn = states.first().id, mode = mode))
}

private fun GameConfig.isValidFor(teams: List<TeamId>): Boolean {
    val overshoot = overshoot
    val penalty = onMissLimit
    return missLimit >= 1 &&
        teamOverrides.keys.all { it in teams } &&
        teams.all { team ->
            val target = targetFor(team)
            target >= 1 &&
                startScoreFor(team) in 0 until target &&
                (overshoot !is Overshoot.ResetTo || overshoot.score in 0 until target) &&
                (penalty !is MissPenalty.ResetScore || penalty.score in 0 until target)
        }
}
