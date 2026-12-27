package uz.matharena.core.practice

/**
 * O'quvchining umumiy rivoji: hisoblagichlar, streak, bugungi faollik, nishonlar.
 * Qoidalar `rewards` modulida; bu yerda faqat ma'lumot.
 */
data class PlayerProgress(
    val totalCorrect: Long = 0,
    val hardCorrect: Long = 0,
    val logicCorrect: Long = 0,
    val gamesFinished: Long = 0,
    val dailyTasksDone: Long = 0,
    val streakDays: Int = 0,
    val lastPlayedDay: Long? = null,
    /** Streak'ni saqlab qolish uchun o'tkazib yuborilgan kun ishlatilgan hafta raqami. */
    val freezeUsedWeek: Long? = null,
    val today: Long? = null,
    val todayGames: Int = 0,
    val todayCorrect: Int = 0,
    val todayGameIds: Set<String> = emptySet(),
    val todayTaskDone: Boolean = false,
    val playedTopics: Set<String> = emptySet(),
    val badges: Set<String> = emptySet(),
)
