package com.yogistudio.molkkyboard.feature.share

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.yogistudio.molkkyboard.core.designsystem.component.BigActionButton
import com.yogistudio.molkkyboard.core.designsystem.component.BigActionKind
import com.yogistudio.molkkyboard.core.designsystem.theme.MBDimens
import com.yogistudio.molkkyboard.feature.share.resources.Res
import com.yogistudio.molkkyboard.feature.share.resources.share_button
import com.yogistudio.molkkyboard.feature.share.resources.share_chooser
import com.yogistudio.molkkyboard.feature.share.resources.share_save
import com.yogistudio.molkkyboard.feature.share.resources.share_save_failed
import com.yogistudio.molkkyboard.feature.share.resources.share_saved
import com.yogistudio.molkkyboard.feature.share.resources.share_whatsapp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.stringResource

/**
 * Photo du moment (N1) : appareil photo du système ou sélecteur de photos, sans permission. La photo reste en mémoire,
 * le fichier de prise de vue est effacé dès qu'il est lu.
 */
@Composable
internal actual fun rememberMomentPhotoSources(onPhoto: (ImageBitmap) -> Unit): MomentPhotoSources {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val load: (Uri?) -> Unit = { uri ->
        if (uri != null) scope.launch { MomentPhoto.load(context, uri)?.let(onPhoto) }
    }
    var capture by remember { mutableStateOf<Uri?>(null) }
    val camera =
        rememberTakePicture { taken ->
            if (taken) load(capture)
        }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia(), load)
    return MomentPhotoSources(
        takePhoto = { capture = MomentPhoto.captureUri(context).also(camera) },
        pickFromGallery = {
            gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
    )
}

@Composable
internal actual fun ShareButtons(layer: GraphicsLayer, text: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val title = stringResource(Res.string.share_chooser)
    val whatsapp = ShareFiles.isInstalled(context, ShareFiles.WHATSAPP)

    fun share(target: String?) {
        scope.launch {
            val bitmap = layer.toImageBitmap().asAndroidBitmap()
            val file = withContext(Dispatchers.IO) { ShareFiles.writePng(context, bitmap, fileName()) }
            context.startActivity(
                ShareFiles.shareIntent(ShareFiles.uriFor(context, file), "image/png", text, title, target),
            )
        }
    }
    Column(
        Modifier.fillMaxWidth().navigationBarsPadding().padding(MBDimens.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(MBDimens.SmallGap),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BigActionButton(
            stringResource(Res.string.share_button),
            { share(null) },
            BigActionKind.Primary,
            Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (whatsapp) {
                TextButton(
                    onClick = { share(ShareFiles.WHATSAPP) },
                ) { Text(stringResource(Res.string.share_whatsapp)) }
            }
            if (ShareFiles.canSaveToGallery) {
                val saved = stringResource(Res.string.share_saved)
                val saveFailed = stringResource(Res.string.share_save_failed)
                TextButton(onClick = {
                    scope.launch {
                        val bitmap = layer.toImageBitmap().asAndroidBitmap()
                        val ok = withContext(Dispatchers.IO) { ShareFiles.saveToGallery(context, bitmap, fileName()) }
                        Toast
                            .makeText(
                                context,
                                if (ok) saved else saveFailed,
                                Toast.LENGTH_SHORT,
                            ).show()
                    }
                }) { Text(stringResource(Res.string.share_save)) }
            }
        }
    }
}

private fun fileName(): String = "molkky-board-${System.currentTimeMillis()}"
