package uz.matharena.games

import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import uz.matharena.core.model.GradeLevel
import uz.matharena.core.skill.SkillPoint
import uz.matharena.core.skill.SkillRepository
import uz.matharena.core.skill.Skills
import uz.matharena.games.brain.AnzanIntent
import uz.matharena.games.brain.AnzanViewModel
import uz.matharena.games.brain.BrainPhase
import uz.matharena.games.brain.BrainSaver
import uz.matharena.games.brain.DigitSpanIntent
import uz.matharena.games.brain.DigitSpanViewModel
import uz.matharena.games.brain.GridMemoryIntent
import uz.matharena.games.brain.GridMemoryViewModel
import uz.matharena.games.common.GameRecorder
import uz.matharena.games.common.SaveStatus
import uz.matharena.rewards.RecordGameResult

class FakeSkillRepository(initial: Map<String, Int> = emptyMap()) : SkillRepository {
    val best = MutableStateFlow(initial)
    val saved = mutableListOf<Triple<String, Long, Int>>()
    override fun observeBest(): Flow<Map<String, Int>> = best
    override suspend fun saveScore(skill: String, day: Long, score: Int) {
        saved += Triple(skill, day, score)
        val current = best.value[skill]
        if (current == null || Skills.isBetter(skill, score, current)) best.value = best.value + (skill to score)
    }
    /** Haqiqiy baza kabi: kun bo'yicha faqat eng yaxshi natija, kun tartibida. */
    override suspend fun history(skill: String, fromDay: Long): List<SkillPoint> =
        saved.filter { it.first == skill && it.second >= fromDay }
            .groupBy { it.second }
            .map { (day, rows) ->
                val scores = rows.map { it.third }
                SkillPoint(day, if (Skills.lowerIsBetter(skill)) scores.min() else scores.max())
            }
            .sortedBy { it.day }
}

