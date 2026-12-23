package com.yogistudio.molkkyboard.feature.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yogistudio.molkkyboard.core.designsystem.component.BigActionButton
import com.yogistudio.molkkyboard.core.designsystem.component.BigActionKind
import com.yogistudio.molkkyboard.core.designsystem.component.FitRollingNumber
import com.yogistudio.molkkyboard.core.designsystem.component.FitToScreen
import com.yogistudio.molkkyboard.core.designsystem.component.GuideAnchors
import com.yogistudio.molkkyboard.core.designsystem.component.GuideBubble
import com.yogistudio.molkkyboard.core.designsystem.component.MBAvatar
import com.yogistudio.molkkyboard.core.designsystem.component.MBTopBar
import com.yogistudio.molkkyboard.core.designsystem.component.MissIndicator
import com.yogistudio.molkkyboard.core.designsystem.component.PinGrid
import com.yogistudio.molkkyboard.core.designsystem.component.PlayerChip
import com.yogistudio.molkkyboard.core.designsystem.component.QuickPad
import com.yogistudio.molkkyboard.core.designsystem.component.RollingNumber
import com.yogistudio.molkkyboard.core.designsystem.component.RoundBadge
import com.yogistudio.molkkyboard.core.designsystem.component.ScoreRing
import com.yogistudio.molkkyboard.core.designsystem.component.ScoreboardRow
import com.yogistudio.molkkyboard.core.designsystem.component.gameModeLabel
import com.yogistudio.molkkyboard.core.designsystem.component.guideAnchor
import com.yogistudio.molkkyboard.core.designsystem.component.rememberGuideAnchors
import com.yogistudio.molkkyboard.core.designsystem.icon.MBIcons
import com.yogistudio.molkkyboard.core.designsystem.sound.Sound
import com.yogistudio.molkkyboard.core.designsystem.sound.rememberSoundEffects
import com.yogistudio.molkkyboard.core.designsystem.theme.MBDimens
import com.yogistudio.molkkyboard.core.designsystem.theme.MolkkyBoardTheme
import com.yogistudio.molkkyboard.core.model.InputMode
import com.yogistudio.molkkyboard.core.model.MissPenalty
import com.yogistudio.molkkyboard.core.model.PlayerId
import com.yogistudio.molkkyboard.core.model.TeamId
import com.yogistudio.molkkyboard.core.scoring.EventId
import com.yogistudio.molkkyboard.core.scoring.NextStarter
import com.yogistudio.molkkyboard.core.scoring.ScoringError
import com.yogistudio.molkkyboard.core.scoring.ThrowResult
import com.yogistudio.molkkyboard.core.sync.RejectCode
import com.yogistudio.molkkyboard.feature.game.resources.Res
import com.yogistudio.molkkyboard.feature.game.resources.duel_preview_zero
import com.yogistudio.molkkyboard.feature.game.resources.game_hint_pins
import com.yogistudio.molkkyboard.feature.game.resources.game_hint_quick
import com.yogistudio.molkkyboard.feature.game.resources.game_last_chance
import com.yogistudio.molkkyboard.feature.game.resources.game_last_chance_eliminate
import com.yogistudio.molkkyboard.feature.game.resources.game_last_chance_reset
import com.yogistudio.molkkyboard.feature.game.resources.game_last_stretch
import com.yogistudio.molkkyboard.feature.game.resources.game_last_stretch_rule
import com.yogistudio.molkkyboard.feature.game.resources.game_menu
import com.yogistudio.molkkyboard.feature.game.resources.game_menu_abandon
import com.yogistudio.molkkyboard.feature.game.resources.game_menu_log
import com.yogistudio.molkkyboard.feature.game.resources.game_menu_players
import com.yogistudio.molkkyboard.feature.game.resources.game_menu_rules
import com.yogistudio.molkkyboard.feature.game.resources.game_miss
import com.yogistudio.molkkyboard.feature.game.resources.game_overshoot_subtitle
import com.yogistudio.molkkyboard.feature.game.resources.game_overshoot_title
import com.yogistudio.molkkyboard.feature.game.resources.game_preview_elimination
import com.yogistudio.molkkyboard.feature.game.resources.game_preview_miss
import com.yogistudio.molkkyboard.feature.game.resources.game_preview_overshoot
import com.yogistudio.molkkyboard.feature.game.resources.game_preview_overshoot_out
import com.yogistudio.molkkyboard.feature.game.resources.game_preview_points
import com.yogistudio.molkkyboard.feature.game.resources.game_preview_win
import com.yogistudio.molkkyboard.feature.game.resources.game_switch_to_pins
import com.yogistudio.molkkyboard.feature.game.resources.game_switch_to_quick
import com.yogistudio.molkkyboard.feature.game.resources.game_title
import com.yogistudio.molkkyboard.feature.game.resources.game_undo
import com.yogistudio.molkkyboard.feature.game.resources.game_undo_action
import com.yogistudio.molkkyboard.feature.game.resources.game_validate
import com.yogistudio.molkkyboard.feature.game.resources.game_validated
import com.yogistudio.molkkyboard.feature.game.resources.game_validated_miss
import com.yogistudio.molkkyboard.feature.game.resources.game_validated_points
import com.yogistudio.molkkyboard.feature.game.resources.killer_hint_pins
import com.yogistudio.molkkyboard.feature.game.resources.log_edited
import com.yogistudio.molkkyboard.feature.game.resources.log_refused
import com.yogistudio.molkkyboard.feature.game.resources.log_refused_invalidates
import com.yogistudio.molkkyboard.feature.game.resources.placement_title
import com.yogistudio.molkkyboard.feature.game.resources.players_joined
import com.yogistudio.molkkyboard.feature.game.resources.players_left
import com.yogistudio.molkkyboard.feature.game.resources.players_order_saved
import com.yogistudio.molkkyboard.feature.game.resources.players_order_scheduled
import com.yogistudio.molkkyboard.feature.game.resources.players_refused_round
import com.yogistudio.molkkyboard.feature.game.resources.shared_refused_forbidden
import com.yogistudio.molkkyboard.feature.game.resources.shared_refused_stale
import com.yogistudio.molkkyboard.feature.game.resources.shared_refused_turn
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.ResourceEnvironment
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.rememberResourceEnvironment
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs

