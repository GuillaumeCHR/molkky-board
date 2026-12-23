package com.yogistudio.molkkyboard.feature.stats

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yogistudio.molkkyboard.core.designsystem.component.MBTopBar
import com.yogistudio.molkkyboard.core.designsystem.format.DateStyle
import com.yogistudio.molkkyboard.core.designsystem.format.formatDate
import com.yogistudio.molkkyboard.core.designsystem.icon.MBIcons
import com.yogistudio.molkkyboard.core.designsystem.theme.MBDimens
import com.yogistudio.molkkyboard.core.designsystem.theme.MolkkyBoardTheme
import com.yogistudio.molkkyboard.core.stats.HallTab
import com.yogistudio.molkkyboard.core.stats.SecondaryRecord
import com.yogistudio.molkkyboard.core.stats.SecondaryRecordKind
import com.yogistudio.molkkyboard.feature.stats.resources.Res
import com.yogistudio.molkkyboard.feature.stats.resources.hall_empty_players
import com.yogistudio.molkkyboard.feature.stats.resources.hall_empty_teams
import com.yogistudio.molkkyboard.feature.stats.resources.hall_fastest
import com.yogistudio.molkkyboard.feature.stats.resources.hall_fastest_line
import com.yogistudio.molkkyboard.feature.stats.resources.hall_fastest_note
import com.yogistudio.molkkyboard.feature.stats.resources.hall_open
import com.yogistudio.molkkyboard.feature.stats.resources.hall_perfect
import com.yogistudio.molkkyboard.feature.stats.resources.hall_period_all
import com.yogistudio.molkkyboard.feature.stats.resources.hall_period_month
import com.yogistudio.molkkyboard.feature.stats.resources.hall_period_year
import com.yogistudio.molkkyboard.feature.stats.resources.hall_played_count
import com.yogistudio.molkkyboard.feature.stats.resources.hall_secondary
import com.yogistudio.molkkyboard.feature.stats.resources.hall_secondary_comeback
import com.yogistudio.molkkyboard.feature.stats.resources.hall_secondary_resets
import com.yogistudio.molkkyboard.feature.stats.resources.hall_secondary_streak
import com.yogistudio.molkkyboard.feature.stats.resources.hall_secondary_twelves
import com.yogistudio.molkkyboard.feature.stats.resources.hall_size
import com.yogistudio.molkkyboard.feature.stats.resources.hall_size_all
import com.yogistudio.molkkyboard.feature.stats.resources.hall_stats
import com.yogistudio.molkkyboard.feature.stats.resources.hall_tab_players
import com.yogistudio.molkkyboard.feature.stats.resources.hall_tab_teams
import com.yogistudio.molkkyboard.feature.stats.resources.hall_team_size
import com.yogistudio.molkkyboard.feature.stats.resources.hall_title
import com.yogistudio.molkkyboard.feature.stats.resources.hall_wins
import com.yogistudio.molkkyboard.feature.stats.resources.hall_wins_count
import com.yogistudio.molkkyboard.feature.stats.resources.hall_wins_line
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

@Composable
fun HallOfFameScreen(
    onOpenGame: (String) -> Unit,
    onOpenStats: () -> Unit,
    viewModel: HallOfFameViewModel = metroViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    HallOfFameContent(
        state = state,
        onTab = viewModel::selectTab,
        onPeriod = viewModel::selectPeriod,
        onTeamSize = viewModel::selectTeamSize,
        onOpenGame = onOpenGame,
        onOpenStats = onOpenStats,
    )
}

