package com.yogistudio.molkkyboard.core.scoring

import com.yogistudio.molkkyboard.core.model.GameConfig
import com.yogistudio.molkkyboard.core.model.GameModeRef
import com.yogistudio.molkkyboard.core.model.KillerOptions
import com.yogistudio.molkkyboard.core.model.TeamId

/**
 * Killer (`RULES_MODES.md` § 3, `SCORING_SPEC.md` § 22) : chaque équipe a une quille attribuée par tirage au sort
 * ([DrawResult.Pins]) et des vies. Faire tomber sa quille rend tueur ; un tueur retire une vie au propriétaire de
 * chaque quille adverse qu'il fait tomber. La dernière équipe en vie gagne. Les vies restantes sont [TeamState.score] :
 * classement, bandeau, historique et notification les montrent sans cas particulier.
 */
object KillerMode : GameMode {
    override val ref: GameModeRef = GameModeRef.Killer

    override val input: InputRequirement = InputRequirement.PINS

    override val hasScoreCurve: Boolean = false

    override val acceptsNewcomers: Boolean = false

    val livesRange: IntRange = 1..5

    /** Une quille par équipe : douze au plus. */
    val maxTeams: Int = ALL_PINS.last

    /** Quille attribuée à une équipe, tueur ou non, et vies qu'elle a retirées aux autres. */
    data class KillerState(
        val pin: Int,
        val killer: Boolean = false,
        val taken: Int = 0,
    ) : ModeState

    /** Règles officielles sans option (hors vies et « se blesser »), douze équipes au plus. */
    override fun accepts(config: GameConfig, teams: Int): Boolean =
        teams <= maxTeams &&
            config.killer.lives in livesRange &&
            config.copy(gameMode = GameModeRef.Classic, killer = KillerOptions()) == GameConfig.Classic

    override fun initialScore(config: GameConfig, team: TeamId): Int = config.killer.lives

    override fun checkEvent(state: SetState, event: PlayEvent): ScoringError? =
        when (event) {
            is Throw, is Fault, is WrongTeam -> ScoringError.INVALID_EVENT.takeUnless { isDrawn(state) }

            // Un nouveau participant n'aurait pas de quille ; un joueur peut rejoindre une équipe existante.
            is AddPlayer -> ScoringError.INVALID_EVENT.takeIf { state.team(event.team) == null }

            is RemovePlayer, is Reorder, is Draw, is Abandon -> null
        }

    override fun applyDraw(state: SetState, draw: Draw): Outcome<SetState> {
        val pins = (draw.result as? DrawResult.Pins)?.pins.orEmpty()
        val valid =
            !isDrawn(state) &&
                pins.keys == state.teams.map { it.id }.toSet() &&
                validatePins(pins.values.toList()) { it in ALL_PINS } == null
        if (!valid) return Outcome.Err(ScoringError.INVALID_EVENT)
        return Outcome.Ok(
            state.copy(teams = state.teams.map { it.copy(modeState = KillerState(pins.getValue(it.id))) }),
        )
    }

    /**
     * Effet d'un lancer : s'armer (ce lancer ne tue pas encore), ou, pour un tueur, se blesser puis toucher les
     * adversaires dans l'ordre de passage. La dernière équipe en vie ne peut plus perdre sa dernière vie : un lanceur
     * qui se blesse mortellement en touchant son dernier adversaire lui laisse la victoire.
     */
    override fun applyThrow(state: SetState, thrower: TeamState, result: ThrowResult): List<TeamState> {
        val pins = (result as ThrowResult.Pins).pins
        if (pins.isEmpty()) return state.teams.replacing(afterMiss(state.config, thrower))
        val own = killerState(thrower)!!
        val scorer = thrower.copy(misses = 0)
        val hitsOwn = own.pin in pins
        if (!own.killer) {
            return state.teams.replacing(if (hitsOwn) scorer.copy(modeState = own.copy(killer = true)) else scorer)
        }
        var teams = state.teams.replacing(if (hitsOwn && state.config.killer.selfHit) scorer.hurt() else scorer)
        val targets = teams.filter { it.id != thrower.id && it.active && killerState(it)!!.pin in pins }
        var taken = 0
        targets.forEach { target ->
            val lastAlive = target.score == 1 && teams.count { it.active } == 1
            if (!lastAlive) {
                teams = teams.replacing(target.hurt())
                taken++
            }
        }
        return teams.map { if (it.id == thrower.id) it.copy(modeState = own.copy(taken = own.taken + taken)) else it }
    }

    /** Trois ratés de suite coûtent une vie, puis le compteur repart de zéro. */
    override fun afterMiss(config: GameConfig, team: TeamState): TeamState {
        val misses = team.misses + 1
        return if (misses < config.missLimit) team.copy(misses = misses) else team.copy(misses = 0).hurt()
    }

    /** Pas de score à atteindre : la manche se termine quand il ne reste qu'une équipe en vie. */
    override fun hasWon(config: GameConfig, team: TeamState): Boolean = false

    /** Les quilles sont attribuées. */
    fun isDrawn(state: SetState): Boolean = state.teams.all { killerState(it) != null }

    /** Quille et statut de tueur de l'équipe ; nul avant le tirage au sort, ou dans un autre mode. */
    fun killerState(team: TeamState): KillerState? = team.modeState as? KillerState

    private fun TeamState.hurt(): TeamState = copy(score = score - 1, eliminated = score == 1)
}
