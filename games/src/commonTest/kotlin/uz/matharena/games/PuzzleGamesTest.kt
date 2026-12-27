package uz.matharena.games

import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import uz.matharena.core.model.Difficulty
import uz.matharena.core.model.GradeLevel
import uz.matharena.engine.generator.TopicCodes
import uz.matharena.engine.puzzle.SudokuSize
import uz.matharena.engine.puzzle.Tangram
import uz.matharena.games.adventure.Adventure
import uz.matharena.games.common.GameRecorder
import uz.matharena.games.common.SaveStatus
import uz.matharena.games.series.SeriesIntent
import uz.matharena.games.series.SeriesKind
import uz.matharena.games.series.SeriesPhase
import uz.matharena.games.series.SeriesViewModel
import uz.matharena.games.sudoku.SudokuIntent
import uz.matharena.games.sudoku.SudokuViewModel
import uz.matharena.games.tangram.TangramIntent
import uz.matharena.games.tangram.TangramViewModel
import uz.matharena.rewards.Badge
import uz.matharena.rewards.RecordGameResult

@OptIn(ExperimentalCoroutinesApi::class)
class PuzzleGamesTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun recorder(repository: FakePracticeRepository) =
        GameRecorder(RecordGameResult(repository), repository, FixedClock, Random(4))

    @Test
    fun sudokuSolvedIsRecorded() = runTest(dispatcher) {
        val repository = FakePracticeRepository()
        val vm = SudokuViewModel(
            grade = GradeLevel(2),
            recorder = recorder(repository),
            appClock = FixedClock,
            monotonicClock = { testScheduler.currentTime },
            random = Random(1),
            computeDispatcher = dispatcher,
        )
        vm.onIntent(SudokuIntent.Start(SudokuSize.FOUR))
        runCurrent()
        val puzzle = assertNotNull(vm.state.value.puzzle)
        val empty = puzzle.givens.indices.filter { !puzzle.isGiven(it) }

        // Noto'g'ri raqam: ziddiyat ko'rsatiladi, yechilmagan.
        val first = empty.first()
        vm.onIntent(SudokuIntent.Select(first))
        val wrong = (1..4).first { it != puzzle.solution[first] }
        vm.onIntent(SudokuIntent.Enter(wrong))
        assertFalse(vm.state.value.solved)

        // Berilgan katakni tanlab bo'lmaydi.
        val given = puzzle.givens.indices.first { puzzle.isGiven(it) }
        vm.onIntent(SudokuIntent.Select(given))
        assertEquals(first, vm.state.value.selected)

        for (index in empty) {
            vm.onIntent(SudokuIntent.Select(index))
            vm.onIntent(SudokuIntent.Enter(puzzle.solution[index]))
        }
        assertTrue(vm.state.value.solved)
        assertTrue(vm.state.value.conflicts.isEmpty())
        advanceTimeBy(2_000)
        runCurrent()
        assertEquals(SaveStatus.SAVED, vm.state.value.saveStatus)
        val outcome = assertNotNull(vm.state.value.outcome)
        assertEquals(25, outcome.xp)
        assertEquals(3, outcome.coins)
        val record = repository.saved.single()
        assertEquals("sudoku", record.gameId)
        assertEquals(TopicCodes.SUDOKU, record.topicCode)
        assertEquals(1, repository.progress.value.logicCorrect)
    }

    @Test
    fun tangramLevelSolvedSavesStars() = runTest(dispatcher) {
        val repository = FakePracticeRepository()
        val stages = FakeStageRepository()
        val vm = TangramViewModel(GradeLevel(1), stages, recorder(repository), FixedClock, { testScheduler.currentTime })
        runCurrent()
        vm.onIntent(TangramIntent.OpenLevel(0))
        val level = Tangram.levels[0]

        // Nishondan tashqariga qo'yib bo'lmaydi.
        vm.onIntent(TangramIntent.SelectPiece(level.solution.first().piece))
        vm.onIntent(TangramIntent.TapCell(10, 10))
        assertTrue(vm.state.value.lastMoveRejected)

        for (placement in level.solution) {
            vm.onIntent(TangramIntent.SelectPiece(placement.piece))
            val target = Tangram.cells(Tangram.normalize(placement.vertices))
            while (Tangram.cells(placement.piece.orientations[vm.state.value.orientationOf(placement.piece)]) != target) {
                vm.onIntent(TangramIntent.Rotate)
            }
            vm.onIntent(TangramIntent.TapCell(placement.vertices.minOf { it.first }, placement.vertices.minOf { it.second }))
        }
        assertTrue(assertNotNull(vm.state.value.board).isComplete)
        runCurrent()
        assertEquals(3, stages.stars.value[TangramViewModel.stageId(level.id)])
        assertEquals(TangramViewModel.LEVEL_XP, assertNotNull(vm.state.value.outcome).xp)
        assertTrue(TangramViewModel.stageId(level.id) in vm.state.value.solvedLevels)
    }

    @Test
    fun tappingPlacedPieceTakesItBack() = runTest(dispatcher) {
        val vm = TangramViewModel(GradeLevel(1), FakeStageRepository(), recorder(FakePracticeRepository()), FixedClock, { 0L })
        runCurrent()
        vm.onIntent(TangramIntent.OpenLevel(0))
        val placement = Tangram.levels[0].solution.first { it.piece.orientations.size == 1 }
        vm.onIntent(TangramIntent.SelectPiece(placement.piece))
        val x = placement.vertices.minOf { it.first }
        val y = placement.vertices.minOf { it.second }
        vm.onIntent(TangramIntent.TapCell(x, y))
        assertTrue(placement.piece in assertNotNull(vm.state.value.board).placed)
        val cell = placement.cells.first()
        vm.onIntent(TangramIntent.SelectPiece(placement.piece))
        vm.onIntent(TangramIntent.TapCell(cell.x, cell.y))
        assertFalse(placement.piece in assertNotNull(vm.state.value.board).placed)
        assertEquals(placement.piece, vm.state.value.selectedPiece)
    }

    @Test
    fun adventureNodesUnlockInOrder() {
        val nodes = Adventure.nodes(GradeLevel(1))
        assertEquals(2 * 3 + 1, nodes.size)
        assertTrue(nodes.last().isBoss)
        assertEquals(Difficulty.EASY, nodes.first().difficulty)
        assertTrue(Adventure.isUnlocked(nodes, 0, emptyMap()))
        assertFalse(Adventure.isUnlocked(nodes, 1, emptyMap()))
        assertFalse(Adventure.isUnlocked(nodes, 1, mapOf(nodes[0].id to 0)))
        assertTrue(Adventure.isUnlocked(nodes, 1, mapOf(nodes[0].id to 1)))
        assertTrue(Adventure.nodes(GradeLevel(7)).isEmpty())
        assertEquals(uz.matharena.games.adventure.AdventureWorld.SPACE, Adventure.worldFor(GradeLevel(4)))
    }

    private fun TestScope.seriesVm(
        kind: SeriesKind,
        repository: FakePracticeRepository,
        stages: FakeStageRepository,
        topic: String? = null,
        stageId: String? = null,
        fixed: Difficulty? = null,
    ) = SeriesViewModel(
        kind = kind,
        grade = GradeLevel(1),
        testTopic = topic,
        questionCount = kind.defaultQuestionCount,
        practiceRepository = repository,
        recorder = recorder(repository),
        stageRepository = stages,
        stageId = stageId,
        fixedDifficulty = fixed,
        appClock = FixedClock,
        monotonicClock = { testScheduler.currentTime },
        random = Random(8),
    )

    @Test
    fun adventureNodeUsesFixedDifficultyAndSavesStars() = runTest(dispatcher) {
        val repository = FakePracticeRepository(difficulty = Difficulty.EASY)
        val stages = FakeStageRepository()
        val node = Adventure.nodes(GradeLevel(1))[2]
        val vm = seriesVm(SeriesKind.ADVENTURE, repository, stages, node.topicCode, node.id, node.difficulty)
        runCurrent()
        repeat(SeriesKind.ADVENTURE.defaultQuestionCount) {
            val q = assertNotNull(vm.state.value.question)
            assertEquals(Difficulty.HARD, q.difficulty, "belgilangan qiyinlik o'zgarmaydi")
            vm.onIntent(SeriesIntent.Choose(q.correctIndex))
            advanceUntilIdle()
        }
        assertEquals(SeriesPhase.FINISHED, vm.state.value.phase)
        assertEquals(3, stages.stars.value[node.id])
        assertEquals("adventure", repository.saved.single().gameId)
    }

    @Test
    fun lostBossNodeGivesNoStars() = runTest(dispatcher) {
        val stages = FakeStageRepository()
        val vm = seriesVm(SeriesKind.BOSS, FakePracticeRepository(), stages, stageId = "adv.g1.boss")
        runCurrent()
        repeat(3) {
            val q = assertNotNull(vm.state.value.question)
            vm.onIntent(SeriesIntent.Choose((q.correctIndex + 1) % 4))
            advanceUntilIdle()
        }
        assertEquals(false, assertNotNull(vm.state.value.result).won)
        assertEquals(0, stages.stars.value["adv.g1.boss"])
    }

    @Test
    fun pizzaAcceptsSliceCount() = runTest(dispatcher) {
        val repository = FakePracticeRepository()
        val vm = seriesVm(SeriesKind.PIZZA, repository, FakeStageRepository())
        runCurrent()
        val q = assertNotNull(vm.state.value.question)
        assertEquals(TopicCodes.FRACTION_PIZZA, q.topicCode)
        vm.onIntent(SeriesIntent.SubmitValue(q.answer))
        assertEquals(true, vm.state.value.reveal?.isCorrect)
        advanceUntilIdle()
        val next = assertNotNull(vm.state.value.question)
        val wrong = (0..20).first { it != next.answer && it !in next.choices }
        vm.onIntent(SeriesIntent.SubmitValue(wrong))
        assertEquals(false, vm.state.value.reveal?.isCorrect)
        assertEquals(-1, vm.state.value.reveal?.chosenIndex)
        assertNull(vm.state.value.result)
    }

    @Test
    fun badgeForLogicStillCountsPuzzles() {
        assertTrue(uz.matharena.engine.topic.TopicCatalog.isLogic(TopicCodes.SUDOKU))
        assertTrue(uz.matharena.engine.topic.TopicCatalog.isLogic(TopicCodes.TANGRAM))
        assertFalse(uz.matharena.engine.topic.TopicCatalog.isLogic(TopicCodes.FRACTION_PIZZA))
        assertEquals(16, Badge.entries.size)
    }
}
