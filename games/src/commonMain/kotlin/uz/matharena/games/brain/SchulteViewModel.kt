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
import uz.matharena.engine.brain.Schulte
import uz.matharena.engine.game.GameId
import uz.matharena.engine.generator.TopicCodes
import uz.matharena.games.common.SaveStatus

data class SchulteState(
    val phase: BrainPhase = BrainPhase.INTRO,
    val suggestedSize: Int = 4,
    /** O'lcham → eng yaxshi vaqt (soniyaning o'ndan bir ulushi). */
    val records: Map<Int, Int> = emptyMap(),
    val size: Int = 4,
    val numbers: List<Int> = emptyList(),
    val next: Int = 1,
    val wrongCell: Int? = null,
    val elapsedTenths: Int = 0,
    val outcome: BrainOutcome? = null,
    val saveStatus: SaveStatus = SaveStatus.NONE,
)

sealed interface SchulteIntent {
    data class Start(val size: Int) : SchulteIntent
    data class Tap(val cell: Int) : SchulteIntent
    data object Again : SchulteIntent
}

/** Schulte jadvali: 1 dan n² gacha tartib bilan bosish. Natija — vaqt (kamroq yaxshiroq). Xato bosish faqat belgilanadi. */
class SchulteViewModel(
    private val grade: GradeLevel,
    private val saver: BrainSaver,
    private val skillRepository: SkillRepository,
    private val appClock: AppClock,
    private val monotonicClock: MonotonicClock,
    private val random: Random = Random.Default,
) : MviViewModel<SchulteState, SchulteIntent, Nothing>(
    SchulteState(suggestedSize = Schulte.sizeForGrade(grade.value), size = Schulte.sizeForGrade(grade.value)),
) {
    private var timer: Job? = null
    private var startedAt = 0L
    private var startedAtEpochMillis = 0L

    init {
        viewModelScope.launch {
            val best = runCatching { skillRepository.observeBest().first() }.getOrDefault(emptyMap())
            setState { copy(records = Schulte.sizes.mapNotNull { size -> best[Skills.schulte(size)]?.let { size to it } }.toMap()) }
        }
    }

    override fun onIntent(intent: SchulteIntent) {
        when (intent) {
            is SchulteIntent.Start -> start(intent.size)
            is SchulteIntent.Tap -> tap(intent.cell)
            SchulteIntent.Again -> {
                timer?.cancel()
                setState { copy(phase = BrainPhase.INTRO, numbers = emptyList(), next = 1, wrongCell = null, elapsedTenths = 0, outcome = null, saveStatus = SaveStatus.NONE) }
            }
        }
    }

    private fun start(size: Int) {
        if (state.value.phase != BrainPhase.INTRO || size !in Schulte.sizes) return
        startedAt = monotonicClock.nowMillis()
        startedAtEpochMillis = appClock.epochMillis()
        setState { copy(phase = BrainPhase.INPUT, size = size, numbers = Schulte.generate(size, random), next = 1, wrongCell = null, elapsedTenths = 0) }
        timer = viewModelScope.launch {
            while (state.value.phase == BrainPhase.INPUT) {
                delay(TICK_MILLIS)
                setState { copy(elapsedTenths = tenthsSince(startedAt)) }
            }
        }
    }

    private fun tap(cell: Int) {
        val snapshot = state.value
        if (snapshot.phase != BrainPhase.INPUT) return
        val number = snapshot.numbers.getOrNull(cell) ?: return
        if (number < snapshot.next) return
        if (number != snapshot.next) {
            setState { copy(wrongCell = cell) }
            return
        }
        val last = snapshot.size * snapshot.size
        if (number < last) {
            setState { copy(next = next + 1, wrongCell = null) }
        } else {
            finish(snapshot.size)
        }
    }

    private fun finish(size: Int) {
        timer?.cancel()
        val tenths = tenthsSince(startedAt).coerceAtLeast(1)
        val skill = Skills.schulte(size)
        val previous = state.value.records[size] ?: 0
        setState { copy(phase = BrainPhase.FINISHED, next = size * size + 1, wrongCell = null, elapsedTenths = tenths) }
        viewModelScope.launch {
            try {
                val outcome = saver.save(
                    gameId = GameId.SCHULTE,
                    topicCode = TopicCodes.BRAIN_SCHULTE,
                    skill = skill,
                    grade = grade,
                    best = tenths,
                    previousRecord = previous,
                    levels = 1..Schulte.sizes.size,
                    durationMillis = tenths * 100L,
                    startedAtEpochMillis = startedAtEpochMillis,
                    rewardLevel = Schulte.sizes.indexOf(size) + 1,
                )
                setState { copy(outcome = outcome, saveStatus = SaveStatus.SAVED, records = records + (size to minOf(tenths, records[size] ?: tenths))) }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                setState { copy(saveStatus = SaveStatus.FAILED) }
            }
        }
    }

    private fun tenthsSince(start: Long): Int = ((monotonicClock.nowMillis() - start) / 100).toInt()

    companion object {
        const val TICK_MILLIS = 100L
    }
}
