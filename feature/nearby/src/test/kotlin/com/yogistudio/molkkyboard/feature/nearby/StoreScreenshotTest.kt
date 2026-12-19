package com.yogistudio.molkkyboard.feature.nearby

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.yogistudio.molkkyboard.core.designsystem.theme.MolkkyBoardTheme
import com.yogistudio.molkkyboard.core.model.PlayerId
import com.yogistudio.molkkyboard.core.nearby.NearbyRole
import com.yogistudio.molkkyboard.core.nearby.NearbyState
import com.yogistudio.molkkyboard.core.nearby.NetworkMode
import com.yogistudio.molkkyboard.core.sync.ConnectionId
import com.yogistudio.molkkyboard.core.sync.DeviceId
import com.yogistudio.molkkyboard.core.sync.GuestDevice
import com.yogistudio.molkkyboard.core.sync.JoinCandidate
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Écran « Inviter » (QR code, demande d'arrivée, téléphone connecté) pour la fiche du Play Store, en français et en
 * anglais.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class StoreScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    @Config(qualifiers = "fr-w411dp-h891dp-xxhdpi")
    fun inviterFrancais() = inviter("fr", "Chloé")

    @Test
    @Config(qualifiers = "en-w411dp-h891dp-xxhdpi")
    fun inviterAnglais() = inviter("en", "Chloe")

    /** Un invité associé à un joueur porte son nom (et non « Arbitre ») ; ce joueur n'est plus proposé. */
    @Test
    @Config(qualifiers = "fr-w411dp-h1400dp-xxhdpi")
    fun invitationSombre() {
        inviter("fr_sombre", "Chloé", dark = true)
        compose.onNodeWithText("C'est Chloé").assertExists()
        compose.onNodeWithText("C'est Bruno").assertDoesNotExist()
        compose.onNodeWithText("Arbitre · compte les points de tous").assertDoesNotExist()
    }

    private fun inviter(lang: String, chloe: String, dark: Boolean = false) {
        // Lien factice : adresse privée, empreinte et jeton fictifs (aucun réseau n'est ouvert).
        val link = "molkkyboard://join#v=1&h=192.168.49.1&p=48213&fp=${"ab".repeat(32)}&t=${"cd".repeat(16)}"
        val state =
            NearbyState(
                role = NearbyRole.HOST,
                gameId = "g1",
                link = link,
                networkMode = NetworkMode.HOTSPOT,
                ssid = "DIRECT-MolkkyBoard",
                candidates = listOf(JoinCandidate(ConnectionId(2L), chloe, null)),
                guests = listOf(GuestDevice(DeviceId("d1"), "Bruno", PlayerId("b"), ConnectionId(1L), "token")),
            )
        val players = listOf(PartyPlayer(PlayerId("b"), "Bruno"), PartyPlayer(PlayerId("c"), chloe))
        compose.setContent {
            MolkkyBoardTheme(darkTheme = dark, reducedMotion = true) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    InviteContent(state, players, true, NetworkMode.HOTSPOT, {}, {}, {}, InviteActions())
                }
            }
        }
        compose.onRoot().captureRoboImage("src/test/screenshots/store/invite_$lang.png")
    }
}
