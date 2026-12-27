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
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import uz.matharena.core.model.GradeLevel
import uz.matharena.core.skill.SkillRepository
import uz.matharena.core.skill.Skills
import uz.matharena.engine.brain.InkColor
import uz.matharena.engine.brain.Stroop
import uz.matharena.games.brain.BrainHubViewModel
import uz.matharena.games.brain.BrainPhase
import uz.matharena.games.brain.BrainSaver
import uz.matharena.games.brain.GrowthViewModel
import uz.matharena.games.brain.IqIntent
import uz.matharena.games.brain.IqViewModel
import uz.matharena.games.brain.SchulteIntent
import uz.matharena.games.brain.SchulteViewModel
import uz.matharena.games.brain.StroopIntent
import uz.matharena.games.brain.StroopViewModel
import uz.matharena.games.brain.WorkoutDoneViewModel
import uz.matharena.games.common.GameRecorder
import uz.matharena.rewards.RecordGameResult

@OptIn(ExperimentalCoroutinesApi::class)
class AttentionLogicTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private val practice = FakePracticeRepository()
    private fun saver(skills: SkillRepository) =
        BrainSaver(GameRecorder(RecordGameResult(practice), practice, FixedClock, Random(1)), skills, FixedClock)

    @Test
    fun schulteMeasuresTimeAndKeepsFastestRecord() = runTest(dispatcher) {
        val skills = FakeSkillRepository(mapOf(Skills.schulte(3) to 200))
        val vm = SchulteViewModel(GradeLevel(1), saver(skills), skills, FixedClock, { testScheduler.currentTime }, Random(3))
        advanceUntilIdle()
        assertEquals(3, vm.state.value.suggestedSize)
        assertEquals(200, vm.state.value.records[3])
        vm.onIntent(SchulteIntent.Start(3))
        val numbers = vm.state.value.numbers
        // Noto'g'ri son faqat belgilanadi.
        vm.onIntent(SchulteIntent.Tap(numbers.indexOf(2)))
        assertEquals(numbers.indexOf(2), vm.state.value.wrongCell)
        assertEquals(1, vm.state.value.next)
        for (n in 1..9) {
            advanceTimeBy(1_000)
            vm.onIntent(SchulteIntent.Tap(numbers.indexOf(n)))
        }
        advanceUntilIdle()
        val state = vm.state.value
        assertEquals(BrainPhase.FINISHED, state.phase)
        assertEquals(90, state.elapsedTenths, "9 soniya")
        assertTrue(assertNotNull(state.outcome).isNewRecord)
        assertEquals(90, skills.best.value[Skills.schulte(3)])
    }

    @Test
    fun slowerSchulteIsNotARecord() = runTest(dispatcher) {
        val skills = FakeSkillRepository(mapOf(Skills.schulte(3) to 50))
        val vm = SchulteViewModel(GradeLevel(1), saver(skills), skills, FixedClock, { testScheduler.currentTime }, Random(8))
        advanceUntilIdle()
        vm.onIntent(SchulteIntent.Start(3))
        val numbers = vm.state.value.numbers
        for (n in 1..9) {
            advanceTimeBy(1_000)
            vm.onIntent(SchulteIntent.Tap(numbers.indexOf(n)))
        }
        advanceUntilIdle()
        assertEquals(false, vm.state.value.outcome?.isNewRecord)
        assertEquals(50, skills.best.value[Skills.schulte(3)])
    }

    @Test
    fun stroopCountsCorrectMinusWrongUntilTimeRunsOut() = runTest(dispatcher) {
        val skills = FakeSkillRepository()
        val vm = StroopViewModel(GradeLevel(3), saver(skills), skills, FixedClock, { testScheduler.currentTime }, Random(5))
        advanceUntilIdle()
        vm.onIntent(StroopIntent.Start)
        repeat(10) {
            val ink = assertNotNull(vm.state.value.item).ink
            vm.onIntent(StroopIntent.Choose(ink))
        }
        repeat(2) {
            val ink = assertNotNull(vm.state.value.item).ink
            vm.onIntent(StroopIntent.Choose(InkColor.entries.first { it != ink }))
        }
        assertEquals(8, vm.state.value.score)
        advanceTimeBy(Stroop.DURATION_MILLIS + 500)
        runCurrent()
        advanceUntilIdle()
        assertEquals(BrainPhase.FINISHED, vm.state.value.phase)
        assertEquals(8, vm.state.value.outcome?.best)
        assertEquals(8, skills.best.value[Skills.STROOP])
        assertEquals(2, StroopViewModel.rewardLevel(8))
    }

    @Test
    fun iqSessionClimbsAndSavesStageStars() = runTest(dispatcher) {
        val skills = FakeSkillRepository()
        val stages = FakeStageRepository()
        val vm = IqViewModel(GradeLevel(2), saver(skills), skills, FixedClock, { testScheduler.currentTime }, Random(9), count = 6, stageRepository = stages, stageId = "r.g2.iq")
        advanceUntilIdle()
        vm.onIntent(IqIntent.Start)
        repeat(6) { i ->
            val puzzle = assertNotNull(vm.state.value.puzzle)
            assertEquals(i + 1, vm.state.value.level, "Har to'g'ri javobda daraja oshadi")
            val answer = if (i == 5) (puzzle.answerIndex + 1) % puzzle.optionCount else puzzle.answerIndex
            vm.onIntent(IqIntent.Choose(answer))
            assertEquals(BrainPhase.FEEDBACK, vm.state.value.phase)
            vm.onIntent(IqIntent.Next)
        }
        advanceUntilIdle()
        val state = vm.state.value
        assertEquals(BrainPhase.FINISHED, state.phase)
        assertEquals(5, state.correctCount)
        assertEquals(5, state.outcome?.best)
        assertEquals(5, skills.best.value[Skills.LOGIC])
        assertEquals(2, stages.stars.value["r.g2.iq"], "6 dan 5 — 83%")
        assertEquals(1, practice.saved.size)
    }

    @Test
    fun workoutIsMarkedOncePerDayAndHubShowsIt() = runTest(dispatcher) {
        val skills = FakeSkillRepository()
        val done = WorkoutDoneViewModel(skills, FixedClock)
        advanceUntilIdle()
        assertEquals(1, done.state.value.workoutDays)
        WorkoutDoneViewModel(skills, FixedClock)
        advanceUntilIdle()
        val hub = BrainHubViewModel(skills, FixedClock)
        advanceUntilIdle()
        assertTrue(hub.state.value.workoutDoneToday)
        assertEquals(1, hub.state.value.workoutDays, "Bir kunda ikki marta — bitta kun")
    }

    @Test
    fun growthShowsOnlyPractisedSkills() = runTest(dispatcher) {
        val skills = FakeSkillRepository()
        val today = FixedClock.tashkentEpochDay()
        skills.saveScore(Skills.ANZAN, today - 40, 2)
        skills.saveScore(Skills.ANZAN, today - 3, 4)
        skills.saveScore(Skills.ANZAN, today, 6)
        skills.saveScore(Skills.schulte(4), today, 312)
        val vm = GrowthViewModel(skills, FixedClock)
        advanceUntilIdle()
        val series = vm.state.value.series
        assertEquals(listOf(Skills.ANZAN, Skills.schulte(4)), series.map { it.skill })
        assertEquals(listOf(4, 6), series[0].points.map { it.score }, "30 kundan eskisi ko'rsatilmaydi")
        assertTrue(series[1].lowerIsBetter)
    }
}
