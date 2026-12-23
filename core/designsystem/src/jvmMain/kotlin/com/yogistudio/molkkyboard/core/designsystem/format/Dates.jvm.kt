package com.yogistudio.molkkyboard.core.designsystem.format

import androidx.compose.runtime.Composable

/** Cible JVM : contrôle de compilation du code commun seulement (jamais livrée). */
@Composable
actual fun formatDate(
    epochMillis: Long,
    style: DateStyle,
): String = epochMillis.toString()
