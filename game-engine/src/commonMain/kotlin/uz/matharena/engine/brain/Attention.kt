package uz.matharena.engine.brain

import kotlin.random.Random

/** Schulte jadvali: 1 dan n² gacha sonlar aralash joylashgan. */
object Schulte {
    val sizes: List<Int> = listOf(3, 4, 5)

    fun generate(size: Int, random: Random): List<Int> {
        require(size in sizes) { "O'lcham $sizes dan biri bo'lishi kerak: $size" }
        return (1..size * size).shuffled(random)
    }

    /** Sinf bo'yicha tavsiya: 1–2 → 3×3, 3–6 → 4×4, 7+ → 5×5. */
    fun sizeForGrade(grade: Int): Int = when {
        grade <= 2 -> 3
        grade <= 6 -> 4
        else -> 5
    }
}

enum class InkColor { RED, BLUE, GREEN, YELLOW }

/** "Rang va so'z": [word] rang nomi, [ink] — u yozilgan rang. Javob — [ink]. */
data class StroopItem(val word: InkColor, val ink: InkColor) {
    val congruent: Boolean get() = word == ink
}

object Stroop {
    const val DURATION_MILLIS = 45_000L

    /** Taxminan 25% so'z va rang bir xil; ketma-ket ikki bir xil topshiriq yo'q. */
    fun next(previous: StroopItem?, random: Random): StroopItem {
        while (true) {
            val ink = InkColor.entries.random(random)
            val word = if (random.nextInt(100) < 25) ink else InkColor.entries.filter { it != ink }.random(random)
            val item = StroopItem(word, ink)
            if (item != previous && item.ink != previous?.ink) return item
        }
    }

    /** Ball: to'g'ri javoblar minus xatolar, 0 dan kam emas. */
    fun score(correct: Int, wrong: Int): Int = (correct - wrong).coerceAtLeast(0)
}
