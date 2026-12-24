package com.yogistudio.molkkyboard.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.uikit.LocalUIViewController
import com.yogistudio.molkkyboard.core.designsystem.format.appLanguageTag
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.toKString
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSURLComponents
import platform.Foundation.NSURLQueryItem
import platform.Foundation.NSUserDefaults
import platform.Foundation.NSUserDomainMask
import platform.UIKit.UIApplication
import platform.UIKit.UIDevice
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerViewController
import platform.UniformTypeIdentifiers.UTTypeJSON
import platform.darwin.NSObject
import platform.posix.uname
import platform.posix.utsname

/** « iOS 18.2 · iPhone15,2 » : version du système et identifiant du modèle, rien d'autre. */
@OptIn(ExperimentalForeignApi::class)
internal actual fun platformSummary(): String {
    val machine =
        memScoped {
            val info = alloc<utsname>()
            uname(info.ptr)
            info.machine.toKString()
        }
    return "iOS ${UIDevice.currentDevice.systemVersion} · $machine"
}

/** Lien `mailto:` : l'app d'e-mail choisie sur l'iPhone s'ouvre avec le message prérempli. */
@Composable
internal actual fun rememberEmailComposer(): (subject: String, body: String) -> Boolean =
    remember {
        { subject, body ->
            val url =
                NSURLComponents(string = "mailto:$SUPPORT_EMAIL")
                    .apply {
                        queryItems =
                            listOf(
                                NSURLQueryItem(name = "subject", value = subject),
                                NSURLQueryItem(name = "body", value = body),
                            )
                    }.URL
            val app = UIApplication.sharedApplication
            if (url != null && app.canOpenURL(url)) {
                app.openURL(url, options = emptyMap<Any?, Any>(), completionHandler = null)
                true
            } else {
                false
            }
        }
    }

internal actual fun currentAppLanguage(): String = appLanguageTag()

/**
 * Place [tag] en tête des langues préférées de l'app (`AppleLanguages`), où iOS et Compose lisent la langue ;
 * la racine de l'app se recompose sur ce changement.
 */
internal actual fun setAppLanguage(tag: String) {
    NSUserDefaults.standardUserDefaults.setObject(listOf(tag), forKey = APPLE_LANGUAGES)
    AppLanguageChanges.notify(tag)
}

private const val APPLE_LANGUAGES = "AppleLanguages"

/**
 * Sauvegarde : le fichier est écrit dans le dossier Documents de l'app, visible dans l'app Fichiers (« Sur mon
 * iPhone › Molkky Board »), d'où l'utilisateur peut le déplacer ou le partager. Restauration : sélecteur de
 * documents du système, qui fournit une copie du fichier choisi (aucune permission).
 */
@Composable
internal actual fun rememberDocumentPickers(
    mimeType: String,
    onCreated: (String) -> Unit,
    onOpened: (String) -> Unit,
): DocumentPickers {
    val controller = LocalUIViewController.current
    val delegate = remember { DocumentPickerDelegate() }
    delegate.onPicked = onOpened
    return DocumentPickers(
        create = { fileName -> documentsPath(fileName)?.let(onCreated) },
        open = {
            val picker = UIDocumentPickerViewController(forOpeningContentTypes = listOf(UTTypeJSON), asCopy = true)
            picker.delegate = delegate
            controller.presentViewController(picker, animated = true, completion = null)
        },
    )
}

/** Chemin libre dans Documents : « nom.json », puis « nom (1).json »… sans jamais écraser un fichier. */
private fun documentsPath(fileName: String): String? {
    val manager = NSFileManager.defaultManager
    val directory =
        manager.URLsForDirectory(NSDocumentDirectory, inDomains = NSUserDomainMask).firstOrNull() as? NSURL
            ?: return null
    val base = fileName.substringBeforeLast('.')
    val extension = fileName.substringAfterLast('.', "")
    return generateSequence(0) { it + 1 }
        .map { n -> if (n == 0) fileName else "$base ($n).$extension" }
        .mapNotNull { directory.URLByAppendingPathComponent(it)?.path }
        .first { !manager.fileExistsAtPath(it) }
}

private class DocumentPickerDelegate :
    NSObject(),
    UIDocumentPickerDelegateProtocol {
    var onPicked: (String) -> Unit = {}

    override fun documentPicker(
        controller: UIDocumentPickerViewController,
        didPickDocumentsAtURLs: List<*>,
    ) {
        (didPickDocumentsAtURLs.firstOrNull() as? NSURL)?.path?.let(onPicked)
    }
}
