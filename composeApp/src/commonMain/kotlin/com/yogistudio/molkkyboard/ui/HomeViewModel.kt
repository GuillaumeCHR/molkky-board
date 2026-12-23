package com.yogistudio.molkkyboard.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yogistudio.molkkyboard.core.data.GameRepository
import com.yogistudio.molkkyboard.core.data.SettingsRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Partie en cours à reprendre : scores et joueur dont c'est le tour. */
data class OngoingGame(
    val id: String,
    val scores: List<Pair<String, Int>>,
    val nextPlayer: String?,
)

@ContributesIntoMap(AppScope::class)
@ViewModelKey
class HomeViewModel
    @Inject
    constructor(
        games: GameRepository,
        private val settings: SettingsRepository,
    ) : ViewModel() {
        /** Prise en main pas encore faite ni passée : l'accueil propose la partie guidée. */
        val firstTime: StateFlow<Boolean> =
            settings.settings
                .map { !it.onboardingDone }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), false)

        /** « Non merci » : comme « Passer le guide » ; on la retrouve dans Réglages › « Revoir la prise en main ». */
        fun skipGuide() {
            viewModelScope.launch { settings.setOnboardingDone(true) }
        }

        @OptIn(ExperimentalCoroutinesApi::class)
        val ongoing: StateFlow<OngoingGame?> =
            games
                .observeOngoingGameId()
                .flatMapLatest { id ->
                    if (id == null) {
                        flowOf(null)
                    } else {
                        games.observe(id).map { snapshot ->
                            snapshot?.let { game ->
                                val state = game.currentSet.replay.state
                                OngoingGame(
                                    id = game.id,
                                    scores = state.teams.map { (game.team(it.id)?.name ?: it.id.value) to it.score },
                                    nextPlayer = state.currentPlayer?.let(game::playerName),
                                )
                            }
                        }
                    }
                }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

        private companion object {
            const val STOP_TIMEOUT_MS = 5_000L
        }
    }
