package com.yogistudio.molkkyboard.core.designsystem.theme

import android.content.Context
import android.graphics.Typeface
import com.yogistudio.molkkyboard.core.designsystem.resources.Res
import com.yogistudio.molkkyboard.core.designsystem.resources.bricolage_grotesque_extrabold
import com.yogistudio.molkkyboard.core.designsystem.resources.inter_semibold
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.FontResource
import org.jetbrains.compose.resources.getFontResourceBytes
import org.jetbrains.compose.resources.getSystemResourceEnvironment
import java.io.File

/**
 * Polices de la marque en `Typeface` Android, pour dessiner hors de Compose (vidéo et GIF de partage). Copiées une
 * fois depuis les ressources communes dans le cache de l'app (Android ne crée une police que depuis un fichier).
 */
object BrandTypefaces {
    /** Bricolage Grotesque 800 (titres, scores). */
    suspend fun display(context: Context): Typeface =
        load(context, Res.font.bricolage_grotesque_extrabold, "bricolage_grotesque_extrabold.ttf")

    /** Inter 600 (texte). */
    suspend fun body(context: Context): Typeface = load(context, Res.font.inter_semibold, "inter_semibold.ttf")

    @OptIn(ExperimentalResourceApi::class)
    private suspend fun load(
        context: Context,
        font: FontResource,
        name: String,
    ): Typeface {
        val bytes = getFontResourceBytes(getSystemResourceEnvironment(), font)
        return withContext(Dispatchers.IO) {
            val file = File(context.cacheDir, "fonts/$name")
            if (file.length() != bytes.size.toLong()) {
                file.parentFile?.mkdirs()
                val temp = File(file.parentFile, "$name.tmp")
                temp.writeBytes(bytes)
                temp.renameTo(file)
            }
            Typeface.createFromFile(file)
        }
    }
}
