package com.yogistudio.molkkyboard.platform

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import androidx.core.os.LocaleListCompat
import java.util.Locale

internal actual fun platformSummary(): String =
    "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}) · ${Build.MANUFACTURER} ${Build.MODEL}"

/** L'envoi passe par la messagerie de l'utilisateur (l'app elle-même ne se connecte pas à Internet). */
@Composable
internal actual fun rememberEmailComposer(): (subject: String, body: String) -> Boolean {
    val context = LocalContext.current
    return remember(context) {
        { subject, body ->
            val intent =
                Intent(Intent.ACTION_SENDTO, "mailto:".toUri())
                    .putExtra(Intent.EXTRA_EMAIL, arrayOf(SUPPORT_EMAIL))
                    .putExtra(Intent.EXTRA_SUBJECT, subject)
                    .putExtra(Intent.EXTRA_TEXT, body)
            try {
                context.startActivity(intent)
                true
            } catch (_: ActivityNotFoundException) {
                false
            }
        }
    }
}

/** Langue par application : AppCompat, pour les versions d'Android antérieures à 13. */
internal actual fun currentAppLanguage(): String {
    val chosen = AppCompatDelegate.getApplicationLocales()
    return (if (chosen.isEmpty) Locale.getDefault() else chosen[0])?.language ?: Locale.getDefault().language
}

internal actual fun setAppLanguage(tag: String) {
    AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
}

@Composable
internal actual fun rememberDocumentPickers(
    mimeType: String,
    onCreated: (String) -> Unit,
    onOpened: (String) -> Unit,
): DocumentPickers {
    val create =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(mimeType)) { uri ->
            uri?.let { onCreated(it.toString()) }
        }
    val open =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri?.let { onOpened(it.toString()) }
        }
    return DocumentPickers(
        create = { create.launch(it) },
        // Un fichier de sauvegarde partagé peut avoir perdu son type : on accepte aussi le texte et le binaire.
        open = { open.launch(arrayOf(mimeType, "text/plain", "application/octet-stream")) },
    )
}
