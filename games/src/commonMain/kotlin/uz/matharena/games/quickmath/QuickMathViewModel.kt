package uz.matharena.games.quickmath

import androidx.lifecycle.viewModelScope
import kotlin.random.Random
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import uz.matharena.core.model.GradeLevel
import uz.matharena.core.mvi.MviViewModel
import uz.matharena.core.practice.PracticeRepository
import uz.matharena.core.stage.StageRepository
import uz.matharena.core.time.AppClock
import uz.matharena.core.time.MonotonicClock
import uz.matharena.engine.game.GameConfig
import uz.matharena.engine.game.GameResult
import uz.matharena.engine.question.Question
import uz.matharena.games.common.GameRecorder
import uz.matharena.games.common.Reveal
import uz.matharena.games.common.RewardSummary
import uz.matharena.games.common.SaveStatus

enum class QuickMathPhase { LOADING, COUNTDOWN, PLAYING, FINISHED, ERROR }

data class QuickMathState(
    val phase: QuickMathPhase = QuickMathPhase.LOADING,
    val countdown: Int = QuickMathViewModel.COUNTDOWN_SECONDS,
    val question: Question? = null,
    val remainingMillis: Long = QuickMathGame.DURATION_MILLIS,
    val xp: Int = 0,
    val coins: Int = 0,
    val streak: Int = 0,
    val reveal: Reveal? = null,
    /** Har to'g'ri javobda oshadi — yulduz animatsiyasini ishga tushiradi. */
    val starBurstCount: Int = 0,
    /** Xato javobda boyqush aytadigan dalda matni indeksi. */
    val encouragementIndex: Int? = null,
    val result: GameResult? = null,
    val saveStatus: SaveStatus = SaveStatus.NONE,
    val rewards: RewardSummary? = null,
    val showingReview: Boolean = false,
)

sealed interface QuickMathIntent {
    data class Choose(val index: Int) : QuickMathIntent
    data object PlayAgain : QuickMathIntent
    data object OpenReview : QuickMathIntent
    data object CloseReview : QuickMathIntent
}

class QuickMathViewModel(
    private val topicCode: String,
    private val grade: GradeLevel,
    private val practiceRepository: PracticeRepository,
    private val recorder: GameRecorder,
    private val stageRepository: StageRepository,
    private val appClock: AppClock,
    private val monotonicClock: MonotonicClock,
    /** Yo'l xaritasi bekati: natija yulduzlari shu id bilan saqlanadi. */
    private val stageId: String? = null,
    private val random: Random = Random.Default,
) : MviViewModel<QuickMathState, QuickMathIntent, Nothing>(QuickMathState()) {

    private var session: QuickMathSession? = null
    private var gameJob: Job? = null
    private var startedAtEpochMillis = 0L

    init {
        startGame()
    }

    override fun onIntent(intent: QuickMathIntent) {
        when (intent) {
            is QuickMathIntent.Choose -> choose(intent.index)
            QuickMathIntent.PlayAgain -> startGame()
            QuickMathIntent.OpenReview -> setState { copy(showingReview = true) }
            QuickMathIntent.CloseReview -> setState { copy(showingReview = false) }
        }
    }

    private fun startGame() {
        gameJob?.cancel()
        session = null
        setState { QuickMathState() }
        gameJob = viewModelScope.launch {
            val day = appClock.tashkentEpochDay()
            val progress = try {
                practiceRepository.topicProgress(topicCode, day)
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                setState { copy(phase = QuickMathPhase.ERROR) }
                return@launch
            }
            for (second in COUNTDOWN_SECONDS downTo 1) {
                setState { copy(phase = QuickMathPhase.COUNTDOWN, countdown = second) }
                delay(1_000)
            }
            startedAtEpochMillis = appClock.epochMillis()
            val now = monotonicClock.nowMillis()
            val newSession = QuickMathGame.newSession(
                GameConfig(
                    topicCode = topicCode,
                    startDifficulty = progress.difficulty,
                    xpTodayBefore = progress.xpToday,
                    seed = random.nextLong(),
                    startedAtMillis = now,
                ),
            )
            session = newSession
            setState {
                copy(
                    phase = QuickMathPhase.PLAYING,
                    question = newSession.current,
                    remainingMillis = newSession.remainingMillis(now),
                )
            }
            while (!newSession.isFinished(monotonicClock.nowMillis())) {
                setState { copy(remainingMillis = newSession.remainingMillis(monotonicClock.nowMillis())) }
                delay(TICK_MILLIS)
            }
            finish(newSession)
        }
    }

    private fun choose(index: Int) {
        val current = session ?: return
        val snapshot = state.value
        if (snapshot.phase != QuickMathPhase.PLAYING || snapshot.reveal != null) return
        val outcome = current.answer(index, monotonicClock.nowMillis()) ?: return
        setState {
            copy(
                xp = current.xp,
                coins = current.coins,
                streak = current.streak,
                reveal = Reveal(index, outcome.question.correctIndex, outcome.isCorrect),
                starBurstCount = if (outcome.isCorrect) starBurstCount + 1 else starBurstCount,
                encouragementIndex = if (outcome.isCorrect) null else random.nextInt(ENCOURAGEMENT_VARIANTS),
            )
        }
        viewModelScope.launch {
            delay(if (outcome.isCorrect) REVEAL_CORRECT_MILLIS else REVEAL_WRONG_MILLIS)
            if (state.value.phase == QuickMathPhase.PLAYING && session === current) {
                current.markQuestionShown(monotonicClock.nowMillis())
                setState { copy(question = current.current, reveal = null, encouragementIndex = null) }
            }
        }
    }

    private suspend fun finish(finished: QuickMathSession) {
        val result = finished.result(monotonicClock.nowMillis())
        setState {
            copy(
                phase = QuickMathPhase.FINISHED,
                remainingMillis = 0,
                reveal = null,
                encouragementIndex = null,
                result = result,
            )
        }
        if (result.answers.isEmpty()) return
        try {
            stageId?.let { stageRepository.saveStars(it, result.stars) }
            val rewards = recorder.record(result, grade, startedAtEpochMillis)
            setState { copy(saveStatus = SaveStatus.SAVED, rewards = rewards) }
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            setState { copy(saveStatus = SaveStatus.FAILED) }
        }
    }

    companion object {
        const val COUNTDOWN_SECONDS = 3
        const val TICK_MILLIS = 100L
        const val REVEAL_CORRECT_MILLIS = 450L
        const val REVEAL_WRONG_MILLIS = 1_200L
        const val ENCOURAGEMENT_VARIANTS = 3
    }
}
