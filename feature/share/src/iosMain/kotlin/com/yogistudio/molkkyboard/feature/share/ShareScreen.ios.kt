package com.yogistudio.molkkyboard.feature.share

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.uikit.LocalUIViewController
import com.yogistudio.molkkyboard.core.designsystem.component.BigActionButton
import com.yogistudio.molkkyboard.core.designsystem.component.BigActionKind
import com.yogistudio.molkkyboard.core.designsystem.photo.jpegBytes
import com.yogistudio.molkkyboard.core.designsystem.photo.rememberIosPhotoPickers
import com.yogistudio.molkkyboard.core.designsystem.photo.scaledToFit
import com.yogistudio.molkkyboard.core.designsystem.theme.MBDimens
import com.yogistudio.molkkyboard.feature.share.resources.Res
import com.yogistudio.molkkyboard.feature.share.resources.share_button
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import platform.Foundation.NSData
import platform.Foundation.NSDate
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.create
import platform.Foundation.timeIntervalSince1970
import platform.Foundation.writeToFile
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIImage

/** Photo du moment : photothèque (sans permission) ou appareil photo ; rien n'est conservé, aucune métadonnée. */
@Composable
internal actual fun rememberMomentPhotoSources(onPhoto: (ImageBitmap) -> Unit): MomentPhotoSources {
    val controller = LocalUIViewController.current
    val pickers = rememberIosPhotoPickers()
    val scope = rememberCoroutineScope()
    val load: (UIImage?) -> Unit = { image ->
        if (image != null) scope.launch { image.toMomentBitmap()?.let(onPhoto) }
    }
    return MomentPhotoSources(
        takePhoto = { pickers.takePhoto(controller, load) },
        pickFromGallery = { pickers.pickFromLibrary(controller, load) },
    )
}

private suspend fun UIImage.toMomentBitmap(): ImageBitmap? =
    withContext(Dispatchers.Default) {
        scaledToFit(MOMENT_MAX_SIZE).jpegBytes(MOMENT_JPEG_QUALITY)?.let {
            Image.makeFromEncoded(it).toComposeImageBitmap()
        }
    }

/**
 * Feuille de partage d'iOS (`UIActivityViewController`) avec la vignette en PNG et le texte d'accompagnement : elle
 * propose aussi « Enregistrer l'image » et les apps installées (WhatsApp, Instagram…), sans raccourci propre à l'app.
 */
@Composable
internal actual fun ShareButtons(layer: GraphicsLayer, text: String) {
    val controller = LocalUIViewController.current
    val scope = rememberCoroutineScope()
    BigActionButton(
        stringResource(Res.string.share_button),
        {
            scope.launch {
                val bitmap = layer.toImageBitmap()
                val file = withContext(Dispatchers.IO) { writePng(bitmap) } ?: return@launch
                val sheet = UIActivityViewController(activityItems = listOf(file, text), applicationActivities = null)
                controller.presentViewController(sheet, animated = true, completion = null)
            }
        },
        BigActionKind.Primary,
        Modifier.fillMaxWidth().navigationBarsPadding().padding(MBDimens.ScreenPadding),
    )
}

/** Mini-clip et GIF : pas dans la première version iOS. */
@Composable
internal actual fun ReelSection(data: ReelData, text: String) = Unit

/**
 * PNG produit de zéro (aucune métadonnée) dans le dossier temporaire `share`, vidé à chaque partage : la feuille de
 * partage n'a besoin du fichier que le temps de l'envoi.
 */
@OptIn(ExperimentalForeignApi::class)
private fun writePng(bitmap: ImageBitmap): NSURL? {
    val bytes = Image.makeFromBitmap(bitmap.asSkiaBitmap()).encodeToData(EncodedImageFormat.PNG)?.bytes ?: return null
    val manager = NSFileManager.defaultManager
    val directory = NSTemporaryDirectory() + "share"
    manager.removeItemAtPath(directory, error = null)
    manager.createDirectoryAtPath(directory, withIntermediateDirectories = true, attributes = null, error = null)
    val path = "$directory/molkky-board-${NSDate().timeIntervalSince1970.toLong()}.png"
    val written =
        bytes
            .usePinned { NSData.create(bytes = it.addressOf(0), length = bytes.size.convert()) }
            .writeToFile(path, atomically = true)
    return if (written) NSURL.fileURLWithPath(path) else null
}

private const val MOMENT_MAX_SIZE = 2_160.0
private const val MOMENT_JPEG_QUALITY = 0.9
