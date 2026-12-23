package com.yogistudio.molkkyboard.feature.game

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import app.cash.turbine.test
import com.yogistudio.molkkyboard.core.data.CommandGateway
import com.yogistudio.molkkyboard.core.data.GamePlayer
import com.yogistudio.molkkyboard.core.data.GameTeam
import com.yogistudio.molkkyboard.core.data.JournalStatsRepository
import com.yogistudio.molkkyboard.core.data.NewGame
import com.yogistudio.molkkyboard.core.data.RoomGameRepository
import com.yogistudio.molkkyboard.core.data.RoomPlayerRepository
import com.yogistudio.molkkyboard.core.data.SettingsRepository
import com.yogistudio.molkkyboard.core.data.memberKey
import com.yogistudio.molkkyboard.core.database.MolkkyBoardDatabase
import com.yogistudio.molkkyboard.core.designsystem.component.MOLKKOUT_FORMATION
import com.yogistudio.molkkyboard.core.model.GameConfig
import com.yogistudio.molkkyboard.core.model.GameModeRef
import com.yogistudio.molkkyboard.core.model.InputMode
import com.yogistudio.molkkyboard.core.model.KillerOptions
import com.yogistudio.molkkyboard.core.model.MissPenalty
import com.yogistudio.molkkyboard.core.model.PlayerId
import com.yogistudio.molkkyboard.core.model.TeamId
import com.yogistudio.molkkyboard.core.model.TeamLineup
import com.yogistudio.molkkyboard.core.model.UserSettings
import com.yogistudio.molkkyboard.core.scoring.Draw
import com.yogistudio.molkkyboard.core.scoring.DrawResult
import com.yogistudio.molkkyboard.core.scoring.EventId
import com.yogistudio.molkkyboard.core.scoring.MatchConfig
import com.yogistudio.molkkyboard.core.scoring.NextStarter
import com.yogistudio.molkkyboard.core.scoring.ScoringError
import com.yogistudio.molkkyboard.core.scoring.Throw
import com.yogistudio.molkkyboard.core.scoring.ThrowResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.filterNot
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

@OptIn(ExperimentalCoroutinesApi::class)
// Un cas par comportement de l'écran de jeu, sur la même base en mémoire : la classe grandit avec les modes de jeu.
@Suppress("LargeClass")
@RunWith(RobolectricTestRunner::class)
class GameViewModelTest {
    private val ids = AtomicInteger()
    private lateinit var database: MolkkyBoardDatabase
    private lateinit var games: RoomGameRepository
    private val settings = FakeSettings()
    private lateinit var gameId: String
    private val clock = AtomicLong()

    private val alice = PlayerId("alice")
    private val bruno = PlayerId("bruno")

    @Before
    fun setUp() =
        runBlocking {
            Dispatchers.setMain(UnconfinedTestDispatcher())
            val context: Context = ApplicationProvider.getApplicationContext()
            database =
                Room
                    .inMemoryDatabaseBuilder(context, MolkkyBoardDatabase::class.java)
                    .setDriver(AndroidSQLiteDriver())
                    .build()
            games =
                RoomGameRepository(database.gameDao(), { clock.incrementAndGet() }, { "id-${ids.incrementAndGet()}" })
            gameId =
                games.create(
                    NewGame(
                        config = GameConfig.Classic,
                        matchConfig = MatchConfig(setsToWin = 1),
                        lineup = listOf(TeamLineup(TeamId("A"), listOf(alice)), TeamLineup(TeamId("B"), listOf(bruno))),
                        teams =
                            listOf(
                                GameTeam(TeamId("A"), "Alice", 0, memberKey = memberKey(listOf(alice))),
                                GameTeam(TeamId("B"), "Bruno", 1, memberKey = memberKey(listOf(bruno))),
                            ),
                        players = listOf(GamePlayer(alice, "Alice"), GamePlayer(bruno, "Bruno")),
                    ),
                )
        }

    @After
    fun tearDown() {
        // Les coroutines des ViewModels (annonces, record) se terminent avant la fermeture de la base.
        runBlocking { viewModels.forEach { it.viewModelScope.coroutineContext[Job]?.cancelAndJoin() } }
        database.close()
        Dispatchers.resetMain()
    }

    private val viewModels = mutableListOf<GameViewModel>()

    private fun viewModel() =
        GameViewModel(
            SavedStateHandle(mapOf(GameViewModel.GAME_ID to gameId)),
            games,
            CommandGateway(games, null),
            settings,
            { "ev-${ids.incrementAndGet()}" },
            JournalStatsRepository(games),
            RoomPlayerRepository(database.playerDao()) { 1L },
        ).also(viewModels::add)

    /** Effets visuels seulement : les annonces vocales ont leurs propres tests. */
    private fun GameViewModel.gameEffects() = effectFlow.filterNot { it is GameEffect.Announce }

    private suspend fun play(vararg pins: Int) =
        games.append(
            gameId,
            Throw(EventId("p-${ids.incrementAndGet()}"), ThrowResult.Pins(pins.toList())),
        )

