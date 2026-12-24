package com.yogistudio.molkkyboard.feature.game

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import com.yogistudio.molkkyboard.core.designsystem.format.appLanguageTag
import platform.AVFAudio.AVSpeechBoundary
import platform.AVFAudio.AVSpeechSynthesisVoice
import platform.AVFAudio.AVSpeechSynthesizer
import platform.AVFAudio.AVSpeechUtterance
import platform.AVFAudio.AVSpeechUtteranceDefaultSpeechRate
import platform.AVFAudio.AVSpeechUtteranceMaximumSpeechRate
import platform.AVFAudio.AVSpeechUtteranceMinimumSpeechRate
import platform.UIKit.UIAccessibilityIsVoiceOverRunning

/**
 * Synthèse vocale d'iOS, hors ligne, dans la langue de l'app. Elle passe par la session audio de l'app, réglée en
 * « ambiante » par les effets sonores : muette quand le bouton de silence est enclenché. Rien sous VoiceOver, qui
 * lit déjà l'écran.
 */
private class IosVoiceAnnouncer : VoiceAnnouncer {
    private val synthesizer = AVSpeechSynthesizer().apply { usesApplicationAudioSession = true }

    override fun speak(text: String, rate: Float, volume: Float) {
        if (UIAccessibilityIsVoiceOverRunning()) return
        val utterance = AVSpeechUtterance(string = text)
        utterance.voice = AVSpeechSynthesisVoice.voiceWithLanguage(appLanguageTag())
        // [rate] vaut 1 au débit normal, comme sur Android.
        utterance.rate =
            (AVSpeechUtteranceDefaultSpeechRate * rate)
                .coerceIn(AVSpeechUtteranceMinimumSpeechRate, AVSpeechUtteranceMaximumSpeechRate)
        utterance.volume = volume
        synthesizer.speakUtterance(utterance)
    }

    override fun shutdown() {
        synthesizer.stopSpeakingAtBoundary(AVSpeechBoundary.AVSpeechBoundaryImmediate)
    }
}

@Composable
internal actual fun rememberVoiceAnnouncer(enabled: Boolean): VoiceAnnouncer? {
    val announcer = remember(enabled) { if (enabled) IosVoiceAnnouncer() else null }
    DisposableEffect(announcer) { onDispose { announcer?.shutdown() } }
    return announcer
}
