package com.yogistudio.molkkyboard.core.model

import java.text.Normalizer

internal actual fun isControlOrFormat(codePoint: Int): Boolean =
    when (Character.getType(codePoint).toByte()) {
        Character.CONTROL,
        Character.LINE_SEPARATOR,
        Character.PARAGRAPH_SEPARATOR,
        Character.FORMAT,
        -> true

        else -> false
    }

internal actual fun String.withoutDiacritics(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")