    /** Dernier état qui vérifie [predicate] (les mises à jour de Room arrivent en plusieurs émissions). */
    private suspend fun GameViewModel.awaitState(predicate: (GameUiState) -> Boolean): GameUiState =
        state.first {
            !it.loading &&
                predicate(it)
        }

    @Test
    fun `apercu puis validation d'un lancer`() =
        runTest {
            val vm = viewModel()
            backgroundScope.launchCollect(vm)
            vm.togglePin(7, true)
            val preview = vm.awaitState { it.selection != Selection.None }
            assertEquals(Preview(PreviewKind.POINTS, 7, 7), preview.preview)
            assertTrue(preview.canValidate)
            vm.gameEffects().test {
                vm.validate()
                // N2 : la quille touchée accompagne l'effet, pour s'envoler de la grille.
                assertEquals(setOf(7), (awaitItem() as GameEffect.Validated).pins)
            }
            val after = vm.awaitState { it.currentTeam?.name == "Bruno" }
            assertEquals(7, after.teams.first { it.name == "Alice" }.score)
            assertEquals(Selection.None, after.selection)
        }

    @Test
    fun `carte Prets a jouer - premieres parties seulement, ne plus afficher retenu`() =
        runTest {
            val vm = viewModel()
            backgroundScope.launchCollect(vm)
            assertTrue(vm.awaitState { true }.readyCard)
            vm.startPlaying(neverAgain = false)
            assertFalse(vm.awaitState { !it.readyCard }.readyCard)
            assertEquals(1, settings.settings.value.gamesStarted)
            // Après 3 parties, la carte ne s'affiche plus d'office ; « Ne plus afficher » la coupe tout de suite.
            assertTrue(
                settings.settings.value
                    .copy(gamesStarted = 3)
                    .let { !it.showReadyCard },
            )
            assertTrue(
                settings.settings.value
                    .copy(gamesStarted = 3, readyCard = true)
                    .showReadyCard,
            )
            vm.startPlaying(neverAgain = true)
            assertEquals(false, settings.settings.value.readyCard)
        }

    @Test
    fun `carte Prets a jouer absente une fois la partie commencee`() =
        runTest {
            play(5)
            val vm = viewModel()
            backgroundScope.launchCollect(vm)
            assertFalse(vm.awaitState { it.currentTeam?.name == "Bruno" }.readyCard)
        }

    @Test
    fun `rien n'est enregistre sans selection`() =
        runTest {
            val vm = viewModel()
            backgroundScope.launchCollect(vm)
            vm.validate()
            assertEquals(
                0,
                games
                    .observe(gameId)
                    .first()!!
                    .currentSet.log.size,
            )
        }

    @Test
    fun `rate selectionne puis valide`() =
        runTest {
            val vm = viewModel()
            backgroundScope.launchCollect(vm)
            vm.toggleMiss()
            assertEquals(PreviewKind.MISS, vm.awaitState { it.selection == Selection.Miss }.preview.kind)
            vm.toggleMiss()
            assertEquals(Selection.None, vm.awaitState { it.selection == Selection.None }.selection)
            vm.toggleMiss()
            vm.validate()
            assertEquals(
                1,
                vm
                    .awaitState { it.currentTeam?.name == "Bruno" }
                    .teams
                    .first { it.name == "Alice" }
                    .misses,
            )
        }

    @Test
    fun `depassement retour a 25`() =
        runTest {
            listOf(12, 12, 12, 9).forEach {
                play(it)
                play(1)
            }
            val vm = viewModel()
            backgroundScope.launchCollect(vm)
            vm.togglePin(9, true)
            assertEquals(PreviewKind.OVERSHOOT, vm.awaitState { it.selection != Selection.None }.preview.kind)
            vm.gameEffects().test {
                vm.validate()
                assertEquals(GameEffect.Validated("Alice", 9), awaitItem().withoutPins())
                val overshoot = awaitItem() as GameEffect.Overshoot
                assertEquals(25, overshoot.resetTo)
                // C'est le joueur qui a dépassé qui est mis en scène, pas le suivant.
                assertEquals("Alice", overshoot.team?.name)
                assertTrue(overshoot.from > 50)
            }
        }

    @Test
    fun `victoire la partie est close puis l'annulation la rouvre`() =
        runTest {
            listOf(12, 12, 12, 9).forEach {
                play(it)
                play(1)
            }
            val vm = viewModel()
            backgroundScope.launchCollect(vm)
            vm.togglePin(5, true)
            assertEquals(PreviewKind.WIN, vm.awaitState { it.selection != Selection.None }.preview.kind)
            vm.gameEffects().test {
                vm.validate()
                assertEquals(GameEffect.Validated("Alice", 5), awaitItem().withoutPins())
                assertEquals("Alice", (awaitItem() as GameEffect.Won).name)
            }
            val finished = vm.awaitState { it.finished }
            assertEquals("Alice", finished.winnerName)
            // La clôture est écrite après l'animation de victoire : on attend qu'elle arrive.
            assertNull(games.observeOngoingGameId().first { it == null })
            vm.undo()
            vm.awaitState { !it.finished }
            // La réouverture est écrite juste après l'annulation : on attend qu'elle arrive.
            assertEquals(gameId, games.observeOngoingGameId().first { it == gameId })
        }

