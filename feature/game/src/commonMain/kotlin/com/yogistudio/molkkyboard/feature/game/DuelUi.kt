package com.yogistudio.molkkyboard.feature.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.yogistudio.molkkyboard.core.designsystem.component.BigActionButton
import com.yogistudio.molkkyboard.core.designsystem.component.BigActionKind
import com.yogistudio.molkkyboard.core.designsystem.component.MBAvatar
import com.yogistudio.molkkyboard.core.designsystem.theme.MBDimens
import com.yogistudio.molkkyboard.core.designsystem.theme.MolkkyBoardTheme
import com.yogistudio.molkkyboard.core.model.TeamId
import com.yogistudio.molkkyboard.feature.game.resources.Res
import com.yogistudio.molkkyboard.feature.game.resources.duel_draw
import com.yogistudio.molkkyboard.feature.game.resources.duel_draw_hint
import com.yogistudio.molkkyboard.feature.game.resources.duel_extra_throw
import com.yogistudio.molkkyboard.feature.game.resources.duel_or_choose
import com.yogistudio.molkkyboard.feature.game.resources.duel_starts
import com.yogistudio.molkkyboard.feature.game.resources.duel_team_extra
import com.yogistudio.molkkyboard.feature.game.resources.duel_team_throws
import com.yogistudio.molkkyboard.feature.game.resources.duel_throw
import com.yogistudio.molkkyboard.feature.game.resources.duel_waiting_draw
import com.yogistudio.molkkyboard.feature.game.resources.duel_who_starts
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

/**
 * Duel mölkkout, avant le premier lancer : « Qui commence ? ». L'organisateur tire au sort (ou choisit une équipe) ;
 * un téléphone invité attend le tirage. Elle prend la place des quilles : aucun lancer n'est possible avant.
 */
@Composable
internal fun DuelDrawCard(state: GameUiState, onDraw: (TeamId?) -> Unit, modifier: Modifier = Modifier) {
    val duel = state.duel ?: return
    val colors = MolkkyBoardTheme.colors.teams
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(MBDimens.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(MBDimens.Gap, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            stringResource(Res.string.duel_who_starts),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { heading() },
        )
        if (!duel.canDraw) {
            Text(
                stringResource(Res.string.duel_waiting_draw),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
            return@Column
        }
        Text(
            stringResource(Res.string.duel_draw_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        BigActionButton(
            stringResource(Res.string.duel_draw),
            { onDraw(null) },
            BigActionKind.Validate,
            Modifier.fillMaxWidth(),
        )
        Text(stringResource(Res.string.duel_or_choose), style = MaterialTheme.typography.titleSmall)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(MBDimens.Gap)) {
            state.teams.forEach { team ->
                val color = colors[team.colorIndex % colors.size]
                Surface(
                    onClick = { onDraw(team.id) },
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.weight(1f).heightIn(min = MBDimens.MinTouch),
                ) {
                    Row(
                        Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        MBAvatar(team.avatar, team.name, color, 32.dp)
                        Text(team.name, style = MaterialTheme.typography.titleMedium, maxLines = 2)
                    }
                }
            }
        }
    }
}

/** Ligne du duel sous le nom : « Lancer 2 sur 3 », ou « Tour supplémentaire · lancer 1 sur 1 ». */
@Composable
internal fun duelThrowText(duel: DuelUi): String =
    if (duel.extraRound == 0) {
        stringResource(Res.string.duel_throw, duel.throwNumber, duel.throwsPerTeam)
    } else {
        stringResource(Res.string.duel_extra_throw, duel.throwNumber, duel.throwsPerTeam)
    }

/** Ligne d'une équipe au tableau des scores : « 2 lancers sur 3 ». */
@Composable
internal fun duelTeamDetail(duel: DuelUi, team: TeamId): String {
    val done = duel.done[team] ?: 0
    return if (duel.extraRound == 0) {
        stringResource(Res.string.duel_team_throws, done, duel.throwsPerTeam)
    } else {
        stringResource(Res.string.duel_team_extra, done, duel.throwsPerTeam)
    }
}

/** Résultat du tirage au sort à annoncer ; [key] distingue deux tirages (revanche). */
data class StarterShow(
    val name: String,
    val colorIndex: Int,
    val key: Int,
)

/** « Léa commence ! » : l'étiquette claque au centre dans la couleur de l'équipe, puis s'efface (passable d'un tap). */
@Composable
internal fun StarterOverlay(show: StarterShow?, onDone: () -> Unit) {
    if (show == null) return
    val reduced = MolkkyBoardTheme.reducedMotion
    val scale = remember(show) { Animatable(if (reduced) 1f else 0.3f) }
    LaunchedEffect(show) {
        if (!reduced) {
            scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        }
        delay(STARTER_SHOW_MS)
        onDone()
    }
    val colors = MolkkyBoardTheme.colors.teams
    val color = colors[show.colorIndex % colors.size]
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = color.fill,
            contentColor = color.onFill,
            shadowElevation = 8.dp,
            modifier =
                Modifier
                    .padding(MBDimens.ScreenPadding)
                    .scale(scale.value)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        onDone()
                    }.semantics { liveRegion = LiveRegionMode.Assertive },
        ) {
            Text(
                stringResource(Res.string.duel_starts, show.name),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 20.dp),
            )
        }
    }
}

private const val STARTER_SHOW_MS = 1_400L
