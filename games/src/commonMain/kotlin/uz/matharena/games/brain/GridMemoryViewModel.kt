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
import uz.matharena.core.stage.StageRepository
import uz.matharena.core.skill.Skills
import uz.matharena.core.time.AppClock
import uz.matharena.core.time.MonotonicClock
import uz.matharena.engine.brain.GridLevel
import uz.matharena.engine.brain.GridMemory
import uz.matharena.engine.brain.Ladder
import uz.matharena.engine.game.GameId
import uz.matharena.engine.generator.TopicCodes
import uz.matharena.games.common.SaveStatus

data class GridMemoryState(
    val phase: BrainPhase = BrainPhase.INTRO,
    val record: Int = 0,
    val level: Int = 1,
    val grid: GridLevel = GridMemory.level(1),
    val lit: Set<Int> = emptySet(),
    val tapped: Set<Int> = emptySet(),
    val wrongTap: Int? = null,
    val lastCorrect: Boolean? = null,
    val outcome: BrainOutcome? = null,
    val saveStatus: SaveStatus = SaveStatus.NONE,
)

sealed interface GridMemoryIntent {
    data object Start : GridMemoryIntent
    data class Tap(val cell: Int) : GridMemoryIntent
    data object Next : GridMemoryIntent
    data object Again : GridMemoryIntent
}

/**
 * Yonib o'chgan kataklar: kataklar bir zum yonadi, bola o'shalarni bosadi. Noto'g'ri katak bosilsa raund
 * yutqazilgan. To'g'ri javobda daraja oshadi; ketma-ket 2 xatodan keyin mashq tugaydi.
 */
class GridMemoryViewModel(
    private val grade: GradeLevel,
    private val saver: BrainSaver,
    private val skillRepository: SkillRepository,
    private val appClock: AppClock,
    private val monotonicClock: MonotonicClock,
    private val random: Random = Random.Default,
    private val stageRepository: StageRepository? = null,
    /** Yo'l xaritasi bekati: natija yulduzga aylantiriladi ([starsFor]). */
    private val stageId: String? = null,
) : MviViewModel<GridMemoryState, GridMemoryIntent, Nothing>(GridMemoryState()) {

    private var ladder = newLadder()
    private var showJob: Job? = null
    private var startedAt = 0L
    private var startedAtEpochMillis = 0L

    init {
        viewModelScope.launch {
            val record = runCatching { skillRepository.observeBest().first()[Skills.GRID] ?: 0 }.getOrDefault(0)
            setState { copy(record = record) }
        }
    }

    override fun onIntent(intent: GridMemoryIntent) {
        when (intent) {
            GridMemoryIntent.Start -> start()
            is GridMemoryIntent.Tap -> tap(intent.cell)
            GridMemoryIntent.Next -> next()
            GridMemoryIntent.Again -> {
                showJob?.cancel()
                val record = maxOf(state.value.record, state.value.outcome?.best ?: 0)
                setState { GridMemoryState(record = record) }
            }
        }
    }

    private fun start() {
        if (state.value.phase != BrainPhase.INTRO) return
        ladder = newLadder()
        startedAt = monotonicClock.nowMillis()
        startedAtEpochMillis = appClock.epochMillis()
        playRound()
    }

    private fun playRound() {
        val grid = GridMemory.level(ladder.level)
        val lit = GridMemory.generate(grid, random)
        setState {
            copy(phase = BrainPhase.SHOWING, level = ladder.level, grid = grid, lit = emptySet(), tapped = emptySet(), wrongTap = null, lastCorrect = null)
        }
        showJob = viewModelScope.launch {
            delay(READY_MILLIS)
            setState { copy(lit = lit) }
            delay(grid.showMillis)
            setState { copy(phase = BrainPhase.INPUT) }
        }
    }

    private fun tap(cell: Int) {
        val snapshot = state.value
        if (snapshot.phase != BrainPhase.INPUT || cell in snapshot.tapped) return
        if (cell !in 0 until snapshot.grid.size * snapshot.grid.size) return
        if (cell !in snapshot.lit) {
            ladder.onResult(false)
            setState { copy(wrongTap = cell, phase = BrainPhase.FEEDBACK, lastCorrect = false) }
            return
        }
        val tapped = snapshot.tapped + cell
        if (tapped == snapshot.lit) {
            ladder.onResult(true)
            setState { copy(tapped = tapped, phase = BrainPhase.FEEDBACK, lastCorrect = true) }
        } else {
            setState { copy(tapped = tapped) }
        }
    }

    private fun next() {
        if (state.value.phase != BrainPhase.FEEDBACK) return
        if (ladder.finished) finish() else playRound()
    }

    private fun finish() {
        val best = ladder.best
        val previous = state.value.record
        setState { copy(phase = BrainPhase.FINISHED) }
        viewModelScope.launch {
            try {
                val outcome = saver.save(
                    gameId = GameId.GRID_MEMORY,
                    topicCode = TopicCodes.BRAIN_GRID,
                    skill = Skills.GRID,
                    grade = grade,
                    best = best,
                    previousRecord = previous,
                    levels = GridMemory.levelRange,
                    durationMillis = monotonicClock.nowMillis() - startedAt,
                    startedAtEpochMillis = startedAtEpochMillis,
                )
                if (stageId != null && stageRepository != null) stageRepository.saveStars(stageId, starsFor(best))
                setState { copy(outcome = outcome, saveStatus = SaveStatus.SAVED) }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                setState { copy(saveStatus = SaveStatus.FAILED) }
            }
        }
    }

    private fun newLadder() = Ladder(1, GridMemory.levelRange, downOnFail = false, maxFailsInRow = 2)

    companion object {
        const val READY_MILLIS = 600L

        fun starsFor(best: Int): Int = when {
            best >= 4 -> 3
            best >= 2 -> 2
            best >= 1 -> 1
            else -> 0
        }
    }
}
