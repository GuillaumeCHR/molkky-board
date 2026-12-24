package com.yogistudio.molkkyboard.core.designsystem.sound

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.yogistudio.molkkyboard.core.designsystem.resources.Res
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.AVFAudio.AVAudioPlayer
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryAmbient
import platform.AVFAudio.setActive
import platform.Foundation.NSData
import platform.Foundation.create

private const val VOLUME = 0.8f

/**
 * Lecture par `AVAudioPlayer`. La session audio « ambiante » respecte le bouton de silence de l'iPhone (muet en
 * silencieux, comme sur Android) et se mêle à la musique en cours au lieu de la couper.
 */
private class IosSoundEffects : SoundEffects {
    private val players = mutableMapOf<Sound, AVAudioPlayer>()

    @OptIn(ExperimentalForeignApi::class)
    suspend fun load() {
        AVAudioSession.sharedInstance().apply {
            setCategory(AVAudioSessionCategoryAmbient, error = null)
            setActive(true, error = null)
        }
        Sound.entries.forEach { sound ->
            val player = AVAudioPlayer(data = Res.readBytes(sound.path).toNSData(), error = null)
            player.volume = VOLUME
            player.prepareToPlay()
            players[sound] = player
        }
    }

    override fun play(sound: Sound) {
        players[sound]?.apply {
            currentTime = 0.0
            play()
        }
    }

    fun release() {
        players.values.forEach { it.stop() }
        players.clear()
    }
}

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
private fun ByteArray.toNSData(): NSData =
    if (isEmpty()) {
        NSData()
    } else {
        usePinned { NSData.create(bytes = it.addressOf(0), length = size.toULong()) }
    }

@Composable
actual fun rememberSoundEffects(enabled: Boolean): SoundEffects? {
    val sounds = remember(enabled) { if (enabled) IosSoundEffects() else null }
    // Chargement en tâche de fond : un son demandé avant la fin du chargement est simplement omis.
    LaunchedEffect(sounds) { sounds?.load() }
    DisposableEffect(sounds) { onDispose { sounds?.release() } }
    return sounds
}
