package com.yogistudio.molkkyboard.feature.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yogistudio.molkkyboard.core.designsystem.component.BigActionButton
import com.yogistudio.molkkyboard.core.designsystem.component.BigActionKind
import com.yogistudio.molkkyboard.core.designsystem.component.LifeIndicator
import com.yogistudio.molkkyboard.core.designsystem.component.MBAvatar
import com.yogistudio.molkkyboard.core.designsystem.component.PinOwner
import com.yogistudio.molkkyboard.core.designsystem.component.PinView
import com.yogistudio.molkkyboard.core.designsystem.theme.MBDimens
import com.yogistudio.molkkyboard.core.designsystem.theme.MolkkyBoardTheme
import com.yogistudio.molkkyboard.core.designsystem.theme.TeamColor
import com.yogistudio.molkkyboard.core.model.TeamId
import com.yogistudio.molkkyboard.core.scoring.ALL_PINS
import com.yogistudio.molkkyboard.core.scoring.ThrowResult
import com.yogistudio.molkkyboard.feature.game.resources.Res
import com.yogistudio.molkkyboard.feature.game.resources.duel_draw
import com.yogistudio.molkkyboard.feature.game.resources.game_last_chance
import com.yogistudio.molkkyboard.feature.game.resources.game_last_chance_eliminate
import com.yogistudio.molkkyboard.feature.game.resources.game_preview_miss
import com.yogistudio.molkkyboard.feature.game.resources.killer_armed
import com.yogistudio.molkkyboard.feature.game.resources.killer_badge
import com.yogistudio.molkkyboard.feature.game.resources.killer_draw_assign
import com.yogistudio.molkkyboard.feature.game.resources.killer_draw_choose
import com.yogistudio.molkkyboard.feature.game.resources.killer_draw_choose_for
import com.yogistudio.molkkyboard.feature.game.resources.killer_draw_hint
import com.yogistudio.molkkyboard.feature.game.resources.killer_draw_save
import com.yogistudio.molkkyboard.feature.game.resources.killer_draw_title
import com.yogistudio.molkkyboard.feature.game.resources.killer_drawn
import com.yogistudio.molkkyboard.feature.game.resources.killer_effect_lives
import com.yogistudio.molkkyboard.feature.game.resources.killer_effect_none
import com.yogistudio.molkkyboard.feature.game.resources.killer_effect_self
import com.yogistudio.molkkyboard.feature.game.resources.killer_effect_win
import com.yogistudio.molkkyboard.feature.game.resources.killer_life_lost
import com.yogistudio.molkkyboard.feature.game.resources.killer_lives
import com.yogistudio.molkkyboard.feature.game.resources.killer_miss_life
import com.yogistudio.molkkyboard.feature.game.resources.killer_pin
import com.yogistudio.molkkyboard.feature.game.resources.killer_throw_pins
import com.yogistudio.molkkyboard.feature.game.resources.killer_to_arm
import com.yogistudio.molkkyboard.feature.game.resources.killer_unarmed
import com.yogistudio.molkkyboard.feature.game.resources.killer_unarmed_preview
import com.yogistudio.molkkyboard.feature.game.resources.killer_waiting_draw
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

// Écran de jeu du Killer : attribution des quilles, carte du joueur actif, effets d'un lancer.

/**
 * Avant le premier lancer : « À chacun sa quille ». L'organisateur tire au sort, ou attribue les quilles à la main ; un
 * téléphone invité attend. La carte prend la place de la grille : aucun lancer n'est possible avant.
 */