/** Actions de l'écran de jeu (l'écran lui-même reste sans état, pour les aperçus et les captures). */
data class GameActions(
    val onBack: () -> Unit = {},
    val onTogglePin: (Int, Boolean) -> Unit = { _, _ -> },
    val onQuick: (Int?) -> Unit = {},
    val onMiss: () -> Unit = {},
    val onValidate: () -> Unit = {},
    val onUndo: () -> Unit = {},
    val onInputMode: (InputMode) -> Unit = {},
    val onAbandon: () -> Unit = {},
    val onNewGame: () -> Unit = {},
    val onHome: () -> Unit = {},
    val onCorrect: (EventId, ThrowResult) -> Unit = { _, _ -> },
    val onDelete: (EventId) -> Unit = {},
    val onReorder: (List<TeamId>) -> Unit = {},
    val onAddPlayer: (String) -> Unit = {},
    val onRemovePlayer: (PlayerId) -> Unit = {},
    val onCancelPendingOrder: () -> Unit = {},
    val onRematch: (NextStarter) -> Unit = {},
    val onNextSet: () -> Unit = {},
    val onMolkkout: (Set<Int>) -> Unit = {},
    val onMolkkoutUndo: () -> Unit = {},
    val onGuideDone: () -> Unit = {},
    val onShare: () -> Unit = {},
    val onStartPlaying: (neverAgain: Boolean) -> Unit = {},
    /** « Inviter des téléphones » (partie à côté) ; `null` : entrée absente. */
    val onInvite: (() -> Unit)? = null,
    /** Invité : quitter la partie partagée (elle reste consultable sur ce téléphone). */
    val onLeaveSharing: () -> Unit = {},
    /** Duel mölkkout : équipe qui commence, choisie (ou `null` : tirée au sort). */
    val onDraw: (TeamId?) -> Unit = {},
    /** Killer : quilles attribuées à la main (ou `null` : tirées au sort). */
    val onDrawPins: (Map<TeamId, Int>?) -> Unit = {},
)

