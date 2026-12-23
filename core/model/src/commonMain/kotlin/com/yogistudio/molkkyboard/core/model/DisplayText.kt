package com.yogistudio.molkkyboard.core.model

/*
 * Textes saisis par les joueurs (pseudos, noms d'équipe, lieu) : on refuse les caractères invisibles qui changent
 * l'affichage, comme l'inversion du sens de lecture (U+202E), les isolats bidirectionnels, les espaces de largeur
 * nulle ou les séparateurs de ligne, ainsi que les caractères de contrôle. Le liant sans chasse (U+200D) reste
 * permis : il compose les emoji (👨‍👩‍👧).
 */

/** Vrai pour un caractère de contrôle, un séparateur de ligne ou de paragraphe, ou un caractère de mise en forme. */
internal expect fun isControlOrFormat(codePoint: Int): Boolean

/** Le texte décomposé (NFD) sans ses diacritiques : « Léa » → « Lea ». */
internal expect fun String.withoutDiacritics(): String

private const val ZERO_WIDTH_JOINER = 0x200D
private const val HIGH_SURROGATE_START = 0xD800
private const val LOW_SURROGATE_START = 0xDC00
private const val SUPPLEMENTARY_START = 0x10000
private const val SURROGATE_BITS = 10

private fun isUnsafe(codePoint: Int): Boolean = codePoint != ZERO_WIDTH_JOINER && isControlOrFormat(codePoint)

/**
 * Parcourt les points de code du texte, comme `String.codePoints()` de Java : une paire de substitution valide donne
 * un seul point de code, un demi-caractère isolé est rendu tel quel. [action] reçoit aussi sa place dans le texte.
 */
private inline fun String.forEachCodePoint(action: (start: Int, end: Int, codePoint: Int) -> Unit) {
    var i = 0
    while (i < length) {
        val high = this[i]
        if (high.isHighSurrogate() && i + 1 < length && this[i + 1].isLowSurrogate()) {
            val low = this[i + 1]
            val codePoint =
                ((high.code - HIGH_SURROGATE_START) shl SURROGATE_BITS) +
                    (low.code - LOW_SURROGATE_START) + SUPPLEMENTARY_START
            action(i, i + 2, codePoint)
            i += 2
        } else {
            action(i, i + 1, high.code)
            i++
        }
    }
}

/** Vrai si le texte contient un caractère de contrôle ou de mise en forme invisible. */
fun String.hasUnsafeChars(): Boolean {
    forEachCodePoint { _, _, cp -> if (isUnsafe(cp)) return true }
    return false
}

/**
 * Le texte sans ses caractères de contrôle ou de mise en forme invisibles (filtre à la saisie). [keepNewlines] :
 * garde les retours à la ligne d'un texte libre sur plusieurs lignes.
 */
fun String.withoutUnsafeChars(keepNewlines: Boolean = false): String {
    val keep = { cp: Int -> !isUnsafe(cp) || (keepNewlines && cp == '\n'.code) }
    var clean = true
    forEachCodePoint { _, _, cp -> if (!keep(cp)) clean = false }
    if (clean) return this
    return buildString {
        this@withoutUnsafeChars.forEachCodePoint { start, end, cp ->
            if (keep(cp)) append(this@withoutUnsafeChars, start, end)
        }
    }
}

/**
 * Clé de comparaison de deux noms (joueurs, équipes) : sans majuscules, sans accents, espaces réduits. « Léa »,
 * « lea » et « Léa » désignent la même personne pour l'app.
 */
fun String.nameKey(): String =
    trim()
        .withoutDiacritics()
        .lowercase()
        .replace(Regex("\\s+"), " ")

/**
 * Premier nom libre à partir de [this] : « Léa 2 », « Léa 3 »… (longueur bornée à [maxLength]), différent de tous
 * les noms [taken] au sens de [nameKey].
 */
fun String.nextFreeName(taken: Collection<String>, maxLength: Int): String {
    val keys = taken.map { it.nameKey() }.toSet()
    val base = trim()
    return (2..taken.size + 2)
        .asSequence()
        .map { n -> "${base.take(maxLength - " $n".length).trimEnd()} $n" }
        .first { it.nameKey() !in keys }
}
