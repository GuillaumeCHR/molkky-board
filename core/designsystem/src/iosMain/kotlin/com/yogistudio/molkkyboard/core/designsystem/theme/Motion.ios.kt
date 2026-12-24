package com.yogistudio.molkkyboard.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.UIKit.UIAccessibilityIsReduceMotionEnabled

/** Réglage d'accessibilité « Réduire les animations » d'iOS. */
@Composable
internal actual fun rememberSystemReducedMotion(): Boolean = remember { UIAccessibilityIsReduceMotionEnabled() }
