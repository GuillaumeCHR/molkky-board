package com.yogistudio.molkkyboard.feature.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yogistudio.molkkyboard.core.data.StatsRepository
import com.yogistudio.molkkyboard.core.stats.FastestEntry
import com.yogistudio.molkkyboard.core.stats.HallTab
import com.yogistudio.molkkyboard.core.stats.RankingFilter
import com.yogistudio.molkkyboard.core.stats.SecondaryRecord
import com.yogistudio.molkkyboard.core.stats.SetSummary
import com.yogistudio.molkkyboard.core.stats.WinsEntry
import com.yogistudio.molkkyboard.core.stats.fastestRanking
import com.yogistudio.molkkyboard.core.stats.secondaryRecords
import com.yogistudio.molkkyboard.core.stats.winsRanking
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

enum class Period { ALL, YEAR, MONTH }

data class HallFilters(
    val tab: HallTab = HallTab.PLAYERS,
    val period: Period = Period.ALL,
    /** Onglet Équipes : taille d'équipe, `null` pour toutes. */
    val teamSize: Int? = null,
)

data class HallUiState(
    val loading: Boolean = true,
    val filters: HallFilters = HallFilters(),
    val wins: List<WinsEntry> = emptyList(),
    val fastest: List<FastestEntry> = emptyList(),
    /** Tailles d'équipe présentes dans l'historique (filtre de l'onglet Équipes). */
    val teamSizes: List<Int> = emptyList(),
    /** Records secondaires (plus de « 12 », plus longue série, retours à 25, remontée), sur la période choisie. */
    val secondary: List<SecondaryRecord> = emptyList(),
)

/** Hall of Fame local : classements recalculés depuis les journaux à chaque changement de filtre ou de partie. */
@ContributesIntoMap(AppScope::class)
@ViewModelKey
class HallOfFameViewModel
    @Inject
    constructor(
        stats: StatsRepository,
    ) : ViewModel() {
        private val filters = MutableStateFlow(HallFilters())

        val state: StateFlow<HallUiState> =
            combine(
                stats.summaries,
                filters,
            ) { summaries, current -> hallState(summaries, current, Clock.System.now().toEpochMilliseconds()) }
                .flowOn(Dispatchers.Default)
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), HallUiState())

        fun selectTab(tab: HallTab) = filters.update { it.copy(tab = tab, teamSize = null) }

        fun selectPeriod(period: Period) = filters.update { it.copy(period = period) }

        fun selectTeamSize(size: Int?) = filters.update { it.copy(teamSize = size) }

        private companion object {
            const val STOP_TIMEOUT_MS = 5_000L
        }
    }

internal fun hallState(
    summaries: List<SetSummary>,
    filters: HallFilters,
    now: Long,
    zone: TimeZone = TimeZone.currentSystemDefault(),
): HallUiState {
    val since = filters.period.since(now, zone)
    val filter = RankingFilter(filters.tab, since = since, teamSize = filters.teamSize)
    return HallUiState(
        loading = false,
        filters = filters,
        wins = winsRanking(summaries, filter),
        fastest = fastestRanking(summaries, filter),
        teamSizes =
            summaries
                .filter { !it.solo }
                .flatMap { s -> s.teams.map { it.players.size } }
                .distinct()
                .sorted(),
        secondary = secondaryRecords(summaries.filter { since == null || it.playedAt >= since }),
    )
}

/** Début de la période dans le fuseau local (1er janvier ou 1er du mois, à minuit). */
internal fun Period.since(now: Long, zone: TimeZone): Long? {
    val today = Instant.fromEpochMilliseconds(now).toLocalDateTime(zone).date
    val start =
        when (this) {
            Period.ALL -> return null
            Period.YEAR -> LocalDate(today.year, 1, 1)
            Period.MONTH -> LocalDate(today.year, today.month, 1)
        }
    return start.atStartOfDayIn(zone).toEpochMilliseconds()
}
