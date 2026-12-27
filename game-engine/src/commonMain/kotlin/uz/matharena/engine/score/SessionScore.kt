package uz.matharena.engine.score

import uz.matharena.core.model.Difficulty

data class AnswerReward(
    val xp: Int,
    val coins: Int,
    val speedBonus: Int,
    val comboReached: Boolean,
)

/** Bitta o'yin sessiyasi davomida XP va tangani yig'adi (kombo va kunlik limit bilan). */
class SessionScore(private val xpTodayBefore: Int) {
    var xp: Int = 0
        private set
    var coins: Int = 0
        private set
    var streak: Int = 0
        private set
    var bestStreak: Int = 0
        private set

    fun onAnswer(isCorrect: Boolean, difficulty: Difficulty, timeLeftMillis: Long, timeTotalMillis: Long): AnswerReward {
        if (!isCorrect) {
            streak = 0
            return AnswerReward(xp = 0, coins = 0, speedBonus = 0, comboReached = false)
        }
        streak++
        bestStreak = maxOf(bestStreak, streak)
        val speedBonus = ScoreRules.speedBonus(timeLeftMillis, timeTotalMillis)
        val comboReached = streak % ScoreRules.COMBO_LENGTH == 0
        var rawXp = ScoreRules.xpFor(difficulty) + speedBonus
        var gainedCoins = ScoreRules.coinsFor(difficulty)
        if (comboReached) {
            rawXp += ScoreRules.COMBO_XP
            gainedCoins += ScoreRules.COMBO_COINS
        }
        val gainedXp = ScoreRules.applyTopicDailyLimit(xpTodayBefore + xp, rawXp)
        xp += gainedXp
        coins += gainedCoins
        return AnswerReward(gainedXp, gainedCoins, speedBonus, comboReached)
    }
}
