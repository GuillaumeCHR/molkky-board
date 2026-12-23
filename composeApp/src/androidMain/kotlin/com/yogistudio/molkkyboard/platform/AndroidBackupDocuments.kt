package com.yogistudio.molkkyboard.platform

import android.content.Context
import androidx.core.net.toUri
import com.yogistudio.molkkyboard.core.data.BackupRepository
import com.yogistudio.molkkyboard.core.data.RestoreError
import com.yogistudio.molkkyboard.core.data.RestoreException
import com.yogistudio.molkkyboard.core.data.RestoreReport
import com.yogistudio.molkkyboard.core.data.export
import com.yogistudio.molkkyboard.core.data.restore
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

/** Documents du sélecteur Android (`content://…`) : aucune permission de stockage. */
@Inject
@ContributesBinding(AppScope::class)
class AndroidBackupDocuments(
    private val context: Context,
    private val backup: BackupRepository,
) : BackupDocuments {
    override suspend fun exportTo(uri: String) {
        try {
            withContext(Dispatchers.IO) {
                context.contentResolver.openOutputStream(uri.toUri(), "wt")?.use { backup.export(it) }
                    ?: throw IOException("flux indisponible")
            }
        } catch (e: IOException) {
            throw DocumentAccessException(e)
        } catch (e: SecurityException) {
            throw DocumentAccessException(e)
        }
    }

    override suspend fun restoreFrom(uri: String): RestoreReport =
        try {
            withContext(Dispatchers.IO) {
                context.contentResolver.openInputStream(uri.toUri())?.use { backup.restore(it) }
                    ?: throw RestoreException(RestoreError.UNREADABLE)
            }
        } catch (_: IOException) {
            throw RestoreException(RestoreError.UNREADABLE)
        } catch (_: SecurityException) {
            throw RestoreException(RestoreError.UNREADABLE)
        }
}
