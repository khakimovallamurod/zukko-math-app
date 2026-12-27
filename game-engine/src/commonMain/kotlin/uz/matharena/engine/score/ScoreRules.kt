package uz.matharena.engine.score

import uz.matharena.core.model.Difficulty

/**
 * Ball qoidalari (docs/02-malumotlar-modeli.md, 3-bo'lim). Rasmiy hisob serverda;
 * klient bu qoidalar bilan offline taxmin ko'rsatadi.
 */
object ScoreRules {
    const val COMBO_LENGTH = 5
    const val COMBO_XP = 20
    const val COMBO_COINS = 5
    const val MAX_SPEED_BONUS = 5
    const val TOPIC_DAILY_XP_LIMIT = 500
    const val OVER_LIMIT_PERCENT = 20

    fun xpFor(difficulty: Difficulty): Int = when (difficulty) {
        Difficulty.EASY -> 10
        Difficulty.MEDIUM -> 15
        Difficulty.HARD -> 25
    }

    fun coinsFor(difficulty: Difficulty): Int = when (difficulty) {
        Difficulty.EASY -> 1
        Difficulty.MEDIUM -> 2
        Difficulty.HARD -> 3
    }

    /** `5 × qolgan vaqt ÷ umumiy vaqt`, pastga yaxlitlanadi. */
    fun speedBonus(timeLeftMillis: Long, timeTotalMillis: Long): Int {
        require(timeTotalMillis > 0)
        val left = timeLeftMillis.coerceIn(0, timeTotalMillis)
        return (MAX_SPEED_BONUS * left / timeTotalMillis).toInt()
    }

    /**
     * Mavzu bo'yicha kunlik limit: [alreadyToday] XP'dan keyingi [gain]ning limitdan oshgan qismi
     * 20% bilan beriladi (pastga yaxlitlanadi).
     */
    fun applyTopicDailyLimit(alreadyToday: Int, gain: Int): Int {
        require(alreadyToday >= 0 && gain >= 0)
        val underLimit = (TOPIC_DAILY_XP_LIMIT - alreadyToday).coerceAtLeast(0).coerceAtMost(gain)
        val overLimit = gain - underLimit
        return underLimit + overLimit * OVER_LIMIT_PERCENT / 100
    }
}
