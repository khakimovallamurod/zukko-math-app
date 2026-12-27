package uz.matharena.engine.brain

/**
 * Mashq darajasining zinasi: to'g'ri javobdan keyin daraja ko'tariladi.
 *
 * - [downOnFail] `true` (Anzan): xatoda daraja bittaga tushadi, mashq raundlar soni bilan tugaydi.
 * - [downOnFail] `false` (xotira mashqlari): xatoda shu daraja qaytariladi; ketma-ket [maxFailsInRow] xatodan
 *   keyin yoki eng yuqori daraja o'tilganda mashq tugaydi.
 */
class Ladder(
    start: Int,
    val levels: IntRange,
    private val downOnFail: Boolean,
    private val maxFailsInRow: Int = 0,
) {
    var level: Int = start.coerceIn(levels)
        private set

    /** O'tilgan eng yuqori daraja; hech biri o'tilmagan bo'lsa 0. */
    var best: Int = 0
        private set

    var finished: Boolean = false
        private set

    private var failsInRow = 0

    fun onResult(success: Boolean) {
        check(!finished) { "Mashq tugagan" }
        if (success) {
            failsInRow = 0
            best = maxOf(best, level)
            if (level == levels.last) {
                if (!downOnFail) finished = true
            } else {
                level++
            }
        } else {
            failsInRow++
            if (downOnFail) level = (level - 1).coerceAtLeast(levels.first)
            if (maxFailsInRow > 0 && failsInRow >= maxFailsInRow) finished = true
        }
    }
}
