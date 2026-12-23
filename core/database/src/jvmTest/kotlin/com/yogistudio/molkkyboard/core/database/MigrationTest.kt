package com.yogistudio.molkkyboard.core.database

import androidx.room.Room
import androidx.room.migration.Migration
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import java.nio.file.Path
import kotlin.io.path.Path
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** Une base existante sur un téléphone doit toujours s'ouvrir après une mise à jour de l'app. */
class MigrationTest {
    private val folder: Path = createTempDirectory("migration")

    @AfterTest
    fun cleanUp() {
        folder.toFile().deleteRecursively()
    }

    /** Assistant de migration sur un fichier neuf ; schémas lus dans `schemas/` (exportés par Room). */
    private fun helper(name: String) =
        MigrationTestHelper(
            schemaDirectoryPath = Path("schemas"),
            databasePath = folder.resolve(name),
            driver = BundledSQLiteDriver(),
            databaseClass = MolkkyBoardDatabase::class,
        )

    private fun MigrationTestHelper.create(version: Int, setUp: SQLiteConnection.() -> Unit = {}) =
        createDatabase(version).apply {
            setUp()
            close()
        }

    private fun MigrationTestHelper.migrate(version: Int, migration: Migration) =
        runMigrationsAndValidate(version, listOf(migration)).close()

    private fun openMigrated(name: String): MolkkyBoardDatabase =
        Room
            .databaseBuilder<MolkkyBoardDatabase>(folder.resolve(name).toString())
            .setDriver(BundledSQLiteDriver())
            .addMigrations(*MolkkyBoardDatabase.MIGRATIONS)
            .build()

    @Test
    fun `une base du J3 sans la table game_player s'ouvre apres migration`() =
        runTest {
            // Cas du plantage constaté sur téléphone : la table game_player n'existait pas encore.
            helper(DB).apply {
                create(1) {
                    execSQL("DROP TABLE `game_player`")
                    execSQL("INSERT INTO player_profile VALUES ('p1', 'Alice', 0, '🦊', NULL, 1, 0)")
                }
                migrate(2, MIGRATION_1_2)
            }
            val database = openMigrated(DB)
            assertEquals(
                listOf("Alice"),
                database
                    .playerDao()
                    .observeProfiles()
                    .first()
                    .map { it.name },
            )
            database.close()
        }

    @Test
    fun `une base recente qui a deja la table game_player migre aussi`() {
        helper(DB_RECENT).apply {
            create(1)
            migrate(2, MIGRATION_1_2)
        }
    }

    @Test
    fun `une base du J4 garde ses parties apres l'ajout du Molkkout`() =
        runTest {
            helper(DB_J4).apply {
                create(2) { execSQL("INSERT INTO game VALUES ('g1', 1, 1, '{}', '{}', NULL, NULL)") }
                migrate(3, MIGRATION_2_3)
            }
            val database = openMigrated(DB_J4)
            assertEquals(
                "g1",
                database
                    .gameDao()
                    .observeOngoing()
                    .first()
                    ?.id,
            )
            assertEquals(emptyList(), database.gameDao().molkkoutThrows("g1"))
            database.close()
        }

    @Test
    fun `une base du J5 garde ses parties, devenues locales, apres la preparation multi-telephones`() =
        runTest {
            helper(DB_J5).apply {
                create(3) {
                    execSQL("INSERT INTO game VALUES ('g1', 1, 1, '{}', '{}', NULL, NULL)")
                    execSQL("INSERT INTO game_event VALUES ('e1', 'g1', 0, 1, NULL, 'LOCAL', 1, '{}')")
                    execSQL("INSERT INTO molkkout_throw VALUES ('g1', 1, '{}')")
                }
                migrate(4, MIGRATION_3_4)
            }
            val database = openMigrated(DB_J5)
            val dao = database.gameDao()
            assertEquals("LOCAL", dao.observeGame("g1").first()?.origin)
            assertEquals(
                null,
                dao
                    .observeEvents("g1")
                    .first()
                    .single()
                    .authorDevice,
            )
            assertEquals(null, dao.molkkoutThrows("g1").single().authorDevice)
            database.close()
        }

    @Test
    fun `une base a jour a exactement le schema exporte de la version 4`() {
        // Ouvre une base v4 créée par Room, puis la valide contre schemas/…/4.json.
        helper(DB_CURRENT).apply {
            create(4)
            runMigrationsAndValidate(4).close()
        }
    }

    private companion object {
        const val DB_J5 = "migration-j5.db"
        const val DB_J4 = "migration-j4.db"
        const val DB = "migration-test.db"
        const val DB_RECENT = "migration-recent.db"
        const val DB_CURRENT = "migration-current.db"
    }
}
