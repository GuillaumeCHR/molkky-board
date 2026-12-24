package com.yogistudio.molkkyboard.feature.setup

import androidx.compose.runtime.Composable

/**
 * Photo de joueur : pas encore disponible sur iOS (étape I3). Le choix est annulé aussitôt, comme si l'utilisateur
 * avait renoncé ; le joueur garde son emblème.
 */
@Composable
internal actual fun rememberPhotoPicker(onResult: (String?) -> Unit): PhotoPicker =
    PhotoPicker(takePhoto = { onResult(null) }, pickFromGallery = { onResult(null) })
