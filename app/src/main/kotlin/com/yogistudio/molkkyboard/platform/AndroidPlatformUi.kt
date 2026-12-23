package com.yogistudio.molkkyboard.platform

import android.content.res.Resources
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mikepenz.aboutlibraries.ui.compose.android.produceLibraries
import com.mikepenz.aboutlibraries.ui.compose.m3.LibrariesContainer
import com.yogistudio.molkkyboard.R
import com.yogistudio.molkkyboard.app.resources.Res
import com.yogistudio.molkkyboard.app.resources.about_licenses
import com.yogistudio.molkkyboard.core.designsystem.component.MBTopBar
import com.yogistudio.molkkyboard.feature.nearby.InviteScreen
import com.yogistudio.molkkyboard.feature.nearby.JoinScreen
import com.yogistudio.molkkyboard.feature.share.ShareScreen
import com.yogistudio.molkkyboard.navigation.SharingViewModel
import com.yogistudio.molkkyboard.navigation.badgeFor
import com.yogistudio.molkkyboard.navigation.text
import com.yogistudio.molkkyboard.notification.NotificationPermissionPrompt
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource

/** Écrans et services propres à Android, branchés dans la navigation commune. */
object AndroidPlatformUi : PlatformUi {
    @Composable
    override fun Licenses(onBack: () -> Unit) {
        // Licences collectées au build (AboutLibraries, sans accès réseau).
        val libraries by produceLibraries(R.raw.aboutlibraries)
        Column(Modifier.fillMaxSize()) {
            MBTopBar(stringResource(Res.string.about_licenses), onBack)
            LibrariesContainer(libraries, Modifier.fillMaxSize())
        }
    }

    @Composable
    override fun Join(link: String?, onBack: () -> Unit, onJoined: (gameId: String) -> Unit) {
        JoinScreen(initialLink = link, onBack = onBack, onJoined = onJoined)
    }

    @Composable
    override fun Invite(gameId: String, onBack: () -> Unit) {
        InviteScreen(gameId, onBack = onBack)
    }

    @Composable
    override fun Share(onBack: () -> Unit) {
        ShareScreen(onBack = onBack)
    }

    @Composable
    override fun rememberGameSharing(gameId: String): GameSharing {
        val resources: Resources = LocalContext.current.resources
        val sharing = metroViewModel<SharingViewModel>()
        val nearby by sharing.state.collectAsStateWithLifecycle()
        val notices = remember(sharing, resources) { sharing.notices.map { it.text(resources) } }
        return GameSharing(connection = nearby.badgeFor(gameId), notices = notices, leave = sharing::leave)
    }

    @Composable
    override fun NotificationPrompt(prompted: Boolean?, enabled: Boolean, onPrompted: () -> Unit) {
        NotificationPermissionPrompt(prompted, enabled, onPrompted)
    }
}
