package com.yogistudio.molkkyboard.feature.game

import android.content.Context
import android.media.AudioManager
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.accessibility.AccessibilityManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * Annonces vocales par la synthèse vocale d'Android (moteur installé sur le téléphone, aucune requête de
 * l'application), au volume média. Muettes seulement si le téléphone est en silencieux (pas en vibreur), et
 * pendant TalkBack (doublon). Une phrase demandée avant que le moteur soit prêt est lue dès qu'il l'est.
 */
class TtsVoiceAnnouncer(
    context: Context,
) : VoiceAnnouncer {
    private val appContext = context.applicationContext

    // Langue de l'écran (celle choisie dans l'app), pas celle du contexte d'application.
    private val locale = context.resources.configuration.locales[0]
    private val audio = appContext.getSystemService(AudioManager::class.java)
    private val accessibility = appContext.getSystemService(AccessibilityManager::class.java)
    private var ready = false
    private var counter = 0

    // Phrases demandées pendant l'initialisation du moteur (rappel sur le fil principal).
    private val pending = mutableListOf<Triple<String, Float, Float>>()
    private val tts: TextToSpeech =
        TextToSpeech(appContext) { status ->
            ready = status == TextToSpeech.SUCCESS
            if (ready) pending.forEach { (text, rate, volume) -> say(text, rate, volume) }
            pending.clear()
        }

    override fun speak(text: String, rate: Float, volume: Float) {
        if (muted()) return
        if (!ready) {
            if (pending.size < MAX_PENDING) pending += Triple(text, rate, volume)
            return
        }
        say(text, rate, volume)
    }

    private fun say(text: String, rate: Float, volume: Float) {
        tts.language = locale
        tts.setSpeechRate(rate)
        val params = Bundle().apply { putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume) }
        tts.speak(text, TextToSpeech.QUEUE_ADD, params, "mb-${counter++}")
    }

    private fun muted(): Boolean =
        audio?.ringerMode == AudioManager.RINGER_MODE_SILENT || accessibility?.isTouchExplorationEnabled == true

    override fun shutdown() {
        pending.clear()
        tts.stop()
        tts.shutdown()
    }

    private companion object {
        const val MAX_PENDING = 3
    }
}

@Composable
internal actual fun rememberVoiceAnnouncer(enabled: Boolean): VoiceAnnouncer? {
    val context = LocalContext.current
    val announcer = remember(enabled) { if (enabled) TtsVoiceAnnouncer(context) else null }
    DisposableEffect(announcer) { onDispose { announcer?.shutdown() } }
    return announcer
}
