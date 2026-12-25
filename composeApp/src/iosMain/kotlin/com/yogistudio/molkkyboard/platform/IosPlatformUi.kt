package com.yogistudio.molkkyboard.platform

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.mikepenz.aboutlibraries.ui.compose.m3.LibrariesContainer
import com.mikepenz.aboutlibraries.ui.compose.produceLibraries
import com.yogistudio.molkkyboard.app.resources.Res
import com.yogistudio.molkkyboard.app.resources.about_licenses
import com.yogistudio.molkkyboard.app.resources.platform_coming_soon
import com.yogistudio.molkkyboard.core.designsystem.component.MBTopBar
import com.yogistudio.molkkyboard.core.designsystem.theme.MBDimens
import com.yogistudio.molkkyboard.feature.share.ShareScreen
import kotlinx.coroutines.flow.emptyFlow
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.stringResource

/**
 * Écrans propres à iOS. Première version iOS : un seul téléphone, donc pas de partie à côté (« Rejoindre » et
 * « Inviter » sont masqués, ces écrans ne sont jamais ouverts) ni de notification de partie en cours.
 */
object IosPlatformUi : PlatformUi {
    override val nearby: Boolean get() = false

    override val ongoingNotification: Boolean get() = false

    /** Lien vers l'App Store : quand l'app y sera publiée (son identifiant Apple n'est connu qu'alors). */
    override val storeLink: StoreLink? get() = StoreLink.AppStore

    /** Licences collectées au build (AboutLibraries, sans accès réseau) pour les bibliothèques de l'app iOS. */
    @OptIn(ExperimentalResourceApi::class)
    @Composable
    override fun Licenses(onBack: () -> Unit) {
        val libraries by produceLibraries { Res.readBytes("files/aboutlibraries.json").decodeToString() }
        Column(Modifier.fillMaxSize()) {
            MBTopBar(stringResource(Res.string.about_licenses), onBack)
            LibrariesContainer(libraries, Modifier.fillMaxSize())
        }
    }

    @Composable
    override fun Join(link: String?, onBack: () -> Unit, onJoined: (gameId: String) -> Unit) {
        ComingSoon("", onBack)
    }

    @Composable
    override fun Invite(gameId: String, onBack: () -> Unit) {
        ComingSoon("", onBack)
    }

    /** Vignette du moment, partagée par la feuille de partage d'iOS (ni mini-clip ni GIF dans cette version). */
    @Composable
    override fun Share(onBack: () -> Unit) {
        ShareScreen(onBack = onBack)
    }

    @Composable
    override fun rememberGameSharing(gameId: String): GameSharing =
        remember { GameSharing(connection = null, notices = emptyFlow(), leave = {}) }

    @Composable
    override fun NotificationPrompt(prompted: Boolean?, enabled: Boolean, onPrompted: () -> Unit) = Unit
}

@Composable
private fun ComingSoon(title: String, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        MBTopBar(title, onBack)
        Text(
            stringResource(Res.string.platform_coming_soon),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(MBDimens.ScreenPadding),
        )
    }
}
