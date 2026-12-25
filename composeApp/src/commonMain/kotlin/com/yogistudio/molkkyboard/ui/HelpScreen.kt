package com.yogistudio.molkkyboard.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.yogistudio.molkkyboard.app.resources.Res
import com.yogistudio.molkkyboard.app.resources.help_contact
import com.yogistudio.molkkyboard.app.resources.help_contact_button
import com.yogistudio.molkkyboard.app.resources.help_contact_subject
import com.yogistudio.molkkyboard.app.resources.help_contact_title
import com.yogistudio.molkkyboard.app.resources.help_title
import com.yogistudio.molkkyboard.core.designsystem.component.MBTopBar
import com.yogistudio.molkkyboard.core.designsystem.theme.MBDimens
import com.yogistudio.molkkyboard.feature.game.RulesContent
import com.yogistudio.molkkyboard.platform.LocalBuildInfo
import com.yogistudio.molkkyboard.platform.SUPPORT_EMAIL
import com.yogistudio.molkkyboard.platform.deviceSummary
import com.yogistudio.molkkyboard.platform.rememberEmailComposer
import org.jetbrains.compose.resources.stringResource

/**
 * Aide (accueil, Réglages) : questions sur l'utilisation de l'app, puis les règles et leur FAQ, le tout couvert par la
 * même recherche ; en bas, une question à Yogi Studio par e-mail (l'utilisateur relit avant d'envoyer).
 */
@Composable
internal fun HelpScreen(onBack: () -> Unit, nearby: Boolean = true) {
    Column(Modifier.fillMaxSize()) {
        MBTopBar(stringResource(Res.string.help_title), onBack)
        RulesContent(Modifier.navigationBarsPadding(), appHelp = true, footer = { ContactCard() }, nearby = nearby)
    }
}

@Composable
private fun ContactCard() {
    val sendEmail = rememberEmailComposer()
    val build = LocalBuildInfo.current
    val subject = stringResource(Res.string.help_contact_subject)
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().padding(top = 20.dp),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                stringResource(Res.string.help_contact_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() },
            )
            Text(stringResource(Res.string.help_contact, SUPPORT_EMAIL), style = MaterialTheme.typography.bodyLarge)
            OutlinedButton(
                // Seuls la version et le modèle sont joints, pour situer la question ; rien d'autre.
                onClick = { sendEmail(subject, "\n\n— ${deviceSummary(build)}") },
                modifier = Modifier.heightIn(min = MBDimens.MinTouch),
            ) { Text(stringResource(Res.string.help_contact_button)) }
        }
    }
}
