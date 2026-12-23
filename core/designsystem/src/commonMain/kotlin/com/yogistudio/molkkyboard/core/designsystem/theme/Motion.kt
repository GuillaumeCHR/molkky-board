package com.yogistudio.molkkyboard.core.designsystem.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable

/** Ressorts partagés : aucune animation linéaire dans l'application. */
object MBMotion {
    /** Retour généreux : quilles, boutons, compteurs. */
    fun <T> bouncy(): SpringSpec<T> =
        spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        )

    /** Mouvement posé : jauges, transitions. */
    fun <T> gentle(): SpringSpec<T> =
        spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow,
        )

    /** Réaction immédiate : appui. */
    fun <T> snappy(): SpringSpec<T> =
        spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMedium,
        )
}

/** Réglage système « Supprimer les animations » (sur Android, échelle de durée des animations à 0). */
@Composable
internal expect fun rememberSystemReducedMotion(): Boolean
