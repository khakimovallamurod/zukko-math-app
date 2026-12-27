package uz.matharena.games.sudoku

import androidx.lifecycle.viewModelScope
import kotlin.random.Random
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import uz.matharena.core.model.Difficulty
import uz.matharena.core.model.GradeLevel
import uz.matharena.core.mvi.MviViewModel
import uz.matharena.core.stage.StageRepository
import uz.matharena.core.time.AppClock
import uz.matharena.core.time.MonotonicClock
import uz.matharena.engine.game.GameId
import uz.matharena.engine.generator.TopicCodes
import uz.matharena.engine.puzzle.Sudoku
import uz.matharena.engine.puzzle.SudokuPuzzle
import uz.matharena.engine.puzzle.SudokuSize
import uz.matharena.games.common.PuzzleOutcome
import uz.matharena.games.common.GameRecorder
import uz.matharena.games.common.SaveStatus

data class SudokuState(
    val size: SudokuSize? = null,
    val puzzle: SudokuPuzzle? = null,
    val grid: List<Int> = emptyList(),
    val selected: Int? = null,
    val conflicts: Set<Int> = emptySet(),
    val elapsedMillis: Long = 0,
    val solved: Boolean = false,
    val generating: Boolean = false,
    val outcome: PuzzleOutcome? = null,
    val saveStatus: SaveStatus = SaveStatus.NONE,
)

sealed interface SudokuIntent {
    data class Start(val size: SudokuSize) : SudokuIntent
    data class Select(val index: Int) : SudokuIntent
    data class Enter(val value: Int) : SudokuIntent
    data object Erase : SudokuIntent
    data object ChooseSize : SudokuIntent
}

class SudokuViewModel(
    private val grade: GradeLevel,
    private val recorder: GameRecorder,
    private val stageRepository: StageRepository,
    private val appClock: AppClock,
    private val monotonicClock: MonotonicClock,
    private val random: Random = Random.Default,
    /** 9×9 generatsiyasi asosiy oqimni band qilmasligi uchun. */
    private val computeDispatcher: CoroutineDispatcher = Dispatchers.Default,
    /** Yo'l xaritasi bekati: o'lcham oldindan tanlangan, yechilsa 3 yulduz saqlanadi. */
    initialSize: SudokuSize? = null,
    private val stageId: String? = null,
) : MviViewModel<SudokuState, SudokuIntent, Nothing>(SudokuState()) {

    private var timer: Job? = null
    private var startedAt = 0L
    private var startedAtEpochMillis = 0L

    init {
        initialSize?.let(::start)
    }

    override fun onIntent(intent: SudokuIntent) {
        when (intent) {
            is SudokuIntent.Start -> start(intent.size)
            is SudokuIntent.Select -> select(intent.index)
            is SudokuIntent.Enter -> enter(intent.value)
            SudokuIntent.Erase -> enter(0)
            SudokuIntent.ChooseSize -> {
                timer?.cancel()
                setState { SudokuState() }
            }
        }
    }

    private fun start(size: SudokuSize) {
        timer?.cancel()
        setState { SudokuState(size = size, generating = true) }
        timer = viewModelScope.launch {
            val seed = random.nextLong()
            val puzzle = withContext(computeDispatcher) { Sudoku.generate(size, Random(seed)) }
            startedAt = monotonicClock.nowMillis()
            startedAtEpochMillis = appClock.epochMillis()
            setState { copy(puzzle = puzzle, grid = puzzle.givens, generating = false) }
            while (!state.value.solved) {
                delay(1_000)
                setState { copy(elapsedMillis = monotonicClock.nowMillis() - startedAt) }
            }
        }
    }

    private fun select(index: Int) {
        val puzzle = state.value.puzzle ?: return
        if (state.value.solved || puzzle.isGiven(index)) return
        setState { copy(selected = index) }
    }

    private fun enter(value: Int) {
        val snapshot = state.value
        val puzzle = snapshot.puzzle ?: return
        val index = snapshot.selected ?: return
        if (snapshot.solved || puzzle.isGiven(index) || value !in 0..puzzle.size.n) return
        val grid = snapshot.grid.toMutableList().also { it[index] = value }
        val solved = puzzle.isSolved(grid)
        setState { copy(grid = grid, conflicts = puzzle.conflicts(grid), solved = solved, selected = if (solved) null else selected) }
        if (solved) finish(puzzle)
    }

    private fun finish(puzzle: SudokuPuzzle) {
        val duration = monotonicClock.nowMillis() - startedAt
        setState { copy(elapsedMillis = duration) }
        viewModelScope.launch {
            try {
                stageId?.let { stageRepository.saveStars(it, 3) }
                val (xp, coins) = rewardFor(puzzle.size)
                val outcome = recorder.recordPuzzle(
                    gameId = GameId.SUDOKU,
                    topicCode = TopicCodes.SUDOKU,
                    grade = grade,
                    solved = true,
                    baseXp = xp,
                    baseCoins = coins,
                    difficulty = difficultyOf(puzzle.size),
                    durationMillis = duration,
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
        /** Yechilgan sudoku uchun XP va tanga (docs/06-bosqich-2b.md, tasdiqlanishi kerak). */
        fun rewardFor(size: SudokuSize): Pair<Int, Int> = when (size) {
            SudokuSize.FOUR -> 25 to 3
            SudokuSize.SIX -> 50 to 6
            SudokuSize.NINE -> 100 to 12
        }

        fun difficultyOf(size: SudokuSize): Difficulty = when (size) {
            SudokuSize.FOUR -> Difficulty.EASY
            SudokuSize.SIX -> Difficulty.MEDIUM
            SudokuSize.NINE -> Difficulty.HARD
        }
    }
}
