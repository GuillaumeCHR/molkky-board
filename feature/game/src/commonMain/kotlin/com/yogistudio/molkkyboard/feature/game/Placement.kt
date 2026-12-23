package com.yogistudio.molkkyboard.feature.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.yogistudio.molkkyboard.core.designsystem.component.MBDragHandle
import com.yogistudio.molkkyboard.core.designsystem.component.MBTopBar
import com.yogistudio.molkkyboard.core.designsystem.component.MOLKKOUT_FORMATION
import com.yogistudio.molkkyboard.core.designsystem.component.PIN_FORMATION
import com.yogistudio.molkkyboard.core.designsystem.component.PinGrid
import com.yogistudio.molkkyboard.core.designsystem.theme.MBDimens
import com.yogistudio.molkkyboard.core.designsystem.theme.MolkkyBoardTheme
import com.yogistudio.molkkyboard.feature.game.resources.Res
import com.yogistudio.molkkyboard.feature.game.resources.placement_caption
import com.yogistudio.molkkyboard.feature.game.resources.placement_center
import com.yogistudio.molkkyboard.feature.game.resources.placement_center_left
import com.yogistudio.molkkyboard.feature.game.resources.placement_center_right
import com.yogistudio.molkkyboard.feature.game.resources.placement_distance
import com.yogistudio.molkkyboard.feature.game.resources.placement_left
import com.yogistudio.molkkyboard.feature.game.resources.placement_molkkout
import com.yogistudio.molkkyboard.feature.game.resources.placement_pin
import com.yogistudio.molkkyboard.feature.game.resources.placement_right
import com.yogistudio.molkkyboard.feature.game.resources.placement_row_1
import com.yogistudio.molkkyboard.feature.game.resources.placement_row_2
import com.yogistudio.molkkyboard.feature.game.resources.placement_row_3
import com.yogistudio.molkkyboard.feature.game.resources.placement_row_4
import com.yogistudio.molkkyboard.feature.game.resources.placement_title
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val ROW_NAMES =
    listOf(
        Res.string.placement_row_1,
        Res.string.placement_row_2,
        Res.string.placement_row_3,
        Res.string.placement_row_4,
    )

/** Rangée (0 = devant) et position dans la rangée, pour la description d'une quille. */
private fun rowName(pin: Int): StringResource =
    ROW_NAMES[
        PIN_FORMATION.size - 1 -
            PIN_FORMATION.indexOfFirst { pin in it },
    ]

private fun sideName(pin: Int): StringResource {
    val row = PIN_FORMATION.first { pin in it }
    val index = row.indexOf(pin)
    return when {
        index == 0 -> Res.string.placement_left
        index == row.lastIndex -> Res.string.placement_right
        row.size % 2 == 1 -> Res.string.placement_center
        index == 1 -> Res.string.placement_center_left
        else -> Res.string.placement_center_right
    }
}

/**
 * Placement des quilles : la formation complète d'emblée, vue depuis la ligne de lancer (retour du test : le pas à
 * pas était trop long), puis la distance de lancer. Chaque quille annonce sa position à TalkBack.
 */
@Composable
fun PlacementGuide(modifier: Modifier = Modifier) {
    val labels = (1..PIN_COUNT).associateWith { placementLabel(it) }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(MBDimens.SmallGap)) {
        Text(stringResource(Res.string.placement_caption), style = MaterialTheme.typography.bodyLarge)
        Box(Modifier.fillMaxWidth().height(FORMATION_HEIGHT)) {
            PinGrid(
                knocked = emptySet(),
                onToggle = { _, _ -> },
                pinModifier = { pin ->
                    Modifier.clearAndSetSemantics { contentDescription = labels.getValue(pin) }
                },
                modifier = Modifier.fillMaxSize(),
            )
        }
        Text(stringResource(Res.string.placement_distance), style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun placementLabel(pin: Int): String =
    stringResource(Res.string.placement_pin, pin, stringResource(rowName(pin)), stringResource(sideName(pin)))

/** Placement en surimpression pendant une partie (bouton « Quilles »), sans quitter la saisie. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PlacementSheet(onDismiss: () -> Unit, molkkout: Boolean = false) {
    ModalBottomSheet(
        dragHandle = { MBDragHandle() },
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = MBDimens.ScreenPadding)
                .padding(bottom = MBDimens.ScreenPadding)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(MBDimens.Gap),
        ) {
            Text(
                stringResource(Res.string.placement_title),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.semantics { heading() },
            )
            if (molkkout) MolkkoutPlacement() else PlacementGuide()
        }
    }
}

/** Duel mölkkout : les cinq quilles 6, 4, 12, 10, 8 alignées, la première à 3,5 m de la ligne de lancer. */
@Composable
internal fun MolkkoutPlacement(modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(MBDimens.SmallGap)) {
        Text(stringResource(Res.string.placement_molkkout), style = MaterialTheme.typography.bodyLarge)
        Box(Modifier.fillMaxWidth().height(MOLKKOUT_HEIGHT)) {
            PinGrid(
                knocked = emptySet(),
                onToggle = { _, _ -> },
                formation = MOLKKOUT_FORMATION,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

private val MOLKKOUT_HEIGHT = 120.dp

/** Placement en écran plein (raccourci de l'icône « Placer les quilles »). */
@Composable
fun PlacementScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        MBTopBar(stringResource(Res.string.placement_title), onBack)
        PlacementGuide(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = MBDimens.ScreenPadding)
                .padding(bottom = MBDimens.ScreenPadding)
                .navigationBarsPadding(),
        )
    }
}

private val FORMATION_HEIGHT = 300.dp

/** Nombre de quilles de la formation de départ. */
private const val PIN_COUNT = 12
