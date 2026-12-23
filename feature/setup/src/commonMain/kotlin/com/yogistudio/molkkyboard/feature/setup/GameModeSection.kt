package com.yogistudio.molkkyboard.feature.setup

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yogistudio.molkkyboard.core.data.PlayerProfile
import com.yogistudio.molkkyboard.core.designsystem.component.BigActionButton
import com.yogistudio.molkkyboard.core.designsystem.component.BigActionKind
import com.yogistudio.molkkyboard.core.designsystem.component.GuideBubble
import com.yogistudio.molkkyboard.core.designsystem.component.MBAvatar
import com.yogistudio.molkkyboard.core.designsystem.component.MBDragHandle
import com.yogistudio.molkkyboard.core.designsystem.component.MBTopBar
import com.yogistudio.molkkyboard.core.designsystem.component.gameModeLabel
import com.yogistudio.molkkyboard.core.designsystem.component.guideAnchor
import com.yogistudio.molkkyboard.core.designsystem.component.rememberGuideAnchors
import com.yogistudio.molkkyboard.core.designsystem.icon.PLAYER_AVATARS
import com.yogistudio.molkkyboard.core.designsystem.icon.TEAM_EMBLEMS
import com.yogistudio.molkkyboard.core.designsystem.icon.emblemLabel
import com.yogistudio.molkkyboard.core.designsystem.resources.ds_mode_house_rule
import com.yogistudio.molkkyboard.core.designsystem.resources.ds_mode_title
import com.yogistudio.molkkyboard.core.designsystem.theme.MBDimens
import com.yogistudio.molkkyboard.core.designsystem.theme.MolkkyBoardTheme
import com.yogistudio.molkkyboard.core.designsystem.theme.TeamColor
import com.yogistudio.molkkyboard.core.model.GameConfig
import com.yogistudio.molkkyboard.core.model.GameModeRef
import com.yogistudio.molkkyboard.core.model.PlayerId
import com.yogistudio.molkkyboard.core.model.RulesMode
import com.yogistudio.molkkyboard.core.model.TeamId
import com.yogistudio.molkkyboard.core.model.TeamOverride
import com.yogistudio.molkkyboard.core.model.withoutUnsafeChars
import com.yogistudio.molkkyboard.core.scoring.KillerMode
import com.yogistudio.molkkyboard.core.scoring.SuddenDeathMode
import com.yogistudio.molkkyboard.feature.setup.resources.Res
import com.yogistudio.molkkyboard.feature.setup.resources.setup_killer_hint
import com.yogistudio.molkkyboard.feature.setup.resources.setup_killer_lives
import com.yogistudio.molkkyboard.feature.setup.resources.setup_killer_self
import com.yogistudio.molkkyboard.feature.setup.resources.setup_killer_self_hint
import com.yogistudio.molkkyboard.feature.setup.resources.setup_rules_imo
import com.yogistudio.molkkyboard.feature.setup.resources.setup_rules_imo_hint
import com.yogistudio.molkkyboard.feature.setup.resources.setup_sudden_death_hint
import com.yogistudio.molkkyboard.feature.setup.resources.setup_sudden_death_misses
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import com.yogistudio.molkkyboard.core.designsystem.resources.Res as DsRes

/** Modes proposés à la création, dans cet ordre (`RULES_MODES.md`). */
private val GAME_MODES = listOf(GameModeRef.Classic, GameModeRef.SuddenDeath, GameModeRef.Molkkout, GameModeRef.Killer)

/** « Mode de jeu » : une carte par mode, avec son résumé ; la règle maison est signalée. */
@Composable
internal fun GameModeSection(state: SetupUiState, actions: SetupActions) {
    Label(stringResource(DsRes.string.ds_mode_title))
    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        GAME_MODES.forEach { mode ->
            val label = gameModeLabel(mode.id) ?: return@forEach
            val selected = state.gameMode == mode
            Surface(
                shape = RoundedCornerShape(20.dp),
                color =
                    if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
                border =
                    BorderStroke(
                        if (selected) 2.dp else 1.dp,
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                    ),
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = MBDimens.MinTouch)
                        .selectable(selected, role = Role.RadioButton, onClick = { actions.onGameMode(mode) }),
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = selected, onClick = null)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(label.name), style = MaterialTheme.typography.titleMedium)
                        Text(
                            stringResource(label.summary),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (label.houseRule) {
                            Text(
                                stringResource(DsRes.string.ds_mode_house_rule),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Mort subite : seuls le nombre de ratés et le règlement IMO se règlent (`RULES_MODES.md` § 1). */
@Composable
internal fun SuddenDeathRules(state: SetupUiState, actions: SetupActions) {
    Hint(Res.string.setup_sudden_death_hint)
    Text(stringResource(Res.string.setup_sudden_death_misses), style = MaterialTheme.typography.titleSmall)
    val options = SuddenDeathMode.missLimits.toList()
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        options.forEachIndexed { index, misses ->
            SegmentedButton(
                selected = state.suddenDeathMisses == misses,
                onClick = { actions.onSuddenDeathMisses(misses) },
                shape = SegmentedButtonDefaults.itemShape(index, options.size),
                modifier = Modifier.heightIn(min = MBDimens.MinTouch),
                icon = {},
            ) { Text(misses.toString()) }
        }
    }
    SwitchCard(
        title = stringResource(Res.string.setup_rules_imo),
        hint = stringResource(Res.string.setup_rules_imo_hint),
        checked = state.imo,
        onChange = actions.onImo,
    )
}

/** Killer : nombre de vies et « se blesser » (`RULES_MODES.md` § 3). */
@Composable
internal fun KillerRules(state: SetupUiState, actions: SetupActions) {
    Hint(Res.string.setup_killer_hint)
    Text(stringResource(Res.string.setup_killer_lives), style = MaterialTheme.typography.titleSmall)
    val options = KillerMode.livesRange.toList()
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        options.forEachIndexed { index, lives ->
            SegmentedButton(
                selected = state.killer.lives == lives,
                onClick = { actions.onKiller(state.killer.copy(lives = lives)) },
                shape = SegmentedButtonDefaults.itemShape(index, options.size),
                modifier = Modifier.heightIn(min = MBDimens.MinTouch),
                icon = {},
            ) { Text(lives.toString()) }
        }
    }
    SwitchCard(
        title = stringResource(Res.string.setup_killer_self),
        hint = stringResource(Res.string.setup_killer_self_hint),
        checked = state.killer.selfHit,
        onChange = { actions.onKiller(state.killer.copy(selfHit = it)) },
    )
}
