package com.yogistudio.molkkyboard.core.scoring

import com.yogistudio.molkkyboard.core.model.GameConfig
import com.yogistudio.molkkyboard.core.model.GameModeRef
import com.yogistudio.molkkyboard.core.model.MissPenalty
import com.yogistudio.molkkyboard.core.model.Overshoot
import com.yogistudio.molkkyboard.core.model.TeamId
import com.yogistudio.molkkyboard.core.model.isExemptFromMissLimit
import com.yogistudio.molkkyboard.core.model.startScoreFor
import com.yogistudio.molkkyboard.core.model.targetFor

/** Saisie qu'un mode exige pour un lancer. */
enum class InputRequirement {
    /** Quilles touchées ou points saisis au pavé rapide. */
    ANY,

    /** Quilles touchées seulement : le mode doit savoir lesquelles sont tombées. */
    PINS,
}

/**
 * État propre à un mode pour une équipe (vies, quille attribuée, grille…), porté par [TeamState.modeState]. Le
 * moteur le transporte sans l'interpréter ; il est recalculé au rejeu, jamais stocké.
 */
interface ModeState

/**
 * Mode de jeu, stratégie injectée dans le moteur (`MODES_AUDIT.md`). Le moteur garde ce qui est commun à tous les
 * modes : journal, Undo / Correct / Delete, ordre de passage et tour courant, joueurs ajoutés ou retirés, fautes,
 * classement final et fin de manche. Le mode décide de l'effet de chaque lancer, des ratés, de la victoire et du
 * critère de classement. Toutes ses fonctions sont pures.
 */
interface GameMode {
    val ref: GameModeRef

    val input: InputRequirement get() = InputRequirement.ANY

    /** La courbe de la partie a un sens (il y a un score qui progresse vers une cible). */
    val hasScoreCurve: Boolean get() = true

    /** Un nouveau joueur ou une nouvelle équipe peut entrer dans la manche en cours. */
    val acceptsNewcomers: Boolean get() = true

    /** Équipes encore en lice classées entre elles à la fin de la manche (score décroissant par défaut). */
    val ranking: Comparator<TeamState> get() = compareByDescending { it.score }

    /** La configuration convient à ce mode pour [teams] équipes (en plus des contrôles communs du moteur). */
    fun accepts(config: GameConfig, teams: Int): Boolean = true

    /**
     * Contrôle propre au mode d'un événement de jeu, avant son application (gestion des joueurs interdite, lancer
     * avant le tirage au sort…) ; nul s'il est accepté.
     */
    fun checkEvent(state: SetState, event: PlayEvent): ScoringError? = null

    /** Contrôle propre au mode du résultat d'un lancer (quilles autorisées…), après les contrôles communs. */
    fun checkResult(result: ThrowResult): ScoringError? = null

    /** Équipe qui lance ensuite, si le mode impose son ordre ; nul = la prochaine équipe en lice. */
    fun nextTeam(state: SetState): TeamId? = null

    /**
     * Vainqueur désigné par le mode à la fin d'un tour (lancer ou faute), en plus de la cible atteinte ([hasWon]) ;
     * nul tant que rien n'est décidé.
     */
    fun decidedWinner(state: SetState): TeamId? = null

    /** Score d'une équipe au début de la manche (celui du mode famille en classique, les vies en Killer). */
    fun initialScore(config: GameConfig, team: TeamId): Int = config.startScoreFor(team)

    /** État propre au mode d'une équipe qui entre dans la manche (au départ ou en retard). */
    fun initialState(config: GameConfig): ModeState? = null

    /**
     * Effet d'un lancer régulier : [thrower] est l'équipe au tour, son tour déjà consommé. Renvoie toutes les équipes
     * de la manche après le lancer, dans le même ordre ; le moteur repère ensuite les éliminations et la victoire.
     */
    fun applyThrow(state: SetState, thrower: TeamState, result: ThrowResult): List<TeamState>

    /** L'équipe après un raté (lancer à 0 ou faute comptée comme raté) : compteur et sanction éventuelle. */
    fun afterMiss(config: GameConfig, team: TeamState): TeamState

