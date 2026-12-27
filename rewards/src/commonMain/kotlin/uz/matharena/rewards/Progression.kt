package uz.matharena.rewards

import uz.matharena.core.practice.PlayerProgress

data class ProgressionResult(
    val progress: PlayerProgress,
    val bonusXp: Int,
    val bonusCoins: Int,
    val newBadges: List<Badge>,
    val dailyTaskCompleted: Boolean,
    val streakBonus: Boolean,
)

/** O'yin tugagach rivojni yangilaydi: hisoblagichlar, streak, kunlik topshiriq, nishonlar. Sof funksiya. */
object Progression {
    fun apply(before: PlayerProgress, game: GameSummary, day: Long): ProgressionResult {
        val streak = StreakRules.advance(before, day)
        val sameDay = before.today == day
        var progress = before.copy(
            totalCorrect = before.totalCorrect + game.correct,
            hardCorrect = before.hardCorrect + game.hardCorrect,
            logicCorrect = before.logicCorrect + game.logicCorrect,
            gamesFinished = before.gamesFinished + 1,
            streakDays = streak.streakDays,
            lastPlayedDay = maxOf(day, before.lastPlayedDay ?: day),
            freezeUsedWeek = streak.freezeUsedWeek,
            today = day,
            todayGames = (if (sameDay) before.todayGames else 0) + 1,
            todayCorrect = (if (sameDay) before.todayCorrect else 0) + game.correct,
            todayGameIds = (if (sameDay) before.todayGameIds else emptySet()) + game.gameId,
            todayTaskDone = sameDay && before.todayTaskDone,
            playedTopics = before.playedTopics + game.topicsPlayed,
        )

        var bonusXp = 0
        var bonusCoins = 0
        if (streak.reachedBonus) {
            bonusXp += StreakRules.BONUS_XP
            bonusCoins += StreakRules.BONUS_COINS
        }

        val task = DailyTask.forDay(day)
        val dailyCompleted = !progress.todayTaskDone && task.progressOn(progress, day) >= task.target
        if (dailyCompleted) {
            bonusXp += DailyTask.REWARD_XP
            bonusCoins += DailyTask.REWARD_COINS
            progress = progress.copy(todayTaskDone = true, dailyTasksDone = progress.dailyTasksDone + 1)
        }

        val newBadges = BadgeRules.newlyEarned(progress, game)
        progress = progress.copy(badges = progress.badges + newBadges.map { it.code })
        return ProgressionResult(progress, bonusXp, bonusCoins, newBadges, dailyCompleted, streak.reachedBonus)
    }
}