// Une branche par effet de jeu (animation, vibration, son) : les éclater rendrait le fil moins lisible.
@Suppress("CyclomaticComplexMethod")
@Composable
fun GameScreen(
    onBack: () -> Unit,
    onNewGame: () -> Unit,
    onHome: () -> Unit,
    onOpenGame: (String) -> Unit = {},
    onShare: () -> Unit = {},
    onInvite: (() -> Unit)? = null,
    onLeaveSharing: () -> Unit = {},
    connection: ConnectionBadge? = null,
    /** Partie à côté : « Tristan s'est déconnecté », « L'organisateur vous a déconnecté »… */
    notices: Flow<String> = emptyFlow(),
    viewModel: GameViewModel = assistedMetroViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(notices) { notices.collect { snackbar.showSnackbar(it) } }
    val haptic = LocalHapticFeedback.current
    val environment = rememberResourceEnvironment()
    val scope = rememberCoroutineScope()
    var overshoot by remember { mutableStateOf<OvershootShow?>(null) }
    var twelve by remember { mutableStateOf<TwelveShow?>(null) }
    var flight by remember { mutableStateOf<ThrowFlightShow?>(null) }
    // Un lancer de Killer peut en éliminer plusieurs : les animations se suivent.
    val eliminations = remember { mutableStateListOf<EliminationShow>() }
    val elimination = eliminations.firstOrNull()
    var killer by remember { mutableStateOf<KillerShow?>(null) }
    var victory by remember { mutableStateOf<VictoryShow?>(null) }
    var starter by remember { mutableStateOf<StarterShow?>(null) }
    val voice = state.voice
    val announcer = rememberVoiceAnnouncer(voice.enabled)
    val currentAnnouncer by rememberUpdatedState(announcer)
    val currentVoice by rememberUpdatedState(voice)
    val sounds = rememberSoundEffects(state.sounds)
    val currentSounds by rememberUpdatedState(sounds)
    var animationKey by remember { mutableIntStateOf(0) }
    var logMessage by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(logMessage) {
        if (logMessage == null) return@LaunchedEffect
        delay(LOG_MESSAGE_MS)
        logMessage = null
    }

    KeepScreenOn()
    LaunchedEffect(viewModel) {
        viewModel.effectFlow.collect { effect ->
            sheetMessage(environment, effect)?.let { logMessage = it }
            when (effect) {
                is GameEffect.Validated -> {
                    scope.launch { showValidated(snackbar, environment, effect, viewModel::undo) }
                    flight = ThrowFlightShow(effect.pins, ++animationKey)
                }

                is GameEffect.Overshoot -> {
                    haptic.performHapticFeedback(HapticFeedbackType.Reject)
                    overshoot = OvershootShow(effect.team, effect.from, effect.resetTo, ++animationKey)
                }

                is GameEffect.PlayerJoined,
                is GameEffect.PlayerLeft,
                GameEffect.OrderChanged,
                is GameEffect.OrderScheduled,
                -> {
                    Unit
                }

                GameEffect.Edited -> {
                    haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                }

                is GameEffect.EditRefused -> {
                    haptic.performHapticFeedback(HapticFeedbackType.Reject)
                }

                is GameEffect.Twelve -> {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    // Le « 12 ! » a son propre envol : il remplace celui du lancer ordinaire.
                    flight = null
                    twelve = TwelveShow(effect.strike, ++animationKey)
                    currentSounds?.play(Sound.TWELVE)
                }

                is GameEffect.EliminationCancelled -> {
                    eliminations +=
                        EliminationShow(
                            effect.team,
                            effect.missLimit,
                            reverse = true,
                            key = ++animationKey,
                            overshootTarget = effect.overshootTarget,
                            outOfLives = effect.outOfLives,
                        )
                }

                is GameEffect.Eliminated -> {
                    eliminations +=
                        EliminationShow(
                            effect.team,
                            effect.missLimit,
                            reverse = false,
                            key = ++animationKey,
                            overshootTarget = effect.overshootTarget,
                            outOfLives = effect.outOfLives,
                        )
                    currentSounds?.play(Sound.ELIMINATED)
                    scope.launch {
                        // Double vibration à l'élimination.
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        delay(DOUBLE_VIBRATION_GAP_MS)
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                }

                is GameEffect.Won -> {
                    victory =
                        VictoryShow(
                            effect.name,
                            effect.colorIndex,
                            effect.target,
                            effect.newRecord,
                            effect.perfect,
                            ++animationKey,
                        )
                    currentSounds?.play(Sound.VICTORY)
                    scope.launch {
                        // Double vibration de célébration.
                        haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                        delay(DOUBLE_VIBRATION_GAP_MS)
                        haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                    }
                }

                is GameEffect.StarterDrawn -> {
                    haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                    starter = StarterShow(effect.name, effect.colorIndex, ++animationKey)
                }

                is GameEffect.PinsDrawn -> {
                    haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                    killer = KillerShow.Drawn(effect.teams, ++animationKey)
                }

                is GameEffect.KillerStrike -> {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    killer = KillerShow.Strike(effect.armed, effect.hurt, effect.lives, ++animationKey)
                }

                is GameEffect.OpenGame -> {
                    onOpenGame(effect.gameId)
                }

                is GameEffect.Announce -> {
                    currentAnnouncer?.speak(effect.text.text(environment), currentVoice.rate, currentVoice.volume)
                }
            }
        }
    }
    GameContent(
        state = state.forGuest(connection),
        actions =
            GameActions(
                onBack = onBack,
                onTogglePin = viewModel::togglePin,
                onQuick = viewModel::selectQuick,
                onMiss = viewModel::toggleMiss,
                onValidate = viewModel::validate,
                onUndo = viewModel::undo,
                onInputMode = viewModel::setInputMode,
                onAbandon = viewModel::abandon,
                onNewGame = onNewGame,
                onHome = onHome,
                onCorrect = viewModel::correct,
                onDelete = viewModel::delete,
                onReorder = viewModel::reorder,
                onAddPlayer = viewModel::addLatePlayer,
                onRemovePlayer = viewModel::removePlayer,
                onCancelPendingOrder = viewModel::cancelPendingOrder,
                onRematch = viewModel::rematch,
                onNextSet = viewModel::nextSet,
                onMolkkout = viewModel::molkkoutThrow,
                onMolkkoutUndo = viewModel::undoMolkkout,
                onGuideDone = viewModel::finishGuide,
                onShare = onShare,
                onStartPlaying = viewModel::startPlaying,
                onInvite = onInvite,
                onLeaveSharing = onLeaveSharing,
                onDraw = viewModel::drawStarter,
                onDrawPins = viewModel::drawPins,
            ),
        logMessage = logMessage,
        connection = connection,
        snackbar = snackbar,
        overshoot = overshoot,
        onOvershootShown = { overshoot = null },
        twelve = twelve,
        onTwelveDone = { twelve = null },
        flight = flight,
        onFlightDone = { flight = null },
        elimination = elimination,
        onEliminationDone = { elimination?.let(eliminations::remove) },
        victory = victory,
        onVictoryDone = { victory = null },
        starter = starter,
        onStarterDone = { starter = null },
        killer = killer,
        onKillerDone = { killer = null },
    )
}

/** Snackbar « Alice : 7 points », avec « Annuler » pour revenir en arrière d'un tap. */
private suspend fun showValidated(
    snackbar: SnackbarHostState,
    environment: ResourceEnvironment,
    effect: GameEffect.Validated,
    onUndo: () -> Unit,
) {
    val what =
        if (effect.points == 0) {
            getString(environment, Res.string.game_validated_miss)
        } else {
            getString(environment, Res.string.game_validated_points, effect.points)
        }
    snackbar.currentSnackbarData?.dismiss()
    val result =
        snackbar.showSnackbar(
            message = getString(environment, Res.string.game_validated, effect.name, what),
            actionLabel = getString(environment, Res.string.game_undo_action),
            duration = SnackbarDuration.Short,
        )
    if (result == SnackbarResult.ActionPerformed) onUndo()
}

/** Retour affiché dans le déroulé ou la gestion des joueurs, pour les effets qui en ont un. */
private suspend fun sheetMessage(environment: ResourceEnvironment, effect: GameEffect): String? =
    when (effect) {
        is GameEffect.PlayerJoined -> getString(environment, Res.string.players_joined, effect.name)
        is GameEffect.PlayerLeft -> getString(environment, Res.string.players_left, effect.name)
        GameEffect.OrderChanged -> getString(environment, Res.string.players_order_saved)
        is GameEffect.OrderScheduled -> getString(environment, Res.string.players_order_scheduled, effect.round)
        GameEffect.Edited -> getString(environment, Res.string.log_edited)
        is GameEffect.EditRefused -> getString(environment, refusalMessage(effect.error, effect.code))
        else -> null
    }

private fun refusalMessage(error: ScoringError, code: RejectCode): StringResource =
    when {
        code == RejectCode.NOT_YOUR_TURN -> Res.string.shared_refused_turn
        code == RejectCode.FORBIDDEN -> Res.string.shared_refused_forbidden
        code == RejectCode.STALE -> Res.string.shared_refused_stale
        error == ScoringError.CORRECTION_INVALIDATES_LOG -> Res.string.log_refused_invalidates
        error == ScoringError.NOT_BETWEEN_ROUNDS -> Res.string.players_refused_round
        else -> Res.string.log_refused
    }

/** Écran maintenu allumé pendant une partie. */
@Composable
internal expect fun KeepScreenOn()

@Composable
fun GameContent(
    state: GameUiState,
    actions: GameActions,
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
    overshoot: OvershootShow? = null,
    onOvershootShown: () -> Unit = {},
    twelve: TwelveShow? = null,
    onTwelveDone: () -> Unit = {},
    flight: ThrowFlightShow? = null,
    onFlightDone: () -> Unit = {},
    elimination: EliminationShow? = null,
    onEliminationDone: () -> Unit = {},
    victory: VictoryShow? = null,
    onVictoryDone: () -> Unit = {},
    scoreboardOpen: Boolean = false,
    logOpen: Boolean = false,
    playersOpen: Boolean = false,
    logMessage: String? = null,
    connection: ConnectionBadge? = null,
    starter: StarterShow? = null,
    onStarterDone: () -> Unit = {},
    killer: KillerShow? = null,
    onKillerDone: () -> Unit = {},
) {
    var showScoreboard by rememberSaveable { mutableStateOf(scoreboardOpen) }
    var showLog by rememberSaveable { mutableStateOf(logOpen) }
    var showPlayers by rememberSaveable { mutableStateOf(playersOpen) }
    var showRules by rememberSaveable { mutableStateOf(false) }
    var showPlacement by rememberSaveable { mutableStateOf(false) }
    val anchors = rememberGuideAnchors()
    // Surface parente : fond et couleur de texte du thème (clair, sombre, Plein soleil).
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize()) {
                GameTopBar(state, actions, anchors, connection, onOpenLog = {
                    showLog = true
                }, onOpenPlayers = { showPlayers = true }, onOpenRules = {
                    showRules =
                        true
                }, onOpenPlacement = { showPlacement = true })
                if (state.loading) return@Column
                GuestBanner(state, connection, onLeave = actions.onLeaveSharing)
                // Pendant « 12 ! », les quilles de la grille s'effacent (elles s'envolent) puis reviennent en fondu.
                val pinsAlpha by animateFloatAsState(if (twelve != null) TWELVE_PINS_ALPHA else 1f, label = "pins")
                val input: @Composable (Modifier) -> Unit = { modifier ->
                    Box(modifier.fillMaxWidth()) {
                        InputArea(
                            state,
                            actions,
                            Modifier.fillMaxSize().alpha(pinsAlpha).guideAnchor(anchors, GUIDE_INPUT),
                            // Pendant l'envol, les quilles touchées quittent la grille, puis reviennent avec un rebond.
                            flying = flight?.pins.orEmpty(),
                        )
                        // Les quilles s'envolent depuis la grille ; la bulle claque au centre de la zone de saisie.
                        TwelveOverlay(twelve, onTwelveDone)
                        ThrowFlightOverlay(flight, onFlightDone)
                    }
                }
                GameBody(state, actions, anchors, { showScoreboard = true }, input, Modifier.weight(1f).fillMaxWidth())
            }
            SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(bottom = 96.dp))
            OvershootSticker(overshoot, onOvershootShown, Modifier.align(Alignment.Center))
            // Un 12 gagnant claque d'abord, puis la victoire ; l'écran de fin suit.
            if ((state.finished || state.abandoned) && twelve == null) {
                EndPanel(
                    state,
                    actions,
                    onOpenLog = { showLog = true },
                    onOpenPlacement = { showPlacement = true },
                    celebrating = victory != null,
                )
            }
            // Une animation à la fois : le « 12 ! », les éliminations, puis les vies perdues et la victoire.
            val calm = twelve == null && elimination == null
            if (calm) KillerOverlay(killer, onKillerDone)
            EliminationOverlay(elimination, onEliminationDone)
            StarterOverlay(starter, onStarterDone)
            if (calm) {
                VictoryOverlay(victory, onVictoryDone)
                if (!state.readyCard) GameGuide(state, anchors, actions.onGuideDone)
            }
        }
    }
    if (!state.loading) {
        GameSheets(
            state = state,
            actions = actions,
            logMessage = logMessage,
            scoreboard = showScoreboard,
            log = showLog,
            players = showPlayers,
            onDismiss = { sheet ->
                when (sheet) {
                    Sheet.SCOREBOARD -> showScoreboard = false
                    Sheet.LOG -> showLog = false
                    Sheet.PLAYERS -> showPlayers = false
                }
            },
        )
    }
    HelpSheets(state, actions, showRules, onRulesClosed = { showRules = false }, showPlacement) { showPlacement = it }
}

