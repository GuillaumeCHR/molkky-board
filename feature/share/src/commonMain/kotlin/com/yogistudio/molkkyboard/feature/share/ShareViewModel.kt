package com.yogistudio.molkkyboard.feature.share

import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.yogistudio.molkkyboard.core.data.GameRepository
import com.yogistudio.molkkyboard.core.data.GameSnapshot
import com.yogistudio.molkkyboard.core.data.PlayerRepository
import com.yogistudio.molkkyboard.core.data.StatsRepository
import com.yogistudio.molkkyboard.core.data.toStatsGame
import com.yogistudio.molkkyboard.core.model.withoutUnsafeChars
import com.yogistudio.molkkyboard.core.stats.Moment
import com.yogistudio.molkkyboard.core.stats.isNewRecord
import com.yogistudio.molkkyboard.core.stats.moments
import com.yogistudio.molkkyboard.core.stats.summarize
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metrox.viewmodel.ViewModelAssistedFactory
import dev.zacsweers.metrox.viewmodel.ViewModelAssistedFactoryKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

/** Type de moment, pour n'en proposer qu'un de chaque sorte (le strike et le « 12 » seul restent distincts). */
private val Moment.kind: String get() =
    if (this is Moment.Twelve) {
        "twelve-$strike"
    } else {
        this::class
            .simpleName
            .orEmpty()
    }

/** Réglages de la vignette choisis par l'auteur. */
data class ShareChoices(
    val momentIndex: Int = 0,
    val template: ShareTemplate? = null,
    val format: ShareFormat = ShareFormat.STORY,
    val text: String? = null,
)

data class ShareUiState(
    val loading: Boolean = true,
    val snapshot: GameSnapshot? = null,
    val moments: List<Moment> = emptyList(),
    val choices: ShareChoices = ShareChoices(),
    val avatars: Map<String, String> = emptyMap(),
    /** Photo du moment, en mémoire seulement (jamais enregistrée). */
    val photo: ImageBitmap? = null,
) {
    val moment: Moment? get() = moments.getOrNull(choices.momentIndex)
    val victory: Moment.Victory? get() = moments.filterIsInstance<Moment.Victory>().firstOrNull()

    /** Modèle affiché : celui choisi, sinon celui qui convient au moment. */
    val template: ShareTemplate get() = choices.template ?: moment?.defaultTemplate() ?: ShareTemplate.PODIUM
}

/**
 * Partage d'une partie : moments détectés depuis le journal (le plus fort en premier), modèle, format. Le partage
 * est toujours proposé, jamais imposé.
 */
class ShareViewModel
    @AssistedInject
    constructor(
        @Assisted savedStateHandle: SavedStateHandle,
        games: GameRepository,
        stats: StatsRepository,
        players: PlayerRepository,
    ) : ViewModel() {
        private val gameId: String = checkNotNull(savedStateHandle[GAME_ID])
        private val choices = MutableStateFlow(ShareChoices())
        private val photo = MutableStateFlow<ImageBitmap?>(null)

        val state: StateFlow<ShareUiState> =
            combine(
                games.observe(gameId).filterNotNull(),
                stats.summaries,
                choices,
                players.profiles.map { list -> list.mapNotNull { p -> p.avatar?.let { p.id to it } }.toMap() },
                photo,
            ) { snapshot, history, chosen, avatars, picture ->
                val game = snapshot.toStatsGame()
                val index = snapshot.currentSet.index
                val added = summarize(game).firstOrNull { it.setIndex == index }
                val previous = history.filterNot { it.gameId == gameId }
                val record = added != null && isNewRecord(previous, added)
                // Un seul moment par type (quatre « 12 » d'une partie parfaite ne font qu'une vignette).
                val distinct = moments(game, index, record).distinctBy { it.kind }
                ShareUiState(false, snapshot, distinct, chosen, avatars, picture)
            }.flowOn(Dispatchers.Default)
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), ShareUiState())

        fun selectMoment(index: Int) = choices.update { it.copy(momentIndex = index, template = null, text = null) }

        fun selectTemplate(template: ShareTemplate) = choices.update { it.copy(template = template) }

        fun selectFormat(format: ShareFormat) = choices.update { it.copy(format = format) }

        /** Photo du moment choisie : le modèle « Photo » s'affiche aussitôt. */
        fun setPhoto(picture: ImageBitmap) {
            photo.value = picture
            choices.update { it.copy(template = ShareTemplate.PHOTO) }
        }

        fun removePhoto() {
            photo.value = null
            choices.update { it.copy(template = null) }
        }

        fun editText(text: String) =
            choices.update {
                it.copy(text = text.withoutUnsafeChars(keepNewlines = true).take(MAX_TEXT))
            }

        /** Fabrique pour Metro : le `SavedStateHandle` (arguments de navigation) vient de l'écran qui l'ouvre. */
        @AssistedFactory
        @ViewModelAssistedFactoryKey(ShareViewModel::class)
        @ContributesIntoMap(AppScope::class)
        interface Factory : ViewModelAssistedFactory {
            override fun create(extras: CreationExtras): ShareViewModel = create(extras.createSavedStateHandle())

            fun create(
                @Assisted savedStateHandle: SavedStateHandle,
            ): ShareViewModel
        }

        companion object {
            const val GAME_ID = "gameId"
            private const val STOP_TIMEOUT_MS = 5_000L
            private const val MAX_TEXT = 280
        }
    }