/** Onglets Joueurs / Équipes, filtres de période et de taille, puis les deux classements. */
@Composable
fun HallOfFameContent(
    state: HallUiState,
    onTab: (HallTab) -> Unit = {},
    onPeriod: (Period) -> Unit = {},
    onTeamSize: (Int?) -> Unit = {},
    onOpenGame: (String) -> Unit = {},
    onOpenStats: () -> Unit = {},
) {
    val filters = state.filters
    Column(Modifier.fillMaxSize()) {
        MBTopBar(stringResource(Res.string.hall_title)) {
            IconButton(onClick = onOpenStats, modifier = Modifier.heightIn(min = MBDimens.MinTouch)) {
                Icon(MBIcons.Chart, contentDescription = stringResource(Res.string.hall_stats))
            }
        }
        PrimaryTabRow(selectedTabIndex = filters.tab.ordinal, containerColor = MaterialTheme.colorScheme.background) {
            Tab(filters.tab == HallTab.PLAYERS, {
                onTab(HallTab.PLAYERS)
            }, text = { Text(stringResource(Res.string.hall_tab_players)) })
            Tab(
                filters.tab == HallTab.TEAMS,
                { onTab(HallTab.TEAMS) },
                text = { Text(stringResource(Res.string.hall_tab_teams)) },
            )
        }
        LazyColumn(
            contentPadding = PaddingValues(MBDimens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(MBDimens.SmallGap),
        ) {
            item {
                ChipRow {
                    Period.entries.forEach { period ->
                        FilterChip(
                            filters.period == period,
                            { onPeriod(period) },
                            label = { Text(stringResource(period.label())) },
                        )
                    }
                }
            }
            if (filters.tab == HallTab.TEAMS && state.teamSizes.size > 1) {
                item {
                    ChipRow {
                        FilterChip(
                            filters.teamSize == null,
                            { onTeamSize(null) },
                            label = { Text(stringResource(Res.string.hall_size_all)) },
                        )
                        state.teamSizes.forEach { size ->
                            FilterChip(
                                filters.teamSize == size,
                                { onTeamSize(size) },
                                label = { Text(stringResource(Res.string.hall_size, size)) },
                            )
                        }
                    }
                }
            }
            if (!state.loading && state.wins.isEmpty()) {
                item {
                    Text(
                        stringResource(
                            if (filters.tab ==
                                HallTab.PLAYERS
                            ) {
                                Res.string.hall_empty_players
                            } else {
                                Res.string.hall_empty_teams
                            },
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp),
                    )
                }
            }
            if (state.wins.isNotEmpty()) item { SectionTitle(stringResource(Res.string.hall_wins)) }
            itemsIndexed(state.wins, key = { _, entry -> "w" + entry.memberKey }) { index, entry ->
                val teamSize = entry.size.takeIf { filters.tab == HallTab.TEAMS }
                RecordRow(
                    rank = index + 1,
                    name = entry.name,
                    teamSize = teamSize,
                    detail =
                        stringResource(
                            Res.string.hall_wins_line,
                            pluralStringResource(Res.plurals.hall_wins_count, entry.wins, entry.wins),
                            pluralStringResource(Res.plurals.hall_played_count, entry.played, entry.played),
                            (entry.rate * PERCENT).roundToInt(),
                        ),
                    onOpen = entry.lastWinGameId?.let { id -> { onOpenGame(id) } },
                )
            }
            if (state.fastest.isNotEmpty()) {
                item { SectionTitle(stringResource(Res.string.hall_fastest)) }
                item {
                    Text(
                        stringResource(Res.string.hall_fastest_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            itemsIndexed(state.fastest, key = { _, entry -> "f" + entry.memberKey }) { index, entry ->
                RecordRow(
                    rank = index + 1,
                    name = entry.name,
                    teamSize = entry.size.takeIf { filters.tab == HallTab.TEAMS },
                    detail = stringResource(Res.string.hall_fastest_line, entry.throws, formatDate(entry.playedAt)),
                    badge = if (entry.perfect) stringResource(Res.string.hall_perfect) else null,
                    onOpen = { onOpenGame(entry.gameId) },
                )
            }
            if (state.secondary.isNotEmpty()) item { SectionTitle(stringResource(Res.string.hall_secondary)) }
            itemsIndexed(state.secondary, key = { _, record -> "s" + record.kind }) { _, record ->
                SecondaryRow(record, onOpen = { onOpenGame(record.gameId) })
            }
        }
    }
}

/** Un record secondaire : son intitulé, le détenteur et la valeur ; un tap ouvre la partie. */
@Composable
private fun SecondaryRow(record: SecondaryRecord, onOpen: () -> Unit) {
    val (emoji, label) =
        when (record.kind) {
            SecondaryRecordKind.MOST_TWELVES -> {
                "🎯" to stringResource(Res.string.hall_secondary_twelves, record.value)
            }

            SecondaryRecordKind.LONGEST_STREAK -> {
                "🔥" to stringResource(Res.string.hall_secondary_streak, record.value)
            }

            SecondaryRecordKind.MOST_RESETS -> {
                "😅" to stringResource(Res.string.hall_secondary_resets, record.value)
            }

            SecondaryRecordKind.BIGGEST_COMEBACK -> {
                "🚀" to
                    stringResource(Res.string.hall_secondary_comeback, record.value)
            }
        }
    val openLabel = stringResource(Res.string.hall_open)
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().clickable(onClickLabel = openLabel, onClick = onOpen),
    ) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 12.dp).heightIn(min = 40.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(emoji, style = MaterialTheme.typography.titleLarge)
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.titleMedium)
                Text("${record.holder} · ${formatDate(record.playedAt)}", style = MaterialTheme.typography.bodyMedium)
            }
            Icon(MBIcons.ChevronRight, contentDescription = null)
        }
    }
}

private const val PERCENT = 100

@Composable
private fun ChipRow(content: @Composable () -> Unit) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) { content() }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(top = 12.dp).semantics { heading() },
    )
}

@Composable
private fun formatDate(at: Long): String =
    formatDate(at, DateStyle.SHORT)

/** Une ligne de classement : rang, nom, détail ; un tap ouvre le déroulé de la partie du record. */
@Composable
private fun RecordRow(
    rank: Int,
    name: String,
    teamSize: Int?,
    detail: String,
    badge: String? = null,
    onOpen: (() -> Unit)?,
) {
    val first = rank == 1
    val openLabel = stringResource(Res.string.hall_open)
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (first) MolkkyBoardTheme.colors.saffron else MaterialTheme.colorScheme.surface,
        contentColor = if (first) MolkkyBoardTheme.colors.onSaffron else MaterialTheme.colorScheme.onSurface,
        modifier =
            Modifier
                .fillMaxWidth()
                .then(if (onOpen != null) Modifier.clickable(onClickLabel = openLabel, onClick = onOpen) else Modifier),
    ) {
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 12.dp).heightIn(min = 40.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                rank.toString(),
                style = MolkkyBoardTheme.typography.scoreSmall,
                modifier = Modifier.widthIn(min = 28.dp),
            )
            Column(Modifier.weight(1f)) {
                Text(
                    name + (teamSize?.let { " · " + stringResource(Res.string.hall_team_size, it) } ?: ""),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(detail, style = MaterialTheme.typography.bodyMedium)
                if (badge != null) Text("✨ $badge", style = MaterialTheme.typography.labelLarge)
            }
            if (onOpen != null) Icon(MBIcons.ChevronRight, contentDescription = null)
        }
    }
}

private fun Period.label(): StringResource =
    when (this) {
        Period.ALL -> Res.string.hall_period_all
        Period.YEAR -> Res.string.hall_period_year
        Period.MONTH -> Res.string.hall_period_month
    }