private enum class Sheet { SCOREBOARD, LOG, PLAYERS }

/** Feuilles qui couvrent l'écran de saisie sans la perdre : tableau des scores, déroulé, joueurs. */
@Composable
private fun GameSheets(
    state: GameUiState,
    actions: GameActions,
    logMessage: String?,
    scoreboard: Boolean,
    log: Boolean,
    players: Boolean,
    onDismiss: (Sheet) -> Unit,
) {
    if (scoreboard) ScoreboardSheet(state, onDismiss = { onDismiss(Sheet.SCOREBOARD) })
    if (log) LogSheet(state, actions, logMessage, onDismiss = { onDismiss(Sheet.LOG) })
    if (players) PlayersSheet(state, actions, logMessage, onDismiss = { onDismiss(Sheet.PLAYERS) })
}

/**
 * Joueur actif, scores et saisie. Sur grand écran en paysage (tablette, pliable ouvert) : joueur actif à gauche, saisie
 * à droite. Sur téléphone (toujours en portrait, moins de 600 dp de large) : une seule colonne.
 */
@Composable
private fun GameBody(
    state: GameUiState,
    actions: GameActions,
    anchors: GuideAnchors,
    onOpenScoreboard: () -> Unit,
    input: @Composable (Modifier) -> Unit,
    modifier: Modifier,
) {
    // Avant le tirage au sort (duel, Killer) : personne n'est encore au tour.
    val drawing = state.awaitingDraw
    BoxWithConstraints(modifier) {
        if (maxWidth >= MBDimens.TwoPaneMinWidth && maxWidth > maxHeight) {
            Row(Modifier.fillMaxSize()) {
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    ScoresStrip(state, onOpen = onOpenScoreboard)
                    if (!drawing) {
                        ActiveCard(state)
                        PreviewLine(state, actions)
                    }
                }
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    input(Modifier.weight(1f))
                    ActionButtons(state, actions, anchors)
                }
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                ScoresStrip(state, onOpen = onOpenScoreboard)
                if (!drawing) {
                    ActiveCard(state)
                    PreviewLine(state, actions)
                }
                input(Modifier.weight(1f))
                ActionButtons(state, actions, anchors)
            }
        }
    }
}

