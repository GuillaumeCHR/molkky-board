package com.yogistudio.molkkyboard.core.data

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.yogistudio.molkkyboard.core.database.MolkkyBoardDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PlayerRepositoryTest {
    private lateinit var database: MolkkyBoardDatabase
    private lateinit var repository: PlayerRepository

    @BeforeTest
    fun setUp() {
        database =
            Room
                .inMemoryDatabaseBuilder<MolkkyBoardDatabase>()
                .setDriver(BundledSQLiteDriver())
                .build()
        repository = RoomPlayerRepository(database.playerDao()) { 1L }
    }

    @AfterTest
    fun tearDown() = database.close()

    @Test
    fun `profils tries, mis a jour et archives`() =
        runTest {
            repository.saveProfile(PlayerProfile("b", "bruno", 1, "🐻"))
            repository.saveProfile(PlayerProfile("a", "Alice", 0, "🦊"))
            assertEquals(listOf("Alice", "bruno"), repository.profiles.first().map { it.name })
            repository.saveProfile(PlayerProfile("a", "Alice", 0, "🐸", photoUri = "file:///a.jpg"))
            assertEquals(
                "file:///a.jpg",
                repository.profiles
                    .first()
                    .first()
                    .photoUri,
            )
            repository.archiveProfile("b")
            assertEquals(listOf("a"), repository.profiles.first().map { it.id })
        }

    @Test
    fun `une equipe se retrouve par ses joueurs`() =
        runTest {
            assertNull(repository.team("key"))
            repository.saveTeam(KnownTeam("key", "Les Bouleaux", 3, "leaf"))
            assertEquals(KnownTeam("key", "Les Bouleaux", 3, "leaf"), repository.team("key"))
        }
}