    @Test
    fun `saisie rapide directe du score`() =
        runTest {
            val vm = viewModel()
            backgroundScope.launchCollect(vm)
            vm.setInputMode(InputMode.QUICK)
            assertEquals(InputMode.QUICK, vm.awaitState { it.inputMode == InputMode.QUICK }.inputMode)
            vm.selectQuick(3)
            assertEquals(
                Preview(PreviewKind.POINTS, 3, 3),
                vm.awaitState { it.selection == Selection.Quick(3) }.preview,
            )
            vm.validate()
            assertEquals(
                3,
                vm
                    .awaitState { it.currentTeam?.name == "Bruno" }
                    .teams
                    .first { it.name == "Alice" }
                    .score,
            )
        }

    @Test
    fun `abandon`() =
        runTest {
            val vm = viewModel()
            backgroundScope.launchCollect(vm)
            vm.abandon()
            assertTrue(vm.awaitState { it.abandoned }.abandoned)
            // La clôture est écrite juste après l'abandon : on l'attend.
            assertNull(games.observeOngoingGameId().first { it == null })
        }

    @Test
    fun `tour courant et avertissement au deuxieme rate`() =
        runTest {
            val vm = viewModel()
            backgroundScope.launchCollect(vm)
            assertEquals(1, vm.awaitState { true }.round)
            play()
            play(1)
            play()
            val second = vm.awaitState { it.round == 2 && it.currentTeam?.name == "Bruno" }
            assertEquals(false, second.missWarning)
            assertEquals(null, second.missPenalty)
            play(1)
            val warned = vm.awaitState { it.round == 3 }
            assertEquals("Alice", warned.currentTeam?.name)
            assertTrue(warned.missWarning)
            // N3 : la carte annonce la sanction qui attend le joueur (règles officielles : élimination).
            assertEquals(MissPenalty.Eliminate, warned.missPenalty)
        }

    @Test
    fun `douze avec la quille 12 seule puis strike des 12 quilles`() =
        runTest {
            val vm = viewModel()
            backgroundScope.launchCollect(vm)
            vm.gameEffects().test {
                vm.togglePin(12, true)
                vm.awaitState { it.selection != Selection.None }
                vm.validate()
                assertEquals(GameEffect.Validated("Alice", 12), awaitItem().withoutPins())
                assertEquals(GameEffect.Twelve(strike = false), awaitItem())
                vm.awaitState { it.currentTeam?.name == "Bruno" }
                (1..12).forEach { vm.togglePin(it, true) }
                vm.awaitState { (it.selection as? Selection.Pins)?.pins?.size == 12 }
                vm.validate()
                assertEquals(GameEffect.Validated("Bruno", 12), awaitItem().withoutPins())
                assertEquals(GameEffect.Twelve(strike = true), awaitItem())
            }
        }

    @Test
    fun `un douze gagnant claque avant la victoire, un douze qui depasse ne se celebre pas`() =
        runTest {
            listOf(12, 12, 12).forEach {
                play(it)
                play(1)
            }
            play(1, 2)
            play(1)
            val vm = viewModel()
            backgroundScope.launchCollect(vm)
            vm.gameEffects().test {
                vm.togglePin(12, true)
                vm.awaitState { it.selection != Selection.None }
                vm.validate()
                assertEquals(GameEffect.Validated("Alice", 12), awaitItem().withoutPins())
                assertEquals(GameEffect.Twelve(strike = false), awaitItem())
                assertEquals("Alice", (awaitItem() as GameEffect.Won).name)
                assertNull(games.observeOngoingGameId().first { it == null })
                vm.undo()
                vm.awaitState { !it.finished }
                // La partie rouverte prouve que le ViewModel a traité l'annulation : sans cette attente, Room peut
                // livrer l'annulation et le lancer suivant ensemble, qui se traitent alors comme un rattrapage.
                assertEquals(gameId, games.observeOngoingGameId().first { it == gameId })
                // Lancers arrivés par le journal (comme d'un autre téléphone) : ils se jouent aussi.
                play(1, 2, 3, 4, 5, 6, 7)
                assertEquals(GameEffect.Validated("Alice", 7), awaitItem().withoutPins())
                play(1)
                assertEquals(GameEffect.Validated("Bruno", 1), awaitItem().withoutPins())
                vm.awaitState { it.currentTeam?.name == "Alice" && it.teams.first().score == 45 }
                vm.togglePin(12, true)
                vm.awaitState { it.selection != Selection.None }
                vm.validate()
                assertEquals(GameEffect.Validated("Alice", 12), awaitItem().withoutPins())
                val overshoot = awaitItem() as GameEffect.Overshoot
                assertEquals(25, overshoot.resetTo)
                // C'est le joueur qui a dépassé qui est mis en scène, pas le suivant.
                assertEquals("Alice", overshoot.team?.name)
                assertTrue(overshoot.from > 50)
                expectNoEvents()
            }
        }

