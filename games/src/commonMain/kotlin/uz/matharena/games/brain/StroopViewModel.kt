package uz.matharena.games.brain

import androidx.lifecycle.viewModelScope
import kotlin.random.Random
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import uz.matharena.core.model.GradeLevel
import uz.matharena.core.mvi.MviViewModel
import uz.matharena.core.skill.SkillRepository
import uz.matharena.core.skill.Skills
import uz.matharena.core.time.AppClock
import uz.matharena.core.time.MonotonicClock
import uz.matharena.engine.brain.InkColor
import uz.matharena.engine.brain.Stroop
import uz.matharena.engine.brain.StroopItem
import uz.matharena.engine.game.GameId
import uz.matharena.engine.generator.TopicCodes
import uz.matharena.games.common.SaveStatus

data class StroopState(
    val phase: BrainPhase = BrainPhase.INTRO,
    val record: Int = 0,
    val item: StroopItem? = null,
    val correct: Int = 0,
    val wrong: Int = 0,
    val remainingMillis: Long = Stroop.DURATION_MILLIS,
    /** Oxirgi javob to'g'rimi (qisqa belgi uchun); `null` — hali javob yo'q. */
    val lastCorrect: Boolean? = null,
    val outcome: BrainOutcome? = null,
    val saveStatus: SaveStatus = SaveStatus.NONE,
) {
    val score: Int get() = Stroop.score(correct, wrong)
}

sealed interface StroopIntent {
    data object Start : StroopIntent
    data class Choose(val color: InkColor) : StroopIntent
    data object Again : StroopIntent
}

/** "Rang va so'z": 45 soniyada iloji boricha ko'p so'zning rangini topish. Ball = to'g'ri − xato. */
class StroopViewModel(
    private val grade: GradeLevel,
    private val saver: BrainSaver,
    private val skillRepository: SkillRepository,
    private val appClock: AppClock,
    private val monotonicClock: MonotonicClock,
    private val random: Random = Random.Default,
) : MviViewModel<StroopState, StroopIntent, Nothing>(StroopState()) {
    private var timer: Job? = null
    private var startedAt = 0L
    private var startedAtEpochMillis = 0L

    init {
        viewModelScope.launch {
            val record = runCatching { skillRepository.observeBest().first()[Skills.STROOP] ?: 0 }.getOrDefault(0)
            setState { copy(record = record) }
        }
    }

    override fun onIntent(intent: StroopIntent) {
        when (intent) {
            StroopIntent.Start -> start()
            is StroopIntent.Choose -> choose(intent.color)
            StroopIntent.Again -> {
                timer?.cancel()
                val record = maxOf(state.value.record, state.value.outcome?.best ?: 0)
                setState { StroopState(record = record) }
            }
        }
    }

    private fun start() {
        if (state.value.phase != BrainPhase.INTRO) return
        startedAt = monotonicClock.nowMillis()
        startedAtEpochMillis = appClock.epochMillis()
        setState { copy(phase = BrainPhase.INPUT, item = Stroop.next(null, random), correct = 0, wrong = 0, remainingMillis = Stroop.DURATION_MILLIS) }
        timer = viewModelScope.launch {
            while (true) {
                delay(TICK_MILLIS)
                val remaining = (Stroop.DURATION_MILLIS - (monotonicClock.nowMillis() - startedAt)).coerceAtLeast(0)
                setState { copy(remainingMillis = remaining) }
                if (remaining == 0L) break
            }
            finish()
        }
    }

    private fun choose(color: InkColor) {
        val snapshot = state.value
        val item = snapshot.item ?: return
        if (snapshot.phase != BrainPhase.INPUT) return
        val correct = color == item.ink
        setState {
            copy(
                correct = if (correct) this.correct + 1 else this.correct,
                wrong = if (correct) wrong else wrong + 1,
                lastCorrect = correct,
                item = Stroop.next(item, random),
            )
        }
    }

    private fun finish() {
        val score = state.value.score
        val previous = state.value.record
        setState { copy(phase = BrainPhase.FINISHED, item = null) }
        viewModelScope.launch {
            try {
                val outcome = saver.save(
                    gameId = GameId.STROOP,
                    topicCode = TopicCodes.BRAIN_STROOP,
                    skill = Skills.STROOP,
                    grade = grade,
                    best = score,
                    previousRecord = previous,
                    levels = 1..MAX_REWARD_LEVEL,
                    durationMillis = Stroop.DURATION_MILLIS,
                    startedAtEpochMillis = startedAtEpochMillis,
                    rewardLevel = rewardLevel(score),
                )
                setState { copy(outcome = outcome, saveStatus = SaveStatus.SAVED) }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                setState { copy(saveStatus = SaveStatus.FAILED) }
            }
        }
    }

    companion object {
        const val TICK_MILLIS = 200L
        private const val MAX_REWARD_LEVEL = 10

        /** Har 4 ball — 1 mukofot darajasi (eng ko'pi 10). */
        fun rewardLevel(score: Int): Int = ((score + 3) / 4).coerceIn(0, MAX_REWARD_LEVEL)
    }
}
