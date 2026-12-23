package com.yogistudio.molkkyboard.feature.game

import androidx.compose.runtime.Composable

/** Cible JVM : contrôle de compilation du code commun seulement (jamais livrée). */
@Composable
internal actual fun rememberVoiceAnnouncer(enabled: Boolean): VoiceAnnouncer? = null
