package uz.matharena.core.model

enum class Difficulty {
    EASY,
    MEDIUM,
    HARD;

    fun harder(): Difficulty = entries.getOrElse(ordinal + 1) { this }

    fun easier(): Difficulty = entries.getOrElse(ordinal - 1) { this }
}