@Composable
internal fun KillerDrawCard(state: GameUiState, onDraw: (Map<TeamId, Int>?) -> Unit, modifier: Modifier = Modifier) {
    val killer = state.killer ?: return
    var chosen by remember(state.teams.size) { mutableStateOf(emptyMap<TeamId, Int>()) }
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(MBDimens.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(MBDimens.Gap, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            stringResource(Res.string.killer_draw_title),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { heading() },
        )
        if (!killer.canDraw) {
            Text(
                stringResource(Res.string.killer_waiting_draw),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
            return@Column
        }
        Text(
            stringResource(Res.string.killer_draw_hint),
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
        Text(
            stringResource(Res.string.killer_draw_assign),
            style = MaterialTheme.typography.titleSmall,
            textAlign = TextAlign.Center,
        )
        state.teams.forEach { team ->
            AssignRow(
                team = team,
                pin = chosen[team.id],
                // Une quille par équipe : celles des autres ne sont plus proposées.
                free = ALL_PINS.filter { pin -> chosen.none { (id, taken) -> id != team.id && taken == pin } },
                onChoose = { chosen = chosen + (team.id to it) },
            )
        }
        BigActionButton(
            stringResource(Res.string.killer_draw_save),
            { onDraw(chosen) },
            BigActionKind.Secondary,
            Modifier.fillMaxWidth(),
            enabled = state.teams.all { it.id in chosen },
        )
    }
}

@Composable
private fun AssignRow(team: TeamUi, pin: Int?, free: List<Int>, onChoose: (Int) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val label = stringResource(Res.string.killer_draw_choose_for, team.name)
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        MBAvatar(team.avatar, team.name, teamColor(team), 32.dp)
        Text(team.name, style = MaterialTheme.typography.titleMedium, maxLines = 2, modifier = Modifier.weight(1f))
        Box {
            OutlinedButton(
                onClick = { open = true },
                modifier =
                    Modifier
                        .heightIn(min = MBDimens.MinTouch)
                        .semantics { if (pin == null) contentDescription = label },
            ) {
                Text(
                    if (pin == null) {
                        stringResource(Res.string.killer_draw_choose)
                    } else {
                        stringResource(Res.string.killer_pin, pin)
                    },
                )
            }
            DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                free.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.killer_pin, option)) },
                        onClick = {
                            onChoose(option)
                            open = false
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun teamColor(team: TeamUi): TeamColor {
    val colors = MolkkyBoardTheme.colors.teams
    return colors[team.colorIndex % colors.size]
}

/** Quilles attribuées à une équipe encore en jeu ; les autres sont neutres et gardent la couleur du bois. */
@Composable
internal fun pinOwners(state: GameUiState): Map<Int, PinOwner> =
    buildMap {
        state.teams.filterNot { it.out }.forEach { team ->
            team.killer?.let { put(it.pin, PinOwner(team.name, teamColor(team))) }
        }
    }

/** La quille du joueur actif, en grand, à la place de la jauge de score. */
@Composable
internal fun KillerPin(team: TeamUi, mark: KillerTeamUi) {
    PinView(
        number = mark.pin,
        knocked = false,
        onToggle = null,
        size = ACTIVE_PIN,
        owner = PinOwner(team.name, teamColor(team)),
    )
}

/** Sous le nom du joueur actif : ses vies, le badge « Tueur », et la vie en jeu au prochain raté. */
@Composable
internal fun ColumnScope.KillerStatus(team: TeamUi, killer: KillerUi, missWarning: Boolean) {
    // Une autre équipe n'est pas une vie perdue : l'animation ne joue que pour la même.
    key(team.id) { LifeIndicator(team.score, killer.lives, pinHeight = 30.dp) }
    val mark = team.killer
    if (mark?.armed == true) {
        KillerPill(Modifier.align(Alignment.Start))
    } else if (mark != null) {
        // Sans ce rappel, toucher la quille d'un adversaire sans effet passe pour un défaut (retour du test).
        Text(
            stringResource(Res.string.killer_to_arm, mark.pin),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    if (missWarning) {
        WarningBanner(
            stringResource(Res.string.game_last_chance),
            stringResource(if (team.score == 1) Res.string.game_last_chance_eliminate else Res.string.killer_miss_life),
        )
    }
}

@Composable
private fun KillerPill(modifier: Modifier = Modifier) {
    Surface(
        shape = CircleShape,
        color = MolkkyBoardTheme.colors.saffron,
        contentColor = MolkkyBoardTheme.colors.onSaffron,
        modifier = modifier,
    ) {
        Text(
            stringResource(Res.string.killer_badge),
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
        )
    }
}

/** Médaillon d'une puce du bandeau : le numéro de la quille à viser. */
@Composable
internal fun PinBadge(pin: Int, color: Color) {
    // Le médaillon a une taille fixe : le numéro aussi, pour tenir dedans en grande police.
    val size = with(LocalDensity.current) { BADGE_NUMBER.toSp() }
    Text(
        pin.toString(),
        style = MolkkyBoardTheme.typography.scoreSmall.copy(fontSize = size),
        color = color,
        maxLines = 1,
        softWrap = false,
    )
}

/** Fin d'une puce du bandeau : vies restantes, et « Tueur ». */
@Composable
internal fun KillerChipStatus(team: TeamUi, total: Int) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        LifeIndicator(team.score, total, pinHeight = 20.dp)
        if (team.killer?.armed == true && !team.out) Text("🎯", style = MaterialTheme.typography.titleMedium)
    }
}

/** « Quille 7 · 2 vies · Tueur » : ligne du tableau des scores. */
@Composable
internal fun killerDetail(team: TeamUi): String =
    listOfNotNull(
        team.killer?.let { stringResource(Res.string.killer_pin, it.pin) },
        pluralStringResource(Res.plurals.killer_lives, team.score, team.score),
        if (team.killer?.armed == true) stringResource(Res.string.killer_badge) else null,
    ).joinToString(" · ")

/** Ce que TalkBack lit pour une équipe. */
@Composable
internal fun killerDescription(team: TeamUi): String = "${team.name}, ${killerDetail(team)}"

/** Effet d'un lancer en clair : « 🎯 Tueur ! », « −1 vie : Léa, Tom », « Raté · 2/3 ». */
@Composable
internal fun killerOutcomeText(outcome: KillerOutcome, brief: Boolean = false): String {
    // Pas encore tueur : aucun adversaire ne peut perdre de vie, on dit pourquoi (en bref dans le déroulé).
    if (outcome.unarmed) {
        return stringResource(if (brief) Res.string.killer_unarmed else Res.string.killer_unarmed_preview)
    }
    val parts =
        listOfNotNull(
            outcome.misses?.let { stringResource(Res.string.game_preview_miss, it, MISS_LIMIT) },
            if (outcome.missedLife) stringResource(Res.string.killer_life_lost) else null,
            if (outcome.armed) stringResource(Res.string.killer_armed) else null,
            outcome.victims
                .takeIf { it.isNotEmpty() }
                ?.let { stringResource(Res.string.killer_effect_lives, it.joinToString(", ")) },
            if (outcome.selfHit) stringResource(Res.string.killer_effect_self) else null,
            if (outcome.win) stringResource(Res.string.killer_effect_win) else null,
        )
    return if (parts.isEmpty()) stringResource(Res.string.killer_effect_none) else parts.joinToString(" · ")
}

/** Ligne du déroulé : les quilles tombées, puis leur effet. */
@Composable
internal fun killerThrowText(result: ThrowResult, outcome: KillerOutcome): String {
    val pins = (result as? ThrowResult.Pins)?.pins.orEmpty()
    val effect = killerOutcomeText(outcome, brief = true)
    return when (pins.size) {
        0 -> effect
        1 -> "${stringResource(Res.string.killer_pin, pins.first())} · $effect"
        else -> "${stringResource(Res.string.killer_throw_pins, pins.sorted().joinToString(", "))} · $effect"
    }
}

/** Ce qu'un événement de Killer met en scène ; [key] distingue deux événements successifs. */
sealed interface KillerShow {
    val key: Int

    /** Les quilles viennent d'être attribuées. */
    data class Drawn(
        val teams: List<TeamUi>,
        override val key: Int,
    ) : KillerShow

    /** Une équipe devient tueuse, ou des équipes perdent une vie ; [total] : vies de départ. */
    data class Strike(
        val armed: TeamUi?,
        val hurt: List<TeamUi>,
        val total: Int,
        override val key: Int,
    ) : KillerShow
}

/**
 * Étiquette centrale : la quille de chacun après le tirage, « Tueur ! », ou les vies perdues (la quille-vie tombe).
 * Seule l'étiquette capte un tap, pour passer : la saisie suivante n'attend pas.
 */
@Composable
internal fun KillerOverlay(show: KillerShow?, onDone: () -> Unit) {
    if (show == null) return
    val reduced = MolkkyBoardTheme.reducedMotion
    val scale = remember(show) { Animatable(if (reduced) 1f else START_SCALE) }
    // Les vies s'affichent d'abord comme avant le lancer, puis la quille-vie tombe.
    var dropped by remember(show) { mutableStateOf(reduced) }
    LaunchedEffect(show) {
        if (!reduced) {
            scale.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow))
        }
        dropped = true
        delay(if (show is KillerShow.Drawn) DRAWN_MS + show.teams.size * DRAWN_PER_TEAM_MS else STRIKE_MS)
        onDone()
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp,
            modifier =
                Modifier
                    .padding(MBDimens.ScreenPadding)
                    .scale(scale.value)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        onDone()
                    }.semantics { liveRegion = LiveRegionMode.Polite },
        ) {
            Column(
                Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 28.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                when (show) {
                    is KillerShow.Drawn -> DrawnPins(show.teams)
                    is KillerShow.Strike -> StrikeContent(show, dropped)
                }
            }
        }
    }
}