    @Test
    fun `elimination au troisieme rate puis annulation qui la defait`() =
        runTest {
            play()
            play(1)
            play()
            play(1)
            val vm = viewModel()
            backgroundScope.launchCollect(vm)
            vm.gameEffects().test {
                vm.toggleMiss()
                assertEquals(PreviewKind.ELIMINATION, vm.awaitState { it.selection == Selection.Miss }.preview.kind)
                vm.validate()
                assertEquals(GameEffect.Validated("Alice", 0), awaitItem().withoutPins())
                val eliminated = awaitItem() as GameEffect.Eliminated
                assertEquals("Alice", eliminated.team.name)
                assertEquals(3, eliminated.missLimit)
                // Il ne reste que Bruno : l'élimination s'enchaîne avec sa victoire.
                assertEquals("Bruno", (awaitItem() as GameEffect.Won).name)
                vm.awaitState { it.finished }
                vm.undo()
                val cancelled = awaitItem() as GameEffect.EliminationCancelled
                assertEquals("Alice", cancelled.team.name)
            }
            val back = vm.awaitState { !it.finished }
            assertEquals(false, back.teams.first { it.name == "Alice" }.out)
        }

    @Test
    fun `mort subite - tension des 39, depassement qui elimine avec le tampon Depasse, annulation`() =
        runTest {
            gameId =
                games.create(
                    NewGame(
                        config = GameConfig.Classic.copy(gameMode = GameModeRef.SuddenDeath),
                        matchConfig = MatchConfig(setsToWin = 1),
                        lineup = listOf(TeamLineup(TeamId("A"), listOf(alice)), TeamLineup(TeamId("B"), listOf(bruno))),
                        teams =
                            listOf(
                                GameTeam(TeamId("A"), "Alice", 0, memberKey = memberKey(listOf(alice))),
                                GameTeam(TeamId("B"), "Bruno", 1, memberKey = memberKey(listOf(bruno))),
                            ),
                        players = listOf(GamePlayer(alice, "Alice"), GamePlayer(bruno, "Bruno")),
                    ),
                )
            listOf(12, 12, 12, 9).forEach {
                play(it)
                play(1)
            }
            val vm = viewModel()
            backgroundScope.launchCollect(vm)
            // Alice à 45 : un lancer peut la faire dépasser, la carte bat (le seuil de 39 est testé dans le moteur).
            val tense = vm.awaitState { it.currentTeam?.score == 45 }
            assertEquals("sudden-death", tense.gameMode)
            assertTrue(tense.overshootWarning)
            assertFalse(tense.teams.first { it.name == "Bruno" }.out)
            vm.gameEffects().test {
                vm.togglePin(9, true)
                val preview = vm.awaitState { it.selection != Selection.None }.preview
                assertEquals(PreviewKind.OVERSHOOT_ELIMINATION, preview.kind)
                vm.validate()
                assertEquals(GameEffect.Validated("Alice", 9), awaitItem().withoutPins())
                // Pas de retour à 25 : l'élimination, marquée « dépassé », puis la victoire de Bruno.
                val eliminated = awaitItem() as GameEffect.Eliminated
                assertEquals("Alice", eliminated.team.name)
                assertEquals(50, eliminated.overshootTarget)
                assertEquals("Bruno", (awaitItem() as GameEffect.Won).name)
                vm.awaitState { it.finished }
                vm.undo()
                assertEquals(50, (awaitItem() as GameEffect.EliminationCancelled).overshootTarget)
            }
        }

    @Test
    fun `duel molkkout - tirage, lancers alternes, victoire au plus gros total`() =
        runTest {
            gameId =
                games.create(
                    NewGame(
                        config = GameConfig.Classic.copy(gameMode = GameModeRef.Molkkout),
                        matchConfig = MatchConfig(setsToWin = 1),
                        lineup = listOf(TeamLineup(TeamId("A"), listOf(alice)), TeamLineup(TeamId("B"), listOf(bruno))),
                        teams =
                            listOf(
                                GameTeam(TeamId("A"), "Alice", 0, memberKey = memberKey(listOf(alice))),
                                GameTeam(TeamId("B"), "Bruno", 1, memberKey = memberKey(listOf(bruno))),
                            ),
                        players = listOf(GamePlayer(alice, "Alice"), GamePlayer(bruno, "Bruno")),
                    ),
                )
            val vm = viewModel()
            backgroundScope.launchCollect(vm)
            val waiting = vm.awaitState { it.duel != null }
            assertTrue(waiting.duel!!.awaitingDraw)
            assertTrue(waiting.duel!!.canDraw)
            assertEquals(MOLKKOUT_FORMATION, waiting.pinFormation)
            // Aucun lancer avant le tirage.
            vm.togglePin(6, true)
            assertFalse(vm.awaitState { it.selection != Selection.None }.canValidate)
            vm.togglePin(6, false)
            vm.gameEffects().test {
                vm.drawStarter(TeamId("B"))
                assertEquals(GameEffect.StarterDrawn("Bruno", 1), awaitItem())
                val started = vm.awaitState { it.duel?.awaitingDraw == false }
                assertEquals("Bruno", started.currentTeam?.name)
                assertEquals(1, started.duel!!.throwNumber)
                assertEquals(3, started.duel!!.throwsPerTeam)
                // B A A B B A : Bruno 6 + 4 + 0 = 10, Alice 12 + 12 + 2 = 26.
                listOf(
                    listOf(6),
                    listOf(12),
                    listOf(12),
                    listOf(4),
                    listOf(),
                    listOf(6, 8),
                ).forEach { play(*it.toIntArray()) }
                val won = vm.awaitState { it.finished }
                assertEquals("Alice", won.winnerName)
                assertNull(won.end?.curve)
                cancelAndIgnoreRemainingEvents()
            }
        }

