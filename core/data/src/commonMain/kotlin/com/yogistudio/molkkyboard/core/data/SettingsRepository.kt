package com.yogistudio.molkkyboard.core.data

import com.yogistudio.molkkyboard.core.datastore.SettingsDataSource
import com.yogistudio.molkkyboard.core.model.GameConfig
import com.yogistudio.molkkyboard.core.model.InputMode
import com.yogistudio.molkkyboard.core.model.ThemeMode
import com.yogistudio.molkkyboard.core.model.UserSettings
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<UserSettings>

    suspend fun setInputMode(mode: InputMode)

    suspend fun setSunlight(enabled: Boolean)

    suspend fun setThemeMode(mode: ThemeMode)

    suspend fun setVoiceAnnouncements(enabled: Boolean)

    suspend fun setSounds(enabled: Boolean)

    suspend fun setVoiceRate(rate: Float)

    suspend fun setVoiceVolume(volume: Float)

    suspend fun setOngoingNotification(enabled: Boolean)

    suspend fun setNotificationPrompted()

    suspend fun setOnboardingDone(done: Boolean)

    suspend fun setPlayfulRules(config: GameConfig)

    suspend fun setReadyCard(enabled: Boolean)

    suspend fun recordGameStarted()

    suspend fun recordLaunch(): UserSettings
}

@SingleIn(AppScope::class)
class DataStoreSettingsRepository
    @Inject
    constructor(
        private val source: SettingsDataSource,
    ) : SettingsRepository {
        override val settings: Flow<UserSettings> = source.settings

        override suspend fun setInputMode(mode: InputMode) {
            source.setInputMode(mode)
        }

        override suspend fun setSunlight(enabled: Boolean) {
            source.setSunlight(enabled)
        }

        override suspend fun setThemeMode(mode: ThemeMode) {
            source.setThemeMode(mode)
        }

        override suspend fun setVoiceAnnouncements(enabled: Boolean) {
            source.setVoiceAnnouncements(enabled)
        }

        override suspend fun setSounds(enabled: Boolean) {
            source.setSounds(enabled)
        }

        override suspend fun setVoiceRate(rate: Float) {
            source.setVoiceRate(rate)
        }

        override suspend fun setVoiceVolume(volume: Float) {
            source.setVoiceVolume(volume)
        }

        override suspend fun setOngoingNotification(enabled: Boolean) {
            source.setOngoingNotification(enabled)
        }

        override suspend fun setNotificationPrompted() {
            source.setNotificationPrompted()
        }

        override suspend fun setOnboardingDone(done: Boolean) {
            source.setOnboardingDone(done)
        }

        override suspend fun setPlayfulRules(config: GameConfig) {
            source.setPlayfulRules(config)
        }

        override suspend fun setReadyCard(enabled: Boolean) {
            source.setReadyCard(enabled)
        }

        override suspend fun recordGameStarted() {
            source.recordGameStarted()
        }

        override suspend fun recordLaunch(): UserSettings = source.recordLaunch()
    }
