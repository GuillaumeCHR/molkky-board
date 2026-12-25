package com.yogistudio.molkkyboard.feature.share

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.layer.GraphicsLayer

// Cible JVM : contrôle de compilation du code commun seulement (jamais livrée).

@Composable
internal actual fun rememberMomentPhotoSources(onPhoto: (ImageBitmap) -> Unit): MomentPhotoSources =
    MomentPhotoSources(takePhoto = {}, pickFromGallery = {})

@Composable
internal actual fun ShareButtons(layer: GraphicsLayer, text: String) = Unit

@Composable
internal actual fun ReelSection(data: ReelData, text: String) = Unit
