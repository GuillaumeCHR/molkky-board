package com.yogistudio.molkkyboard.core.designsystem.component

import androidx.compose.runtime.Composable

/**
 * Rien à faire sur iOS : une app ne peut pas dessiner par-dessus une autre, le détournement de toucher
 * (tapjacking) contre lequel Android a besoin de `filterTouchesWhenObscured` n'existe pas.
 */
@Composable
actual fun ObscuredTouchGuard() = Unit
