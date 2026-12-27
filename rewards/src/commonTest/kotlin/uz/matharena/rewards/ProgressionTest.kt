package uz.matharena.rewards

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import uz.matharena.core.practice.PlayerProgress

class ProgressionTest {
    private fun game(
        gameId: String = GameIds.QUICK_MATH,
        correct: Int = 5,
        total: Int = 8,
        hard: Int = 0,
        logic: Int = 0,
        bestStreak: Int = 3,
        topics: Set<String> = setOf("g1.add20"),
        gradeTopics: Set<String> = setOf("g1.add20", "g1.sub20"),
        won: Boolean? = null,
    ) = GameSummary(gameId, correct, total, hard, logic, bestStreak, topics, gradeTopics, won)

    /** Dushanba kuni (hafta boshi) uchun epoch kun. 2026-12-28 dushanba. */
    private val monday = 20_815L

    @Test
    fun weekStartsOnMonday() {
        assertEquals(StreakRules.weekOf(monday), StreakRules.weekOf(monday + 6))
        assertEquals(StreakRules.weekOf(monday) + 1, StreakRules.weekOf(monday + 7))
        assertEquals(StreakRules.weekOf(monday) - 1, StreakRules.weekOf(monday - 1))
    }

    @Test
    fun streakGrowsDailyAndResetsAfterGap() {
        var p = PlayerProgress()
        p = Progression.apply(p, game(), monday).progress
        assertEquals(1, p.streakDays)
        p = Progression.apply(p, game(), monday).progress
        assertEquals(1, p.streakDays, "bir kunda ikki o'yin streakni oshirmaydi")
        p = Progression.apply(p, game(), monday + 1).progress
        assertEquals(2, p.streakDays)
        p = Progression.apply(p, game(), monday + 5).progress
        assertEquals(1, p.streakDays)
    }

    @Test
    fun oneMissedDayPerWeekIsForgiven() {
        var p = PlayerProgress()
        p = Progression.apply(p, game(), monday).progress
        p = Progression.apply(p, game(), monday + 2).progress // seshanba o'tkazildi
        assertEquals(2, p.streakDays)
        assertEquals(2, StreakRules.current(p, monday + 3))
        p = Progression.apply(p, game(), monday + 4).progress // payshanba o'tkazildi, shu haftada ikkinchi
        assertEquals(1, p.streakDays)
        p = Progression.apply(p, game(), monday + 5).progress
        p = Progression.apply(p, game(), monday + 7).progress // yakshanba o'tkazildi — bu hafta allaqachon ishlatilgan
        assertEquals(1, p.streakDays)
        p = Progression.apply(p, game(), monday + 9).progress // keyingi haftaning seshanbasi o'tkazildi
        assertEquals(2, p.streakDays)
    }

    @Test
    fun currentStreakDropsWhenBroken() {
        val p = Progression.apply(PlayerProgress(streakDays = 4, lastPlayedDay = monday - 1), game(), monday).progress
        assertEquals(5, StreakRules.current(p, monday))
        assertEquals(5, StreakRules.current(p, monday + 1))
        assertEquals(5, StreakRules.current(p, monday + 2))
        assertEquals(0, StreakRules.current(p, monday + 3))
        assertEquals(0, StreakRules.current(PlayerProgress(), monday))
    }

    @Test
    fun seventhDayGivesStreakBonusOnce() {
        val before = PlayerProgress(streakDays = 6, lastPlayedDay = monday - 1)
        val first = Progression.apply(before, game(), monday)
        assertTrue(first.streakBonus)
        assertEquals(7, first.progress.streakDays)
        assertTrue(first.bonusXp >= StreakRules.BONUS_XP)
        val second = Progression.apply(first.progress, game(), monday)
        assertFalse(second.streakBonus)
    }

