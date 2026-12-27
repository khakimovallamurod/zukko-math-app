package uz.matharena.rewards

import uz.matharena.core.practice.PlayerProgress

/** 16 ta nishon (docs/04-nishonlar.md). */
enum class Badge(val code: String) {
    FIRST_STEP("first_step"),
    LIGHTNING("lightning"),
    PATIENT("patient"),
    LOGIC_MASTER("logic_master"),
    WEEK_FIRE("week_fire"),
    BRIDGE_BUILDER("bridge_builder"),
    BOSS_SLAYER("boss_slayer"),
    PERFECT_TEST("perfect_test"),
    HUNDRED("hundred"),
    THOUSAND("thousand"),
    COMBO_MASTER("combo_master"),
    DAILY_TEN("daily_ten"),
    EXPLORER("explorer"),
    HARD_WORKER("hard_worker"),
    SCALE_MASTER("scale_master"),
    SEQUENCE_DETECTIVE("sequence_detective");

    companion object {
        fun fromCode(code: String): Badge? = entries.firstOrNull { it.code == code }
    }
}

object BadgeRules {
    const val LIGHTNING_CORRECT = 20
    const val PATIENT_DAYS = 30
    const val LOGIC_MASTER_COUNT = 100L
    const val COMBO_MASTER_STREAK = 15
    const val DAILY_TEN_COUNT = 10L
    const val HARD_WORKER_COUNT = 50L
    const val PERFECT_TEST_MIN_QUESTIONS = 20

    /** [progress] — shu o'yindan keyingi holat. Faqat hali olinmagan nishonlar qaytariladi. */
    fun newlyEarned(progress: PlayerProgress, game: GameSummary): List<Badge> =
        Badge.entries.filter { it.code !in progress.badges && isEarned(it, progress, game) }

    private fun isEarned(badge: Badge, p: PlayerProgress, game: GameSummary): Boolean = when (badge) {
        Badge.FIRST_STEP -> p.gamesFinished >= 1
        Badge.LIGHTNING -> game.gameId == GameIds.QUICK_MATH && game.correct >= LIGHTNING_CORRECT
        Badge.PATIENT -> p.streakDays >= PATIENT_DAYS
        Badge.LOGIC_MASTER -> p.logicCorrect >= LOGIC_MASTER_COUNT
        Badge.WEEK_FIRE -> p.streakDays >= StreakRules.BONUS_EVERY_DAYS
        Badge.BRIDGE_BUILDER -> game.gameId == GameIds.BRIDGE && game.isPerfect
        Badge.BOSS_SLAYER -> game.gameId == GameIds.BOSS && game.won == true
        Badge.PERFECT_TEST -> game.gameId == GameIds.TEST && game.total >= PERFECT_TEST_MIN_QUESTIONS && game.isPerfect
        Badge.HUNDRED -> p.totalCorrect >= 100
        Badge.THOUSAND -> p.totalCorrect >= 1000
        Badge.COMBO_MASTER -> game.bestStreak >= COMBO_MASTER_STREAK
        Badge.DAILY_TEN -> p.dailyTasksDone >= DAILY_TEN_COUNT
        Badge.EXPLORER -> game.gradeTopics.isNotEmpty() && p.playedTopics.containsAll(game.gradeTopics)
        Badge.HARD_WORKER -> p.hardCorrect >= HARD_WORKER_COUNT
        Badge.SCALE_MASTER -> game.gameId == GameIds.BALANCE && game.isPerfect
        Badge.SEQUENCE_DETECTIVE -> game.gameId == GameIds.SEQUENCE && game.isPerfect
    }
}