    /** Effet d'une faute sur l'équipe, avant le raté qu'elle compte (règle des 37 en classique). */
    fun afterFault(config: GameConfig, team: TeamState, kind: FaultKind?): TeamState = team

    /** L'équipe a atteint la condition de victoire du mode. */
    fun hasWon(config: GameConfig, team: TeamState): Boolean

    /** Tirage au sort journalisé (quilles attribuées, équipe qui commence) ; refusé par défaut. */
    fun applyDraw(state: SetState, draw: Draw): Outcome<SetState> = Outcome.Err(ScoringError.INVALID_EVENT)
}

/**
 * Modes connus de cette version de l'app. Un mode absent ici rend la partie illisible ([ScoringError.UNKNOWN_MODE]).
 */
object GameModes {
    val all: List<GameMode> = listOf(ClassicMode, SuddenDeathMode, DuelMolkkoutMode, KillerMode)

    val supported: List<GameModeRef> get() = all.map { it.ref }

    fun resolve(ref: GameModeRef): GameMode? = all.firstOrNull { it.ref == ref }
}

/** Mode classique : les règles du Mölkky paramétrées par [GameConfig] (Officiel, Tournoi IMO, Ludique, famille). */
object ClassicMode : GameMode {
    private const val RULE_37_THRESHOLD = 37
    private const val RULE_37_RESET = 25

    override val ref: GameModeRef = GameModeRef.Classic

    override fun applyThrow(state: SetState, thrower: TeamState, result: ThrowResult): List<TeamState> {
        val points = result.points
        if (points == 0) return state.teams.replacing(afterMiss(state.config, thrower))
        val scorer = thrower.copy(score = scoreAfterThrow(state.config, thrower, points), misses = 0)
        if (hasWon(state.config, scorer)) return state.teams.replacing(scorer)
        return state.teams.map {
            when {
                it.id == scorer.id -> scorer
                it.active -> afterOpponentScored(state.config, scorer, it)
                else -> it
            }
        }
    }

    /** Score après un lancer réussi de [points] (dépassement de la cible compris). */
    fun scoreAfterThrow(config: GameConfig, team: TeamState, points: Int): Int {
        val target = config.targetFor(team.id)
        val raw = team.score + points
        if (raw <= target) return raw
        return when (val overshoot = config.overshoot) {
            is Overshoot.ResetTo -> overshoot.score
            Overshoot.Stay -> team.score
            Overshoot.Bounce -> (target - (raw - target)).coerceAtLeast(0)
        }
    }

    override fun afterMiss(config: GameConfig, team: TeamState): TeamState {
        val misses = team.misses + 1
        if (misses < config.missLimit || config.isExemptFromMissLimit(team.id)) return team.copy(misses = misses)
        return when (val penalty = config.onMissLimit) {
            MissPenalty.Eliminate -> team.copy(misses = misses, eliminated = true)
            is MissPenalty.ResetScore -> team.copy(score = penalty.score, misses = 0)
            MissPenalty.Nothing -> team.copy(misses = misses)
        }
    }

    /** Règle des 37 : mordu, mauvais joueur ou mauvaise équipe ([kind] nul) à 37 points ou plus → 25. */
    override fun afterFault(config: GameConfig, team: TeamState, kind: FaultKind?): TeamState {
        val triggers = kind?.triggersRule37 ?: true
        return if (config.rule37 && triggers && team.score >= RULE_37_THRESHOLD) {
            team.copy(score = RULE_37_RESET)
        } else {
            team
        }
    }

    /** Règles standard : exactement la cible. */
    override fun hasWon(config: GameConfig, team: TeamState): Boolean = team.score == config.targetFor(team.id)

    /** Variante « rejoindre un score » : l'équipe rejointe redescend à la moitié de sa cible. */
    private fun afterOpponentScored(config: GameConfig, scorer: TeamState, other: TeamState): TeamState {
        if (!config.catchUpReset) return other
        val reset = config.targetFor(other.id) / 2
        return if (other.score == scorer.score && other.score > reset) other.copy(score = reset) else other
    }
}

/** La liste, avec [team] à la place de l'équipe de même identifiant. */
internal fun List<TeamState>.replacing(team: TeamState): List<TeamState> = map { if (it.id == team.id) team else it }
