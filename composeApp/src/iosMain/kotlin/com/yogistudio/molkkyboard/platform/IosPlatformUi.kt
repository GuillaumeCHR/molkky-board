package com.yogistudio.molkkyboard.platform

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.yogistudio.molkkyboard.app.resources.Res
import com.yogistudio.molkkyboard.app.resources.about_licenses
import com.yogistudio.molkkyboard.app.resources.platform_coming_soon
import com.yogistudio.molkkyboard.core.designsystem.component.MBTopBar
import com.yogistudio.molkkyboard.core.designsystem.theme.MBDimens
import kotlinx.coroutines.flow.emptyFlow
import org.jetbrains.compose.resources.stringResource

/**
 * Écrans propres à iOS. Première version iOS : un seul téléphone, donc pas de partie à côté (« Rejoindre » et
 * « Inviter » sont masqués) ni de notification de partie en cours. Licences et partage d'image : étape I3.
 */
object IosPlatformUi : PlatformUi {
    override val nearby: Boolean get() = false

    @Composable
    override fun Licenses(onBack: () -> Unit) {
        ComingSoon(stringResource(Res.string.about_licenses), onBack)
    }

    @Composable
    override fun Join(link: String?, onBack: () -> Unit, onJoined: (gameId: String) -> Unit) {
        ComingSoon("", onBack)
    }

    @Composable
    override fun Invite(gameId: String, onBack: () -> Unit) {
        ComingSoon("", onBack)
    }

    @Composable
    override fun Share(onBack: () -> Unit) {
        ComingSoon("", onBack)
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
