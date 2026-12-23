package com.yogistudio.molkkyboard

import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.yogistudio.molkkyboard.core.data.SettingsRepository
import com.yogistudio.molkkyboard.core.designsystem.theme.MolkkyBoardTheme
import com.yogistudio.molkkyboard.core.model.ThemeMode
import com.yogistudio.molkkyboard.core.nearby.JoinLink
import com.yogistudio.molkkyboard.crash.CrashReports
import com.yogistudio.molkkyboard.navigation.LaunchTarget
import com.yogistudio.molkkyboard.navigation.MolkkyBoardNavHost
import com.yogistudio.molkkyboard.platform.AndroidPlatformUi
import com.yogistudio.molkkyboard.platform.BuildInfo
import com.yogistudio.molkkyboard.platform.LocalBuildInfo
import com.yogistudio.molkkyboard.startup.StartupLoader
import dev.zacsweers.metrox.viewmodel.LocalMetroViewModelFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

/** Activité unique. `AppCompatActivity` pour la langue par application sur les versions d'Android antérieures à 13. */
class MainActivity : AppCompatActivity() {
    private val graph get() = (application as MolkkyBoardApp).graph
    private val startupLoader: StartupLoader get() = graph.startupLoader
    private val settingsRepository: SettingsRepository get() = graph.settingsRepository
    private val crashReports: CrashReports get() = graph.crashReports

    /** Rapport du dernier plantage, proposé (jamais envoyé) au retour sur l'accueil. */
    private val crashReport = MutableStateFlow<String?>(null)

    /** Écran demandé par la notification « Saisir le lancer » ou par un raccourci de l'icône. */
    private val target = MutableStateFlow<LaunchTarget?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        // L'écran de démarrage système ne reste que le temps de lire les réglages (sons de l'intro).
        installSplashScreen().setKeepOnScreenCondition { !startupLoader.state.value.settingsRead }
        super.onCreate(savedInstanceState)
        // Portrait sur téléphone seulement. Sur grand écran (tablette, pliable ouvert), la mise en page s'adapte et
        // Android ignore de toute façon toute restriction d'orientation : rien n'est déclaré dans le manifeste.
        // Un pliable qu'on plie ou déplie recrée l'activité, qui réévalue ce choix.
        if (resources.configuration.smallestScreenWidthDp < LARGE_SCREEN_DP) {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        if (savedInstanceState == null) {
            readTarget(intent)
            lifecycleScope.launch { crashReport.value = withContext(Dispatchers.IO) { crashReports.pending() } }
        }
        AppShortcuts.publish(this)
        enableEdgeToEdge()
        setContent {
            val startup by startupLoader.state.collectAsStateWithLifecycle()
            val settings by settingsRepository.settings.collectAsStateWithLifecycle(initialValue = null)
            val dark =
                when (settings?.themeMode) {
                    ThemeMode.LIGHT -> false
                    ThemeMode.DARK -> true
                    ThemeMode.SYSTEM, null -> isSystemInDarkTheme()
                }
            val sunlight = settings?.sunlight ?: false
            // Icônes des barres système accordées au thème choisi, et non à celui du téléphone.
            val darkBars = dark && !sunlight
            DisposableEffect(darkBars) {
                val style =
                    if (darkBars) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                onDispose {}
            }
            // Les ViewModels des écrans viennent du graphe de l'app (Metro).
            CompositionLocalProvider(
                LocalMetroViewModelFactory provides graph.metroViewModelFactory,
                LocalBuildInfo provides BUILD_INFO,
            ) {
                MolkkyBoardTheme(darkTheme = dark, sunlight = sunlight) {
                    val open by target.collectAsStateWithLifecycle()
                    val crash by crashReport.collectAsStateWithLifecycle()
                    MolkkyBoardNavHost(
                        platform = AndroidPlatformUi,
                        startup = startup,
                        target = open,
                        onTargetOpened = { target.value = null },
                        crashReport = crash,
                        onCrashReportHandled = {
                            crashReport.value = null
                            lifecycleScope.launch(Dispatchers.IO) { crashReports.clear() }
                        },
                        settings = settings,
                        onNotificationPrompted = {
                            lifecycleScope.launch { settingsRepository.setNotificationPrompted() }
                        },
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        readTarget(intent)
    }

    /**
     * Seuls un identifiant de partie bien formé (UUID) et les trois raccourcis connus sont acceptés ; tout le reste
     * est ignoré.
     */
    private fun readTarget(intent: Intent?) {
        intent ?: return
        intent.getStringExtra(EXTRA_GAME_ID)?.let { id ->
            runCatching { UUID.fromString(id).toString() }.getOrNull()?.takeIf { it == id }?.let {
                target.value = LaunchTarget.Game(it)
            }
            return
        }
        // Debug seulement : l'émulateur n'a pas de caméra pour scanner le QR code de l'organisateur. Même validation
        // stricte que pour un scan ; jamais pris en compte en release.
        if (BuildConfig.DEBUG) {
            intent.getStringExtra(EXTRA_DEBUG_JOIN)?.takeIf { JoinLink.parse(it) != null }?.let {
                target.value = LaunchTarget.Join(it)
                return
            }
        }
        target.value =
            when (intent.getStringExtra(AppShortcuts.EXTRA_SHORTCUT)) {
                AppShortcuts.NEW_GAME -> LaunchTarget.NewGame
                AppShortcuts.PLACEMENT -> LaunchTarget.Placement
                AppShortcuts.RULES -> LaunchTarget.Rules
                else -> return
            }
    }

    companion object {
        const val EXTRA_GAME_ID = "com.yogistudio.molkkyboard.GAME_ID"
        private const val LARGE_SCREEN_DP = 600
        const val EXTRA_DEBUG_JOIN = "com.yogistudio.molkkyboard.DEBUG_JOIN"

        /** Version et options de build, pour l'interface commune (À propos, crédits, retours). */
        val BUILD_INFO =
            BuildInfo(
                versionName = BuildConfig.VERSION_NAME,
                versionCode = BuildConfig.VERSION_CODE,
                debug = BuildConfig.DEBUG,
                feedback = BuildConfig.FEEDBACK,
            )
    }
}