/** Grille de quilles ou pavé rapide, selon le mode de saisie. */
@Composable
private fun InputArea(
    state: GameUiState,
    actions: GameActions,
    modifier: Modifier,
    flying: Set<Int> = emptySet(),
) {
    val duel = state.duel
    if (duel?.awaitingDraw == true) {
        DuelDrawCard(state, actions.onDraw, modifier)
        return
    }
    if (state.killer?.awaitingDraw == true) {
        KillerDrawCard(state, actions.onDrawPins, modifier)
        return
    }
    Box(modifier.padding(horizontal = MBDimens.ScreenPadding), contentAlignment = Alignment.Center) {
        when (state.inputMode) {
            InputMode.PINS -> {
                PinGrid(
                    knocked = (state.selection as? Selection.Pins)?.pins.orEmpty(),
                    onToggle = actions.onTogglePin,
                    enabled = !state.finished,
                    visible = if (flying.isEmpty()) null else ALL_PINS - flying,
                    modifier = Modifier.fillMaxSize(),
                    formation = state.pinFormation,
                    owners = pinOwners(state),
                    highlighted = setOfNotNull(state.currentTeam?.killer?.pin),
                )
            }

            InputMode.QUICK -> {
                FitToScreen(Modifier.fillMaxSize()) {
                    QuickPad(
                        selected = (state.selection as? Selection.Quick)?.value,
                        onSelect = actions.onQuick,
                        allowed = state.quickValues,
                    )
                }
            }
        }
    }
}

