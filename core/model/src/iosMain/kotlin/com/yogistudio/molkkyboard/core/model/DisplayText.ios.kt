package com.yogistudio.molkkyboard.core.model

import platform.Foundation.NSCharacterSet
import platform.Foundation.NSString
import platform.Foundation.decomposedStringWithCanonicalMapping

private const val LINE_SEPARATOR = 0x2028
private const val PARAGRAPH_SEPARATOR = 0x2029

/** `controlCharacterSet` couvre les catégories Unicode Cc et Cf ; Zl et Zp n'ont chacune qu'un caractère. */
internal actual fun isControlOrFormat(codePoint: Int): Boolean =
    codePoint == LINE_SEPARATOR ||
        codePoint == PARAGRAPH_SEPARATOR ||
        NSCharacterSet.controlCharacterSet.longCharacterIsMember(codePoint.toUInt())

@Suppress("CAST_NEVER_SUCCEEDS") // String et NSString sont interchangeables sur les plateformes Apple.
actual fun String.withoutDiacritics(): String =
    (this as NSString).decomposedStringWithCanonicalMapping.replace(Regex("\\p{Mn}+"), "")