@OptIn(ExperimentalCoroutinesApi::class)
class BrainGamesTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private val practice = FakePracticeRepository()
    private val saver = BrainSaver(GameRecorder(RecordGameResult(practice), practice, FixedClock, Random(1)), FakeSkillRepository(), FixedClock)

    private fun TestScope.saverWith(skills: SkillRepository) =
        BrainSaver(GameRecorder(RecordGameResult(practice), practice, FixedClock, Random(1)), skills, FixedClock)

    @Test
    fun anzanClimbsOnCorrectAnswersAndSavesRecord() = runTest(dispatcher) {
        val skills = FakeSkillRepository(mapOf(Skills.ANZAN to 5))
        val vm = AnzanViewModel(GradeLevel(3), saverWith(skills), skills, FixedClock, { testScheduler.currentTime }, Random(7))
        advanceUntilIdle()
        assertEquals(3, vm.state.value.level, "Rekorddan 2 pog'ona past boshlanadi")
        vm.onIntent(AnzanIntent.Start)
        repeat(AnzanViewModel.ROUNDS) { round ->
            advanceUntilIdle()
            val state = vm.state.value
            assertEquals(BrainPhase.INPUT, state.phase, "raund $round")
            val answer = assertNotNull(state.task).answer
            answer.toString().forEach { vm.onIntent(AnzanIntent.Digit(it.digitToInt())) }
            vm.onIntent(AnzanIntent.Submit)
            assertEquals(true, vm.state.value.lastCorrect)
            vm.onIntent(AnzanIntent.Next)
        }
        advanceUntilIdle()
        val state = vm.state.value
        assertEquals(BrainPhase.FINISHED, state.phase)
        assertEquals(SaveStatus.SAVED, state.saveStatus)
        val outcome = assertNotNull(state.outcome)
        assertEquals(10, outcome.best, "3-darajadan 8 ta to'g'ri javob: 3..10")
        assertTrue(outcome.isNewRecord)
        assertEquals(10, skills.best.value[Skills.ANZAN])
        assertEquals(1, practice.saved.size)
        assertEquals(BrainSaver.rewardFor(10).first, practice.saved.single().estimatedXp)
    }

    @Test
    fun anzanWrongAnswerShowsSolutionAndGoesDown() = runTest(dispatcher) {
        val skills = FakeSkillRepository(mapOf(Skills.ANZAN to 6))
        val vm = AnzanViewModel(GradeLevel(3), saverWith(skills), skills, FixedClock, { testScheduler.currentTime }, Random(2))
        advanceUntilIdle()
        vm.onIntent(AnzanIntent.Start)
        advanceUntilIdle()
        val answer = assertNotNull(vm.state.value.task).answer
        (answer + 1).toString().forEach { vm.onIntent(AnzanIntent.Digit(it.digitToInt())) }
        vm.onIntent(AnzanIntent.Submit)
        assertEquals(false, vm.state.value.lastCorrect)
        vm.onIntent(AnzanIntent.Next)
        advanceUntilIdle()
        assertEquals(3, vm.state.value.level)
    }

    @Test
    fun digitSpanStopsAfterTwoMistakesInARow() = runTest(dispatcher) {
        val skills = FakeSkillRepository()
        val vm = DigitSpanViewModel(GradeLevel(2), saverWith(skills), skills, FixedClock, { testScheduler.currentTime }, Random(5))
        advanceUntilIdle()
        vm.onIntent(DigitSpanIntent.Start(backward = true))
        // Ikki raund to'g'ri (3 va 4 raqam), keyin ikki marta xato.
        repeat(2) {
            advanceUntilIdle()
            vm.state.value.expected.forEach { vm.onIntent(DigitSpanIntent.Digit(it)) }
            assertEquals(true, vm.state.value.lastCorrect)
            vm.onIntent(DigitSpanIntent.Next)
        }
        repeat(2) {
            advanceUntilIdle()
            val state = vm.state.value
            assertEquals(5, state.length)
            state.expected.reversed().let { wrong ->
                val input = if (wrong == state.expected) wrong.map { (it + 1) % 10 } else wrong
                input.forEach { vm.onIntent(DigitSpanIntent.Digit(it)) }
            }
            assertEquals(false, vm.state.value.lastCorrect)
            vm.onIntent(DigitSpanIntent.Next)
        }
        advanceUntilIdle()
        assertEquals(BrainPhase.FINISHED, vm.state.value.phase)
        assertEquals(4, vm.state.value.outcome?.best)
        assertEquals(4, skills.best.value[Skills.SPAN_BACKWARD])
        assertEquals(null, skills.best.value[Skills.SPAN_FORWARD])
    }

    @Test
    fun gridMemoryWrongTapEndsRoundAndTwoEndGame() = runTest(dispatcher) {
        val skills = FakeSkillRepository()
        val vm = GridMemoryViewModel(GradeLevel(1), saverWith(skills), skills, FixedClock, { testScheduler.currentTime }, Random(11))
        advanceUntilIdle()
        vm.onIntent(GridMemoryIntent.Start)
        advanceUntilIdle()
        vm.state.value.lit.forEach { vm.onIntent(GridMemoryIntent.Tap(it)) }
        assertEquals(true, vm.state.value.lastCorrect)
        vm.onIntent(GridMemoryIntent.Next)
        repeat(2) {
            advanceUntilIdle()
            val state = vm.state.value
            assertEquals(2, state.level)
            val wrong = (0 until state.grid.size * state.grid.size).first { it !in state.lit }
            vm.onIntent(GridMemoryIntent.Tap(wrong))
            assertEquals(wrong, vm.state.value.wrongTap)
            vm.onIntent(GridMemoryIntent.Next)
        }
        advanceUntilIdle()
        assertEquals(BrainPhase.FINISHED, vm.state.value.phase)
        assertEquals(1, vm.state.value.outcome?.best)
        assertEquals(1, skills.best.value[Skills.GRID])
    }

    @Test
    fun noLevelPassedGivesNoRewardAndNoRecord() = runTest(dispatcher) {
        val skills = FakeSkillRepository()
        val vm = GridMemoryViewModel(GradeLevel(1), saverWith(skills), skills, FixedClock, { testScheduler.currentTime }, Random(3))
        advanceUntilIdle()
        vm.onIntent(GridMemoryIntent.Start)
        repeat(2) {
            advanceUntilIdle()
            val state = vm.state.value
            vm.onIntent(GridMemoryIntent.Tap((0 until 9).first { it !in state.lit }))
            vm.onIntent(GridMemoryIntent.Next)
        }
        advanceUntilIdle()
        assertEquals(0, vm.state.value.outcome?.best)
        assertEquals(0, vm.state.value.outcome?.rewards?.xp)
        assertTrue(skills.saved.isEmpty())
    }

    @Test
    fun difficultyFollowsLevel() {
        assertEquals(uz.matharena.core.model.Difficulty.EASY, BrainSaver.difficultyOf(3, 1..18))
        assertEquals(uz.matharena.core.model.Difficulty.MEDIUM, BrainSaver.difficultyOf(10, 1..18))
        assertEquals(uz.matharena.core.model.Difficulty.HARD, BrainSaver.difficultyOf(18, 1..18))
        assertEquals(0 to 0, BrainSaver.rewardFor(0))
        assertEquals(35 to 2, BrainSaver.rewardFor(5))
        assertNotNull(saver)
    }
}
