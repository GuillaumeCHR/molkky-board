package com.yogistudio.molkkyboard.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.yogistudio.molkkyboard.core.model.GameConfig
import com.yogistudio.molkkyboard.core.model.InputMode
import com.yogistudio.molkkyboard.core.model.ThemeMode
import com.yogistudio.molkkyboard.core.model.UserSettings
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/** Réglages persistés dans DataStore (Preferences) : un accesseur par réglage. */
@Suppress("TooManyFunctions")
@SingleIn(AppScope::class)
class SettingsDataSource
    @Inject
    constructor(
        private val dataStore: DataStore<Preferences>,
    ) {
        val settings: Flow<UserSettings> = dataStore.data.map { it.toSettings() }

        suspend fun setInputMode(mode: InputMode) = dataStore.edit { it[Keys.INPUT_MODE] = mode.name }

        suspend fun setSunlight(enabled: Boolean) = dataStore.edit { it[Keys.SUNLIGHT] = enabled }

        suspend fun setThemeMode(mode: ThemeMode) = dataStore.edit { it[Keys.THEME_MODE] = mode.name }

        suspend fun setVoiceAnnouncements(enabled: Boolean) = dataStore.edit { it[Keys.VOICE] = enabled }

        suspend fun setVoiceRate(rate: Float) = dataStore.edit { it[Keys.VOICE_RATE] = rate }

        suspend fun setVoiceVolume(volume: Float) = dataStore.edit { it[Keys.VOICE_VOLUME] = volume }

        suspend fun setOngoingNotification(enabled: Boolean) =
            dataStore.edit {
                it[Keys.ONGOING_NOTIFICATION] = enabled
            }

        suspend fun setNotificationPrompted() = dataStore.edit { it[Keys.NOTIFICATION_PROMPTED] = true }

        suspend fun setSounds(enabled: Boolean) = dataStore.edit { it[Keys.SOUNDS] = enabled }

        suspend fun setOnboardingDone(done: Boolean) = dataStore.edit { it[Keys.ONBOARDING_DONE] = done }

        suspend fun setReadyCard(enabled: Boolean) = dataStore.edit { it[Keys.READY_CARD] = enabled }

        suspend fun recordGameStarted() = dataStore.edit { it[Keys.GAMES_STARTED] = (it[Keys.GAMES_STARTED] ?: 0) + 1 }

        /** Les surcharges par équipe dépendent d'une partie : elles ne font pas partie des valeurs par défaut. */
        suspend fun setPlayfulRules(config: GameConfig) =
            dataStore.edit { it[Keys.PLAYFUL_RULES] = json.encodeToString(config.copy(teamOverrides = emptyMap())) }

        /** Compte un lancement de l'application et renvoie les réglages à jour. */
        suspend fun recordLaunch(): UserSettings =
            dataStore.edit { it[Keys.LAUNCH_COUNT] = (it[Keys.LAUNCH_COUNT] ?: 0) + 1 }.toSettings()

        // Une valeur par défaut par réglage : la complexité vient seulement des « ?: ».
        @Suppress("CyclomaticComplexMethod")
        private fun Preferences.toSettings() =
            UserSettings(
                inputMode = decodeInputMode(this[Keys.INPUT_MODE]),
                sunlight = this[Keys.SUNLIGHT] ?: false,
                themeMode = ThemeMode.entries.firstOrNull { it.name == this[Keys.THEME_MODE] } ?: ThemeMode.SYSTEM,
                voiceAnnouncements = this[Keys.VOICE] ?: false,
                voiceRate = this[Keys.VOICE_RATE] ?: 1f,
                voiceVolume = this[Keys.VOICE_VOLUME] ?: 1f,
                ongoingNotification = this[Keys.ONGOING_NOTIFICATION] ?: true,
                notificationPrompted = this[Keys.NOTIFICATION_PROMPTED] ?: false,
                sounds = this[Keys.SOUNDS] ?: false,
                launchCount = this[Keys.LAUNCH_COUNT] ?: 0,
                onboardingDone = this[Keys.ONBOARDING_DONE] ?: false,
                readyCard = this[Keys.READY_CARD],
                gamesStarted = this[Keys.GAMES_STARTED] ?: 0,
                playfulRules = this[Keys.PLAYFUL_RULES]?.let(::decodeRules) ?: GameConfig.Playful,
            )

        private fun decodeInputMode(name: String?): InputMode =
            InputMode.entries.firstOrNull { it.name == name } ?: InputMode.PINS

        /** Une valeur illisible (version future, fichier abîmé) redonne les exceptions par défaut. */
        private fun decodeRules(encoded: String): GameConfig? =
            try {
                json.decodeFromString<GameConfig>(encoded)
            } catch (_: SerializationException) {
                null
            } catch (_: IllegalArgumentException) {
                null
            }

        private val json = Json { ignoreUnknownKeys = true }

        private object Keys {
            val INPUT_MODE = stringPreferencesKey("input_mode")
            val SUNLIGHT = booleanPreferencesKey("sunlight")
            val THEME_MODE = stringPreferencesKey("theme_mode")
            val VOICE = booleanPreferencesKey("voice_announcements")
            val VOICE_RATE = floatPreferencesKey("voice_rate")
            val VOICE_VOLUME = floatPreferencesKey("voice_volume")
            val ONGOING_NOTIFICATION = booleanPreferencesKey("ongoing_notification")
            val NOTIFICATION_PROMPTED = booleanPreferencesKey("notification_prompted")
            val SOUNDS = booleanPreferencesKey("sounds")
            val LAUNCH_COUNT = intPreferencesKey("launch_count")
            val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
            val PLAYFUL_RULES = stringPreferencesKey("playful_rules")
            val READY_CARD = booleanPreferencesKey("ready_card")
            val GAMES_STARTED = intPreferencesKey("games_started")
        }
    }
