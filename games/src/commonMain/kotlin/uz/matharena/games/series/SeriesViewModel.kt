package uz.matharena.games.series

import androidx.lifecycle.viewModelScope
import kotlin.random.Random
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import uz.matharena.core.model.Difficulty
import uz.matharena.core.model.GradeLevel
import uz.matharena.core.mvi.MviViewModel
import uz.matharena.core.practice.PracticeRepository
import uz.matharena.core.stage.StageRepository
import uz.matharena.core.time.AppClock
import uz.matharena.core.time.MonotonicClock
import uz.matharena.engine.game.GameConfig
import uz.matharena.engine.game.GameResult
import uz.matharena.engine.question.Question
import uz.matharena.games.common.AnswerOutcome
import uz.matharena.games.common.GameRecorder
import uz.matharena.games.common.Reveal
import uz.matharena.games.common.RewardSummary
import uz.matharena.games.common.SaveStatus

enum class SeriesPhase { LOADING, PLAYING, FINISHED, ERROR }

data class SeriesState(
    val kind: SeriesKind,
    val phase: SeriesPhase = SeriesPhase.LOADING,
    val question: Question? = null,
    val answeredCount: Int = 0,
    val questionCount: Int = kind.defaultQuestionCount,
    val livesLeft: Int? = kind.lives,
    /** Har javob to'g'ri/noto'g'ri (Ko'prik taxtalari uchun). */
    val outcomes: List<Boolean> = emptyList(),
    val xp: Int = 0,
    val streak: Int = 0,
    val reveal: Reveal? = null,
    val starBurstCount: Int = 0,
    val encouragementIndex: Int? = null,
    val result: GameResult? = null,
    val saveStatus: SaveStatus = SaveStatus.NONE,
    val rewards: RewardSummary? = null,
    val showingReview: Boolean = false,
)

sealed interface SeriesIntent {
    data class Choose(val index: Int) : SeriesIntent
    /** Variantsiz javob (Kasr pitsasi). */
    data class SubmitValue(val value: Int) : SeriesIntent
    data object PlayAgain : SeriesIntent
    data object OpenReview : SeriesIntent
    data object CloseReview : SeriesIntent
}

class SeriesViewModel(
    private val kind: SeriesKind,
    private val grade: GradeLevel,
    testTopic: String?,
    private val questionCount: Int,
    private val practiceRepository: PracticeRepository,
    private val recorder: GameRecorder,
    private val stageRepository: StageRepository,
    /** Sarguzasht xaritasi tuguni: natija yulduzlari shu id bilan saqlanadi. */
    private val stageId: String? = null,
    /** Belgilangan qiyinlik (sarguzasht tuguni); `null` — saqlangan holatdan. */
    private val fixedDifficulty: Difficulty? = null,
    private val appClock: AppClock,
    private val monotonicClock: MonotonicClock,
    private val random: Random = Random.Default,
) : MviViewModel<SeriesState, SeriesIntent, Nothing>(SeriesState(kind, questionCount = questionCount)) {

    private val topicCode = kind.topicCode(grade, testTopic)
    private var session: SeriesSession? = null
    private var job: Job? = null
    private var startedAtEpochMillis = 0L

    init {
        start()
    }

    override fun onIntent(intent: SeriesIntent) {
        when (intent) {
            is SeriesIntent.Choose -> answer { it.answer(intent.index, monotonicClock.nowMillis()) }
            is SeriesIntent.SubmitValue -> answer { it.answerValue(intent.value, monotonicClock.nowMillis()) }
            SeriesIntent.PlayAgain -> start()
            SeriesIntent.OpenReview -> setState { copy(showingReview = true) }
            SeriesIntent.CloseReview -> setState { copy(showingReview = false) }
        }
    }

    private fun start() {
        job?.cancel()
        session = null
        setState { SeriesState(kind, questionCount = questionCount) }
        job = viewModelScope.launch {
            val progress = try {
                practiceRepository.topicProgress(topicCode, appClock.tashkentEpochDay())
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                setState { copy(phase = SeriesPhase.ERROR) }
                return@launch
            }
            startedAtEpochMillis = appClock.epochMillis()
            val newSession = SeriesGame(kind, questionCount).newSession(
                GameConfig(
                    topicCode = topicCode,
                    startDifficulty = fixedDifficulty ?: kind.startDifficulty(progress.difficulty),
                    xpTodayBefore = progress.xpToday,
                    seed = random.nextLong(),
                    startedAtMillis = monotonicClock.nowMillis(),
                ),
            )
            session = newSession
            setState { copy(phase = SeriesPhase.PLAYING, question = newSession.current, livesLeft = newSession.livesLeft) }
        }
    }

    private fun answer(submit: (SeriesSession) -> AnswerOutcome?) {
        val current = session ?: return
        val snapshot = state.value
        if (snapshot.phase != SeriesPhase.PLAYING || snapshot.reveal != null) return
        val outcome = submit(current) ?: return
        val feedback = kind.instantFeedback
        setState {
            copy(
                answeredCount = current.answeredCount,
                outcomes = current.outcomes,
                livesLeft = current.livesLeft,
                xp = current.xp,
                streak = current.streak,
                reveal = if (feedback) Reveal(outcome.chosenIndex, outcome.question.correctIndex, outcome.isCorrect) else null,
                starBurstCount = if (feedback && outcome.isCorrect) starBurstCount + 1 else starBurstCount,
                encouragementIndex = if (feedback && !outcome.isCorrect) random.nextInt(ENCOURAGEMENT_VARIANTS) else null,
                question = if (feedback || current.isComplete) question else current.current,
            )
        }
        if (!feedback) current.markQuestionShown(monotonicClock.nowMillis())
        job = viewModelScope.launch {
            if (feedback) delay(if (outcome.isCorrect) REVEAL_CORRECT_MILLIS else REVEAL_WRONG_MILLIS)
            if (session !== current) return@launch
            if (current.isComplete) {
                finish(current)
            } else if (feedback) {
                current.markQuestionShown(monotonicClock.nowMillis())
                setState { copy(question = current.current, reveal = null, encouragementIndex = null) }
            }
        }
    }

    private suspend fun finish(finished: SeriesSession) {
        val result = finished.result(monotonicClock.nowMillis())
        setState { copy(phase = SeriesPhase.FINISHED, reveal = null, encouragementIndex = null, result = result) }
        try {
            stageId?.let { stageRepository.saveStars(it, stageStars(result)) }
            val rewards = recorder.record(result, grade, startedAtEpochMillis)
            setState { copy(saveStatus = SaveStatus.SAVED, rewards = rewards) }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            setState { copy(saveStatus = SaveStatus.FAILED) }
        }
    }

    /** Boss tugunida mag'lubiyat 0 yulduz; boshqalarida aniqlik bo'yicha. */
    private fun stageStars(result: GameResult): Int = if (result.won == false) 0 else result.stars

    companion object {
        const val REVEAL_CORRECT_MILLIS = 600L
        const val REVEAL_WRONG_MILLIS = 1_500L
        const val ENCOURAGEMENT_VARIANTS = 3
    }
}