    /** Partie de Killer à deux vies : Alice a la quille 5, Bruno la 7. */
    private suspend fun killerGame() {
        gameId =
            games.create(
                NewGame(
                    config = GameConfig.Classic.copy(gameMode = GameModeRef.Killer, killer = KillerOptions(lives = 2)),
                    matchConfig = MatchConfig(setsToWin = 1),
                    lineup = listOf(TeamLineup(TeamId("A"), listOf(alice)), TeamLineup(TeamId("B"), listOf(bruno))),
                    teams =
                        listOf(
                            GameTeam(TeamId("A"), "Alice", 0, memberKey = memberKey(listOf(alice))),
                            GameTeam(TeamId("B"), "Bruno", 1, memberKey = memberKey(listOf(bruno))),
                        ),
                    players = listOf(GamePlayer(alice, "Alice"), GamePlayer(bruno, "Bruno")),
                ),
            )
    }

    private val killerPins = mapOf(TeamId("A") to 5, TeamId("B") to 7)

    @Test
    fun `killer - tirage, tueur, vies perdues, dernier en vie`() =
        runTest {
            killerGame()
            settings.setInputMode(InputMode.QUICK)
            val vm = viewModel()
            backgroundScope.launchCollect(vm)
            val waiting = vm.awaitState { it.killer != null }
            assertTrue(waiting.killer!!.awaitingDraw)
            assertTrue(waiting.killer!!.canDraw)
            assertEquals("le Killer impose la grille", InputMode.PINS, waiting.inputMode)
            vm.togglePin(5, true)
            assertFalse(vm.awaitState { it.selection != Selection.None }.canValidate)
            vm.togglePin(5, false)
            vm.gameEffects().filterNot { it is GameEffect.Validated }.test {
                vm.drawPins(killerPins)
                val drawn = awaitItem() as GameEffect.PinsDrawn
                assertEquals(listOf(5, 7), drawn.teams.map { it.killer?.pin })

                // Alice s'arme : ce lancer ne tue pas encore.
                play(5, 7)
                val armed = awaitItem() as GameEffect.KillerStrike
                assertEquals("Alice", armed.armed?.name)
                assertEquals(emptyList<TeamUi>(), armed.hurt)
                play(3)

                // Blessée en touchant Bruno : une vie chacun.
                play(5, 7)
                val hurt = awaitItem() as GameEffect.KillerStrike
                assertNull(hurt.armed)
                assertEquals(listOf("Alice" to 1, "Bruno" to 1), hurt.hurt.map { it.name to it.score })
                play(1)

                vm.awaitState { it.currentTeam?.name == "Alice" && it.currentTeam?.score == 1 }
                vm.togglePin(7, true)
                val preview = vm.awaitState { it.selection != Selection.None }.preview
                assertEquals(KillerOutcome(victims = listOf("Bruno"), win = true), preview.killer)
                vm.togglePin(7, false)

                play(7)
                val out = awaitItem() as GameEffect.Eliminated
                assertEquals("Bruno", out.team.name)
                assertTrue(out.outOfLives)
                assertNull(out.overshootTarget)
                assertEquals(5, (awaitItem() as GameEffect.Won).target)
                cancelAndIgnoreRemainingEvents()
            }
            val won = vm.awaitState { it.finished }
            assertEquals("Alice", won.winnerName)
            assertNull(won.end?.curve)
            assertEquals(
                2,
                won.teams
                    .first { it.name == "Alice" }
                    .killer
                    ?.taken,
            )
        }

