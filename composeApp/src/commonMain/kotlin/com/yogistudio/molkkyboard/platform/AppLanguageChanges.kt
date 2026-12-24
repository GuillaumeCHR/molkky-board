package com.yogistudio.molkkyboard.platform

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Langue choisie dans l'app pendant la session. Sur Android, le système recrée l'activité de lui-même ; sur iOS, la
 * racine de l'app observe ce flux et recompose tout l'écran dans la nouvelle langue.
 */
object AppLanguageChanges {
    private val tag = MutableStateFlow<String?>(null)

    val current: StateFlow<String?> = tag.asStateFlow()

    internal fun notify(newTag: String) {
        tag.value = newTag
    }
}
