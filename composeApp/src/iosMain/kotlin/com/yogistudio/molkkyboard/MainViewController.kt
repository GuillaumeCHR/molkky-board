package com.yogistudio.molkkyboard

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.window.ComposeUIViewController
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.yogistudio.molkkyboard.core.designsystem.theme.MolkkyBoardTheme
import com.yogistudio.molkkyboard.core.model.ThemeMode
import com.yogistudio.molkkyboard.di.IosAppGraph
import com.yogistudio.molkkyboard.navigation.MolkkyBoardNavHost
import com.yogistudio.molkkyboard.platform.AppLanguageChanges
import com.yogistudio.molkkyboard.platform.IosPlatformUi
import com.yogistudio.molkkyboard.platform.LocalBuildInfo
import com.yogistudio.molkkyboard.platform.iosBuildInfo
import dev.zacsweers.metro.createGraph
import dev.zacsweers.metrox.viewmodel.LocalMetroViewModelFactory
import platform.UIKit.UIApplication
import platform.UIKit.UIUserInterfaceStyle
import platform.UIKit.UIViewController
import platform.UIKit.UIWindow

/** Graphe de l'app, créé une fois pour toute la vie du processus. */
private val graph: IosAppGraph by lazy { createGraph<IosAppGraph>() }

/**
 * Point d'entrée appelé par l'app Swift (`iosApp`). Le chargement de démarrage part tout de suite, en parallèle
 * de l'intro, comme dans `Application.onCreate` sur Android.
 */
@Suppress("FunctionName", "unused")
fun MainViewController(): UIViewController {
    graph.startupLoader.start()
    return ComposeUIViewController { IosApp(graph) }
}

@Composable
private fun IosApp(graph: IosAppGraph) {
    val startup by graph.startupLoader.state.collectAsStateWithLifecycle()
    val settings by graph.settingsRepository.settings.collectAsStateWithLifecycle(initialValue = null)
    val language by AppLanguageChanges.current.collectAsStateWithLifecycle()
    val dark =
        when (settings?.themeMode) {
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
            ThemeMode.SYSTEM, null -> isSystemInDarkTheme()
        }
    val sunlight = settings?.sunlight ?: false
    WindowStyle(dark = dark && !sunlight, follow = settings?.themeMode == ThemeMode.SYSTEM && !sunlight)
    // La pile de navigation survit au changement de langue : seul le contenu est recomposé dans la nouvelle langue.
    val navController = rememberNavController()
    CompositionLocalProvider(
        LocalMetroViewModelFactory provides graph.metroViewModelFactory,
        LocalBuildInfo provides iosBuildInfo,
    ) {
        // Sur iOS, rien ne recrée l'écran quand la langue change (contrairement à l'activité Android) : la clé
        // recompose tout, textes, dates et nombres compris, dans la langue choisie.
        key(language) {
            MolkkyBoardTheme(darkTheme = dark, sunlight = sunlight) {
                MolkkyBoardNavHost(
                    platform = IosPlatformUi,
                    startup = startup,
                    navController = navController,
                    settings = settings,
                )
            }
        }
    }
}

/**
 * Style clair ou sombre de la fenêtre, accordé au thème choisi dans l'app : la barre d'état (heure, batterie) reste
 * lisible même si le thème diffère de celui du téléphone.
 */
@Composable
private fun WindowStyle(dark: Boolean, follow: Boolean) {
    DisposableEffect(dark, follow) {
        val style =
            when {
                follow -> UIUserInterfaceStyle.UIUserInterfaceStyleUnspecified
                dark -> UIUserInterfaceStyle.UIUserInterfaceStyleDark
                else -> UIUserInterfaceStyle.UIUserInterfaceStyleLight
            }
        UIApplication.sharedApplication.windows.forEach { (it as? UIWindow)?.overrideUserInterfaceStyle = style }
        onDispose {}
    }
}
