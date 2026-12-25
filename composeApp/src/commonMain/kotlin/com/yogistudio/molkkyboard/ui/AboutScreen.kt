package com.yogistudio.molkkyboard.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yogistudio.molkkyboard.app.resources.Res
import com.yogistudio.molkkyboard.app.resources.about_contact
import com.yogistudio.molkkyboard.app.resources.about_contact_button
import com.yogistudio.molkkyboard.app.resources.about_contact_subject
import com.yogistudio.molkkyboard.app.resources.about_feedback
import com.yogistudio.molkkyboard.app.resources.about_feedback_body
import com.yogistudio.molkkyboard.app.resources.about_feedback_hint
import com.yogistudio.molkkyboard.app.resources.about_feedback_subject
import com.yogistudio.molkkyboard.app.resources.about_feedback_title
import com.yogistudio.molkkyboard.app.resources.about_license
import com.yogistudio.molkkyboard.app.resources.about_license_title
import com.yogistudio.molkkyboard.app.resources.about_license_trademarks
import com.yogistudio.molkkyboard.app.resources.about_licenses
import com.yogistudio.molkkyboard.app.resources.about_privacy_control
import com.yogistudio.molkkyboard.app.resources.about_privacy_headline
import com.yogistudio.molkkyboard.app.resources.about_privacy_local
import com.yogistudio.molkkyboard.app.resources.about_privacy_no_ads
import com.yogistudio.molkkyboard.app.resources.about_privacy_open_source
import com.yogistudio.molkkyboard.app.resources.about_privacy_policy
import com.yogistudio.molkkyboard.app.resources.about_privacy_policy_url
import com.yogistudio.molkkyboard.app.resources.about_privacy_single
import com.yogistudio.molkkyboard.app.resources.about_privacy_title
import com.yogistudio.molkkyboard.app.resources.about_publisher
import com.yogistudio.molkkyboard.app.resources.about_rate
import com.yogistudio.molkkyboard.app.resources.about_rate_app_store
import com.yogistudio.molkkyboard.app.resources.about_rate_hint
import com.yogistudio.molkkyboard.app.resources.about_rate_hint_app_store
import com.yogistudio.molkkyboard.app.resources.about_rate_title
import com.yogistudio.molkkyboard.app.resources.about_rate_url
import com.yogistudio.molkkyboard.app.resources.about_rate_url_app_store
import com.yogistudio.molkkyboard.app.resources.about_source
import com.yogistudio.molkkyboard.app.resources.about_source_button
import com.yogistudio.molkkyboard.app.resources.about_terms
import com.yogistudio.molkkyboard.app.resources.about_terms_url
import com.yogistudio.molkkyboard.app.resources.about_version
import com.yogistudio.molkkyboard.app.resources.settings_about
import com.yogistudio.molkkyboard.core.designsystem.brand.YogiStudioLogo
import com.yogistudio.molkkyboard.core.designsystem.component.MBTopBar
import com.yogistudio.molkkyboard.core.designsystem.component.MolkkyBoardLogotype
import com.yogistudio.molkkyboard.core.designsystem.theme.MBDimens
import com.yogistudio.molkkyboard.platform.LocalBuildInfo
import com.yogistudio.molkkyboard.platform.SUPPORT_EMAIL
import com.yogistudio.molkkyboard.platform.StoreLink
import com.yogistudio.molkkyboard.platform.deviceSummary
import com.yogistudio.molkkyboard.platform.rememberEmailComposer
import com.yogistudio.molkkyboard.platform.rememberUrlOpener
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * « À propos » : logotype, version, éditeur, encart « Vie privée » (chaque phrase est vraie et vérifiable), crédits
 * (bloc « Crédits », la liste des bibliothèques sur son propre écran) et, dans les versions de test, « Envoyer un
 * retour ».
 */
