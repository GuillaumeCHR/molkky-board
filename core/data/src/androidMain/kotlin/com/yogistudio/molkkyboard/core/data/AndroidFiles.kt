package com.yogistudio.molkkyboard.core.data

import android.content.Context
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

/** Photos de joueurs (`files/avatars`) et fichiers temporaires de partage et d'appareil photo (`cache`). */
@Inject
@ContributesBinding(AppScope::class)
class AndroidDeviceFiles(
    private val context: Context,
) : DeviceFiles {
    override suspend fun deleteUserFiles() {
        listOf(
            File(context.filesDir, "avatars"),
            File(context.cacheDir, "share"),
            File(context.cacheDir, "camera"),
        ).forEach { it.deleteRecursively() }
    }
}

/** Écrit toutes les données locales dans [out] (fichier choisi par l'utilisateur). */
suspend fun BackupRepository.export(out: OutputStream) {
    val bytes = export()
    out.write(bytes)
    out.flush()
}

/** Restaure une sauvegarde lue dans [input], par lecture bornée ; une erreur de lecture donne `UNREADABLE`. */
suspend fun BackupRepository.restore(input: InputStream): RestoreReport {
    val content =
        try {
            readBackup { input.read(it) }
        } catch (_: IOException) {
            throw RestoreException(RestoreError.UNREADABLE)
        }
    return restore(content)
}
