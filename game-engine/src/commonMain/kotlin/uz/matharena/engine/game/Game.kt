package uz.matharena.engine.game

import uz.matharena.core.model.Difficulty
import uz.matharena.engine.question.Question

enum class GameId(val key: String) {
    QUICK_MATH("quick_math"),
    BRIDGE("bridge"),
    SEQUENCE("sequence"),
    BALANCE("balance"),
    BOSS("boss"),
    TEST("test"),
    PIZZA("pizza"),
    SUDOKU("sudoku"),
    TANGRAM("tangram"),
    PRACTICE("practice"),
    ANZAN("anzan"),
    DIGIT_SPAN("digit_span"),
    GRID_MEMORY("grid_memory"),
    SCHULTE("schulte"),
    STROOP("stroop"),
    IQ("iq"),
}

/** O'yin qoidalari. `null` — cheklov yo'q. */
data class GameRules(
    val durationMillis: Long? = null,
    val questionCount: Int? = null,
    val lives: Int? = null,
)

/** Barcha o'yinlar uchun umumiy interfeys. Har o'yin o'z sessiya turini yaratadi. */
interface Game<out S : GameSession> {
    val id: GameId
    val rules: GameRules
    fun newSession(config: GameConfig): S
}

data class GameConfig(
    val topicCode: String,
    val startDifficulty: Difficulty,
    val xpTodayBefore: Int,
    val seed: Long,
    val startedAtMillis: Long,
)

interface GameSession {
    fun isFinished(nowMillis: Long): Boolean
    fun result(nowMillis: Long): GameResult
}

data class AnsweredQuestion(
    val question: Question,
    val chosen: Int,
    val isCorrect: Boolean,
    val timeSpentMillis: Long,
)

data class GameResult(
    val gameId: GameId,
    val topicCode: String,
    val durationMillis: Long,
    val answers: List<AnsweredQuestion>,
    val xp: Int,
    val coins: Int,
    val bestStreak: Int,
    val finalDifficulty: Difficulty,
    /** Jonli o'yinlarda (Boss jangi) g'alaba; boshqalarida `null`. */
    val won: Boolean? = null,
) {
    val correctCount: Int get() = answers.count { it.isCorrect }
    val mistakes: List<AnsweredQuestion> get() = answers.filterNot { it.isCorrect }

    /** 0–3 yulduz: aniqlik bo'yicha. */
    val stars: Int
        get() {
            if (answers.isEmpty()) return 0
            val accuracy = correctCount * 100 / answers.size
            return when {
                accuracy >= 90 -> 3
                accuracy >= 70 -> 2
                accuracy >= 40 -> 1
                else -> 0
            }
        }
}
