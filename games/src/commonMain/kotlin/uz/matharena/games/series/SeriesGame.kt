package uz.matharena.games.series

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
import uz.matharena.engine.generator.TopicCodes
import uz.matharena.engine.question.Question
import uz.matharena.engine.score.AdaptiveDifficulty
import uz.matharena.engine.score.SessionScore
import uz.matharena.engine.topic.Topic
import uz.matharena.games.common.AnswerOutcome
import uz.matharena.games.common.TopicResolver

/**
 * Savollar soni belgilangan o'yinlar. [instantFeedback] — javobdan keyin to'g'risi darhol ko'rsatiladimi
 * (Testda yo'q: tahlil oxirida).
 */
enum class SeriesKind(
    val gameId: GameId,
    val defaultQuestionCount: Int,
    val lives: Int?,
    val instantFeedback: Boolean,
) {
    BRIDGE(GameId.BRIDGE, 10, null, true),
    SEQUENCE(GameId.SEQUENCE, 8, null, true),
    BALANCE(GameId.BALANCE, 8, null, true),
    BOSS(GameId.BOSS, 15, 3, true),
    TEST(GameId.TEST, 10, null, false),
    PIZZA(GameId.PIZZA, 10, null, true),
    /** Yo'l xaritasi bekatidagi mashq: bitta mavzu, 8 savol. */
    PRACTICE(GameId.PRACTICE, 8, null, true);

    /** Savollar qaysi mavzudan olinadi. Testda o'quvchi tanlaydi. */
    fun topicCode(grade: GradeLevel, testTopic: String?): String = when (this) {
        // Yo'l xaritasida Ko'prik bekat mavzusida o'ynaladi; aks holda sinfning barcha mavzulari.
        BRIDGE, BOSS -> testTopic ?: TopicResolver.mixedCode(grade)
        SEQUENCE -> TopicCodes.LOGIC_SEQUENCE
        BALANCE -> TopicCodes.LOGIC_BALANCE
        PIZZA -> TopicCodes.FRACTION_PIZZA
        TEST, PRACTICE -> requireNotNull(testTopic) { "$this uchun mavzu kerak" }
    }

    /** Boss jangi kamida o'rta qiyinlikdan boshlanadi. */
    fun startDifficulty(saved: Difficulty): Difficulty =
        if (this == BOSS && saved == Difficulty.EASY) Difficulty.MEDIUM else saved

    companion object {
        val TEST_LENGTHS = listOf(10, 20, 30)
        fun fromGameId(key: String): SeriesKind? = entries.firstOrNull { it.gameId.key == key }
    }
}

class SeriesGame(private val kind: SeriesKind, private val questionCount: Int) : Game<SeriesSession> {
    init {
        require(questionCount > 0)
    }

    override val id: GameId = kind.gameId
    override val rules = GameRules(questionCount = questionCount, lives = kind.lives)

    override fun newSession(config: GameConfig) =
        SeriesSession(kind, TopicResolver.topicsFor(config.topicCode), questionCount, config)

    companion object {
        /** Tezlik bonusi uchun bitta savolga ajratilgan vaqt. */
        const val QUESTION_BONUS_WINDOW_MILLIS = 20_000L
    }
}

class SeriesSession internal constructor(
    val kind: SeriesKind,
    private val topics: List<Topic>,
    val questionCount: Int,
    private val config: GameConfig,
) : GameSession {
    private val random = Random(config.seed)
    private val adaptive = AdaptiveDifficulty(config.startDifficulty)
    private val score = SessionScore(config.xpTodayBefore)
    private val answered = mutableListOf<AnsweredQuestion>()
    private var questionShownAt = config.startedAtMillis
    private var lastAnswerAt = config.startedAtMillis

    var current: Question = nextQuestion()
        private set

    var livesLeft: Int? = kind.lives
        private set

    val answeredCount: Int get() = answered.size
    val outcomes: List<Boolean> get() = answered.map { it.isCorrect }
    val xp: Int get() = score.xp
    val coins: Int get() = score.coins
    val streak: Int get() = score.streak

    val isComplete: Boolean get() = answered.size >= questionCount || livesLeft == 0

    /** Vaqt bu o'yinlarda cheklanmagan, tugash faqat savollar yoki jonlarga bog'liq. */
    override fun isFinished(nowMillis: Long): Boolean = isComplete

    fun answer(choiceIndex: Int, nowMillis: Long): AnswerOutcome? {
        if (isComplete) return null
        require(choiceIndex in current.choices.indices)
        return answerValue(current.choices[choiceIndex], nowMillis)
    }

    /** Variantsiz javob (Kasr pitsasida tanlangan bo'laklar soni). */
    fun answerValue(chosen: Int, nowMillis: Long): AnswerOutcome? {
        if (isComplete) return null
        val question = current
        val choiceIndex = question.choices.indexOf(chosen)
        val isCorrect = chosen == question.answer
        val spent = (nowMillis - questionShownAt).coerceAtLeast(0)
        val reward = score.onAnswer(
            isCorrect = isCorrect,
            difficulty = question.difficulty,
            timeLeftMillis = SeriesGame.QUESTION_BONUS_WINDOW_MILLIS - spent,
            timeTotalMillis = SeriesGame.QUESTION_BONUS_WINDOW_MILLIS,
        )
        adaptive.record(isCorrect)
        answered += AnsweredQuestion(question, chosen, isCorrect, spent)
        lastAnswerAt = nowMillis
        if (!isCorrect) livesLeft = livesLeft?.minus(1)
        if (!isComplete) current = nextQuestion()
        return AnswerOutcome(question, choiceIndex, isCorrect, reward)
    }

    fun markQuestionShown(nowMillis: Long) {
        questionShownAt = nowMillis
    }

    /** Jonli o'yinda: barcha savollarga jon qolganda javob berilsa g'alaba. */
    val won: Boolean?
        get() = livesLeft?.let { isComplete && it > 0 }

    override fun result(nowMillis: Long): GameResult = GameResult(
        gameId = kind.gameId,
        topicCode = config.topicCode,
        durationMillis = (lastAnswerAt - config.startedAtMillis).coerceAtLeast(0),
        answers = answered.toList(),
        xp = score.xp,
        coins = score.coins,
        bestStreak = score.bestStreak,
        finalDifficulty = adaptive.current,
        won = won,
    )

    private fun nextQuestion(): Question {
        val topic = topics[random.nextInt(topics.size)]
        var question = topic.generate(adaptive.current, random)
        var attempts = 0
        while (answered.any { it.question.prompt == question.prompt } && attempts++ < 10) {
            question = topic.generate(adaptive.current, random)
        }
        return question
    }
}
