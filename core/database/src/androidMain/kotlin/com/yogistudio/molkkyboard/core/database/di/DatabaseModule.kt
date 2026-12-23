package com.yogistudio.molkkyboard.core.database.di

import android.content.Context
import androidx.room.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.yogistudio.molkkyboard.core.database.MolkkyBoardDatabase
import com.yogistudio.molkkyboard.core.database.dao.BackupDao
import com.yogistudio.molkkyboard.core.database.dao.GameDao
import com.yogistudio.molkkyboard.core.database.dao.PlayerDao
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

@ContributesTo(AppScope::class)
interface DatabaseModule {
    @Provides
    @SingleIn(AppScope::class)
    fun database(
        context: Context,
    ): MolkkyBoardDatabase =
        Room
            .databaseBuilder(context, MolkkyBoardDatabase::class.java, MolkkyBoardDatabase.NAME)
            .apply { MolkkyBoardDatabase.MIGRATIONS.forEach { addMigrations(it) } }
            // SQLite du système, par l'interface de pilote commune à toutes les plateformes : les migrations
            // (code commun, SQLiteConnection) s'exécutent ainsi à l'identique sur Android et, plus tard, sur iOS.
            .setDriver(AndroidSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()

    @Provides
    fun gameDao(database: MolkkyBoardDatabase): GameDao = database.gameDao()

    @Provides
    fun playerDao(database: MolkkyBoardDatabase): PlayerDao = database.playerDao()

    @Provides
    fun backupDao(database: MolkkyBoardDatabase): BackupDao = database.backupDao()
}
