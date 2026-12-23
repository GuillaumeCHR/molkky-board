package com.yogistudio.molkkyboard.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalUriHandler

/** Ouvre une adresse dans le navigateur ; sans navigateur, rien ne se passe (l'adresse reste lisible à l'écran). */
@Composable
internal fun rememberUrlOpener(): (String) -> Unit {
    val handler = LocalUriHandler.current
    return remember(handler) { { url -> runCatching { handler.openUri(url) } } }
}
