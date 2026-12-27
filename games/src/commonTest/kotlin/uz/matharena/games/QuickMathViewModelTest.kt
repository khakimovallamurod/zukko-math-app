package uz.matharena.games

import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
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
import uz.matharena.core.practice.PracticeRecord
import uz.matharena.core.practice.PracticeRepository
import uz.matharena.core.practice.TopicProgress
import uz.matharena.core.time.AppClock
import uz.matharena.games.quickmath.QuickMathIntent
import uz.matharena.games.quickmath.QuickMathPhase
import uz.matharena.games.quickmath.QuickMathViewModel
import uz.matharena.games.quickmath.SaveStatus

@OptIn(ExperimentalCoroutinesApi::class)
class QuickMathViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private class FakePracticeRepository(var failLoad: Boolean = false) : PracticeRepository {
        val saved = mutableListOf<PracticeRecord>()
        override suspend fun topicProgress(topicCode: String, dayTashkent: Long): TopicProgress {
            if (failLoad) error("baza xatosi")
            return TopicProgress(topicCode, Difficulty.MEDIUM, xpToday = 0)
        }
        override suspend fun saveResult(record: PracticeRecord) { saved += record }
        override suspend fun pendingCount(): Long = saved.size.toLong()
    }

    private val appClock = object : AppClock {
        override fun epochMillis() = 1_798_000_000_000L
    }

    private fun TestScope.viewModel(repository: PracticeRepository) = QuickMathViewModel(
        topicCode = "g3.multiply",
        grade = GradeLevel(3),
        practiceRepository = repository,
        appClock = appClock,
        monotonicClock = { testScheduler.currentTime },
        random = Random(3),
    )

    @Test
    fun fullGameIsPlayedAndSaved() = runTest(dispatcher) {
        val repository = FakePracticeRepository()
        val vm = viewModel(repository)
        runCurrent()
        assertEquals(QuickMathPhase.COUNTDOWN, vm.state.value.phase)
        assertEquals(3, vm.state.value.countdown)

        advanceTimeBy(3_001)
        val playing = vm.state.value
        assertEquals(QuickMathPhase.PLAYING, playing.phase)
        val question = assertNotNull(playing.question)
        assertEquals(Difficulty.MEDIUM, question.difficulty)

        vm.onIntent(QuickMathIntent.Choose(question.correctIndex))
        val revealed = vm.state.value
        assertEquals(true, revealed.reveal?.isCorrect)
        assertEquals(1, revealed.starBurstCount)
        assertTrue(revealed.xp >= 15)

        // Javob ochilib turgan paytda ikkinchi bosish e'tiborsiz qoladi.
        vm.onIntent(QuickMathIntent.Choose(0))
        assertEquals(revealed, vm.state.value)

        advanceTimeBy(QuickMathViewModel.REVEAL_CORRECT_MILLIS + 1)
        val next = vm.state.value
        assertNull(next.reveal)
        val nextQuestion = assertNotNull(next.question)
        vm.onIntent(QuickMathIntent.Choose((nextQuestion.correctIndex + 1) % 4))
        assertEquals(false, vm.state.value.reveal?.isCorrect)
        assertNotNull(vm.state.value.encouragementIndex)

        advanceUntilIdle()
        val finished = vm.state.value
        assertEquals(QuickMathPhase.FINISHED, finished.phase)
        val result = assertNotNull(finished.result)
        assertEquals(2, result.answers.size)
        assertEquals(1, result.mistakes.size)
        assertEquals(SaveStatus.SAVED, finished.saveStatus)
        val record = repository.saved.single()
        assertEquals("quick_math", record.gameId)
        assertEquals(result.xp, record.estimatedXp)
        assertEquals(2, record.totalCount)
        assertEquals(32, record.clientSessionId.length)

        vm.onIntent(QuickMathIntent.OpenReview)
        assertTrue(vm.state.value.showingReview)
        vm.onIntent(QuickMathIntent.CloseReview)
        assertEquals(false, vm.state.value.showingReview)
    }

    @Test
    fun timerCountsDown() = runTest(dispatcher) {
        val vm = viewModel(FakePracticeRepository())
        advanceTimeBy(3_001 + 20_000)
        val remaining = vm.state.value.remainingMillis
        assertTrue(remaining in 39_000..40_100, "qolgan: $remaining")
        advanceUntilIdle()
        assertEquals(0, vm.state.value.remainingMillis)
        assertEquals(SaveStatus.NONE, vm.state.value.saveStatus)
    }

    @Test
    fun loadErrorShowsErrorAndRetryWorks() = runTest(dispatcher) {
        val repository = FakePracticeRepository(failLoad = true)
        val vm = viewModel(repository)
        runCurrent()
        assertEquals(QuickMathPhase.ERROR, vm.state.value.phase)
        repository.failLoad = false
        vm.onIntent(QuickMathIntent.PlayAgain)
        runCurrent()
        assertEquals(QuickMathPhase.COUNTDOWN, vm.state.value.phase)
    }
}
