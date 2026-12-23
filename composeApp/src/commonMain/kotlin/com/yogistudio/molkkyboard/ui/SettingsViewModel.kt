package com.yogistudio.molkkyboard.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yogistudio.molkkyboard.core.data.BackupRepository
import com.yogistudio.molkkyboard.core.data.RestoreError
import com.yogistudio.molkkyboard.core.data.RestoreException
import com.yogistudio.molkkyboard.core.data.RestoreReport
import com.yogistudio.molkkyboard.core.data.SettingsRepository
import com.yogistudio.molkkyboard.core.model.InputMode
import com.yogistudio.molkkyboard.core.model.ThemeMode
import com.yogistudio.molkkyboard.core.model.UserSettings
import com.yogistudio.molkkyboard.platform.BackupDocuments
import com.yogistudio.molkkyboard.platform.DocumentAccessException
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Résultat de la dernière opération sur les données, affiché sous la section « Données ». */
sealed interface DataMessage {
    data object BackupDone : DataMessage

    data object BackupFailed : DataMessage

    data class Restored(
        val report: RestoreReport,
    ) : DataMessage

    data class RestoreFailed(
        val error: RestoreError,
    ) : DataMessage

    data object Deleted : DataMessage
}

data class DataState(
    val busy: Boolean = false,
    val message: DataMessage? = null,
)

@ContributesIntoMap(AppScope::class)
@ViewModelKey
class SettingsViewModel
    @Inject
    constructor(
        private val repository: SettingsRepository,
        private val backup: BackupRepository,
        private val documents: BackupDocuments,
    ) : ViewModel() {
        val settings: StateFlow<UserSettings> =
            repository.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UserSettings())

        private val mutableData = MutableStateFlow(DataState())
        val data: StateFlow<DataState> = mutableData.asStateFlow()

        fun setSunlight(enabled: Boolean) = launch { repository.setSunlight(enabled) }

        /** Un des trois thèmes : quitte « Plein soleil » s'il était choisi. */
        fun chooseTheme(mode: ThemeMode) =
            launch {
                repository.setSunlight(false)
                repository.setThemeMode(mode)
            }

        fun setInputMode(mode: InputMode) = launch { repository.setInputMode(mode) }

        fun setVoiceAnnouncements(enabled: Boolean) = launch { repository.setVoiceAnnouncements(enabled) }

        fun setVoiceRate(rate: Float) = launch { repository.setVoiceRate(rate) }

        fun setVoiceVolume(volume: Float) = launch { repository.setVoiceVolume(volume) }

        fun setOngoingNotification(enabled: Boolean) = launch { repository.setOngoingNotification(enabled) }

        /** « Revoir la prise en main » : les bulles d'aide reviennent à la prochaine partie. */
        fun replayGuide() = launch { repository.setOnboardingDone(false) }

        fun setReadyCard(enabled: Boolean) = launch { repository.setReadyCard(enabled) }

        fun setSounds(enabled: Boolean) = launch { repository.setSounds(enabled) }

        /** Écrit la sauvegarde dans le fichier choisi par l'utilisateur (sélecteur de documents de la plateforme). */
        fun backupTo(uri: String) =
            dataOperation {
                try {
                    documents.exportTo(uri)
                    DataMessage.BackupDone
                } catch (_: DocumentAccessException) {
                    DataMessage.BackupFailed
                }
            }

        fun restoreFrom(uri: String) =
            dataOperation {
                try {
                    DataMessage.Restored(documents.restoreFrom(uri))
                } catch (e: RestoreException) {
                    DataMessage.RestoreFailed(e.error)
                }
            }

        fun deleteAll() =
            dataOperation {
                backup.deleteAll()
                DataMessage.Deleted
            }

        private fun dataOperation(block: suspend () -> DataMessage) {
            if (mutableData.value.busy) return
            mutableData.update { DataState(busy = true) }
            viewModelScope.launch {
                val message = block()
                mutableData.update { DataState(message = message) }
            }
        }

        private fun launch(block: suspend () -> Unit) {
            viewModelScope.launch { block() }
        }

        private companion object {
            const val STOP_TIMEOUT_MS = 5_000L
        }
    }
