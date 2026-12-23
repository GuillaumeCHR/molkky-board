package com.yogistudio.molkkyboard.core.data

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import app.cash.turbine.test
import com.yogistudio.molkkyboard.core.database.MolkkyBoardDatabase
import com.yogistudio.molkkyboard.core.model.GameConfig
import com.yogistudio.molkkyboard.core.model.PlayerId
import com.yogistudio.molkkyboard.core.model.TeamId
import com.yogistudio.molkkyboard.core.model.TeamLineup
import com.yogistudio.molkkyboard.core.scoring.Correct
import com.yogistudio.molkkyboard.core.scoring.Delete
import com.yogistudio.molkkyboard.core.scoring.EventId
import com.yogistudio.molkkyboard.core.scoring.MatchConfig
import com.yogistudio.molkkyboard.core.scoring.MatchStatus
import com.yogistudio.molkkyboard.core.scoring.MolkkoutThrow
import com.yogistudio.molkkyboard.core.scoring.NextStarter
import com.yogistudio.molkkyboard.core.scoring.Outcome
import com.yogistudio.molkkyboard.core.scoring.ScoringError
import com.yogistudio.molkkyboard.core.scoring.SetStatus
import com.yogistudio.molkkyboard.core.scoring.Throw
import com.yogistudio.molkkyboard.core.scoring.ThrowResult
import com.yogistudio.molkkyboard.core.scoring.Undo
import com.yogistudio.molkkyboard.core.scoring.errorOrNull
import com.yogistudio.molkkyboard.core.sync.Author
import com.yogistudio.molkkyboard.core.sync.CommandOutcome
import com.yogistudio.molkkyboard.core.sync.DeviceId
import com.yogistudio.molkkyboard.core.sync.GameCommand
import com.yogistudio.molkkyboard.core.sync.RejectCode
import com.yogistudio.molkkyboard.core.sync.Role
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import java.io.File
import java.util.concurrent.atomic.AtomicInteger
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

class GameRepositoryTest {
    private val dbDir: File = createTempDirectory("repository").toFile()
    private val clock = AtomicInteger(1_000)
    private val ids = AtomicInteger()
    private lateinit var database: MolkkyBoardDatabase
    private lateinit var repository: GameRepository

    private val alice = PlayerId("alice")
    private val bruno = PlayerId("bruno")
    private val newGame =
        NewGame(
            config = GameConfig.Classic,
            matchConfig = MatchConfig.Classic,
            lineup = listOf(TeamLineup(TeamId("A"), listOf(alice)), TeamLineup(TeamId("B"), listOf(bruno))),
            teams =
                listOf(
                    GameTeam(TeamId("A"), "Alice", 0, memberKey = memberKey(listOf(alice))),
                    GameTeam(TeamId("B"), "Bruno", 1, memberKey = memberKey(listOf(bruno))),
                ),
            players = listOf(GamePlayer(alice, "Alice"), GamePlayer(bruno, "Bruno")),
        )

    private fun open(name: String? = null): MolkkyBoardDatabase =
        (
            if (name ==
                null
            ) {
                Room.inMemoryDatabaseBuilder<MolkkyBoardDatabase>()
            } else {
                Room.databaseBuilder<MolkkyBoardDatabase>(File(dbDir, name).path)
            }
        ).setDriver(BundledSQLiteDriver())
            .build()

    private fun repositoryOn(db: MolkkyBoardDatabase) =
        RoomGameRepository(db.gameDao(), { clock.incrementAndGet().toLong() }, { "id-${ids.incrementAndGet()}" })

    @BeforeTest
    fun setUp() {
        database = open()
        repository = repositoryOn(database)
    }

    @AfterTest
    fun tearDown() = database.close()

    private fun pins(vararg pins: Int) = Throw(EventId("e-${ids.incrementAndGet()}"), ThrowResult.Pins(pins.toList()))

    @Test
    fun `memberKey - meme empreinte que les versions precedentes, quel que soit l'ordre`() {
        // SHA-256 de « alice\0bruno\0 » : valeur des cles deja enregistrees sur les telephones.
        val expected = "cb67419d57907dcaf12059c2e192e1bc4c47f9d2bd7068a89db6a4a5d4636604"
        assertEquals(expected, memberKey(listOf(PlayerId("bruno"), PlayerId("alice"))))
        assertEquals(expected, memberKey(listOf(PlayerId("alice"), PlayerId("bruno"))))
    }

