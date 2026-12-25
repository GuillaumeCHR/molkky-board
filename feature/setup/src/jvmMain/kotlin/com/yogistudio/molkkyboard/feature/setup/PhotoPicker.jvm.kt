package com.yogistudio.molkkyboard.feature.setup

import androidx.compose.runtime.Composable

/** Cible JVM : contrôle de compilation du code commun seulement (jamais livrée). */
@Composable
internal actual fun rememberPhotoPicker(onResult: (String?) -> Unit): PhotoPicker =
    PhotoPicker(takePhoto = { onResult(null) }, pickFromGallery = { onResult(null) })

internal actual fun photoModel(photoUri: String): Any = photoUri
