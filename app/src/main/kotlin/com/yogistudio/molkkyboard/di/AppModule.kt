package com.yogistudio.molkkyboard.di

import com.yogistudio.molkkyboard.BuildConfig
import com.yogistudio.molkkyboard.core.data.AppInfo
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides

@ContributesTo(AppScope::class)
interface AppModule {
    @Provides
    fun appInfo(): AppInfo = AppInfo { "Molkky Board ${BuildConfig.VERSION_NAME}" }
}
