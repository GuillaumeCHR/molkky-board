package com.yogistudio.molkkyboard.core.designsystem.photo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.useContents
import kotlinx.cinterop.usePinned
import platform.CoreGraphics.CGRectMake
import platform.CoreGraphics.CGSizeMake
import platform.Foundation.NSData
import platform.PhotosUI.PHPickerConfiguration
import platform.PhotosUI.PHPickerFilter
import platform.PhotosUI.PHPickerResult
import platform.PhotosUI.PHPickerViewController
import platform.PhotosUI.PHPickerViewControllerDelegateProtocol
import platform.UIKit.UIGraphicsImageRenderer
import platform.UIKit.UIGraphicsImageRendererFormat
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIImagePickerController
import platform.UIKit.UIImagePickerControllerDelegateProtocol
import platform.UIKit.UIImagePickerControllerOriginalImage
import platform.UIKit.UIImagePickerControllerSourceType
import platform.UIKit.UINavigationControllerDelegateProtocol
import platform.UIKit.UIViewController
import platform.UniformTypeIdentifiers.UTTypeImage
import platform.darwin.NSObject
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import platform.posix.memcpy
import kotlin.math.max
import kotlin.math.min

/**
 * Photothèque et appareil photo d'iOS, pour la photo de joueur et la photo du moment.
 * - Photothèque : `PHPickerViewController`, qui tourne hors de l'app ; aucune permission d'accès aux photos.
 * - Appareil photo : `UIImagePickerController` ; iOS demande lui-même l'accès à la caméra la première fois
 *   (`NSCameraUsageDescription`). Indisponible sur le simulateur : rien ne se passe.
 *
 * L'image reçue est toujours redessinée ([scaledToFit]) : l'orientation est appliquée et aucune métadonnée (EXIF,
 * lieu) ne survit.
 */
class IosPhotoPickers internal constructor() {
    private val library = LibraryDelegate()
    private val camera = CameraDelegate()

    /** Ouvre la photothèque ; [onImage] reçoit l'image choisie, ou `null`, sur le fil principal. */
    fun pickFromLibrary(controller: UIViewController, onImage: (UIImage?) -> Unit) {
        val configuration =
            PHPickerConfiguration().apply {
                filter = PHPickerFilter.imagesFilter
                selectionLimit = 1
            }
        val picker = PHPickerViewController(configuration)
        library.onImage = onImage
        picker.delegate = library
        controller.presentViewController(picker, animated = true, completion = null)
    }

    /** Ouvre l'appareil photo s'il existe ; [onImage] reçoit la photo prise, ou `null`. */
    fun takePhoto(controller: UIViewController, onImage: (UIImage?) -> Unit) {
        val source = UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera
        if (!UIImagePickerController.isSourceTypeAvailable(source)) {
            onImage(null)
            return
        }
        val picker = UIImagePickerController()
        picker.sourceType = source
        camera.onImage = onImage
        picker.delegate = camera
        controller.presentViewController(picker, animated = true, completion = null)
    }
}

/** Sélecteurs gardés pour toute la vie de l'écran (iOS ne retient pas les délégués). */
@Composable
fun rememberIosPhotoPickers(): IosPhotoPickers = remember { IosPhotoPickers() }

/** Image redessinée à l'endroit, au plus [maxSide] points de côté, à l'échelle 1 (pixels = points). */
@OptIn(ExperimentalForeignApi::class)
fun UIImage.scaledToFit(maxSide: Double): UIImage {
    val (width, height) = size.useContents { width to height }
    val ratio = min(1.0, maxSide / max(width, height))
    val w = width * ratio
    val h = height * ratio
    val format = UIGraphicsImageRendererFormat.defaultFormat().apply { scale = 1.0 }
    return UIGraphicsImageRenderer(size = CGSizeMake(w, h), format = format).imageWithActions {
        drawInRect(CGRectMake(0.0, 0.0, w, h))
    }
}

/** JPEG de l'image (sans métadonnées), ou `null`. */
fun UIImage.jpegBytes(quality: Double): ByteArray? = UIImageJPEGRepresentation(this, quality)?.toByteArray()

@OptIn(ExperimentalForeignApi::class)
fun NSData.toByteArray(): ByteArray {
    val size = length.toInt()
    val bytes = ByteArray(size)
    if (size > 0) bytes.usePinned { memcpy(it.addressOf(0), this.bytes, length) }
    return bytes
}

private class LibraryDelegate :
    NSObject(),
    PHPickerViewControllerDelegateProtocol {
    var onImage: (UIImage?) -> Unit = {}

    override fun picker(picker: PHPickerViewController, didFinishPicking: List<*>) {
        picker.dismissViewControllerAnimated(true, completion = null)
        val callback = onImage
        val result = didFinishPicking.firstOrNull() as? PHPickerResult
        if (result == null) {
            callback(null)
            return
        }
        result.itemProvider.loadDataRepresentationForTypeIdentifier(UTTypeImage.identifier) { data, _ ->
            val image = data?.let { UIImage.imageWithData(it) }
            dispatch_async(dispatch_get_main_queue()) { callback(image) }
        }
    }
}

private class CameraDelegate :
    NSObject(),
    UIImagePickerControllerDelegateProtocol,
    UINavigationControllerDelegateProtocol {
    var onImage: (UIImage?) -> Unit = {}

    override fun imagePickerController(
        picker: UIImagePickerController,
        didFinishPickingMediaWithInfo: Map<Any?, *>,
    ) {
        picker.dismissViewControllerAnimated(true, completion = null)
        onImage(didFinishPickingMediaWithInfo[UIImagePickerControllerOriginalImage] as? UIImage)
    }

    override fun imagePickerControllerDidCancel(picker: UIImagePickerController) {
        picker.dismissViewControllerAnimated(true, completion = null)
        onImage(null)
    }
}
