package com.yogistudio.molkkyboard.feature.share

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yogistudio.molkkyboard.core.designsystem.component.BigActionButton
import com.yogistudio.molkkyboard.core.designsystem.component.BigActionKind
import com.yogistudio.molkkyboard.core.designsystem.component.MBTopBar
import com.yogistudio.molkkyboard.core.designsystem.theme.MBDimens
import com.yogistudio.molkkyboard.core.stats.Moment
import com.yogistudio.molkkyboard.feature.share.resources.Res
import com.yogistudio.molkkyboard.feature.share.resources.card_hashtag
import com.yogistudio.molkkyboard.feature.share.resources.card_key_eliminated
import com.yogistudio.molkkyboard.feature.share.resources.card_key_reset
import com.yogistudio.molkkyboard.feature.share.resources.card_scan
import com.yogistudio.molkkyboard.feature.share.resources.moment_comeback
import com.yogistudio.molkkyboard.feature.share.resources.moment_perfect
import com.yogistudio.molkkyboard.feature.share.resources.moment_record
import com.yogistudio.molkkyboard.feature.share.resources.moment_strike
import com.yogistudio.molkkyboard.feature.share.resources.moment_twelve
import com.yogistudio.molkkyboard.feature.share.resources.moment_victory
import com.yogistudio.molkkyboard.feature.share.resources.reel_eliminated
import com.yogistudio.molkkyboard.feature.share.resources.reel_reset
import com.yogistudio.molkkyboard.feature.share.resources.reel_round
import com.yogistudio.molkkyboard.feature.share.resources.share_button
import com.yogistudio.molkkyboard.feature.share.resources.share_chooser
import com.yogistudio.molkkyboard.feature.share.resources.share_format_portrait
import com.yogistudio.molkkyboard.feature.share.resources.share_format_square
import com.yogistudio.molkkyboard.feature.share.resources.share_format_story
import com.yogistudio.molkkyboard.feature.share.resources.share_nothing
import com.yogistudio.molkkyboard.feature.share.resources.share_photo_camera
import com.yogistudio.molkkyboard.feature.share.resources.share_photo_gallery
import com.yogistudio.molkkyboard.feature.share.resources.share_photo_hint
import com.yogistudio.molkkyboard.feature.share.resources.share_photo_remove
import com.yogistudio.molkkyboard.feature.share.resources.share_preview_description
import com.yogistudio.molkkyboard.feature.share.resources.share_save
import com.yogistudio.molkkyboard.feature.share.resources.share_save_failed
import com.yogistudio.molkkyboard.feature.share.resources.share_saved
import com.yogistudio.molkkyboard.feature.share.resources.share_template_hint
import com.yogistudio.molkkyboard.feature.share.resources.share_text_comeback
import com.yogistudio.molkkyboard.feature.share.resources.share_text_eliminated
import com.yogistudio.molkkyboard.feature.share.resources.share_text_label
import com.yogistudio.molkkyboard.feature.share.resources.share_text_perfect
import com.yogistudio.molkkyboard.feature.share.resources.share_text_record
import com.yogistudio.molkkyboard.feature.share.resources.share_text_reset
import com.yogistudio.molkkyboard.feature.share.resources.share_text_strike
import com.yogistudio.molkkyboard.feature.share.resources.share_text_twelve
import com.yogistudio.molkkyboard.feature.share.resources.share_text_victory
import com.yogistudio.molkkyboard.feature.share.resources.share_title
import com.yogistudio.molkkyboard.feature.share.resources.share_whatsapp
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** Actions de l'écran de partage (l'écran reste sans état pour les captures). */
data class ShareActions(
    val onBack: () -> Unit = {},
    val onMoment: (Int) -> Unit = {},
    val onTemplate: (ShareTemplate) -> Unit = {},
    val onFormat: (ShareFormat) -> Unit = {},
    val onText: (String) -> Unit = {},
    val onPhoto: (ImageBitmap) -> Unit = {},
    val onRemovePhoto: () -> Unit = {},
)

