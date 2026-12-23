package com.yogistudio.molkkyboard.di

import android.content.Context
import com.yogistudio.molkkyboard.core.data.SettingsRepository
import com.yogistudio.molkkyboard.crash.CrashReports
import com.yogistudio.molkkyboard.notification.OngoingGameNotifier
import com.yogistudio.molkkyboard.startup.StartupLoader
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import dev.zacsweers.metrox.viewmodel.ViewModelGraph

/**
 * Graphe de dépendances de l'app, vérifié à la compilation par Metro : une dépendance manquante fait échouer le
 * build. Chaque module y contribue ses liaisons (`@ContributesTo(AppScope::class)`) et ses ViewModels.
 */
@DependencyGraph(AppScope::class)
interface AppGraph : ViewModelGraph {
    val startupLoader: StartupLoader
    val ongoingGameNotifier: OngoingGameNotifier
    val crashReports: CrashReports
    val settingsRepository: SettingsRepository

    @DependencyGraph.Factory
    fun interface Factory {
        /** [context] : le contexte de l'application (jamais celui d'une activité). */
        fun create(
            @Provides context: Context,
        ): AppGraph
    }
}
