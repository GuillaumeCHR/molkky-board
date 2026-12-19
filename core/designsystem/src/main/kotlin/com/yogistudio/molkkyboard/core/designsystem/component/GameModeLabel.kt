package com.yogistudio.molkkyboard.core.designsystem.component

import androidx.annotation.StringRes
import com.yogistudio.molkkyboard.core.designsystem.R

/** Nom et résumé d'un mode de jeu, par son identifiant (`GameModeRef.id`) ; `null` pour un mode inconnu. */
data class GameModeLabel(
    @StringRes val name: Int,
    @StringRes val summary: Int,
    /** Règle maison (variante rédigée par nous) plutôt que règle officielle. */
    val houseRule: Boolean,
)

fun gameModeLabel(id: String): GameModeLabel? =
    when (id) {
        "classic" -> GameModeLabel(R.string.ds_mode_classic, R.string.ds_mode_classic_summary, houseRule = false)
        "sudden-death" -> GameModeLabel(R.string.ds_mode_sudden_death, R.string.ds_mode_sudden_death_summary, true)
        "molkkout" -> GameModeLabel(R.string.ds_mode_molkkout, R.string.ds_mode_molkkout_summary, houseRule = false)
        "killer" -> GameModeLabel(R.string.ds_mode_killer, R.string.ds_mode_killer_summary, houseRule = true)
        else -> null
    }
