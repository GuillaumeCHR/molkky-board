package com.yogistudio.molkkyboard.platform

import androidx.compose.runtime.Composable

// Cible JVM : contrôle de compilation du code commun seulement (jamais livrée).

internal actual fun platformSummary(): String = "JVM"

@Composable
internal actual fun rememberEmailComposer(): (subject: String, body: String) -> Boolean = { _, _ -> false }

internal actual fun currentAppLanguage(): String = "en"

internal actual fun setAppLanguage(tag: String) = Unit

@Composable
internal actual fun rememberDocumentPickers(
    mimeType: String,
    onCreated: (String) -> Unit,
    onOpened: (String) -> Unit,
): DocumentPickers = DocumentPickers(create = {}, open = {})