    @Test
    fun `killer - toucher un adversaire sans etre tueur - l'apercu et le deroule disent pourquoi`() =
        runTest {
            killerGame()
            games.append(gameId, Draw(EventId("draw"), DrawResult.Pins(killerPins)))
            val vm = viewModel()
            backgroundScope.launchCollect(vm)
            vm.awaitState { it.currentTeam?.killer != null }
            vm.togglePin(7, true)
            val preview = vm.awaitState { it.selection != Selection.None }.preview
            assertEquals(KillerOutcome(unarmed = true), preview.killer)
            vm.togglePin(7, false)
            play(7)
            val after = vm.awaitState { it.currentTeam?.name == "Bruno" }
            assertEquals(2, after.currentTeam?.score)
            assertEquals(
                KillerOutcome(unarmed = true),
                after.log
                    .flatMap { it.items }
                    .last { it.kind == LogKind.THROW }
                    .killer,
            )
        }

    @Test
    fun `killer - trois rates coutent une vie, le deroule montre l'effet de chaque lancer`() =
        runTest {
            killerGame()
            games.append(gameId, Draw(EventId("draw"), DrawResult.Pins(killerPins)))
            play()
            play(7)
            play()
            play(5)
            val vm = viewModel()
            backgroundScope.launchCollect(vm)
            assertTrue(vm.awaitState { it.currentTeam?.misses == 2 }.missWarning)
            vm.toggleMiss()
            val preview = vm.awaitState { it.selection == Selection.Miss }.preview
            assertEquals(KillerOutcome(misses = 3, missedLife = true), preview.killer)
            play()
            val log = vm.awaitState { s -> s.log.sumOf { it.items.size } == 6 }.log.flatMap { it.items }
            val draw = log.first { it.kind == LogKind.DRAW }
            assertEquals(listOf("Alice" to 5, "Bruno" to 7), draw.drawnPins)
            assertEquals(KillerOutcome(misses = 3, missedLife = true), log.last { it.kind == LogKind.THROW }.killer)
            // Bruno s'est armé, puis a fait tomber la quille d'Alice.
            assertEquals(
                listOf(KillerOutcome(armed = true), KillerOutcome(victims = listOf("Alice"))),
                log.filter { it.teamName == "Bruno" }.map { it.killer },
            )
        }

    @Test
    fun `en mode Ludique sans elimination l'apercu du troisieme rate n'elimine pas`() =
        runTest {
            gameId =
                games.create(
                    NewGame(
                        config = GameConfig.Playful,
                        matchConfig = MatchConfig(setsToWin = 1),
                        lineup = listOf(TeamLineup(TeamId("A"), listOf(alice)), TeamLineup(TeamId("B"), listOf(bruno))),
                        teams =
                            listOf(
                                GameTeam(TeamId("A"), "Alice", 0, memberKey = memberKey(listOf(alice))),
                                GameTeam(TeamId("B"), "Bruno", 1, memberKey = memberKey(listOf(bruno))),
                            ),
                        players = listOf(GamePlayer(alice, "Alice"), GamePlayer(bruno, "Bruno")),
                    ),
                )
            play()
            play(1)
            play()
            play(1)
            val vm = viewModel()
            backgroundScope.launchCollect(vm)
            val calm = vm.awaitState { it.currentTeam?.name == "Alice" }
            assertEquals(false, calm.missWarning)
            assertEquals(null, calm.missPenalty)
            vm.toggleMiss()
            val preview = vm.awaitState { it.selection == Selection.Miss }.preview
            assertEquals(Preview(PreviewKind.MISS, misses = 3), preview)
        }

    @Test
    fun `tableau des scores classe par score, hors jeu en bas`() =
        runTest {
            play(5)
            play(9)
            val vm = viewModel()
            backgroundScope.launchCollect(vm)
            val state = vm.awaitState { it.round == 2 }
            assertEquals(listOf("Bruno", "Alice"), state.scoreboard.map { it.name })
            assertEquals(41, state.scoreboard.first().remaining)
            assertEquals(listOf("Alice"), state.teams.first().members)
        }

    /** Joue un lancer et renvoie son identifiant (pour le corriger ou le supprimer ensuite). */
    private suspend fun throwId(vararg pins: Int): EventId {
        val id = EventId("p-${ids.incrementAndGet()}")
        games.append(gameId, Throw(id, ThrowResult.Pins(pins.toList())))
        return id
    }

    @Test
    fun `deroule groupe par tour, avec attribution et depassement`() =
        runTest {
            listOf(12, 12, 12, 9).forEach {
                play(it)
                play(1)
            }
            play(9)
            val vm = viewModel()
            backgroundScope.launchCollect(vm)
            val log = vm.awaitState { it.round == 5 }.log
            assertEquals(listOf(1, 2, 3, 4, 5), log.map { it.round })
            assertEquals(listOf("Alice", "Bruno"), log.first().items.map { it.teamName })
            assertEquals(listOf("Alice" to 12, "Bruno" to 1), log.first().standings)
            assertEquals(listOf("Alice" to 25, "Bruno" to 4), log.last().standings)
            val overshoot = log.last().items.single()
            assertEquals(LogKind.THROW, overshoot.kind)
            assertEquals(45, overshoot.scoreBefore)
            assertEquals(25, overshoot.scoreAfter)
            assertTrue(overshoot.editable)
        }

