package uz.matharena.engine.brain

import kotlin.random.Random

/** Sonlar zanjiri: raqamlar qatori. Qo'shni raqamlar teng emas va uchta ketma-ket o'suvchi/kamayuvchi (1 2 3) yo'q. */
object DigitSpan {
    const val MIN_LENGTH = 3
    const val MAX_LENGTH = 12
    const val SHOW_MILLIS = 1000L

    val lengths: IntRange get() = MIN_LENGTH..MAX_LENGTH

    fun generate(length: Int, random: Random): List<Int> {
        require(length in lengths) { "Uzunlik $lengths oralig'ida bo'lishi kerak: $length" }
        val digits = mutableListOf<Int>()
        while (digits.size < length) {
            val next = random.nextInt(10)
            if (digits.isNotEmpty() && digits.last() == next) continue
            if (digits.size >= 2) {
                val a = digits[digits.size - 2]
                val b = digits.last()
                if (b - a == next - b && (next - b == 1 || next - b == -1)) continue
            }
            digits += next
        }
        return digits
    }

    /** Bola terishi kerak bo'lgan javob: [backward] bo'lsa teskari tartibda. */
    fun expected(digits: List<Int>, backward: Boolean): List<Int> = if (backward) digits.reversed() else digits
}

/** Yonib o'chgan kataklar darajasi: [size]×[size] jadvalda [cells] ta katak. */
data class GridLevel(val size: Int, val cells: Int) {
    val showMillis: Long get() = 1000L + 150L * cells
}

object GridMemory {
    val levels: List<GridLevel> = listOf(
        GridLevel(3, 3),
        GridLevel(3, 4),
        GridLevel(4, 4),
        GridLevel(4, 5),
        GridLevel(4, 6),
        GridLevel(5, 6),
        GridLevel(5, 7),
        GridLevel(5, 8),
        GridLevel(6, 8),
        GridLevel(6, 9),
        GridLevel(6, 10),
        GridLevel(6, 11),
        GridLevel(6, 12),
    )

    val levelRange: IntRange get() = 1..levels.size

    fun level(number: Int): GridLevel = levels[number.coerceIn(levelRange) - 1]

    /** Yonadigan kataklar indekslari (qator bo'yicha, 0 dan). */
    fun generate(level: GridLevel, random: Random): Set<Int> =
        (0 until level.size * level.size).shuffled(random).take(level.cells).toSet()
}
