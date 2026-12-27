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
import uz.matharena.engine.brain.DigitSpan
import uz.matharena.engine.brain.Ladder
import uz.matharena.engine.game.GameId
import uz.matharena.engine.generator.TopicCodes
import uz.matharena.games.common.SaveStatus

data class DigitSpanState(
    val phase: BrainPhase = BrainPhase.INTRO,
    val backward: Boolean = false,
    val forwardRecord: Int = 0,
    val backwardRecord: Int = 0,
    val length: Int = DigitSpan.MIN_LENGTH,
    val digits: List<Int> = emptyList(),
    /** Hozir ko'rsatilayotgan raqam indeksi; `-1` — hech biri. */
    val shownIndex: Int = -1,
    val input: List<Int> = emptyList(),
    val lastCorrect: Boolean? = null,
    val outcome: BrainOutcome? = null,
    val saveStatus: SaveStatus = SaveStatus.NONE,
) {
    val record: Int get() = if (backward) backwardRecord else forwardRecord
    val expected: List<Int> get() = DigitSpan.expected(digits, backward)
}

sealed interface DigitSpanIntent {
    data class Start(val backward: Boolean) : DigitSpanIntent
    data class Digit(val digit: Int) : DigitSpanIntent
    data object Erase : DigitSpanIntent
    data object Next : DigitSpanIntent
    data object Again : DigitSpanIntent
}

/**
 * Sonlar zanjiri: raqamlar birma-bir ko'rsatiladi, bola ularni (yoki teskari tartibda) teradi.
 * To'g'ri javobda zanjir 1 taga uzayadi; ketma-ket 2 xatodan keyin mashq tugaydi.
 * Oxirgi raqam terilishi bilan javob tekshiriladi.
 */
class DigitSpanViewModel(
    private val grade: GradeLevel,
    private val saver: BrainSaver,
    private val skillRepository: SkillRepository,
    private val appClock: AppClock,
    private val monotonicClock: MonotonicClock,
    private val random: Random = Random.Default,
) : MviViewModel<DigitSpanState, DigitSpanIntent, Nothing>(DigitSpanState()) {

    private var ladder = newLadder()
    private var showJob: Job? = null
    private var startedAt = 0L
    private var startedAtEpochMillis = 0L

    init {
        viewModelScope.launch {
            val records = runCatching { skillRepository.observeBest().first() }.getOrDefault(emptyMap())
            setState { copy(forwardRecord = records[Skills.SPAN_FORWARD] ?: 0, backwardRecord = records[Skills.SPAN_BACKWARD] ?: 0) }
        }
    }

    override fun onIntent(intent: DigitSpanIntent) {
        when (intent) {
            is DigitSpanIntent.Start -> start(intent.backward)
            is DigitSpanIntent.Digit -> enter(intent.digit)
            DigitSpanIntent.Erase -> if (state.value.phase == BrainPhase.INPUT) setState { copy(input = input.dropLast(1)) }
            DigitSpanIntent.Next -> next()
            DigitSpanIntent.Again -> {
                showJob?.cancel()
                val snapshot = state.value
                val best = snapshot.outcome?.best ?: 0
                setState {
                    DigitSpanState(
                        forwardRecord = if (snapshot.backward) snapshot.forwardRecord else maxOf(snapshot.forwardRecord, best),
                        backwardRecord = if (snapshot.backward) maxOf(snapshot.backwardRecord, best) else snapshot.backwardRecord,
                    )
                }
            }
        }
    }

    private fun start(backward: Boolean) {
        if (state.value.phase != BrainPhase.INTRO) return
        ladder = newLadder()
        startedAt = monotonicClock.nowMillis()
        startedAtEpochMillis = appClock.epochMillis()
        setState { copy(backward = backward) }
        playRound()
    }

    private fun playRound() {
        val length = ladder.level
        val digits = DigitSpan.generate(length, random)
        setState { copy(phase = BrainPhase.SHOWING, length = length, digits = digits, shownIndex = -1, input = emptyList(), lastCorrect = null) }
        showJob = viewModelScope.launch {
            delay(READY_MILLIS)
            digits.indices.forEach { index ->
                setState { copy(shownIndex = index) }
                delay(DigitSpan.SHOW_MILLIS)
                setState { copy(shownIndex = -1) }
                delay(GAP_MILLIS)
            }
            setState { copy(phase = BrainPhase.INPUT) }
        }
    }

    private fun enter(digit: Int) {
        val snapshot = state.value
        if (snapshot.phase != BrainPhase.INPUT || digit !in 0..9) return
        val input = snapshot.input + digit
        if (input.size < snapshot.length) {
            setState { copy(input = input) }
            return
        }
        val correct = input == snapshot.expected
        ladder.onResult(correct)
        setState { copy(input = input, phase = BrainPhase.FEEDBACK, lastCorrect = correct) }
    }

    private fun next() {
        if (state.value.phase != BrainPhase.FEEDBACK) return
        if (ladder.finished) finish() else playRound()
    }

    private fun finish() {
        val snapshot = state.value
        val best = ladder.best
        setState { copy(phase = BrainPhase.FINISHED) }
        viewModelScope.launch {
            try {
                val outcome = saver.save(
                    gameId = GameId.DIGIT_SPAN,
                    topicCode = TopicCodes.BRAIN_SPAN,
                    skill = if (snapshot.backward) Skills.SPAN_BACKWARD else Skills.SPAN_FORWARD,
                    grade = grade,
                    best = best,
                    previousRecord = snapshot.record,
                    levels = DigitSpan.lengths,
                    durationMillis = monotonicClock.nowMillis() - startedAt,
                    startedAtEpochMillis = startedAtEpochMillis,
                )
                setState { copy(outcome = outcome, saveStatus = SaveStatus.SAVED) }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                setState { copy(saveStatus = SaveStatus.FAILED) }
            }
        }
    }

    private fun newLadder() = Ladder(DigitSpan.MIN_LENGTH, DigitSpan.lengths, downOnFail = false, maxFailsInRow = 2)

    companion object {
        const val READY_MILLIS = 800L
        const val GAP_MILLIS = 250L
    }
}
