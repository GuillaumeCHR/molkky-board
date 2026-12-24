package com.yogistudio.molkkyboard.core.designsystem.format

import platform.Foundation.NSLocale
import platform.Foundation.preferredLanguages

private val SUPPORTED = setOf("fr", "en")

/**
 * Langue de l'app, « fr » ou « en » : la première langue préférée qu'elle connaît, sinon l'anglais (comme sur
 * Android). Le choix fait dans les Réglages de l'app passe en tête de ces langues (`AppleLanguages`), et c'est aussi
 * là que Compose lit la langue des textes : dates, nombres et voix suivent donc les textes affichés.
 */
fun appLanguageTag(): String =
    NSLocale.preferredLanguages
        .firstNotNullOfOrNull { (it as? String)?.substringBefore('-')?.takeIf(SUPPORTED::contains) }
        ?: "en"

internal fun appLocale(): NSLocale = NSLocale(localeIdentifier = appLanguageTag())
