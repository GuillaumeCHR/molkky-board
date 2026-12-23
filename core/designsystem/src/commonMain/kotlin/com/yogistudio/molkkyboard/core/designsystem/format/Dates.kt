package com.yogistudio.molkkyboard.core.designsystem.format

import androidx.compose.runtime.Composable

/** Présentation d'une date, dans la langue de l'app (format local de la plateforme). */
enum class DateStyle {
    /** « 22 déc. » */
    SHORT,

    /** « 22 déc., 20:50 » */
    SHORT_WITH_TIME,

    /** « 22 décembre » (année seulement si ce n'est pas l'année en cours). */
    MEDIUM,

    /** « 22 décembre 2026 » */
    WITH_YEAR,
}

/** Date de [epochMillis] (millisecondes depuis l'époque Unix) dans le style demandé. */
@Composable
expect fun formatDate(
    epochMillis: Long,
    style: DateStyle,
): String
