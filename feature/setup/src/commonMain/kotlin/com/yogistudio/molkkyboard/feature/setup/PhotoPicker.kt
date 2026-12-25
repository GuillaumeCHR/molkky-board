package com.yogistudio.molkkyboard.feature.setup

import androidx.compose.runtime.Composable

/** Choix d'une photo de joueur sur l'appareil : prise de vue ou galerie. */
class PhotoPicker(
    val takePhoto: () -> Unit,
    val pickFromGallery: () -> Unit,
)

/**
 * [onResult] reçoit l'adresse de la photo choisie (propre à la plateforme), ou `null` si l'utilisateur renonce ou
 * refuse la permission.
 */
@Composable
internal expect fun rememberPhotoPicker(onResult: (String?) -> Unit): PhotoPicker

/** Donnée à afficher (Coil) pour la photo enregistrée dans le profil, propre à la plateforme. */
internal expect fun photoModel(photoUri: String): Any
