package com.yogistudio.molkkyboard.core.designsystem.format

import platform.Foundation.NSNumber
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterDecimalStyle

/** « 5,6 » en français, « 5.6 » en anglais, comme `String.format("%.1f")` sur Android. */
actual fun Float.oneDecimal(): String {
    val formatter = NSNumberFormatter()
    formatter.locale = appLocale()
    formatter.numberStyle = NSNumberFormatterDecimalStyle
    formatter.minimumFractionDigits = 1u
    formatter.maximumFractionDigits = 1u
    formatter.usesGroupingSeparator = false
    return formatter.stringFromNumber(NSNumber(float = this)) ?: toString()
}
