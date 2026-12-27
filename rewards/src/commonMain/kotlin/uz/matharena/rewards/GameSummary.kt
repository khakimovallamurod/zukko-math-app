package uz.matharena.rewards

/** O'yin natijasining nishon va topshiriqlar uchun kerakli qismi. */
data class GameSummary(
    val gameId: String,
    val correct: Int,
    val total: Int,
    val hardCorrect: Int,
    val logicCorrect: Int,
    val bestStreak: Int,
    /** Javob berilgan savollarning mavzulari (aralash o'yinda bir nechta). */
    val topicsPlayed: Set<String>,
    /** O'quvchi sinfidagi barcha mavzular (Kashfiyotchi nishoni uchun). */
    val gradeTopics: Set<String>,
    /** Boss jangi: g'alaba qozonildimi. Boshqa o'yinlarda `null`. */
    val won: Boolean? = null,
) {
    val isPerfect: Boolean get() = total > 0 && correct == total
}

object GameIds {
    const val QUICK_MATH = "quick_math"
    const val BRIDGE = "bridge"
    const val SEQUENCE = "sequence"
    const val BALANCE = "balance"
    const val BOSS = "boss"
    const val TEST = "test"
    const val PIZZA = "pizza"
    const val SUDOKU = "sudoku"
    const val TANGRAM = "tangram"
    const val PRACTICE = "practice"
    /** Bosh ekrandagi yo'l xaritasi (o'yin emas, bo'lim). */
    const val ROADMAP = "roadmap"
}
