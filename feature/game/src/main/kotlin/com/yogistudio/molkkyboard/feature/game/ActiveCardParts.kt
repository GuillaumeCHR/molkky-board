package com.yogistudio.molkkyboard.feature.game

import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.yogistudio.molkkyboard.core.designsystem.component.FitRollingNumber
import com.yogistudio.molkkyboard.core.designsystem.component.MissIndicator
import com.yogistudio.molkkyboard.core.designsystem.component.ScoreRing
import com.yogistudio.molkkyboard.core.designsystem.theme.MolkkyBoardTheme

// Morceaux de la carte du joueur actif qui dépendent du mode de jeu.

/** Jauge du joueur actif : son score sur l'objectif, ou sa quille en Killer. */
@Composable
internal fun ActiveGauge(team: TeamUi, target: Int) {
    val mark = team.killer
    if (mark != null) {
        KillerPin(team, mark)
        return
    }
    val colors = MolkkyBoardTheme.colors.teams
    ScoreRing(
        team.score,
        colors[team.colorIndex % colors.size].fill,
        target = target,
        size = 150.dp,
        strokeWidth = 13.dp,
    ) {
        FitRollingNumber(team.score, MolkkyBoardTheme.typography.scoreHero)
    }
}

/** Sous le nom du joueur actif : ses ratés, ou « Lancer 2 sur 3 » en duel mölkkout. */
@Composable
internal fun ActiveProgress(state: GameUiState, team: TeamUi) {
    val duel = state.duel
    if (duel != null) {
        Text(
            duelThrowText(duel),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
        )
    } else {
        MissIndicator(
            team.misses.coerceAtMost(state.missLimit),
            limit = state.missLimit,
            warning = state.missWarning,
        )
    }
}
