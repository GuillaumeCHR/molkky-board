package com.yogistudio.molkkyboard.platform

import com.yogistudio.molkkyboard.core.data.BackupRepository
import com.yogistudio.molkkyboard.core.data.RestoreError
import com.yogistudio.molkkyboard.core.data.RestoreException
import com.yogistudio.molkkyboard.core.data.RestoreReport
import com.yogistudio.molkkyboard.core.data.readBackup
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import platform.Foundation.NSData
import platform.Foundation.create
import platform.Foundation.writeToFile
import platform.posix.fclose
import platform.posix.ferror
import platform.posix.fopen
import platform.posix.fread

/**
 * Sauvegarde écrite dans le dossier Documents de l'app (visible dans l'app Fichiers) ; restauration depuis la copie
 * du fichier que fournit le sélecteur de documents. [uri] est un chemin de fichier.
 */
@Inject
@ContributesBinding(AppScope::class)
class IosBackupDocuments(
    private val backup: BackupRepository,
) : BackupDocuments {
    @OptIn(ExperimentalForeignApi::class)
    override suspend fun exportTo(uri: String) {
        val bytes = backup.export()
        val written =
            withContext(Dispatchers.IO) {
                bytes
                    .usePinned { NSData.create(bytes = it.addressOf(0), length = bytes.size.convert()) }
                    .writeToFile(uri, atomically = true)
            }
        if (!written) throw DocumentAccessException()
    }

    @OptIn(ExperimentalForeignApi::class)
    override suspend fun restoreFrom(uri: String): RestoreReport {
        val content =
            withContext(Dispatchers.IO) {
                val file = fopen(uri, "rb") ?: throw RestoreException(RestoreError.UNREADABLE)
                try {
                    // Lecture bornée : un fichier trop gros est refusé avant d'être chargé en entier.
                    readBackup { buffer ->
                        val n = buffer.usePinned { fread(it.addressOf(0), 1u, buffer.size.convert(), file) }.toInt()
                        when {
                            n > 0 -> n
                            ferror(file) != 0 -> throw RestoreException(RestoreError.UNREADABLE)
                            else -> -1
                        }
                    }
                } finally {
                    fclose(file)
                }
            }
        return backup.restore(content)
    }
}
