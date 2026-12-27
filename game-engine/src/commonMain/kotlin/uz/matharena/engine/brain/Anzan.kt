package uz.matharena.engine.brain

import kotlin.random.Random

/** Anzan darajasi: [count] ta son, har biri [digits] xonali, ekranda [flashMillis] ko'rinadi. */
data class AnzanLevel(val count: Int, val digits: Int, val flashMillis: Long, val subtraction: Boolean)

/** Ketma-ket chiqadigan sonlar. Ayirishda son manfiy bo'ladi; oraliq yig'indi hech qachon manfiy bo'lmaydi. */
data class AnzanTask(val numbers: List<Int>) {
    val answer: Int get() = numbers.sum()

    /** Har sondan keyingi oraliq yig'indilar (xatodan keyin yechimni ko'rsatish uchun). */
    val runningSums: List<Int> get() = numbers.runningReduce { acc, n -> acc + n }
}

/** Aqliy hisob (Anzan). Daraja 1 dan boshlanadi. */
object Anzan {
    val levels: List<AnzanLevel> = listOf(
        AnzanLevel(3, 1, 1500, false),
        AnzanLevel(4, 1, 1300, false),
        AnzanLevel(5, 1, 1200, false),
        AnzanLevel(5, 1, 1000, true),
        AnzanLevel(6, 1, 900, true),
        AnzanLevel(3, 2, 1500, false),
        AnzanLevel(4, 2, 1300, false),
        AnzanLevel(5, 2, 1100, true),
        AnzanLevel(6, 2, 1000, true),
        AnzanLevel(8, 1, 700, true),
        AnzanLevel(7, 2, 900, true),
        AnzanLevel(10, 1, 600, true),
        AnzanLevel(3, 3, 1500, false),
        AnzanLevel(4, 3, 1300, true),
        AnzanLevel(10, 2, 700, true),
        AnzanLevel(15, 1, 500, true),
        AnzanLevel(15, 2, 600, true),
        AnzanLevel(15, 1, 400, true),
    )

    val levelRange: IntRange get() = 1..levels.size

    fun level(number: Int): AnzanLevel = levels[number.coerceIn(levelRange) - 1]

    /**
     * Ayirish ehtimoli taxminan 40%. Ketma-ket ikki bir xil son chiqmaydi (ekranda bitta son bo'lib ko'rinadi),
     * birinchi son har doim musbat.
     */
    fun generate(level: AnzanLevel, random: Random): AnzanTask {
        val low = if (level.digits == 1) 1 else pow10(level.digits - 1)
        val high = pow10(level.digits) - 1
        val numbers = mutableListOf<Int>()
        var sum = 0
        while (numbers.size < level.count) {
            val magnitude = random.nextInt(low, high + 1)
            val subtract = level.subtraction && numbers.isNotEmpty() && sum - magnitude >= 0 && random.nextInt(100) < 40
            val value = if (subtract) -magnitude else magnitude
            if (numbers.lastOrNull() == value) continue
            numbers += value
            sum += value
        }
        return AnzanTask(numbers)
    }

    private fun pow10(n: Int): Int {
        var result = 1
        repeat(n) { result *= 10 }
        return result
    }
}