    @Test
    fun `corriger un ancien lancer recalcule tout, une correction qui finirait la partie plus tot est refusee`() =
        runTest {
            val first = throwId(12)
            play(1)
            listOf(12, 12, 9).forEach {
                play(it)
                play(1)
            }
            val overshoot = throwId(9)
            play(1)
            val vm = viewModel()
            backgroundScope.launchCollect(vm)
            assertEquals(
                25,
                vm
                    .awaitState { it.round == 6 }
                    .teams
                    .first()
                    .score,
            )
            vm.gameEffects().test {
                // 45 + 5 = 50 : Alice aurait gagné, et le lancer de Bruno qui suit n'aurait pas eu lieu.
                vm.correct(overshoot, ThrowResult.Pins(listOf(5)))
                assertEquals(GameEffect.EditRefused(ScoringError.CORRECTION_INVALIDATES_LOG), awaitItem())
                vm.correct(first, ThrowResult.Pins(listOf(2)))
                assertEquals(GameEffect.Edited, awaitItem())
            }
            // 2 + 12 + 12 + 9 = 35, puis 9 : 44, le retour à 25 a disparu.
            assertEquals(
                44,
                vm
                    .awaitState { it.teams.first().score == 44 }
                    .teams
                    .first()
                    .score,
            )
        }

    @Test
    fun `supprimer le lancer gagnant rouvre la partie`() =
        runTest {
            listOf(12, 12, 12, 9).forEach {
                play(it)
                play(1)
            }
            val vm = viewModel()
            backgroundScope.launchCollect(vm)
            vm.togglePin(5, true)
            vm.awaitState { it.selection != Selection.None }
            vm.gameEffects().test {
                vm.validate()
                assertEquals(GameEffect.Validated("Alice", 5), awaitItem().withoutPins())
                assertEquals("Alice", (awaitItem() as GameEffect.Won).name)
                val finished = vm.awaitState { it.finished }
                // La partie est close juste après la victoire.
                assertNull(games.observeOngoingGameId().first { it == null })
                vm.delete(
                    finished.log
                        .last()
                        .items
                        .last()
                        .id,
                )
                assertEquals(GameEffect.Edited, awaitItem())
            }
            assertEquals("Alice", vm.awaitState { !it.finished }.currentTeam?.name)
            // La réouverture suit le nouvel état observé, un instant après « Corrigé ».
            assertEquals(gameId, games.observeOngoingGameId().first { it != null })
        }

    @Test
    fun `une correction qui annule une elimination la rejoue a l'envers et rouvre la partie`() =
        runTest {
            val firstMiss = throwId()
            play(1)
            play()
            play(1)
            play()
            val vm = viewModel()
            backgroundScope.launchCollect(vm)
            vm.awaitState { it.finished }
            games.close(gameId)
            vm.gameEffects().test {
                vm.correct(firstMiss, ThrowResult.Pins(listOf(3)))
                // « Corrigé » vient de l'action ; l'élimination défaite, du nouvel état (dans un ordre libre).
                val received = listOf(awaitItem(), awaitItem())
                assertTrue(GameEffect.Edited in received)
                assertEquals(
                    "Alice",
                    received
                        .filterIsInstance<GameEffect.EliminationCancelled>()
                        .single()
                        .team.name,
                )
            }
            val state = vm.awaitState { !it.finished }
            assertEquals(3, state.teams.first { it.name == "Alice" }.score)
            assertEquals(gameId, games.observeOngoingGameId().first { it != null })
        }

    @Test
    fun `changer l'ordre entre deux tours, ou au tour suivant si on est en plein tour`() =
        runTest {
            val vm = viewModel()
            backgroundScope.launchCollect(vm)
            assertTrue(vm.awaitState { true }.betweenRounds)
            vm.gameEffects().test {
                vm.reorder(listOf(TeamId("B"), TeamId("A")))
                assertEquals(GameEffect.OrderChanged, awaitItem())
                assertEquals("Bruno", vm.awaitState { it.currentTeam?.name == "Bruno" }.currentTeam?.name)
                play(3)
                assertEquals(GameEffect.Validated("Bruno", 3), awaitItem().withoutPins())
                assertEquals(false, vm.awaitState { it.currentTeam?.name == "Alice" }.betweenRounds)
                // En plein tour : le nouvel ordre est prévu, puis appliqué dès la fin du tour.
                vm.reorder(listOf(TeamId("A"), TeamId("B")))
                assertEquals(GameEffect.OrderScheduled(2), awaitItem())
                assertEquals(listOf(TeamId("A"), TeamId("B")), vm.awaitState { it.pendingOrder != null }.pendingOrder)
                vm.togglePin(4, true)
                vm.awaitState { it.selection != Selection.None }
                vm.validate()
                assertEquals(GameEffect.Validated("Alice", 4), awaitItem().withoutPins())
                assertEquals(GameEffect.OrderChanged, awaitItem())
            }
            val state = vm.awaitState { it.round == 2 && it.pendingOrder == null && it.currentTeam?.name == "Alice" }
            assertEquals(listOf("Alice", "Bruno"), state.teams.map { it.name })
        }

