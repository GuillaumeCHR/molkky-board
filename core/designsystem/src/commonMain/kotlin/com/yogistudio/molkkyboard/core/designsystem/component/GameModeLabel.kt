package com.yogistudio.molkkyboard.core.designsystem.component

import com.yogistudio.molkkyboard.core.designsystem.resources.Res
import com.yogistudio.molkkyboard.core.designsystem.resources.ds_mode_classic
import com.yogistudio.molkkyboard.core.designsystem.resources.ds_mode_classic_summary
import com.yogistudio.molkkyboard.core.designsystem.resources.ds_mode_killer
import com.yogistudio.molkkyboard.core.designsystem.resources.ds_mode_killer_summary
import com.yogistudio.molkkyboard.core.designsystem.resources.ds_mode_molkkout
import com.yogistudio.molkkyboard.core.designsystem.resources.ds_mode_molkkout_summary
import com.yogistudio.molkkyboard.core.designsystem.resources.ds_mode_sudden_death
import com.yogistudio.molkkyboard.core.designsystem.resources.ds_mode_sudden_death_summary
import org.jetbrains.compose.resources.StringResource

/** Nom et résumé d'un mode de jeu, par son identifiant (`GameModeRef.id`) ; `null` pour un mode inconnu. */
data class GameModeLabel(
    val name: StringResource,
    val summary: StringResource,
    /** Règle maison (variante rédigée par nous) plutôt que règle officielle. */
    val houseRule: Boolean,
)

fun gameModeLabel(id: String): GameModeLabel? =
    when (id) {
        "classic" -> GameModeLabel(Res.string.ds_mode_classic, Res.string.ds_mode_classic_summary, houseRule = false)
        "sudden-death" -> GameModeLabel(Res.string.ds_mode_sudden_death, Res.string.ds_mode_sudden_death_summary, true)
        "molkkout" -> GameModeLabel(Res.string.ds_mode_molkkout, Res.string.ds_mode_molkkout_summary, houseRule = false)
        "killer" -> GameModeLabel(Res.string.ds_mode_killer, Res.string.ds_mode_killer_summary, houseRule = true)
        else -> null
    }
