package com.yogistudio.molkkyboard.core.designsystem.format

import java.util.Locale

actual fun Float.oneDecimal(): String = String.format(Locale.getDefault(), "%.1f", this)
