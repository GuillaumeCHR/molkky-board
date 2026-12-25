package com.yogistudio.molkkyboard.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yogistudio.molkkyboard.app.resources.Res
import com.yogistudio.molkkyboard.app.resources.home_guide_hint
import com.yogistudio.molkkyboard.app.resources.home_guide_skip
import com.yogistudio.molkkyboard.app.resources.home_guide_start
import com.yogistudio.molkkyboard.app.resources.home_guide_title
import com.yogistudio.molkkyboard.app.resources.home_help
import com.yogistudio.molkkyboard.app.resources.home_join
import com.yogistudio.molkkyboard.app.resources.home_new_game
import com.yogistudio.molkkyboard.app.resources.home_no_game
import com.yogistudio.molkkyboard.app.resources.home_no_game_hint
import com.yogistudio.molkkyboard.app.resources.home_ongoing
import com.yogistudio.molkkyboard.app.resources.home_ongoing_turn
import com.yogistudio.molkkyboard.app.resources.home_placement
import com.yogistudio.molkkyboard.app.resources.home_resume
import com.yogistudio.molkkyboard.core.designsystem.component.BigActionButton
import com.yogistudio.molkkyboard.core.designsystem.component.BigActionKind
import com.yogistudio.molkkyboard.core.designsystem.component.MolkkyBoardLogotype
import com.yogistudio.molkkyboard.core.designsystem.icon.MBIcons
import com.yogistudio.molkkyboard.core.designsystem.theme.MBDimens
import com.yogistudio.molkkyboard.core.designsystem.theme.MolkkyBoardTheme
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.stringResource

/** Accueil : logotype, les deux actions principales, puis la partie en cours (aucune pour l'instant). */
@Composable
internal fun HomeScreen(
    onNewGame: () -> Unit,
    /** `null` : pas de partie à côté sur cette plateforme, le bouton « Rejoindre » est masqué. */
    onJoin: (() -> Unit)?,
    onResume: (String) -> Unit,
    onHelp: () -> Unit = {},
    onPlacement: () -> Unit = {},
    logotypeModifier: Modifier = Modifier,
    viewModel: HomeViewModel = metroViewModel(),
) {
    val ongoing by viewModel.ongoing.collectAsStateWithLifecycle()
    val firstTime by viewModel.firstTime.collectAsStateWithLifecycle()
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(MBDimens.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(MBDimens.Gap),
    ) {
        // Logotype compact, à la hauteur d'un titre de barre d'application : il ne domine pas l'écran.
        MolkkyBoardLogotype(
            Modifier.padding(top = 4.dp, bottom = 12.dp).then(logotypeModifier),
            fontSize = HOME_LOGOTYPE_SIZE,
        )
        BigActionButton(
            text = stringResource(Res.string.home_new_game),
            onClick = onNewGame,
            kind = BigActionKind.Primary,
            modifier = Modifier.fillMaxWidth(),
        )
        if (onJoin != null) {
            BigActionButton(
                text = stringResource(Res.string.home_join),
                onClick = onJoin,
                kind = BigActionKind.Secondary,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.height(16.dp))
        val game = ongoing
        when {
            game != null -> OngoingCard(game, onResume)

            // Première fois : la partie guidée est proposée ici, sans attendre la création d'une partie.
            firstTime -> GuideCard(onStart = onNewGame, onSkip = viewModel::skipGuide)

            else -> NoGameCard()
        }
        // Pour qui n'a jamais joué : installer les quilles, apprendre les règles et trouver de l'aide avec l'app seule.
        Row(horizontalArrangement = Arrangement.spacedBy(MBDimens.SmallGap)) {
            HomeLink(stringResource(Res.string.home_placement), MBIcons.Pins, onPlacement, Modifier.weight(1f))
            HomeLink(stringResource(Res.string.home_help), MBIcons.Book, onHelp, Modifier.weight(1f))
        }
    }
}

@Composable
private fun HomeLink(text: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.heightIn(min = 72.dp),
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MBDimens.SmallGap),
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(text, style = MaterialTheme.typography.titleMedium)
        }
    }
}

/** S'il existe une partie en cours, l'accueil propose de la reprendre en premier. */
@Composable
private fun OngoingCard(game: OngoingGame, onResume: (String) -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(Res.string.home_ongoing), style = MaterialTheme.typography.titleLarge)
            game.scores.forEach { (name, score) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f), maxLines = 1)
                    Text(score.toString(), style = MolkkyBoardTheme.typography.scoreSmall)
                }
            }
            game.nextPlayer?.let {
                Text(
                    stringResource(Res.string.home_ongoing_turn, it),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            BigActionButton(
                text = stringResource(Res.string.home_resume),
                onClick = { onResume(game.id) },
                kind = BigActionKind.Validate,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** « Première fois ? » : la partie guidée (4 bulles) se lance depuis l'accueil ; « Non merci » la range. */
@Composable
private fun GuideCard(onStart: () -> Unit, onSkip: () -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(Res.string.home_guide_title), style = MaterialTheme.typography.titleLarge)
            Text(
                stringResource(Res.string.home_guide_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            BigActionButton(
                text = stringResource(Res.string.home_guide_start),
                onClick = onStart,
                kind = BigActionKind.Validate,
                modifier = Modifier.fillMaxWidth(),
            )
            TextButton(
                onClick = onSkip,
                modifier = Modifier.align(Alignment.CenterHorizontally).heightIn(min = MBDimens.MinTouch),
            ) { Text(stringResource(Res.string.home_guide_skip)) }
        }
    }
}

@Composable
private fun NoGameCard() {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(Res.string.home_no_game), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(Res.string.home_no_game_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private val HOME_LOGOTYPE_SIZE = 22.sp