@Composable
private fun GameTopBar(
    state: GameUiState,
    actions: GameActions,
    anchors: GuideAnchors,
    connection: ConnectionBadge?,
    onOpenLog: () -> Unit,
    onOpenPlayers: () -> Unit,
    onOpenRules: () -> Unit,
    onOpenPlacement: () -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    var leaving by remember { mutableStateOf(false) }
    // En grande police, les boutons passent avant le titre « Partie » (évident sur cet écran plein écran).
    // Un autre mode que le classique se nomme dans le titre (« Mort subite »).
    val modeName = gameModeLabel(state.gameMode)?.takeIf { state.gameMode != "classic" }?.name
    val title =
        when {
            LocalDensity.current.fontScale >= LARGE_FONT_SCALE -> ""
            modeName != null -> stringResource(modeName)
            else -> stringResource(Res.string.game_title)
        }
    MBTopBar(title, actions.onBack) {
        // Chez l'hôte, la pastille ouvre la gestion des téléphones.
        connection?.let { ConnectionPill(it, onClick = actions.onInvite.takeIf { _ -> !state.joined }) }
        // Placement des quilles, discret mais toujours là (utile entre deux manches).
        IconButton(onClick = onOpenPlacement, modifier = Modifier.size(MBDimens.MinTouch)) {
            Icon(MBIcons.Pins, contentDescription = stringResource(Res.string.placement_title))
        }
        IconButton(
            onClick = actions.onUndo,
            enabled = state.canUndo,
            modifier = Modifier.size(MBDimens.MinTouch).guideAnchor(anchors, GUIDE_UNDO),
        ) {
            Icon(MBIcons.Undo, contentDescription = stringResource(Res.string.game_undo))
        }
        Box {
            IconButton(onClick = { menu = true }, modifier = Modifier.size(MBDimens.MinTouch)) {
                Icon(MBIcons.More, contentDescription = stringResource(Res.string.game_menu))
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(text = { Text(stringResource(Res.string.game_menu_log)) }, onClick = {
                    menu = false
                    onOpenLog()
                })
                // Pas de gestion des joueurs pendant un duel mölkkout (`RULES_MODES.md` § 2).
                if (state.duel == null) {
                    DropdownMenuItem(text = { Text(stringResource(Res.string.game_menu_players)) }, onClick = {
                        menu = false
                        onOpenPlayers()
                    })
                }
                DropdownMenuItem(text = { Text(stringResource(Res.string.game_menu_rules)) }, onClick = {
                    menu = false
                    onOpenRules()
                })
                SharingItems(state, actions, connection, onLeave = { leaving = true }, close = { menu = false })
                if (!state.joined) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                stringResource(Res.string.game_menu_abandon),
                                color = MolkkyBoardTheme.colors.coralText,
                            )
                        },
                        onClick = {
                            menu = false
                            actions.onAbandon()
                        },
                    )
                }
            }
        }
    }
    if (leaving) LeaveDialog(onLeave = actions.onLeaveSharing, onDismiss = { leaving = false })
}

/**
 * Le joueur actif en très grand : jauge, score, nom, ratés. À un raté de la sanction, la carte se met sous
 * tension : contour corail qui bat comme un cœur (trois battements, vibration légère) et bandeau « Dernière
 * chance ». Contour fixe avec « Réduire les animations ». La saisie n'est jamais bloquée.
 */
