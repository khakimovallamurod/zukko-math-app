package uz.matharena.engine.score

/** n-darajadan keyingisiga o'tish uchun `100 × n` XP kerak. n-darajaga yetish uchun jami `50 × n × (n − 1)`. */
data class LevelProgress(
    val level: Int,
    val xpIntoLevel: Long,
    val xpForNextLevel: Long,
) {
    val fraction: Float get() = xpIntoLevel.toFloat() / xpForNextLevel

    companion object {
        fun totalXpToReach(level: Int): Long = 50L * level * (level - 1)

        fun fromTotalXp(totalXp: Long): LevelProgress {
            require(totalXp >= 0)
            var level = 1
            while (totalXpToReach(level + 1) <= totalXp) level++
            return LevelProgress(
                level = level,
                xpIntoLevel = totalXp - totalXpToReach(level),
                xpForNextLevel = 100L * level,
            )
        }
    }
}
