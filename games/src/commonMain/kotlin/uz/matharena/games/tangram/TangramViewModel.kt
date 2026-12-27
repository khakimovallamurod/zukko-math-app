package uz.matharena.games.tangram

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import uz.matharena.core.model.Difficulty
import uz.matharena.core.model.GradeLevel
import uz.matharena.core.mvi.MviViewModel
import uz.matharena.core.stage.StageRepository
import uz.matharena.core.time.AppClock
import uz.matharena.core.time.MonotonicClock
import uz.matharena.engine.game.GameId
import uz.matharena.engine.generator.TopicCodes
import uz.matharena.engine.puzzle.Tangram
import uz.matharena.engine.puzzle.TangramBoard
import uz.matharena.engine.puzzle.TangramPiece
import uz.matharena.games.common.GameRecorder
import uz.matharena.games.common.PuzzleOutcome
import uz.matharena.games.common.SaveStatus

data class TangramState(
    /** Yo'l xaritasidan ochilgan: bosqichlar ro'yxati va "keyingi bosqich" ko'rsatilmaydi. */
    val singleLevel: Boolean = false,
    /** Tanlangan bosqich; `null` — bosqichlar ro'yxati. */
    val levelIndex: Int? = null,
    val board: TangramBoard? = null,
    val selectedPiece: TangramPiece? = null,
    val orientations: Map<TangramPiece, Int> = emptyMap(),
    /** Oxirgi urinish sig'madi (qisqa ogohlantirish uchun). */
    val lastMoveRejected: Boolean = false,
    val solvedLevels: Set<String> = emptySet(),
    val outcome: PuzzleOutcome? = null,
    val saveStatus: SaveStatus = SaveStatus.NONE,
) {
    fun orientationOf(piece: TangramPiece): Int = orientations[piece] ?: 0
}

sealed interface TangramIntent {
    data class OpenLevel(val index: Int) : TangramIntent
    data object BackToLevels : TangramIntent
    data class SelectPiece(val piece: TangramPiece) : TangramIntent
    data object Rotate : TangramIntent
    /** Maydondagi kvadratga tegish: tanlangan bo'lakni qo'yadi yoki u yerdagi bo'lakni olib tashlaydi. */
    data class TapCell(val x: Int, val y: Int) : TangramIntent
}

class TangramViewModel(
    private val grade: GradeLevel,
    private val stageRepository: StageRepository,
    private val recorder: GameRecorder,
    private val appClock: AppClock,
    private val monotonicClock: MonotonicClock,
    /** Yo'l xaritasi bekati: bitta bosqich ochiladi, yechilsa [stageId] ga ham 3 yulduz. */
    initialLevel: Int? = null,
    private val stageId: String? = null,
) : MviViewModel<TangramState, TangramIntent, Nothing>(TangramState(singleLevel = initialLevel != null)) {

    private var startedAt = 0L
    private var startedAtEpochMillis = 0L

    init {
        stageRepository.observeStars()
            .onEach { stars -> setState { copy(solvedLevels = stars.filterValues { it > 0 }.keys) } }
            .launchIn(viewModelScope)
        initialLevel?.let(::open)
    }

    override fun onIntent(intent: TangramIntent) {
        when (intent) {
            is TangramIntent.OpenLevel -> open(intent.index)
            TangramIntent.BackToLevels -> setState { copy(levelIndex = null, board = null, selectedPiece = null, outcome = null) }
            is TangramIntent.SelectPiece -> setState { copy(selectedPiece = intent.piece, lastMoveRejected = false) }
            TangramIntent.Rotate -> rotate()
            is TangramIntent.TapCell -> tap(intent.x, intent.y)
        }
    }

    private fun open(index: Int) {
        val level = Tangram.levels.getOrNull(index) ?: return
        startedAt = monotonicClock.nowMillis()
        startedAtEpochMillis = appClock.epochMillis()
        setState {
            copy(
                levelIndex = index,
                board = TangramBoard(level),
                selectedPiece = TangramPiece.entries.first(),
                orientations = emptyMap(),
                lastMoveRejected = false,
                outcome = null,
                saveStatus = SaveStatus.NONE,
            )
        }
    }

    private fun rotate() {
        val piece = state.value.selectedPiece ?: return
        val next = (state.value.orientationOf(piece) + 1) % piece.orientations.size
        setState { copy(orientations = orientations + (piece to next)) }
    }

    /**
     * Avval tanlangan bo'lakni qo'yishga urinadi; sig'masa va shu kvadratda qo'yilgan bo'lak bo'lsa,
     * o'shani qaytarib oladi (bir kvadratda ikki bo'lakning uchburchaklari bo'lishi mumkin).
     */
    private fun tap(x: Int, y: Int) {
        val snapshot = state.value
        val board = snapshot.board ?: return
        if (board.isComplete) return
        val piece = snapshot.selectedPiece
        val next = piece?.let { board.place(it, snapshot.orientationOf(it), x, y) }
        if (next != null) {
            val remaining = TangramPiece.entries.firstOrNull { it !in next.placed }
            setState { copy(board = next, selectedPiece = remaining, lastMoveRejected = false) }
            if (next.isComplete) finish(next)
            return
        }
        val placed = board.pieceAt(x, y)
        if (placed != null) {
            setState { copy(board = board.remove(placed), selectedPiece = placed, lastMoveRejected = false) }
        } else {
            setState { copy(lastMoveRejected = true) }
        }
    }

    private fun finish(board: TangramBoard) {
        val duration = monotonicClock.nowMillis() - startedAt
        viewModelScope.launch {
            try {
                stageRepository.saveStars(stageId(board.level.id), 3)
                stageId?.let { stageRepository.saveStars(it, 3) }
                val outcome = recorder.recordPuzzle(
                    gameId = GameId.TANGRAM,
                    topicCode = TopicCodes.TANGRAM,
                    grade = grade,
                    solved = true,
                    baseXp = LEVEL_XP,
                    baseCoins = LEVEL_COINS,
                    difficulty = Difficulty.MEDIUM,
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
        const val LEVEL_XP = 40
        const val LEVEL_COINS = 5
        fun stageId(levelId: String) = "tangram.$levelId"
    }
}
