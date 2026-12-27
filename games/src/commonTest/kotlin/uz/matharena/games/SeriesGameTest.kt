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
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import uz.matharena.core.model.Difficulty
import uz.matharena.core.model.GradeLevel
import uz.matharena.engine.game.GameConfig
import uz.matharena.engine.generator.TopicCodes
import uz.matharena.games.common.GameRecorder
import uz.matharena.games.common.SaveStatus
import uz.matharena.games.series.SeriesGame
import uz.matharena.games.series.SeriesIntent
import uz.matharena.games.series.SeriesKind
import uz.matharena.games.series.SeriesPhase
import uz.matharena.games.series.SeriesViewModel
import uz.matharena.rewards.Badge
import uz.matharena.rewards.RecordGameResult

@OptIn(ExperimentalCoroutinesApi::class)
class SeriesGameTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun session(kind: SeriesKind, count: Int = kind.defaultQuestionCount, topic: String? = "g2.add100") =
        SeriesGame(kind, count).newSession(
            GameConfig(kind.topicCode(GradeLevel(2), topic), Difficulty.EASY, 0, seed = 4, startedAtMillis = 0),
        )

    @Test
    fun topicsPerKind() {
        assertEquals("g3.mixed", SeriesKind.BRIDGE.topicCode(GradeLevel(3), null))
        assertEquals("g3.mixed", SeriesKind.BOSS.topicCode(GradeLevel(3), null))
        assertEquals(TopicCodes.LOGIC_SEQUENCE, SeriesKind.SEQUENCE.topicCode(GradeLevel(3), null))
        assertEquals(TopicCodes.LOGIC_BALANCE, SeriesKind.BALANCE.topicCode(GradeLevel(3), null))
        assertEquals("g3.divide", SeriesKind.TEST.topicCode(GradeLevel(3), "g3.divide"))
        assertEquals(Difficulty.MEDIUM, SeriesKind.BOSS.startDifficulty(Difficulty.EASY))
        assertEquals(Difficulty.EASY, SeriesKind.BRIDGE.startDifficulty(Difficulty.EASY))
    }

    @Test
    fun bridgeEndsAfterTenQuestionsWithoutRepeats() {
        val s = session(SeriesKind.BRIDGE)
        val prompts = mutableSetOf<Any>()
        var now = 0L
        while (!s.isComplete) {
            prompts += s.current.prompt
            now += 1_000
            s.answer(s.current.correctIndex, now)
            s.markQuestionShown(now)
        }
        assertEquals(10, s.answeredCount)
        assertEquals(10, prompts.size)
        assertNull(s.answer(0, now))
        val result = s.result(now)
        assertEquals(10, result.correctCount)
        assertNull(result.won)
    }

    @Test
    fun bossIsLostAfterThreeMistakes() {
        val s = session(SeriesKind.BOSS)
        repeat(3) { s.answer((s.current.correctIndex + 1) % 4, 1_000) }
        assertTrue(s.isComplete)
        assertEquals(0, s.livesLeft)
        assertEquals(false, s.result(2_000).won)
    }

    @Test
    fun bossIsWonWithLivesLeft() {
        val s = session(SeriesKind.BOSS)
        s.answer((s.current.correctIndex + 1) % 4, 1_000)
        s.answer((s.current.correctIndex + 1) % 4, 2_000)
        while (!s.isComplete) s.answer(s.current.correctIndex, 3_000)
        assertEquals(15, s.answeredCount)
        assertEquals(1, s.livesLeft)
        assertEquals(true, s.result(4_000).won)
    }

    @Test
    fun logicGamesUseLogicTopics() {
        val sequence = session(SeriesKind.SEQUENCE)
        assertEquals(TopicCodes.LOGIC_SEQUENCE, sequence.current.topicCode)
        val balance = session(SeriesKind.BALANCE)
        assertEquals(TopicCodes.LOGIC_BALANCE, balance.current.topicCode)
    }

    private fun TestScope.viewModel(kind: SeriesKind, repository: FakePracticeRepository, count: Int = kind.defaultQuestionCount) =
        SeriesViewModel(
            kind = kind,
            grade = GradeLevel(1),
            testTopic = "g1.add20",
            questionCount = count,
            practiceRepository = repository,
            recorder = GameRecorder(RecordGameResult(repository), repository, FixedClock, Random(2)),
            stageRepository = FakeStageRepository(),
            appClock = FixedClock,
            monotonicClock = { testScheduler.currentTime },
            random = Random(6),
        )

    @Test
    fun perfectBridgeEarnsBadgeAndSaves() = runTest(dispatcher) {
        val repository = FakePracticeRepository()
        val vm = viewModel(SeriesKind.BRIDGE, repository)
        runCurrent()
        assertEquals(SeriesPhase.PLAYING, vm.state.value.phase)
        repeat(10) {
            val q = assertNotNull(vm.state.value.question)
            vm.onIntent(SeriesIntent.Choose(q.correctIndex))
            assertEquals(true, vm.state.value.reveal?.isCorrect)
            advanceUntilIdle()
        }
        val state = vm.state.value
        assertEquals(SeriesPhase.FINISHED, state.phase)
        assertEquals(List(10) { true }, state.outcomes)
        assertEquals(SaveStatus.SAVED, state.saveStatus)
        val rewards = assertNotNull(state.rewards)
        assertTrue(Badge.BRIDGE_BUILDER.code in rewards.newBadges)
        assertEquals("bridge", repository.saved.single().gameId)
        // Mavzu berilgan (yo'l xaritasi bekati): Ko'prik shu mavzuda o'ynaladi.
        assertEquals("g1.add20", repository.saved.single().topicCode)
    }

    @Test
    fun testModeHasNoInstantFeedback() = runTest(dispatcher) {
        val repository = FakePracticeRepository()
        val vm = viewModel(SeriesKind.TEST, repository, count = 10)
        runCurrent()
        val first = assertNotNull(vm.state.value.question)
        vm.onIntent(SeriesIntent.Choose((first.correctIndex + 1) % 4))
        assertNull(vm.state.value.reveal)
        assertNull(vm.state.value.encouragementIndex)
        assertFalse(first == vm.state.value.question)
        repeat(9) {
            vm.onIntent(SeriesIntent.Choose(vm.state.value.question!!.correctIndex))
            runCurrent()
        }
        advanceUntilIdle()
        val result = assertNotNull(vm.state.value.result)
        assertEquals(10, result.answers.size)
        assertEquals(1, result.mistakes.size)
        assertEquals("g1.add20", repository.saved.single().topicCode)
        assertEquals("test", repository.saved.single().gameId)
    }
}
