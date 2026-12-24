package com.yogistudio.molkkyboard.core.designsystem.format

import androidx.compose.runtime.Composable
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarUnitYear
import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.dateWithTimeIntervalSince1970

private const val MILLIS_PER_SECOND = 1000.0

/** Mêmes formes que `DateUtils` d'Android, par les modèles de date locaux d'iOS. */
@Composable
actual fun formatDate(
    epochMillis: Long,
    style: DateStyle,
): String {
    val date = NSDate.dateWithTimeIntervalSince1970(epochMillis / MILLIS_PER_SECOND)
    val template =
        when (style) {
            DateStyle.SHORT -> "dMMM"
            DateStyle.SHORT_WITH_TIME -> "dMMMjm"
            DateStyle.MEDIUM -> if (isCurrentYear(date)) "dMMMM" else "dMMMMy"
            DateStyle.WITH_YEAR -> "dMMMMy"
        }
    val locale = appLocale()
    val formatter = NSDateFormatter()
    formatter.locale = locale
    formatter.dateFormat = NSDateFormatter.dateFormatFromTemplate(template, 0u, locale) ?: template
    return formatter.stringFromDate(date)
}

private fun isCurrentYear(date: NSDate): Boolean {
    val calendar = NSCalendar.currentCalendar
    return calendar.component(NSCalendarUnitYear, date) == calendar.component(NSCalendarUnitYear, NSDate())
}
