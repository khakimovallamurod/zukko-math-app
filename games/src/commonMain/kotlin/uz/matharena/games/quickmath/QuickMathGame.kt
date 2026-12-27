package uz.matharena.games.quickmath

import kotlin.random.Random
import uz.matharena.core.model.Difficulty
import uz.matharena.core.model.GradeLevel
import uz.matharena.engine.game.AnsweredQuestion
import uz.matharena.engine.game.Game
import uz.matharena.engine.game.GameConfig
import uz.matharena.engine.game.GameId
import uz.matharena.engine.game.GameResult
import uz.matharena.engine.game.GameRules
import uz.matharena.engine.game.GameSession
import uz.matharena.engine.question.Question
import uz.matharena.engine.score.AdaptiveDifficulty
import uz.matharena.engine.score.AnswerReward
import uz.matharena.engine.score.SessionScore
import uz.matharena.engine.topic.Topic
import uz.matharena.engine.topic.TopicCatalog

/** "Tezkor hisob": 60 soniya ichida iloji boricha ko'p misol. */
object QuickMathGame : Game<QuickMathSession> {
    const val DURATION_MILLIS = 60_000L

    /** Tezlik bonusi uchun bitta savolga ajratilgan vaqt. */
    const val QUESTION_BONUS_WINDOW_MILLIS = 10_000L

    override val id = GameId.QUICK_MATH
    override val rules = GameRules(durationMillis = DURATION_MILLIS)

    fun mixedTopicCode(grade: GradeLevel) = "g${grade.value}.mixed"

    override fun newSession(config: GameConfig): QuickMathSession {
        val topics = topicsFor(config.topicCode)
        require(topics.isNotEmpty()) { "Mavzu topilmadi: ${config.topicCode}" }
        return QuickMathSession(topics, config)
    }

    private fun topicsFor(code: String): List<Topic> {
        TopicCatalog.byCode(code)?.let { return listOf(it) }
        val mixed = Regex("""g(\d+)\.mixed""").matchEntire(code) ?: return emptyList()
        return TopicCatalog.forGrade(GradeLevel(mixed.groupValues[1].toInt()))
    }
}

data class AnswerOutcome(
    val question: Question,
    val chosenIndex: Int,
    val isCorrect: Boolean,
    val reward: AnswerReward,
)

class QuickMathSession internal constructor(
    private val topics: List<Topic>,
    private val config: GameConfig,
) : GameSession {
    private val random = Random(config.seed)
    private val adaptive = AdaptiveDifficulty(config.startDifficulty)
    private val score = SessionScore(config.xpTodayBefore)
    private val answered = mutableListOf<AnsweredQuestion>()
    private var questionShownAt = config.startedAtMillis
    private val endsAt = config.startedAtMillis + QuickMathGame.DURATION_MILLIS

    var current: Question = nextQuestion()
        private set

    val xp: Int get() = score.xp
    val coins: Int get() = score.coins
    val streak: Int get() = score.streak
    val difficulty: Difficulty get() = adaptive.current

    fun remainingMillis(nowMillis: Long): Long = (endsAt - nowMillis).coerceAtLeast(0)

    override fun isFinished(nowMillis: Long): Boolean = remainingMillis(nowMillis) == 0L

    /** Joriy savolga javob beradi va keyingi savolni tayyorlaydi. Vaqt tugagan bo'lsa `null`. */
    fun answer(choiceIndex: Int, nowMillis: Long): AnswerOutcome? {
        if (isFinished(nowMillis)) return null
        val question = current
        require(choiceIndex in question.choices.indices)
        val chosen = question.choices[choiceIndex]
        val isCorrect = chosen == question.answer
        val spent = (nowMillis - questionShownAt).coerceAtLeast(0)
        val reward = score.onAnswer(
            isCorrect = isCorrect,
            difficulty = question.difficulty,
            timeLeftMillis = QuickMathGame.QUESTION_BONUS_WINDOW_MILLIS - spent,
            timeTotalMillis = QuickMathGame.QUESTION_BONUS_WINDOW_MILLIS,
        )
        adaptive.record(isCorrect)
        answered += AnsweredQuestion(question, chosen, isCorrect, spent)
        current = nextQuestion()
        return AnswerOutcome(question, choiceIndex, isCorrect, reward)
    }

    /** Keyingi savol ekranga chiqqan vaqtni belgilaydi (tezlik bonusi shundan hisoblanadi). */
    fun markQuestionShown(nowMillis: Long) {
        questionShownAt = nowMillis
    }

    override fun result(nowMillis: Long): GameResult = GameResult(
        gameId = QuickMathGame.id,
        topicCode = config.topicCode,
        durationMillis = (nowMillis - config.startedAtMillis).coerceIn(0, QuickMathGame.DURATION_MILLIS),
        answers = answered.toList(),
        xp = score.xp,
        coins = score.coins,
        bestStreak = score.bestStreak,
        finalDifficulty = adaptive.current,
    )

    private fun nextQuestion(): Question {
        val topic = topics[random.nextInt(topics.size)]
        var question = topic.generate(adaptive.current, random)
        // Ketma-ket bir xil savol chiqmasin.
        if (answered.isNotEmpty()) {
            var attempts = 0
            while (question.prompt == answered.last().question.prompt && attempts++ < 5) {
                question = topic.generate(adaptive.current, random)
            }
        }
        return question
    }
}
