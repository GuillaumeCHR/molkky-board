package com.yogistudio.molkkyboard.feature.game

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import platform.UIKit.UIApplication

/** Mise en veille automatique suspendue tant que l'écran de jeu est affiché. */
@Composable
internal actual fun KeepScreenOn() {
    DisposableEffect(Unit) {
        val app = UIApplication.sharedApplication
        val before = app.idleTimerDisabled
        app.idleTimerDisabled = true
        onDispose { app.idleTimerDisabled = before }
    }
}
