package com.yogistudio.molkkyboard.core.datastore

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import app.cash.turbine.test
import com.yogistudio.molkkyboard.core.model.GameConfig
import com.yogistudio.molkkyboard.core.model.InputMode
import com.yogistudio.molkkyboard.core.model.TeamId
import com.yogistudio.molkkyboard.core.model.TeamOverride
import com.yogistudio.molkkyboard.core.model.ThemeMode
import com.yogistudio.molkkyboard.core.model.UserSettings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsDataSourceTest {
    private val folder: File = createTempDirectory("settings").toFile()

    @AfterTest
    fun cleanUp() {
        folder.deleteRecursively()
    }

    private fun TestScope.source() =
        SettingsDataSource(
            PreferenceDataStoreFactory.create(scope = backgroundScope) { File(folder, "settings.preferences_pb") },
        )

    @Test
    fun `valeurs par defaut`() =
        runTest(UnconfinedTestDispatcher()) {
            assertEquals(UserSettings(), source().settings.first())
        }

    @Test
    fun `chaque reglage est persiste`() =
        runTest(UnconfinedTestDispatcher()) {
            val source = source()
            source.settings.test {
                assertEquals(UserSettings(), awaitItem())
                source.setInputMode(InputMode.QUICK)
                assertEquals(InputMode.QUICK, awaitItem().inputMode)
                source.setSunlight(true)
                assertTrue(awaitItem().sunlight)
                source.setThemeMode(ThemeMode.DARK)
                assertEquals(ThemeMode.DARK, awaitItem().themeMode)
                source.setVoiceAnnouncements(true)
                assertTrue(awaitItem().voiceAnnouncements)
                source.setSounds(true)
                assertTrue(awaitItem().sounds)
                source.setOnboardingDone(true)
                assertTrue(awaitItem().onboardingDone)
            }
        }

    @Test
    fun `theme inconnu ramene au theme du telephone`() =
        runTest(UnconfinedTestDispatcher()) {
            val store =
                PreferenceDataStoreFactory.create(
                    scope = backgroundScope,
                ) { File(folder, "t.preferences_pb") }
            store.edit { it[stringPreferencesKey("theme_mode")] = "SEPIA" }
            assertEquals(ThemeMode.SYSTEM, SettingsDataSource(store).settings.first().themeMode)
        }

    @Test
    fun `regles du mode Ludique persistees sans surcharge par equipe`() =
        runTest(UnconfinedTestDispatcher()) {
            val source = source()
            val rules =
                GameConfig.Playful.copy(
                    targetScore = 40,
                    teamOverrides = mapOf(TeamId("A") to TeamOverride(startScore = 10)),
                )
            source.setPlayfulRules(rules)
            assertEquals(rules.copy(teamOverrides = emptyMap()), source.settings.first().playfulRules)
        }

    @Test
    fun `regles du mode Ludique illisibles remplacees par les valeurs par defaut`() =
        runTest(UnconfinedTestDispatcher()) {
            val store =
                PreferenceDataStoreFactory.create(
                    scope = backgroundScope,
                ) { File(folder, "bad.preferences_pb") }
            store.edit { it[stringPreferencesKey("playful_rules")] = "{pas du json" }
            assertEquals(GameConfig.Playful, SettingsDataSource(store).settings.first().playfulRules)
            store.edit { it[stringPreferencesKey("playful_rules")] = "{\"targetScore\":\"cinquante\"}" }
            assertEquals(GameConfig.Playful, SettingsDataSource(store).settings.first().playfulRules)
        }

    @Test
    fun `les lancements sont comptes`() =
        runTest(UnconfinedTestDispatcher()) {
            val source = source()
            assertEquals(1, source.recordLaunch().launchCount)
            assertEquals(2, source.recordLaunch().launchCount)
        }
}
