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
import uz.matharena.engine.brain.Anzan
import uz.matharena.engine.brain.AnzanTask
import uz.matharena.engine.brain.Ladder
import uz.matharena.engine.game.GameId
import uz.matharena.engine.generator.TopicCodes
import uz.matharena.games.common.SaveStatus

enum class BrainPhase { INTRO, SHOWING, INPUT, FEEDBACK, FINISHED }

data class AnzanState(
    val phase: BrainPhase = BrainPhase.INTRO,
    val record: Int = 0,
    val level: Int = 1,
    val round: Int = 0,
    val task: AnzanTask? = null,
    /** Hozir ekrandagi son; `null` — sonlar orasidagi qisqa bo'shliq. */
    val shown: Int? = null,
    /** Ko'rsatilayotgan sonning tartib raqami (0 dan). */
    val shownIndex: Int = -1,
    val input: String = "",
    val lastCorrect: Boolean? = null,
    val outcome: BrainOutcome? = null,
    val saveStatus: SaveStatus = SaveStatus.NONE,
    val totalRounds: Int = AnzanViewModel.ROUNDS,
)

sealed interface AnzanIntent {
    data object Start : AnzanIntent
    data class Digit(val digit: Int) : AnzanIntent
    data object Erase : AnzanIntent
    data object Submit : AnzanIntent
    data object Next : AnzanIntent
    data object Again : AnzanIntent
}

/**
 * Anzan: sonlar birma-bir chiqadi, bola xayolda qo'shib boradi. [ROUNDS] raund; to'g'ri javobda daraja oshadi,
 * xatoda bittaga tushadi. Boshlang'ich daraja — shaxsiy rekorddan 2 pog'ona past.
 */
class AnzanViewModel(
    private val grade: GradeLevel,
    private val saver: BrainSaver,
    private val skillRepository: SkillRepository,
    private val appClock: AppClock,
    private val monotonicClock: MonotonicClock,
    private val random: Random = Random.Default,
    /** Kunlik miya mashqida qisqaroq. */
    private val rounds: Int = ROUNDS,
) : MviViewModel<AnzanState, AnzanIntent, Nothing>(AnzanState(totalRounds = rounds)) {

    private var ladder = Ladder(1, Anzan.levelRange, downOnFail = true)
    private var flashJob: Job? = null
    private var startedAt = 0L
    private var startedAtEpochMillis = 0L

    init {
        viewModelScope.launch {
            val record = runCatching { skillRepository.observeBest().first()[Skills.ANZAN] ?: 0 }.getOrDefault(0)
            setState { copy(record = record, level = startLevel(record)) }
        }
    }

    override fun onIntent(intent: AnzanIntent) {
        when (intent) {
            AnzanIntent.Start -> start()
            is AnzanIntent.Digit -> if (state.value.phase == BrainPhase.INPUT && state.value.input.length < MAX_INPUT) {
                setState { copy(input = if (input == "0") intent.digit.toString() else input + intent.digit) }
            }
            AnzanIntent.Erase -> if (state.value.phase == BrainPhase.INPUT) setState { copy(input = input.dropLast(1)) }
            AnzanIntent.Submit -> submit()
            AnzanIntent.Next -> next()
            AnzanIntent.Again -> {
                flashJob?.cancel()
                val record = maxOf(state.value.record, state.value.outcome?.best ?: 0)
                setState { AnzanState(record = record, level = startLevel(record), totalRounds = rounds) }
            }
        }
    }

    private fun start() {
        if (state.value.phase != BrainPhase.INTRO) return
        ladder = Ladder(state.value.level, Anzan.levelRange, downOnFail = true)
        startedAt = monotonicClock.nowMillis()
        startedAtEpochMillis = appClock.epochMillis()
        playRound(1)
    }

    private fun playRound(round: Int) {
        val level = Anzan.level(ladder.level)
        val task = Anzan.generate(level, random)
        setState { copy(phase = BrainPhase.SHOWING, round = round, level = ladder.level, task = task, input = "", lastCorrect = null, shown = null, shownIndex = -1) }
        flashJob = viewModelScope.launch {
            delay(READY_MILLIS)
            task.numbers.forEachIndexed { index, number ->
                setState { copy(shown = number, shownIndex = index) }
                delay(level.flashMillis)
                setState { copy(shown = null) }
                delay(GAP_MILLIS)
            }
            setState { copy(phase = BrainPhase.INPUT, shownIndex = -1) }
        }
    }

    private fun submit() {
        val snapshot = state.value
        val task = snapshot.task ?: return
        if (snapshot.phase != BrainPhase.INPUT) return
        val value = snapshot.input.toIntOrNull() ?: return
        val correct = value == task.answer
        ladder.onResult(correct)
        setState { copy(phase = BrainPhase.FEEDBACK, lastCorrect = correct) }
    }

    private fun next() {
        val snapshot = state.value
        if (snapshot.phase != BrainPhase.FEEDBACK) return
        if (snapshot.round >= rounds) finish() else playRound(snapshot.round + 1)
    }

    private fun finish() {
        val best = ladder.best
        setState { copy(phase = BrainPhase.FINISHED, level = ladder.level) }
        viewModelScope.launch {
            try {
                val outcome = saver.save(
                    gameId = GameId.ANZAN,
                    topicCode = TopicCodes.BRAIN_ANZAN,
                    skill = Skills.ANZAN,
                    grade = grade,
                    best = best,
                    previousRecord = state.value.record,
                    levels = Anzan.levelRange,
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

    companion object {
        const val ROUNDS = 8
        const val READY_MILLIS = 1000L
        const val GAP_MILLIS = 200L
        private const val MAX_INPUT = 5

        fun startLevel(record: Int): Int = (record - 2).coerceIn(Anzan.levelRange)
    }
}
