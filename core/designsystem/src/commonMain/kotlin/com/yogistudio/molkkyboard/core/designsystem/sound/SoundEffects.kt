package com.yogistudio.molkkyboard.core.designsystem.sound

import androidx.compose.runtime.Composable

/** Effets sonores maison (`tools/sounds/generate.py`), synthétisés pour l'app : libres de droits. */
enum class Sound(
    /** Chemin dans les ressources communes (`composeResources/files`). */
    internal val path: String,
) {
    IMPACT("files/sounds/sound_impact.wav"),
    TWELVE("files/sounds/sound_twelve.wav"),
    VICTORY("files/sounds/sound_victory.wav"),
    ELIMINATED("files/sounds/sound_eliminated.wav"),
}

/**
 * Lecteur des effets sonores (désactivés par défaut, réglage « Sons »). Muet seulement si le téléphone est en
 * silencieux (en vibreur, ils jouent au volume du jeu). Les sons sont courts et préchargés : aucun délai à la lecture.
 */
interface SoundEffects {
    fun play(sound: Sound)
}

/** Lecteur lié à l'écran ; créé seulement si les sons sont activés (rien n'est chargé sinon). */
@Composable
expect fun rememberSoundEffects(enabled: Boolean): SoundEffects?