@Composable
fun ShareScreen(onBack: () -> Unit, viewModel: ShareViewModel = assistedMetroViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ShareContentScreen(
        state = state,
        actions =
            ShareActions(
                onBack = onBack,
                onMoment = viewModel::selectMoment,
                onTemplate = viewModel::selectTemplate,
                onFormat = viewModel::selectFormat,
                onText = viewModel::editText,
                onPhoto = viewModel::setPhoto,
                onRemovePhoto = viewModel::removePhoto,
            ),
    )
}

@Composable
fun ShareContentScreen(state: ShareUiState, actions: ShareActions) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val layer = rememberGraphicsLayer()
    val snapshot = state.snapshot
    val moment = state.moment
    Column(Modifier.fillMaxSize()) {
        MBTopBar(stringResource(Res.string.share_title), actions.onBack)
        if (snapshot == null || moment == null) {
            if (!state.loading) Text(stringResource(Res.string.share_nothing), Modifier.padding(MBDimens.ScreenPadding))
            return@Column
        }
        val content = snapshot.shareContent(moment, state.victory, state.avatars).copy(photo = state.photo)
        val text = state.choices.text ?: defaultText(content)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = MBDimens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(MBDimens.SmallGap),
        ) {
            ChipRow {
                state.moments.forEachIndexed { index, m ->
                    FilterChip(
                        index == state.choices.momentIndex,
                        { actions.onMoment(index) },
                        label = { Text(momentLabel(m)) },
                    )
                }
            }
            TemplatePager(state, content, layer, actions)
            PhotoButtons(state.photo != null, actions)
            ChipRow {
                ShareFormat.entries.forEach { format ->
                    FilterChip(state.choices.format == format, {
                        actions.onFormat(format)
                    }, label = { Text(stringResource(format.label())) })
                }
            }
            OutlinedTextField(
                value = text,
                onValueChange = actions.onText,
                label = { Text(stringResource(Res.string.share_text_label)) },
                modifier = Modifier.fillMaxWidth(),
            )
            val title = momentLabel(moment)
            val key = keyFigure(content)
            // Modèle « Tour %1$d » lu tel quel (sans paramètre) puis complété à chaque tour du clip.
            val roundTemplate = stringResource(Res.string.reel_round)
            val reset = stringResource(Res.string.reel_reset)
            val eliminated = stringResource(Res.string.reel_eliminated)
            val scan = stringResource(Res.string.card_scan)
            val hashtag = stringResource(Res.string.card_hashtag)
            val reel =
                remember(content, title, key, roundTemplate, reset, eliminated, scan, hashtag) {
                    snapshot.reelData(
                        content,
                        title,
                        key,
                        ReelLabels(
                            round = { roundTemplate.replace("%1\$d", it.toString()) },
                            reset = reset,
                            eliminated = eliminated,
                            scan = scan,
                            hashtag = hashtag,
                        ),
                    )
                }
            ReelSection(reel, text)
        }
        ShareButtons(context, layer, text, onSaved = {})
    }
}

/**
 * Photo du moment (N1) : appareil photo du système ou sélecteur de photos, sans permission. La photo reste en mémoire,
 * le fichier de prise de vue est effacé dès qu'il est lu.
 */
@Composable
private fun PhotoButtons(hasPhoto: Boolean, actions: ShareActions) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val load: (Uri?) -> Unit = { uri ->
        if (uri != null) scope.launch { MomentPhoto.load(context, uri)?.let(actions.onPhoto) }
    }
    var capture by remember { mutableStateOf<Uri?>(null) }
    val camera =
        rememberTakePicture { taken ->
            if (taken) load(capture)
        }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia(), load)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
            onClick = {
                capture = MomentPhoto.captureUri(context).also(camera)
            },
            modifier = Modifier.heightIn(min = MBDimens.MinTouch),
        ) { Text(stringResource(Res.string.share_photo_camera)) }
        OutlinedButton(
            onClick = { gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            modifier = Modifier.heightIn(min = MBDimens.MinTouch),
        ) { Text(stringResource(Res.string.share_photo_gallery)) }
        if (hasPhoto) {
            TextButton(onClick = actions.onRemovePhoto, modifier = Modifier.heightIn(min = MBDimens.MinTouch)) {
                Text(stringResource(Res.string.share_photo_remove))
            }
        }
    }
    Text(
        stringResource(Res.string.share_photo_hint),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun ChipRow(content: @Composable () -> Unit) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) { content() }
}

