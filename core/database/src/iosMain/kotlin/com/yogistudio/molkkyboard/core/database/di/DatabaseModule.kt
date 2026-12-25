package com.yogistudio.molkkyboard.core.database.di

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.yogistudio.molkkyboard.core.database.MolkkyBoardDatabase
import com.yogistudio.molkkyboard.core.database.dao.BackupDao
import com.yogistudio.molkkyboard.core.database.dao.GameDao
import com.yogistudio.molkkyboard.core.database.dao.PlayerDao
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

@ContributesTo(AppScope::class)
interface DatabaseModule {
    /**
     * Base dans « Application Support » : privée à l'app, sauvegardée par iOS, mais absente de l'app Fichiers (le
     * dossier Documents, lui, y est visible et ne reçoit que les sauvegardes JSON choisies par l'utilisateur).
     * SQLite embarqué (`sqlite-bundled`) : même moteur sur toutes les versions d'iOS, aucune option d'édition de liens.
     */
    @Provides
    @SingleIn(AppScope::class)
    fun database(): MolkkyBoardDatabase =
        Room
            .databaseBuilder<MolkkyBoardDatabase>(name = "${applicationSupportPath()}/${MolkkyBoardDatabase.NAME}")
            .apply { MolkkyBoardDatabase.MIGRATIONS.forEach { addMigrations(it) } }
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()

    @Provides
    fun gameDao(database: MolkkyBoardDatabase): GameDao = database.gameDao()

    @Provides
    fun playerDao(database: MolkkyBoardDatabase): PlayerDao = database.playerDao()

    @Provides
    fun backupDao(database: MolkkyBoardDatabase): BackupDao = database.backupDao()
}

/** Dossier « Application Support » de l'app, créé au besoin. */
@OptIn(ExperimentalForeignApi::class)
private fun applicationSupportPath(): String {
    val url =
        NSFileManager.defaultManager.URLForDirectory(
            directory = NSApplicationSupportDirectory,
            inDomain = NSUserDomainMask,
            appropriateForURL = null,
            create = true,
            error = null,
        )
    return requireNotNull(url?.path) { "Application Support indisponible" }
}