@Composable
private fun ActiveCard(state: GameUiState) {
    val team = state.currentTeam ?: return
    val colors = MolkkyBoardTheme.colors.teams
    val tension = state.missWarning || state.overshootWarning
    val beat = remember { Animatable(1f) }
    val reduced = MolkkyBoardTheme.reducedMotion
    val haptic = LocalHapticFeedback.current
    LaunchedEffect(tension, team.id, team.misses) {
        if (!tension || reduced) return@LaunchedEffect
        repeat(TENSION_BEATS) {
            // Battement de cœur : deux coups rapprochés, puis un silence.
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            beat.animateTo(TENSION_SCALE, tween(TENSION_BEAT_MS))
            beat.animateTo(1f, tween(TENSION_BEAT_MS))
            beat.animateTo(TENSION_SCALE_SMALL, tween(TENSION_BEAT_MS))
            beat.animateTo(1f, tween(TENSION_BEAT_MS))
            delay(TENSION_PAUSE_MS)
        }
    }
    Surface(
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surface,
        border = if (tension) BorderStroke(TENSION_BORDER, MolkkyBoardTheme.colors.coral) else null,
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = MBDimens.ScreenPadding, vertical = 6.dp)
                .scale(beat.value),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            ActiveGauge(team, state.target)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                // La pastille passe sous le nom quand la place manque (grandes polices) : le nom n'est jamais coupé.
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    MBAvatar(team.avatar, team.name, colors[team.colorIndex % colors.size], AVATAR_SIZE)
                    Text(
                        team.name,
                        style = MaterialTheme.typography.headlineMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (state.duel == null) RoundBadge(state.round)
                }
                val player = state.currentPlayerName
                if (player != null && player != team.name) {
                    Text(
                        player,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                ActiveProgress(state, team)
                state.killer?.let { KillerStatus(team, it, missWarning = state.missWarning) }
                // « Dernière chance : encore un raté = éliminé » (ou « = retour à 0 ») : la sanction qui attend.
                state.missPenalty?.let { penalty ->
                    WarningBanner(
                        stringResource(Res.string.game_last_chance),
                        when (penalty) {
                            is MissPenalty.ResetScore -> {
                                stringResource(
                                    Res.string.game_last_chance_reset,
                                    penalty.score,
                                )
                            }

                            else -> {
                                stringResource(Res.string.game_last_chance_eliminate)
                            }
                        },
                    )
                }
                if (state.overshootWarning) {
                    WarningBanner(
                        stringResource(Res.string.game_last_stretch),
                        stringResource(Res.string.game_last_stretch_rule, state.target),
                    )
                }
            }
        }
    }
}

/** Bandeau corail de la tension avant la sanction : un titre et la sanction qui attend le joueur. */
@Composable
internal fun WarningBanner(title: String, text: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MolkkyBoardTheme.colors.coral,
        contentColor = MolkkyBoardTheme.colors.onCoral,
        modifier = Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(text, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun previewText(state: GameUiState): String {
    val preview = state.preview
    return when (preview.kind) {
        PreviewKind.KILLER -> {
            preview.killer?.let { killerOutcomeText(it) }.orEmpty()
        }

        PreviewKind.NONE -> {
            if (state.killer != null) return stringResource(Res.string.killer_hint_pins)
            stringResource(
                if (state.inputMode ==
                    InputMode.PINS
                ) {
                    Res.string.game_hint_pins
                } else {
                    Res.string.game_hint_quick
                },
            )
        }

        PreviewKind.MISS -> {
            if (state.duel != null) {
                stringResource(Res.string.duel_preview_zero)
            } else {
                stringResource(Res.string.game_preview_miss, preview.misses, state.missLimit)
            }
        }

        PreviewKind.ELIMINATION -> {
            stringResource(Res.string.game_preview_elimination)
        }

        PreviewKind.POINTS -> {
            stringResource(Res.string.game_preview_points, preview.points, preview.newScore)
        }

        PreviewKind.OVERSHOOT -> {
            stringResource(Res.string.game_preview_overshoot, preview.points, preview.newScore)
        }

        PreviewKind.OVERSHOOT_ELIMINATION -> {
            stringResource(Res.string.game_preview_overshoot_out, preview.points)
        }

        PreviewKind.WIN -> {
            stringResource(Res.string.game_preview_win, preview.points, preview.newScore)
        }
    }
}

@Composable
private fun previewColor(kind: PreviewKind) =
    when (kind) {
        PreviewKind.NONE -> {
            MaterialTheme.colorScheme.onSurfaceVariant
        }

        PreviewKind.MISS, PreviewKind.ELIMINATION, PreviewKind.OVERSHOOT, PreviewKind.OVERSHOOT_ELIMINATION -> {
            MolkkyBoardTheme.colors.coralText
        }

        PreviewKind.WIN -> {
            MaterialTheme.colorScheme.primary
        }

        PreviewKind.POINTS, PreviewKind.KILLER -> {
            MaterialTheme.colorScheme.onSurface
        }
    }

@Composable
private fun PreviewLine(state: GameUiState, actions: GameActions) {
    val preview = state.preview
    val text = previewText(state)
    val color = if (preview.killer?.bad == true) MolkkyBoardTheme.colors.coralText else previewColor(preview.kind)
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = MBDimens.ScreenPadding, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PreviewText(text, preview.kind, color, Modifier.weight(1f))
        // Bascule discrète entre la grille de quilles et le pavé rapide.
        // En Killer, il faut savoir quelles quilles tombent : pas de pavé rapide (l'invite l'explique).
        if (state.killer == null) InputModeSwitch(state, actions)
    }
}

@Composable
private fun PreviewText(text: String, kind: PreviewKind, color: Color, modifier: Modifier) {
    val idle = kind == PreviewKind.NONE
    // L'effet d'un lancer de Killer peut citer plusieurs noms : plus petit, sur deux lignes au besoin.
    val killer = kind == PreviewKind.KILLER
    Text(
        text,
        style =
            when {
                idle -> MaterialTheme.typography.titleMedium
                killer -> MaterialTheme.typography.titleLarge
                else -> MaterialTheme.typography.headlineMedium
            },
        fontWeight = if (idle) null else FontWeight.ExtraBold,
        color = color,
        modifier = modifier,
        maxLines = if (kind == PreviewKind.NONE || killer) 2 else 1,
    )
}

@Composable
private fun InputModeSwitch(state: GameUiState, actions: GameActions) {
    val other = if (state.inputMode == InputMode.PINS) InputMode.QUICK else InputMode.PINS
    TextButton(onClick = { actions.onInputMode(other) }) {
        Text(
            stringResource(
                if (other ==
                    InputMode.QUICK
                ) {
                    Res.string.game_switch_to_quick
                } else {
                    Res.string.game_switch_to_pins
                },
            ),
        )
    }
}

@Composable
private fun ActionButtons(state: GameUiState, actions: GameActions, anchors: GuideAnchors) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(MBDimens.ScreenPadding),
        horizontalArrangement = Arrangement.spacedBy(MBDimens.Gap),
    ) {
        val missSelected = state.selection == Selection.Miss
        BigActionButton(
            text = stringResource(Res.string.game_miss),
            onClick = actions.onMiss,
            kind = if (missSelected) BigActionKind.Miss else BigActionKind.Secondary,
            icon = MBIcons.Cross,
            enabled = !state.finished && !state.awaitingDraw,
            modifier = Modifier.weight(1f),
        )
        BigActionButton(
            text = stringResource(Res.string.game_validate),
            onClick = actions.onValidate,
            kind = BigActionKind.Validate,
            icon = MBIcons.Check,
            enabled = state.canValidate,
            modifier = Modifier.weight(1f).guideAnchor(anchors, GUIDE_VALIDATE),
        )
    }
}