    @Test
    fun `creer une partie puis la suivre en direct`() =
        runTest {
            val id = repository.create(newGame)
            repository.observe(id).test {
                val created = awaitItem()!!
                assertEquals(listOf("Alice", "Bruno"), created.teams.map { it.name })
                assertEquals("Alice", created.playerName(alice))
                assertEquals("inconnu", created.playerName(PlayerId("inconnu")))
                assertEquals(TeamId("A"), created.currentSet.replay.state.turn)
                repository.append(id, pins(7))
                // Plusieurs tables changent dans la transaction : on attend l'état final.
                var item = awaitItem()!!
                while (item.currentSet.log.isEmpty()) item = awaitItem()!!
                assertEquals(
                    7,
                    item.currentSet.replay.state
                        .team(TeamId("A"))!!
                        .score,
                )
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `un evenement refuse n'est pas ecrit`() =
        runTest {
            val id = repository.create(newGame)
            assertEquals(ScoringError.INVALID_PIN, repository.append(id, pins(13)).errorOrNull())
            assertEquals(ScoringError.NOT_YOUR_TURN, repository.append(id, pins(4).copy(by = bruno)).errorOrNull())
            assertEquals(
                ScoringError.NOTHING_TO_UNDO,
                repository.append(id, Undo(EventId("u"), EventId("x"))).errorOrNull(),
            )
            assertEquals(
                0,
                repository
                    .observe(id)
                    .first()!!
                    .currentSet.log.size,
            )
        }

    @Test
    fun `annuler corriger et supprimer passent par le journal`() =
        runTest {
            val id = repository.create(newGame)
            val first = pins(5)
            repository.append(id, first)
            val second = pins(4)
            repository.append(id, second)
            repository.append(id, Correct(EventId("c"), first.id, pins(9)))
            repository.append(id, Undo(EventId("u"), second.id))
            val snapshot = repository.observe(id).first()!!.currentSet
            assertEquals(4, snapshot.log.size)
            assertEquals(
                9,
                snapshot.replay.state
                    .team(TeamId("A"))!!
                    .score,
            )
            assertEquals(TeamId("B"), snapshot.replay.state.turn)
            repository.append(id, Delete(EventId("d"), first.id))
            assertEquals(
                0,
                repository
                    .observe(id)
                    .first()!!
                    .currentSet.replay.state
                    .team(TeamId("A"))!!
                    .score,
            )
        }

    @Test
    fun `partie en cours manche suivante cloture et suppression`() =
        runTest {
            val id = repository.create(newGame.copy(matchConfig = MatchConfig.Classic))
            assertEquals(id, repository.observeOngoingGameId().first())
            // Pas de manche suivante tant que la manche en cours n'est pas finie.
            assertEquals(
                CommandOutcome.Rejected(RejectCode.INVALID, ScoringError.INVALID_EVENT),
                repository.apply(id, GameCommand.NextSet(1)),
            )
            playPerfect(id)
            assertEquals(CommandOutcome.Applied, repository.apply(id, GameCommand.NextSet(1)))
            // Deuxième demande pour la même manche (double tap, autre téléphone) : rien de plus.
            assertEquals(CommandOutcome.Rejected(RejectCode.STALE), repository.apply(id, GameCommand.NextSet(1)))
            val sets = repository.observe(id).first()!!.sets
            assertEquals(listOf(0, 1), sets.map { it.index })
            assertEquals(
                TeamId("B"),
                sets
                    .last()
                    .replay.state.turn,
            )
            repository.close(id)
            assertNull(repository.observeOngoingGameId().first())
            repository.reopen(id)
            assertEquals(id, repository.observeOngoingGameId().first())
            repository.delete(id)
            assertNull(repository.observe(id).first())
            assertEquals(ScoringError.UNKNOWN_EVENT, repository.append(id, pins(1)).errorOrNull())
        }

    @Test
    fun `reprise apres la mort du processus aucun lancer perdu`() =
        runTest {
            val name = "reprise.db"
            File(dbDir, name).delete()
            val firstRun = open(name)
            val id =
                repositoryOn(firstRun).run {
                    val gameId = create(newGame)
                    listOf(12, 12, 12).forEach { value ->
                        append(gameId, pins(value))
                        append(gameId, pins())
                    }
                    gameId
                }
            val before = repositoryOn(firstRun).observe(id).first()!!
            // Le processus meurt : la base est fermée, puis rouverte depuis son fichier par une nouvelle instance.
            firstRun.close()
            val secondRun = open(name)
            val restored = repositoryOn(secondRun)
            assertEquals(id, restored.observeOngoingGameId().first())
            val after = restored.observe(id).first()!!
            assertEquals(before.currentSet.log, after.currentSet.log)
            assertEquals(before.currentSet.replay.state, after.currentSet.replay.state)
            assertEquals(
                36,
                after.currentSet.replay.state
                    .team(TeamId("A"))!!
                    .score,
            )
            secondRun.close()
        }

    @Test
    fun `fin de manche visible dans l'instantane`() =
        runTest {
            val id = repository.create(newGame)
            listOf(12, 12, 12, 12, 2).forEach {
                repository.append(id, pins(it))
                if (repository
                        .observe(id)
                        .first()!!
                        .currentSet.replay.state.status == SetStatus.IN_PROGRESS
                ) {
                    repository.append(id, pins(1))
                }
            }
            val result =
                repository
                    .observe(id)
                    .first()!!
                    .currentSet.replay
            assertEquals(SetStatus.FINISHED, result.state.status)
            assertEquals(TeamId("A"), result.state.winner)
        }

    @Test
    fun `l'identite d'equipe ne depend pas de l'ordre des joueurs`() {
        assertEquals(memberKey(listOf(alice, bruno)), memberKey(listOf(bruno, alice)))
        assertNotEquals(memberKey(listOf(alice)), memberKey(listOf(alice, bruno)))
    }

    @Test
    fun `append renvoie l'etat recalcule`() =
        runTest {
            val id = repository.create(newGame)
            val outcome = repository.append(id, pins(3))
            assertEquals(
                3,
                (outcome as Outcome.Ok)
                    .value.state
                    .team(TeamId("A"))!!
                    .score,
            )
        }

    @Test
    fun `un retardataire rejoint la partie avec son nom`() =
        runTest {
            val id = repository.create(newGame)
            val chloe = PlayerId("chloe")
            val team = GameTeam(TeamId("C"), "Chloé", 2, memberKey = memberKey(listOf(chloe)))
            val event =
                com.yogistudio.molkkyboard.core.scoring
                    .AddPlayer(EventId("add"), chloe, TeamId("C"))
            assertEquals(true, repository.addParticipant(id, event, GamePlayer(chloe, "Chloé"), team) is Outcome.Ok)
            val game = repository.observe(id).first()!!
            assertEquals("Chloé", game.playerName(chloe))
            assertEquals("Chloé", game.team(TeamId("C"))!!.name)
            // Un ajout refusé (joueur déjà présent) n'enregistre rien.
            val again =
                com.yogistudio.molkkyboard.core.scoring
                    .AddPlayer(EventId("add2"), chloe, TeamId("D"))
            assertEquals(
                ScoringError.PLAYER_IN_MULTIPLE_TEAMS,
                repository.addParticipant(id, again, GamePlayer(chloe, "X"), team.copy(id = TeamId("D"))).errorOrNull(),
            )
            assertNull(repository.observe(id).first()!!.team(TeamId("D")))
        }

    /** Alice gagne en 5 lancers (Bruno fait 1 à chaque fois). */
    private suspend fun playPerfect(id: String) {
        listOf(12, 1, 12, 1, 12, 1, 12, 1, 2).forEach { repository.append(id, pins(it)) }
    }

    @Test
    fun `l'historique liste les parties closes, la plus recente d'abord`() =
        runTest {
            val first = repository.create(newGame)
            playPerfect(first)
            repository.close(first)
            val ongoing = repository.create(newGame)
            repository.append(ongoing, pins(3))
            val second = repository.create(newGame)
            repository.close(second)
            val history = repository.observeHistory().first()
            assertEquals(listOf(second, first), history.map { it.id })
            assertEquals(
                SetStatus.FINISHED,
                history[1]
                    .currentSet.replay.state.status,
            )
            val stats = JournalStatsRepository(repository).summaries.first()
            assertEquals(memberKey(listOf(alice)), stats.single { it.gameId == first }.winner)
        }

    @Test
    fun `revanche - memes equipes, le vainqueur joue en dernier`() =
        runTest {
            val id = repository.create(newGame)
            playPerfect(id)
            val rematch = "revanche-1"
            assertEquals(
                CommandOutcome.Applied,
                repository.apply(id, GameCommand.Rematch(rematch, NextStarter.WinnerLast)),
            )
            // Même demande renvoyée : la partie existe déjà, rien n'est dupliqué.
            assertEquals(CommandOutcome.Applied, repository.apply(id, GameCommand.Rematch(rematch, NextStarter.Rotate)))
            val snapshot = repository.observe(rematch).first()!!
            assertEquals(listOf("B", "A"), snapshot.currentSet.lineup.map { it.id.value })
            assertEquals(listOf("Alice", "Bruno"), snapshot.teams.map { it.name }.sorted())
            assertEquals(GameConfig.Classic, snapshot.config)
            assertNotEquals(id, rematch)
        }

    @Test
    fun `match - Molkkout exige a 1-1 et a egalite de points, puis designe qui commence la belle`() =
        runTest {
            val id = repository.create(newGame.copy(matchConfig = MatchConfig.Classic))
            playPerfect(id)
            assertEquals(
                MatchStatus.NextSet(2, listOf(TeamId("B"), TeamId("A"))),
                repository.observe(id).first()!!.match,
            )
            assertEquals(CommandOutcome.Applied, repository.apply(id, GameCommand.NextSet(1)))
            // Bruno gagne la 2e manche 50 à 4 : 54 points partout, il faut un Mölkkout.
            playPerfect(id)
            val tied = repository.observe(id).first()!!
            assertEquals(MatchStatus.MolkkoutRequired(3), tied.match)
            val teams = tied.molkkoutTeams()!!
            // Série réglementaire en solo : 3 lancers chacun, A BB AA BB A.
            val order = listOf("A", "B", "B", "A", "A", "B")
            // Hors de son tour, ou au mauvais rang : refusé.
            assertEquals(
                CommandOutcome.Rejected(RejectCode.NOT_YOUR_TURN, ScoringError.NOT_YOUR_TURN),
                repository.apply(id, GameCommand.MolkkoutPlay(1, MolkkoutThrow(TeamId("B"), bruno, listOf(4)))),
            )
            assertEquals(
                CommandOutcome.Rejected(RejectCode.STALE),
                repository.apply(id, GameCommand.MolkkoutPlay(2, MolkkoutThrow(TeamId("A"), alice, listOf(12)))),
            )
            order.forEachIndexed { index, team ->
                val player = if (team == "A") alice else bruno
                val pins = if (team == "A") listOf(12) else listOf(4)
                assertEquals(
                    CommandOutcome.Applied,
                    repository.apply(
                        id,
                        GameCommand.MolkkoutPlay(index + 1, MolkkoutThrow(TeamId(team), player, pins)),
                    ),
                )
            }
            val decided = repository.observe(id).first()!!
            assertEquals(TeamId("A"), decided.molkkoutState?.winner)
            assertEquals(MatchStatus.NextSet(3, listOf(TeamId("A"), TeamId("B"))), decided.match)
            assertEquals(CommandOutcome.Rejected(RejectCode.STALE), repository.apply(id, GameCommand.MolkkoutUndo(5)))
            assertEquals(CommandOutcome.Applied, repository.apply(id, GameCommand.MolkkoutUndo(6)))
            assertEquals(MatchStatus.MolkkoutRequired(3), repository.observe(id).first()!!.match)
            assertEquals(teams, repository.observe(id).first()!!.molkkoutTeams())
        }

    @Test
    fun `commandes - un telephone joueur ne gere pas le match, et son nom est garde sur ses evenements`() =
        runTest {
            val id = repository.create(newGame.copy(matchConfig = MatchConfig.Classic))
            val aliceDevice = Author(DeviceId("tel-alice"), Role.PLAYER, alice)
            assertEquals(
                CommandOutcome.Rejected(RejectCode.FORBIDDEN),
                repository.apply(id, GameCommand.NextSet(1), aliceDevice),
            )
            assertEquals(
                CommandOutcome.Rejected(RejectCode.FORBIDDEN),
                repository.apply(
                    id,
                    GameCommand.Play(Throw(EventId("x1"), ThrowResult.Pins(listOf(7)), bruno), 0),
                    aliceDevice,
                ),
            )
            assertEquals(
                CommandOutcome.Applied,
                repository.apply(
                    id,
                    GameCommand.Play(Throw(EventId("x2"), ThrowResult.Pins(listOf(7)), alice), 0),
                    aliceDevice,
                ),
            )
            assertEquals(
                "tel-alice",
                database
                    .gameDao()
                    .observeEvents(id)
                    .first()
                    .single()
                    .authorDevice,
            )
        }
}
