package com.yogistudio.molkkyboard.di

import com.yogistudio.molkkyboard.core.data.SettingsRepository
import com.yogistudio.molkkyboard.startup.StartupLoader
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metrox.viewmodel.ViewModelGraph

/**
 * Graphe de dépendances de l'app iOS, vérifié à la compilation par Metro comme celui d'Android : les modules y
 * contribuent leurs liaisons (`@ContributesTo(AppScope::class)`), dont leurs versions iOS (`iosMain`).
 */
@DependencyGraph(AppScope::class)
interface IosAppGraph : ViewModelGraph {
    val startupLoader: StartupLoader
    val settingsRepository: SettingsRepository
}
