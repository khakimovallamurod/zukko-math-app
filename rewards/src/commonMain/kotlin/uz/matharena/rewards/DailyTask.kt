package uz.matharena.rewards

import uz.matharena.core.practice.PlayerProgress

/** Kunlik topshiriq. Har kuni kun raqamidan aniqlanadi, hamma uchun bir xil. */
sealed interface DailyTask {
    val target: Int

    data class PlayGames(override val target: Int) : DailyTask
    data class CorrectAnswers(override val target: Int) : DailyTask
    data class PlayGame(val gameId: String) : DailyTask {
        override val target: Int get() = 1
    }

    companion object {
        const val REWARD_XP = 50
        const val REWARD_COINS = 20
        private val featuredGames = listOf(GameIds.BRIDGE, GameIds.SEQUENCE, GameIds.BALANCE)

        fun forDay(day: Long): DailyTask = when (day.mod(3L).toInt()) {
            0 -> PlayGames(3)
            1 -> CorrectAnswers(25)
            else -> PlayGame(featuredGames[(day / 3).mod(featuredGames.size.toLong()).toInt()])
        }
    }
}

/** Bugungi topshiriq bo'yicha bajarilgan qism (0..target). */
fun DailyTask.progressOn(progress: PlayerProgress, today: Long): Int {
    if (progress.today != today) return 0
    val value = when (this) {
        is DailyTask.PlayGames -> progress.todayGames
        is DailyTask.CorrectAnswers -> progress.todayCorrect
        is DailyTask.PlayGame -> if (gameId in progress.todayGameIds) 1 else 0
    }
    return value.coerceAtMost(target)
}
