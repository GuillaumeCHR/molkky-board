package com.yogistudio.molkkyboard.core.designsystem.format

import java.util.Locale

// La langue par défaut suit celle de l'app (AppCompat met à jour Locale.getDefault()).
actual fun Float.oneDecimal(): String = String.format(Locale.getDefault(), "%.1f", this)