    @Test
    fun dailyTaskCompletesOnce() {
        val day = (0L..2L).map { monday + it }.first { DailyTask.forDay(it) is DailyTask.PlayGames }
        var p = PlayerProgress()
        repeat(2) {
            val r = Progression.apply(p, game(), day)
            assertFalse(r.dailyTaskCompleted)
            p = r.progress
        }
        val third = Progression.apply(p, game(), day)
        assertTrue(third.dailyTaskCompleted)
        assertEquals(1, third.progress.dailyTasksDone)
        val fourth = Progression.apply(third.progress, game(), day)
        assertFalse(fourth.dailyTaskCompleted)
        assertEquals(0, fourth.bonusXp)
        assertEquals(DailyTask.PlayGames(3).target, DailyTask.forDay(day).progressOn(fourth.progress, day))
        assertEquals(0, DailyTask.forDay(day).progressOn(fourth.progress, day + 1))
    }

    @Test
    fun dailyTaskRotatesThroughAllKinds() {
        val tasks = (0L until 9L).map { DailyTask.forDay(monday + it) }
        assertTrue(tasks.any { it is DailyTask.PlayGames })
        assertTrue(tasks.any { it is DailyTask.CorrectAnswers })
        assertEquals(
            setOf(GameIds.BRIDGE, GameIds.SEQUENCE, GameIds.BALANCE),
            tasks.filterIsInstance<DailyTask.PlayGame>().map { it.gameId }.toSet(),
        )
    }

    @Test
    fun badgesAreAwardedOnce() {
        val first = Progression.apply(PlayerProgress(), game(gameId = GameIds.QUICK_MATH, correct = 21, total = 25), monday)
        assertTrue(Badge.FIRST_STEP in first.newBadges)
        assertTrue(Badge.LIGHTNING in first.newBadges)
        val again = Progression.apply(first.progress, game(gameId = GameIds.QUICK_MATH, correct = 22, total = 25), monday)
        assertTrue(again.newBadges.isEmpty())
    }

    @Test
    fun gameSpecificBadges() {
        fun earned(g: GameSummary, p: PlayerProgress = PlayerProgress()) = Progression.apply(p, g, monday).newBadges
        assertTrue(Badge.BRIDGE_BUILDER in earned(game(GameIds.BRIDGE, correct = 10, total = 10)))
        assertFalse(Badge.BRIDGE_BUILDER in earned(game(GameIds.BRIDGE, correct = 9, total = 10)))
        assertTrue(Badge.BOSS_SLAYER in earned(game(GameIds.BOSS, won = true)))
        assertFalse(Badge.BOSS_SLAYER in earned(game(GameIds.BOSS, won = false)))
        assertTrue(Badge.PERFECT_TEST in earned(game(GameIds.TEST, correct = 20, total = 20)))
        assertFalse(Badge.PERFECT_TEST in earned(game(GameIds.TEST, correct = 10, total = 10)))
        assertTrue(Badge.SCALE_MASTER in earned(game(GameIds.BALANCE, correct = 8, total = 8)))
        assertTrue(Badge.SEQUENCE_DETECTIVE in earned(game(GameIds.SEQUENCE, correct = 8, total = 8)))
        assertTrue(Badge.COMBO_MASTER in earned(game(bestStreak = 15)))
        assertTrue(Badge.EXPLORER in earned(game(topics = setOf("g1.add20", "g1.sub20"))))
        assertFalse(Badge.EXPLORER in earned(game(topics = setOf("g1.add20"))))
        assertTrue(Badge.HUNDRED in earned(game(correct = 5), PlayerProgress(totalCorrect = 95)))
        assertTrue(Badge.LOGIC_MASTER in earned(game(logic = 3), PlayerProgress(logicCorrect = 97)))
        assertTrue(Badge.HARD_WORKER in earned(game(hard = 1), PlayerProgress(hardCorrect = 49)))
        assertTrue(Badge.WEEK_FIRE in earned(game(), PlayerProgress(streakDays = 6, lastPlayedDay = monday - 1)))
        assertTrue(Badge.PATIENT in earned(game(), PlayerProgress(streakDays = 29, lastPlayedDay = monday - 1)))
        assertTrue(Badge.DAILY_TEN in earned(game(), PlayerProgress(dailyTasksDone = 10)))
    }

    @Test
    fun allSixteenBadgesExist() {
        assertEquals(16, Badge.entries.size)
        assertEquals(16, Badge.entries.map { it.code }.toSet().size)
    }
}
