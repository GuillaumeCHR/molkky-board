package com.yogistudio.molkkyboard.feature.game

import androidx.compose.runtime.Composable
import com.yogistudio.molkkyboard.feature.game.resources.Res
import com.yogistudio.molkkyboard.feature.game.resources.announce_armed
import com.yogistudio.molkkyboard.feature.game.resources.announce_eliminated
import com.yogistudio.molkkyboard.feature.game.resources.announce_life_lost
import com.yogistudio.molkkyboard.feature.game.resources.announce_reset
import com.yogistudio.molkkyboard.feature.game.resources.announce_round
import com.yogistudio.molkkyboard.feature.game.resources.announce_turn
import com.yogistudio.molkkyboard.feature.game.resources.announce_turn_needed
import com.yogistudio.molkkyboard.feature.game.resources.announce_twelve
import com.yogistudio.molkkyboard.feature.game.resources.announce_victory
import com.yogistudio.molkkyboard.feature.game.resources.announce_victory_team
import org.jetbrains.compose.resources.ResourceEnvironment
import org.jetbrains.compose.resources.getString

/**
 * Annonces vocales par la synthèse vocale de l'appareil (aucune requête de l'application). Sur Android : moteur
 * installé sur le téléphone, au volume média, muet en silencieux et pendant TalkBack.
 */
interface VoiceAnnouncer {
    fun speak(text: String, rate: Float, volume: Float)

    fun shutdown()
}

/** Annonceur lié à l'écran ; créé seulement si les annonces sont activées (aucun moteur sollicité sinon). */
@Composable
internal expect fun rememberVoiceAnnouncer(enabled: Boolean): VoiceAnnouncer?

/** Phrase de l'annonce, dans la langue de l'écran ([environment] : celle choisie dans l'app). */
internal suspend fun Announcement.text(environment: ResourceEnvironment): String =
    when (this) {
        is Announcement.Round -> {
            getString(environment, Res.string.announce_round, round)
        }

        is Announcement.Turn -> {
            if (needed == null) {
                getString(environment, Res.string.announce_turn, name)
            } else {
                getString(environment, Res.string.announce_turn_needed, name, needed)
            }
        }

        is Announcement.Reset -> {
            getString(environment, Res.string.announce_reset, score)
        }

        is Announcement.Eliminated -> {
            getString(environment, Res.string.announce_eliminated, name)
        }

        is Announcement.Victory -> {
            getString(environment, if (team) Res.string.announce_victory_team else Res.string.announce_victory, name)
        }

        is Announcement.LifeLost -> {
            getString(environment, Res.string.announce_life_lost, name)
        }

        is Announcement.Armed -> {
            getString(environment, Res.string.announce_armed, name)
        }

        Announcement.Twelve -> {
            getString(environment, Res.string.announce_twelve)
        }
    }
