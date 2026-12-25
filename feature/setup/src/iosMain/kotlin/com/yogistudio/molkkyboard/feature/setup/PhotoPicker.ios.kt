package com.yogistudio.molkkyboard.feature.setup

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.uikit.LocalUIViewController
import com.yogistudio.molkkyboard.core.designsystem.photo.jpegBytes
import com.yogistudio.molkkyboard.core.designsystem.photo.rememberIosPhotoPickers
import com.yogistudio.molkkyboard.core.designsystem.photo.scaledToFit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import platform.UIKit.UIImage

/**
 * Photo de joueur : photothèque (sans permission) ou appareil photo. L'image est aussitôt réduite et réencodée en
 * JPEG dans un fichier temporaire, que [IosPhotoStore] importe ensuite ; [onResult] reçoit son chemin.
 */
@Composable
internal actual fun rememberPhotoPicker(onResult: (String?) -> Unit): PhotoPicker {
    val controller = LocalUIViewController.current
    val pickers = rememberIosPhotoPickers()
    val scope = rememberCoroutineScope()
    val save: (UIImage?) -> Unit = { image ->
        if (image == null) {
            onResult(null)
        } else {
            scope.launch {
                onResult(
                    withContext(Dispatchers.Default) {
                        image
                            .scaledToFit(
                                AVATAR_MAX_SIZE,
                            ).jpegBytes(AVATAR_JPEG_QUALITY)
                            ?.let(AvatarFiles::writeCapture)
                    },
                )
            }
        }
    }
    return PhotoPicker(
        takePhoto = { pickers.takePhoto(controller, save) },
        pickFromGallery = { pickers.pickFromLibrary(controller, save) },
    )
}

internal const val AVATAR_MAX_SIZE = 512.0
private const val AVATAR_JPEG_QUALITY = 0.85