    @Test
    fun `un retardataire rejoint la partie a 0 en fin d'ordre`() =
        runTest {
            play(5)
            val vm = viewModel()
            backgroundScope.launchCollect(vm)
            vm.awaitState { it.currentTeam?.name == "Bruno" }
            vm.gameEffects().test {
                vm.addLatePlayer("  Chloé ")
                assertEquals(GameEffect.PlayerJoined("Chloé"), awaitItem())
            }
            val state = vm.awaitState { it.teams.size == 3 && it.teams.last().name == "Chloé" }
            assertEquals(listOf("Alice", "Bruno", "Chloé"), state.teams.map { it.name })
            assertEquals(0, state.teams.last().score)
            assertEquals(2, state.teams.last().colorIndex)
            play(1)
            assertEquals("Chloé", vm.awaitState { it.currentTeam?.name == "Chloé" }.currentTeam?.name)
            assertEquals(1, vm.awaitState { true }.round)
        }

    @Test
    fun `retirer un joueur, le dernier en lice gagne`() =
        runTest {
            val vm = viewModel()
            backgroundScope.launchCollect(vm)
            val state = vm.awaitState { true }
            vm.gameEffects().test {
                vm.removePlayer(
                    state.teams
                        .last()
                        .memberIds
                        .single(),
                )
                assertEquals(GameEffect.PlayerLeft("Bruno"), awaitItem())
                assertEquals("Alice", (awaitItem() as GameEffect.Won).name)
            }
            assertEquals(listOf("Alice", "Bruno"), vm.awaitState { it.finished }.ranking.map { it.name })
            assertNull(games.observeOngoingGameId().first { it == null })
        }

    @Test
    fun `deplacer un element de la liste`() {
        assertEquals(listOf("B", "A", "C"), listOf("A", "B", "C").moved(0, 1))
        assertEquals(listOf("A", "C", "B"), listOf("A", "B", "C").moved(2, 1))
        assertEquals(listOf("A", "B"), listOf("A", "B").moved(1, 2))
    }

    private fun CoroutineScope.launchCollect(vm: GameViewModel) =
        launch(
            UnconfinedTestDispatcher(),
        ) { vm.state.collect {} }

    private class FakeSettings : SettingsRepository {
        override val settings = MutableStateFlow(UserSettings())

        override suspend fun setInputMode(mode: InputMode) = settings.emit(settings.value.copy(inputMode = mode))

        override suspend fun setSunlight(enabled: Boolean) = Unit

        override suspend fun setThemeMode(mode: com.yogistudio.molkkyboard.core.model.ThemeMode) = Unit

        override suspend fun setVoiceAnnouncements(enabled: Boolean) = Unit

        override suspend fun setSounds(enabled: Boolean) = Unit

        override suspend fun setVoiceRate(rate: Float) = Unit

        override suspend fun setVoiceVolume(volume: Float) = Unit

        override suspend fun setOngoingNotification(enabled: Boolean) = Unit

        override suspend fun setNotificationPrompted() = Unit

        override suspend fun setOnboardingDone(done: Boolean) = Unit

        override suspend fun setPlayfulRules(config: GameConfig) =
            settings.emit(
                settings.value.copy(playfulRules = config),
            )

        override suspend fun setReadyCard(enabled: Boolean) = settings.emit(settings.value.copy(readyCard = enabled))

        override suspend fun recordGameStarted() =
            settings.emit(settings.value.copy(gamesStarted = settings.value.gamesStarted + 1))

        override suspend fun recordLaunch() = settings.value
    }

    /** Les quilles touchées accompagnent l'effet (envol) ; les autres tests ne regardent que le nom et les points. */
    private fun GameEffect.withoutPins(): GameEffect = (this as? GameEffect.Validated)?.copy(pins = emptySet()) ?: this

    @Test
    fun `un lancer venu d'ailleurs se joue comme un lancer saisi ici, mais rouvrir la partie ne rejoue rien`() =
        runTest {
            listOf(12, 12, 12).forEach {
                play(it)
                play(1)
            }
            // Alice à 38 : il lui faudra 12.
            play(1, 2)
            val vm = viewModel()
            backgroundScope.launchCollect(vm)
            vm.awaitState { it.currentTeam?.name == "Bruno" }
            vm.gameEffects().test {
                // Rien pour l'état déjà présent à l'ouverture.
                expectNoEvents()
                play(1)
                assertEquals(GameEffect.Validated("Bruno", 1), awaitItem().withoutPins())
                // Un lancer à la fois : plusieurs lancers rattrapés d'un coup ne jouent que le résultat final.
                vm.awaitState { it.currentTeam?.name == "Alice" }
                play(12)
                assertEquals(GameEffect.Validated("Alice", 12), awaitItem().withoutPins())
                assertEquals(GameEffect.Twelve(strike = false), awaitItem())
                assertEquals("Alice", (awaitItem() as GameEffect.Won).name)
            }
        }
}