/** Un dépassement à mettre en scène : l'équipe qui a dépassé, son score au-delà de la cible et le score de repli. */
data class OvershootShow(
    val team: TeamUi?,
    val from: Int,
    val resetTo: Int,
    val key: Int,
)

/**
 * Dépassement de la cible, façon « dommage, raté » : un autocollant corail « Aïe ! » surgit en penchant, avec le
 * nom de celui qui a dépassé et son score qui dégringole (55 → 25) pendant que l'autocollant tremble. La carte du
 * joueur actif montre déjà le joueur suivant : c'est l'autocollant qui porte le joueur fautif.
 */
@Composable
private fun OvershootSticker(show: OvershootShow?, onShown: () -> Unit, modifier: Modifier) {
    var visible by remember { mutableStateOf(false) }
    var current by remember { mutableStateOf<OvershootShow?>(null) }
    var score by remember { mutableIntStateOf(0) }
    val shake = remember { Animatable(0f) }
    val reduced = MolkkyBoardTheme.reducedMotion
    LaunchedEffect(show) {
        if (show == null) return@LaunchedEffect
        current = show
        score = if (reduced) show.resetTo else show.from
        visible = true
        if (!reduced) {
            delay(STICKER_DROP_DELAY_MS)
            // « Shake » horizontal, puis le score retombe (compteur qui défile vers le bas).
            score = show.resetTo
            listOf(-18f, 16f, -12f, 9f, -5f, 0f).forEach {
                shake.animateTo(
                    it,
                    spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessHigh),
                )
            }
        }
        delay(STICKER_MS)
        visible = false
        onShown()
    }
    val shown = current ?: return
    val colors = MolkkyBoardTheme.colors.teams
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter =
            scaleIn(
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                initialScale = 0.3f,
            ) +
                fadeIn(),
        exit = fadeOut(),
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MolkkyBoardTheme.colors.coral,
            contentColor = MolkkyBoardTheme.colors.onCoral,
            shadowElevation = 8.dp,
            modifier = Modifier.offset { IntOffset(shake.value.dp.roundToPx(), 0) }.rotate(-8f),
        ) {
            Column(
                Modifier.padding(horizontal = 32.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(stringResource(Res.string.game_overshoot_title), style = MolkkyBoardTheme.typography.scoreLarge)
                shown.team?.let { team ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(Modifier.size(12.dp).background(colors[team.colorIndex % colors.size].fill, CircleShape))
                        Text(
                            team.name,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        RollingNumber(score, MolkkyBoardTheme.typography.scoreSmall)
                    }
                }
                Text(
                    stringResource(Res.string.game_overshoot_subtitle, shown.resetTo),
                    style = MaterialTheme.typography.titleLarge,
                )
            }
        }
    }
}

private val ALL_PINS = (1..12).toSet()
private val AVATAR_SIZE = 36.dp
private const val TENSION_BEATS = 3
private const val TENSION_BEAT_MS = 110
private const val TENSION_PAUSE_MS = 420L
private const val TENSION_SCALE = 1.03f
private const val TENSION_SCALE_SMALL = 1.015f
private val TENSION_BORDER = 3.dp
private const val DOUBLE_VIBRATION_GAP_MS = 180L
private const val TWELVE_PINS_ALPHA = 0.1f
private const val STICKER_MS = 1_400L
private const val STICKER_DROP_DELAY_MS = 350L
private const val LOG_MESSAGE_MS = 4_000L

private const val LARGE_FONT_SCALE = 1.3f