@Composable
internal fun AboutScreen(
    onBack: () -> Unit,
    onLicenses: () -> Unit,
    /** Partie à côté disponible : l'encart « Vie privée » décrit alors les échanges entre téléphones. */
    nearby: Boolean = true,
    storeLink: StoreLink? = StoreLink.GooglePlay,
) {
    val openUrl = rememberUrlOpener()
    val sendEmail = rememberEmailComposer()
    val build = LocalBuildInfo.current
    val scroll = rememberScrollState()
    Column(Modifier.fillMaxSize()) {
        MBTopBar(stringResource(Res.string.settings_about), onBack)
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(scroll)
                    .navigationBarsPadding()
                    .padding(MBDimens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(MBDimens.Gap),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MolkkyBoardLogotype(fontSize = 44.sp)
            Text(
                stringResource(Res.string.about_version, build.versionName),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(stringResource(Res.string.about_publisher), style = MaterialTheme.typography.bodyLarge)
            Text(stringResource(Res.string.about_contact, SUPPORT_EMAIL), style = MaterialTheme.typography.bodyMedium)
            YogiStudioLogo(markSize = 56.dp)
            AboutCard(Res.string.about_privacy_title) {
                // L'essentiel en tête, en gras : rien n'est collecté, et l'app ne peut de toute façon rien envoyer.
                Text(
                    stringResource(Res.string.about_privacy_headline),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                listOf(
                    Res.string.about_privacy_no_ads,
                    if (nearby) Res.string.about_privacy_local else Res.string.about_privacy_single,
                    Res.string.about_privacy_control,
                    Res.string.about_privacy_open_source,
                ).forEach {
                    Text(stringResource(it), style = MaterialTheme.typography.bodyLarge)
                }
                // Pages du site, dans la langue de l'app (exigées par Google Play) : ouvertes dans le navigateur.
                val privacyUrl = stringResource(Res.string.about_privacy_policy_url)
                val termsUrl = stringResource(Res.string.about_terms_url)
                OutlinedButton(
                    onClick = { openUrl(privacyUrl) },
                    modifier = Modifier.heightIn(min = MBDimens.MinTouch),
                ) { Text(stringResource(Res.string.about_privacy_policy)) }
                OutlinedButton(
                    onClick = { openUrl(termsUrl) },
                    modifier = Modifier.heightIn(min = MBDimens.MinTouch),
                ) { Text(stringResource(Res.string.about_terms)) }
            }
            LicenseCard()
            // Un simple lien vers la fiche : pas d'API In-App Review (bibliothèque Google propriétaire, exclue de
            // F-Droid), et jamais de sollicitation pendant le jeu.
            if (storeLink != null) {
                val appStore = storeLink == StoreLink.AppStore
                val storeUrl =
                    stringResource(if (appStore) Res.string.about_rate_url_app_store else Res.string.about_rate_url)
                AboutCard(Res.string.about_rate_title) {
                    Text(
                        stringResource(
                            if (appStore) Res.string.about_rate_hint_app_store else Res.string.about_rate_hint,
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    OutlinedButton(
                        onClick = { openUrl(storeUrl) },
                        modifier = Modifier.heightIn(min = MBDimens.MinTouch),
                    ) { Text(stringResource(if (appStore) Res.string.about_rate_app_store else Res.string.about_rate)) }
                }
            }
            if (build.feedback) {
                val subject = stringResource(Res.string.about_feedback_subject)
                val body = stringResource(Res.string.about_feedback_body, deviceSummary(build))
                AboutCard(Res.string.about_feedback_title) {
                    Text(stringResource(Res.string.about_feedback_hint), style = MaterialTheme.typography.bodyLarge)
                    OutlinedButton(
                        onClick = { sendEmail(subject, body) },
                        modifier = Modifier.heightIn(min = MBDimens.MinTouch),
                    ) { Text(stringResource(Res.string.about_feedback)) }
                }
            }
            CreditsSection(scroll, onLicenses)
        }
    }
}

@Composable
private fun AboutCard(title: StringResource, content: @Composable () -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(MBDimens.SmallGap)) {
            Text(
                stringResource(title),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Start,
                modifier = Modifier.semantics { heading() },
            )
            content()
        }
    }
}

/** Licence GPL v3, code source public, marques réservées et adresse de contact de Yogi Studio. */
@Composable
private fun LicenseCard() {
    val openUrl = rememberUrlOpener()
    val sendEmail = rememberEmailComposer()
    val subject = stringResource(Res.string.about_contact_subject)
    AboutCard(Res.string.about_license_title) {
        listOf(Res.string.about_license, Res.string.about_license_trademarks).forEach {
            Text(stringResource(it), style = MaterialTheme.typography.bodyLarge)
        }
        Text(stringResource(Res.string.about_source, SOURCE_URL), style = MaterialTheme.typography.bodyLarge)
        OutlinedButton(
            onClick = { openUrl(SOURCE_URL) },
            modifier = Modifier.heightIn(min = MBDimens.MinTouch),
        ) { Text(stringResource(Res.string.about_source_button)) }
        Text(stringResource(Res.string.about_contact, SUPPORT_EMAIL), style = MaterialTheme.typography.bodyLarge)
        OutlinedButton(
            onClick = { sendEmail(subject, "") },
            modifier = Modifier.heightIn(min = MBDimens.MinTouch),
        ) { Text(stringResource(Res.string.about_contact_button)) }
    }
}

private const val SOURCE_URL = "https://github.com/GuillaumeCHR/molkky-board"
