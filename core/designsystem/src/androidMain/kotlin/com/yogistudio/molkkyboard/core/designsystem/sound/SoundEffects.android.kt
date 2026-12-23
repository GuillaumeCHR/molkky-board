package com.yogistudio.molkkyboard.core.designsystem.sound

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.yogistudio.molkkyboard.core.designsystem.resources.Res

/** Lecture par `SoundPool`, à partir des fichiers des ressources communes, livrés dans les assets de l'APK. */
private class AndroidSoundEffects(
    context: Context,
) : SoundEffects {
    private val audio = context.applicationContext.getSystemService(AudioManager::class.java)
    private val pool =
        SoundPool
            .Builder()
            .setMaxStreams(2)
            .setAudioAttributes(
                AudioAttributes
                    .Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            ).build()
    private val ids =
        Sound.entries.associateWith { sound ->
            // Les WAV ne sont pas compressés dans l'APK : SoundPool les lit directement dans les assets.
            context.assets.openFd(assetPath(sound)).use { pool.load(it, 1) }
        }

    override fun play(sound: Sound) {
        if (audio?.ringerMode == AudioManager.RINGER_MODE_SILENT) return
        ids[sound]?.let { pool.play(it, VOLUME, VOLUME, 1, 0, 1f) }
    }

    fun release() = pool.release()

    private companion object {
        const val VOLUME = 0.8f
        const val ASSET_URI = "file:///android_asset/"

        fun assetPath(sound: Sound) = Res.getUri(sound.path).removePrefix(ASSET_URI)
    }
}

@Composable
actual fun rememberSoundEffects(enabled: Boolean): SoundEffects? {
    val context = LocalContext.current
    val sounds = remember(enabled) { if (enabled) AndroidSoundEffects(context) else null }
    DisposableEffect(sounds) { onDispose { sounds?.release() } }
    return sounds
}
