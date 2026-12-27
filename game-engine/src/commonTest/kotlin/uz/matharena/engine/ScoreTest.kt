package uz.matharena.engine

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import uz.matharena.core.model.Difficulty
import uz.matharena.engine.score.AdaptiveDifficulty
import uz.matharena.engine.score.LevelProgress
import uz.matharena.engine.score.ScoreRules
import uz.matharena.engine.score.SessionScore

class ScoreTest {
    @Test
    fun speedBonusRoundsDown() {
        assertEquals(5, ScoreRules.speedBonus(10_000, 10_000))
        assertEquals(4, ScoreRules.speedBonus(9_999, 10_000))
        assertEquals(2, ScoreRules.speedBonus(5_000, 10_000))
        assertEquals(0, ScoreRules.speedBonus(1_999, 10_000))
        assertEquals(0, ScoreRules.speedBonus(-5, 10_000))
    }

    @Test
    fun dailyTopicLimitGivesTwentyPercentAbove500() {
        assertEquals(100, ScoreRules.applyTopicDailyLimit(0, 100))
        assertEquals(10 + 18, ScoreRules.applyTopicDailyLimit(490, 100))
        assertEquals(5, ScoreRules.applyTopicDailyLimit(600, 25))
        assertEquals(4, ScoreRules.applyTopicDailyLimit(500, 24))
    }

    @Test
    fun wrongAnswerGivesNothingAndResetsStreak() {
        val score = SessionScore(xpTodayBefore = 0)
        score.onAnswer(true, Difficulty.EASY, 0, 10_000)
        val reward = score.onAnswer(false, Difficulty.EASY, 10_000, 10_000)
        assertEquals(0, reward.xp)
        assertEquals(0, reward.coins)
        assertEquals(0, score.streak)
        assertEquals(10, score.xp)
        assertEquals(1, score.coins)
    }

    @Test
    fun comboEveryFifthCorrect() {
        val score = SessionScore(xpTodayBefore = 0)
        val rewards = List(10) { score.onAnswer(true, Difficulty.MEDIUM, 0, 10_000) }
        assertEquals(listOf(4, 9), rewards.indices.filter { rewards[it].comboReached })
        assertEquals(10 * 15 + 2 * 20, score.xp)
        assertEquals(10 * 2 + 2 * 5, score.coins)
        assertEquals(10, score.bestStreak)
    }

    @Test
    fun sessionRespectsDailyLimit() {
        val score = SessionScore(xpTodayBefore = 495)
        score.onAnswer(true, Difficulty.HARD, 0, 10_000)
        assertEquals(5 + 20 * 20 / 100, score.xp)
        assertEquals(3, score.coins)
    }

    @Test
    fun adaptiveDifficultyMovesAfterRuns() {
        val adaptive = AdaptiveDifficulty(Difficulty.EASY)
        repeat(4) { adaptive.record(true) }
        assertEquals(Difficulty.EASY, adaptive.current)
        adaptive.record(true)
        assertEquals(Difficulty.MEDIUM, adaptive.current)
        adaptive.record(false)
        adaptive.record(false)
        adaptive.record(true)
        adaptive.record(false)
        adaptive.record(false)
        assertEquals(Difficulty.MEDIUM, adaptive.current)
        adaptive.record(false)
        assertEquals(Difficulty.EASY, adaptive.current)
        repeat(3) { adaptive.record(false) }
        assertEquals(Difficulty.EASY, adaptive.current)
    }

    @Test
    fun levelThresholds() {
        assertEquals(LevelProgress(1, 0, 100), LevelProgress.fromTotalXp(0))
        assertEquals(LevelProgress(1, 99, 100), LevelProgress.fromTotalXp(99))
        assertEquals(LevelProgress(2, 0, 200), LevelProgress.fromTotalXp(100))
        assertEquals(LevelProgress(3, 0, 300), LevelProgress.fromTotalXp(300))
        assertEquals(8, LevelProgress.fromTotalXp(2800).level)
        assertEquals(7, LevelProgress.fromTotalXp(2799).level)
        assertTrue(LevelProgress.fromTotalXp(150).fraction in 0.24f..0.26f)
        assertFalse(LevelProgress.fromTotalXp(0).fraction > 0f)
    }
}
