package com.yogistudio.molkkyboard.core.scoring

import com.yogistudio.molkkyboard.core.model.GameConfig
import com.yogistudio.molkkyboard.core.model.GameModeRef
import com.yogistudio.molkkyboard.core.model.targetFor

/**
 * Mort subite (`RULES_MODES.md` § 1, `SCORING_SPEC.md` § 20) : les règles classiques, mais un lancer qui ferait
 * dépasser la cible élimine l'équipe sur-le-champ. Seuls le nombre de ratés (1 à 3) et le règlement IMO se règlent.
 */
object SuddenDeathMode : GameMode by ClassicMode {
    override val ref: GameModeRef = GameModeRef.SuddenDeath

    val missLimits: IntRange = 1..3

    /** Règles officielles (avec ou sans IMO), seul le nombre de ratés change ; le dépassement est sans objet. */
    override fun accepts(config: GameConfig, teams: Int): Boolean {
        val base = config.copy(gameMode = GameModeRef.Classic, missLimit = 3, overshoot = GameConfig.Classic.overshoot)
        // Au moins un raté : déjà exigé par le moteur pour tous les modes.
        return config.missLimit <= missLimits.last && (base == GameConfig.Classic || base == GameConfig.ImoTournament)
    }

    override fun applyThrow(state: SetState, thrower: TeamState, result: ThrowResult): List<TeamState> {
        val points = result.points
        if (points > 0 && thrower.score + points > state.config.targetFor(thrower.id)) {
            return state.teams.replacing(thrower.copy(misses = 0, eliminated = true))
        }
        return ClassicMode.applyThrow(state, thrower, result)
    }

    /** Lancer qui ferait dépasser la cible depuis [score] : la tension avant la sanction commence là. */
    fun canOvershoot(config: GameConfig, team: TeamState): Boolean =
        team.score + ALL_PINS.last > config.targetFor(team.id)
}
