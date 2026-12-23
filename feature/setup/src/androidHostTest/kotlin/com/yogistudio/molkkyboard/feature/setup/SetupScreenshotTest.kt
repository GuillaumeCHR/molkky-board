package com.yogistudio.molkkyboard.feature.setup

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.RoborazziATFAccessibilityCheckOptions
import com.github.takahirom.roborazzi.RoborazziATFAccessibilityChecker
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.checkRoboAccessibility
import com.google.android.apps.common.testing.accessibility.framework.AccessibilityCheckPreset
import com.yogistudio.molkkyboard.core.data.KnownTeam
import com.yogistudio.molkkyboard.core.data.PlayerProfile
import com.yogistudio.molkkyboard.core.designsystem.icon.PLAYER_AVATARS
import com.yogistudio.molkkyboard.core.designsystem.theme.MolkkyBoardTheme
import com.yogistudio.molkkyboard.core.model.GameModeRef
import com.yogistudio.molkkyboard.core.model.PlayerId
import com.yogistudio.molkkyboard.core.model.TeamId
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Captures de la création de partie, en solo et en équipes. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "fr-w411dp-h1400dp-xxhdpi")
class SetupScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val players =
        listOf("Alice", "Bruno", "Chloé", "Denis").mapIndexed { i, name ->
            SetupPlayer(PlayerId(name), name, i, PLAYER_AVATARS[i])
        }

    private fun capture(name: String, state: SetupUiState, dark: Boolean = false) {
        compose.setContent {
            MolkkyBoardTheme(darkTheme = dark, reducedMotion = true) {
                // En sombre, le fond de l'app : sans lui, les textes clairs seraient sur du blanc.
                if (dark) {
                    Surface(color = MaterialTheme.colorScheme.background) { SetupContent(state, SetupActions()) }
                } else {
                    SetupContent(state, SetupActions())
                }
            }
        }
        compose.onRoot().captureRoboImage("src/androidHostTest/screenshots/$name.png")
        compose.onRoot().assertAccessible()
    }

    @Test
    fun solo() =
        capture(
            "creation_solo",
            SetupUiState(players = players, knownProfiles = listOf(PlayerProfile("e", "Emma", 4, "🦉"))),
        )

    @Test
    fun equipes() =
        capture(
            "creation_equipes",
            SetupUiState(
                playMode = PlayMode.TEAMS,
                players = players,
                teams =
                    listOf(
                        SetupTeam(
                            TeamId("t1"),
                            "Les Bouleaux",
                            0,
                            "leaf",
                            listOf(PlayerId("Alice"), PlayerId("Chloé")),
                            known = KnownTeam("k", "Les Pives", 5, "bolt"),
                        ),
                        SetupTeam(TeamId("t2"), "Les Élans", 1, "bolt", listOf(PlayerId("Bruno"), PlayerId("Denis"))),
                    ),
            ),
        )

    @Test
    @Config(qualifiers = "en-w411dp-h1400dp-xxhdpi")
    fun equipesAnglais() =
        capture(
            "creation_equipes_en",
            SetupUiState(
                playMode = PlayMode.TEAMS,
                players = players,
                teams =
                    listOf(
                        SetupTeam(
                            TeamId("t1"),
                            "Les Bouleaux",
                            0,
                            "leaf",
                            listOf(PlayerId("Alice"), PlayerId("Chloé")),
                            known = KnownTeam("k", "Les Pives", 5, "bolt"),
                        ),
                        SetupTeam(TeamId("t2"), "Les Élans", 1, "bolt", listOf(PlayerId("Bruno"), PlayerId("Denis"))),
                    ),
            ),
        )

    @Test
    fun duelMolkkout() =
        capture(
            "creation_duel",
            SetupUiState(players = players.take(3), gameMode = GameModeRef.Molkkout),
        )

    @Test
    fun killer() =
        capture(
            "creation_killer",
            SetupUiState(players = players.take(3), gameMode = GameModeRef.Killer),
        )

    @Test
    fun killerSombre() =
        capture(
            "creation_killer_sombre",
            SetupUiState(players = players.take(3), gameMode = GameModeRef.Killer),
            dark = true,
        )

    @Test
    fun mortSubite() =
        capture(
            "creation_mort_subite",
            SetupUiState(players = players.take(2), gameMode = GameModeRef.SuddenDeath, suddenDeathMisses = 2),
        )

    @Test
    fun guideAjouterLesJoueurs() = capture("guide_ajouter_joueurs", SetupUiState(guide = true))
}

/** Contrôles d'accessibilité automatiques (ATF via Roborazzi) : échec sur toute erreur (cible tactile, libellé…). */
@OptIn(ExperimentalRoborazziApi::class)
private fun SemanticsNodeInteraction.assertAccessible() =
    checkRoboAccessibility(
        roborazziATFAccessibilityCheckOptions =
            RoborazziATFAccessibilityCheckOptions(
                checker = RoborazziATFAccessibilityChecker(preset = AccessibilityCheckPreset.LATEST),
                failureLevel = RoborazziATFAccessibilityChecker.CheckLevel.Error,
            ),
    )