@Composable
private fun DrawnPins(teams: List<TeamUi>) {
    Text(
        stringResource(Res.string.killer_drawn),
        style = MaterialTheme.typography.headlineSmall,
        textAlign = TextAlign.Center,
    )
    teams.forEach { team ->
        val pin = team.killer?.pin ?: return@forEach
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OverlayName(team, Modifier.weight(1f))
            Text(
                stringResource(Res.string.killer_pin, pin),
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
private fun StrikeContent(show: KillerShow.Strike, dropped: Boolean) {
    show.armed?.let { team ->
        Text(stringResource(Res.string.killer_armed), style = MaterialTheme.typography.headlineMedium)
        OverlayName(team)
    }
    if (show.hurt.isEmpty()) return
    Text(
        stringResource(Res.string.killer_life_lost),
        style = MaterialTheme.typography.headlineMedium,
        color = MolkkyBoardTheme.colors.coralText,
    )
    show.hurt.forEach { team ->
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OverlayName(team, Modifier.weight(1f))
            LifeIndicator(if (dropped) team.score else team.score + 1, show.total, pinHeight = 30.dp)
        }
    }
}

@Composable
private fun OverlayName(team: TeamUi, modifier: Modifier = Modifier) {
    Row(
        modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        MBAvatar(team.avatar, team.name, teamColor(team), 32.dp)
        Text(team.name, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Illustration de la fiche de règles : deux quilles attribuées, une neutre, et des vies. */
@Composable
internal fun KillerIllustration() {
    val colors = MolkkyBoardTheme.colors.teams
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ILLUSTRATION.forEachIndexed { index, (name, pin, lives) ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                PinView(pin, knocked = false, onToggle = null, size = DEMO_PIN, owner = PinOwner(name, colors[index]))
                LifeIndicator(lives, DEMO_LIVES, pinHeight = 30.dp)
            }
        }
    }
}

private val ILLUSTRATION = listOf(Triple("Léa", 7, 3), Triple("Tom", 12, 1))
private const val DEMO_LIVES = 3
private val BADGE_NUMBER: Dp = 22.dp
private val DEMO_PIN: Dp = 56.dp
private val ACTIVE_PIN: Dp = 96.dp

/** Trois ratés de suite coûtent une vie (non réglable). */
private const val MISS_LIMIT = 3
private const val START_SCALE = 0.4f
private const val STRIKE_MS = 1_500L
private const val DRAWN_MS = 1_600L
private const val DRAWN_PER_TEAM_MS = 350L