/** Aperçu : un modèle par page, d'un glissement ; la vignette visible est enregistrée dans [layer] pour le partage. */
@Composable
private fun TemplatePager(state: ShareUiState, content: ShareContent, layer: GraphicsLayer, actions: ShareActions) {
    // Le modèle « Photo » n'existe qu'une fois la photo du moment choisie.
    val templates = ShareTemplate.entries.filter { it != ShareTemplate.PHOTO || state.photo != null }
    val selected = templates.indexOf(state.template).coerceAtLeast(0)
    val pager = rememberPagerState(initialPage = selected) { templates.size }
    LaunchedEffect(selected, templates.size) {
        if (pager.currentPage != selected) pager.scrollToPage(selected)
    }
    LaunchedEffect(pager.currentPage) {
        if (pager.currentPage != selected) actions.onTemplate(templates[pager.currentPage])
    }
    val format = state.choices.format
    val description = stringResource(Res.string.share_preview_description, keyFigure(content))
    HorizontalPager(
        pager,
        Modifier.fillMaxWidth().height(PREVIEW_HEIGHT.dp).semantics {
            contentDescription =
                description
        },
    ) { page ->
        BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            val density = LocalDensity.current
            val scale =
                minOf(
                    with(density) { maxWidth.toPx() } / format.width,
                    with(density) { maxHeight.toPx() } / format.height,
                )
            Box(
                Modifier.graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                },
            ) {
                ShareCard(
                    content = content,
                    template = templates[page],
                    format = format,
                    modifier =
                        if (page == pager.currentPage) {
                            Modifier.drawWithContent {
                                layer.record { this@drawWithContent.drawContent() }
                                drawLayer(layer)
                            }
                        } else {
                            Modifier
                        },
                )
            }
        }
    }
    Text(
        stringResource(Res.string.share_template_hint),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun ShareButtons(context: Context, layer: GraphicsLayer, text: String, onSaved: () -> Unit) {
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
                        if (ok) onSaved()
                    }
                }) { Text(stringResource(Res.string.share_save)) }
            }
        }
    }
}

private fun fileName(): String = "molkky-board-${System.currentTimeMillis()}"

@Composable
private fun momentLabel(moment: Moment): String =
    stringResource(
        when (moment) {
            is Moment.Victory -> Res.string.moment_victory
            is Moment.Perfect -> Res.string.moment_perfect
            is Moment.Record -> Res.string.moment_record
            is Moment.Comeback -> Res.string.moment_comeback
            is Moment.Twelve -> if (moment.strike) Res.string.moment_strike else Res.string.moment_twelve
            is Moment.ResetFrom49 -> Res.string.card_key_reset
            is Moment.Eliminated -> Res.string.card_key_eliminated
        },
    )

/** Texte d'accompagnement proposé, modifiable. */
@Composable
internal fun defaultText(content: ShareContent): String {
    val name = content.hero?.name.orEmpty()
    return when (val moment = content.moment) {
        is Moment.Victory -> {
            stringResource(Res.string.share_text_victory, name, content.throws)
        }

        is Moment.Perfect -> {
            stringResource(Res.string.share_text_perfect, name)
        }

        is Moment.Record -> {
            stringResource(Res.string.share_text_record, name, moment.throws)
        }

        is Moment.Comeback -> {
            stringResource(Res.string.share_text_comeback, name, moment.deficit)
        }

        is Moment.Twelve -> {
            stringResource(
                if (moment.strike) Res.string.share_text_strike else Res.string.share_text_twelve,
                name,
            )
        }

        is Moment.ResetFrom49 -> {
            stringResource(Res.string.share_text_reset, name)
        }

        is Moment.Eliminated -> {
            stringResource(Res.string.share_text_eliminated, name)
        }
    }
}

private fun ShareFormat.label(): StringResource =
    when (this) {
        ShareFormat.STORY -> Res.string.share_format_story
        ShareFormat.PORTRAIT -> Res.string.share_format_portrait
        ShareFormat.SQUARE -> Res.string.share_format_square
    }

private const val PREVIEW_HEIGHT = 420
