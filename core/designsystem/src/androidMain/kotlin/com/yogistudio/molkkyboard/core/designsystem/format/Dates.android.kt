package com.yogistudio.molkkyboard.core.designsystem.format

import android.text.format.DateUtils
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun formatDate(
    epochMillis: Long,
    style: DateStyle,
): String {
    val flags =
        when (style) {
            DateStyle.SHORT -> {
                DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_ABBREV_MONTH
            }

            DateStyle.SHORT_WITH_TIME -> {
                DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_TIME or DateUtils.FORMAT_ABBREV_MONTH
            }

            DateStyle.MEDIUM -> {
                DateUtils.FORMAT_SHOW_DATE
            }

            DateStyle.WITH_YEAR -> {
                DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_YEAR
            }
        }
    // Le contexte porte la langue choisie dans l'app (AppCompat), comme avant la migration.
    return DateUtils.formatDateTime(LocalContext.current, epochMillis, flags)
}
