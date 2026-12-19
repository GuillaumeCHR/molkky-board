package com.yogistudio.molkkyboard.feature.game

import com.yogistudio.molkkyboard.core.data.GameSnapshot
import com.yogistudio.molkkyboard.core.model.TeamId
import com.yogistudio.molkkyboard.core.scoring.Fault
import com.yogistudio.molkkyboard.core.scoring.KillerMode
import com.yogistudio.molkkyboard.core.scoring.SetState
import com.yogistudio.molkkyboard.core.scoring.Throw
import com.yogistudio.molkkyboard.core.scoring.describe
import com.yogistudio.molkkyboard.core.scoring.getOrThrow
import com.yogistudio.molkkyboard.core.scoring.points
import com.yogistudio.molkkyboard.core.scoring.reduce

/** Killer (`RULES_MODES.md` § 3) : attribution des quilles et vies de départ. */
data class KillerUi(
    /** Les quilles ne sont pas encore attribuées : aucun lancer possible. */
    val awaitingDraw: Boolean = false,
    /** Ce téléphone fait le tirage (organisateur) ; un invité attend. */
    val canDraw: Boolean = false,
    val lives: Int = 3,
)

/** Ce que porte une équipe en Killer ; ses vies restantes sont son score ([TeamUi.score]). */
data class KillerTeamUi(
    val pin: Int,
    val armed: Boolean = false,
    /** Vies retirées aux autres depuis le début de la manche. */
    val taken: Int = 0,
)

/** Effet d'un lancer de Killer, pour l'aperçu et le déroulé. */
data class KillerOutcome(
    /** Le lanceur devient tueur. */
    val armed: Boolean = false,
    /** Le lanceur a fait tomber sa propre quille en étant tueur. */
    val selfHit: Boolean = false,
    /** Ratés de suite après ce lancer, s'il est raté. */
    val misses: Int? = null,
    /** Ce raté coûte une vie. */
    val missedLife: Boolean = false,
    /** Adversaires qui perdent une vie. */
    val victims: List<String> = emptyList(),
    val win: Boolean = false,
    /** Le lanceur n'est pas encore tueur : il ne peut retirer aucune vie. */
    val unarmed: Boolean = false,
) {
    /** Mauvaise nouvelle pour le lanceur : affichée en corail. */
    val bad: Boolean get() = selfHit || misses != null
}

internal fun killerUi(state: SetState, canDraw: Boolean): KillerUi? =
    if (state.mode == KillerMode) {
        KillerUi(!KillerMode.isDrawn(state), canDraw, state.config.killer.lives)
    } else {
        null
    }

/** Compare l'état avant et après un passage de [thrower] ([missed] : raté ou faute) : qui s'arme, qui perd une vie. */
internal fun GameSnapshot.killerOutcome(
    before: SetState,
    after: SetState,
    thrower: TeamId,
    missed: Boolean,
): KillerOutcome {
    val old = before.team(thrower)!!
    val new = after.team(thrower)!!
    val lostLife = new.score < old.score
    val mark = KillerMode.killerState(new)
    return KillerOutcome(
        armed = KillerMode.killerState(old)?.killer == false && mark?.killer == true,
        selfHit = lostLife && !missed,
        misses = if (missed) old.misses + 1 else null,
        missedLife = lostLife && missed,
        victims =
            after.teams
                .filter { it.id != thrower && it.score < (before.team(it.id)?.score ?: 0) }
                .map { team(it.id)?.name ?: it.id.value },
        win = after.winner == thrower,
        unarmed = mark?.killer == false && !missed,
    )
}

/** Déroulé d'un Killer : l'effet de chaque passage (les points n'y comptent pas) et les vies à la fin du tour. */
internal fun GameSnapshot.killerLog(initial: SetState): List<LogRound> {
    var state = initial
    return describe(initial, currentSet.replay.effectiveLog)
        .map { entry ->
            val before = state
            state = reduce(before, entry.event).getOrThrow()
            val event = entry.event
            val thrower = entry.team.takeIf { event is Throw || event is Fault }
            val missed = event !is Throw || event.result.points == 0
            val item =
                logItem(entry).copy(
                    scoreBefore = null,
                    scoreAfter = null,
                    killer = thrower?.let { killerOutcome(before, state, it, missed) },
                )
            item to state
        }.groupBy { (item, _) -> item.round }
        .map { (round, entries) ->
            LogRound(
                round = round,
                items = entries.map { it.first },
                standings =
                    entries
                        .last()
                        .second.teams
                        .map { (team(it.id)?.name ?: it.id.value) to it.score },
            )
        }
}
