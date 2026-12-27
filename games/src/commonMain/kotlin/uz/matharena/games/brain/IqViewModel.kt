package uz.matharena.games.brain

import androidx.lifecycle.viewModelScope
import kotlin.random.Random
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import uz.matharena.core.model.Difficulty
import uz.matharena.core.model.GradeLevel
import uz.matharena.core.mvi.MviViewModel
import uz.matharena.core.skill.SkillRepository
import uz.matharena.core.skill.Skills
import uz.matharena.core.stage.StageRepository
import uz.matharena.core.time.AppClock
import uz.matharena.core.time.MonotonicClock
import uz.matharena.engine.brain.Ladder
import uz.matharena.engine.game.GameId
import uz.matharena.engine.generator.TopicCodes
import uz.matharena.engine.iq.IqKind
import uz.matharena.engine.iq.IqPuzzle
import uz.matharena.engine.iq.IqPuzzles
import uz.matharena.games.common.SaveStatus

data class IqState(
    val phase: BrainPhase = BrainPhase.INTRO,
    val record: Int = 0,
    val level: Int = 1,
    val index: Int = 0,
    val total: Int = IqViewModel.DEFAULT_COUNT,
    val puzzle: IqPuzzle? = null,
    val chosen: Int? = null,
    val correctCount: Int = 0,
    val outcome: BrainOutcome? = null,
    val saveStatus: SaveStatus = SaveStatus.NONE,
)

sealed interface IqIntent {
    data object Start : IqIntent
    data class Choose(val option: Int) : IqIntent
    data object Next : IqIntent
    data object Again : IqIntent
}

/**
 * Mantiq (IQ) masalalari: [count] ta masala, 4 turi aralash. Daraja 1–9 (1–3 oson, 4–6 o'rta, 7–9 qiyin):
 * to'g'ri javobda oshadi, xatoda bittaga tushadi. Natija — o'tilgan eng yuqori daraja.
 */
class IqViewModel(
    private val grade: GradeLevel,
    private val saver: BrainSaver,
    private val skillRepository: SkillRepository,
    private val appClock: AppClock,
    private val monotonicClock: MonotonicClock,
    private val random: Random = Random.Default,
    private val count: Int = DEFAULT_COUNT,
    private val stageRepository: StageRepository? = null,
    private val stageId: String? = null,
) : MviViewModel<IqState, IqIntent, Nothing>(IqState(total = count)) {
    private var ladder = Ladder(1, LEVELS, downOnFail = true)
    private var kinds: List<IqKind> = emptyList()
    private var startedAt = 0L
    private var startedAtEpochMillis = 0L

    init {
        viewModelScope.launch {
            val record = runCatching { skillRepository.observeBest().first()[Skills.LOGIC] ?: 0 }.getOrDefault(0)
            setState { copy(record = record, level = startLevel(record)) }
        }
    }

    override fun onIntent(intent: IqIntent) {
        when (intent) {
            IqIntent.Start -> start()
            is IqIntent.Choose -> choose(intent.option)
            IqIntent.Next -> next()
            IqIntent.Again -> {
                val record = maxOf(state.value.record, state.value.outcome?.best ?: 0)
                setState { IqState(record = record, level = startLevel(record), total = count) }
            }
        }
    }

    private fun start() {
        if (state.value.phase != BrainPhase.INTRO) return
        ladder = Ladder(state.value.level, LEVELS, downOnFail = true)
        kinds = List((count + IqKind.entries.size - 1) / IqKind.entries.size) { IqKind.entries.shuffled(random) }.flatten().take(count)
        startedAt = monotonicClock.nowMillis()
        startedAtEpochMillis = appClock.epochMillis()
        show(0, correctCount = 0)
    }

    private fun show(index: Int, correctCount: Int) {
        val puzzle = IqPuzzles.generate(kinds[index], difficultyOf(ladder.level), random)
        setState { copy(phase = BrainPhase.INPUT, index = index, level = ladder.level, puzzle = puzzle, chosen = null, correctCount = correctCount) }
    }

    private fun choose(option: Int) {
        val snapshot = state.value
        val puzzle = snapshot.puzzle ?: return
        if (snapshot.phase != BrainPhase.INPUT || option !in 0 until puzzle.optionCount) return
        val correct = option == puzzle.answerIndex
        ladder.onResult(correct)
        setState { copy(phase = BrainPhase.FEEDBACK, chosen = option, correctCount = if (correct) correctCount + 1 else correctCount) }
    }

    private fun next() {
        val snapshot = state.value
        if (snapshot.phase != BrainPhase.FEEDBACK) return
        if (snapshot.index + 1 >= count) finish() else show(snapshot.index + 1, snapshot.correctCount)
    }

    private fun finish() {
        val snapshot = state.value
        val best = ladder.best
        setState { copy(phase = BrainPhase.FINISHED) }
        viewModelScope.launch {
            try {
                val outcome = saver.save(
                    gameId = GameId.IQ,
                    topicCode = TopicCodes.LOGIC_IQ,
                    skill = Skills.LOGIC,
                    grade = grade,
                    best = best,
                    previousRecord = snapshot.record,
                    levels = LEVELS,
                    durationMillis = monotonicClock.nowMillis() - startedAt,
                    startedAtEpochMillis = startedAtEpochMillis,
                    countsAsLogic = true,
                )
                if (stageId != null && stageRepository != null) stageRepository.saveStars(stageId, starsFor(snapshot.correctCount, count))
                setState { copy(outcome = outcome, saveStatus = SaveStatus.SAVED) }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                setState { copy(saveStatus = SaveStatus.FAILED) }
            }
        }
    }

    companion object {
        const val DEFAULT_COUNT = 8
        val LEVELS = 1..9

        fun difficultyOf(level: Int): Difficulty = when {
            level <= 3 -> Difficulty.EASY
            level <= 6 -> Difficulty.MEDIUM
            else -> Difficulty.HARD
        }

        fun startLevel(record: Int): Int = (record - 2).coerceIn(LEVELS)

        fun starsFor(correct: Int, total: Int): Int {
            val percent = correct * 100 / total
            return when {
                percent >= 85 -> 3
                percent >= 60 -> 2
                percent >= 35 -> 1
                else -> 0
            }
        }
    }
}
