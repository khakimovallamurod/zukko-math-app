package uz.matharena.engine.question

enum class Operator(val symbol: String) {
    PLUS("+"),
    MINUS("−"),
    TIMES("×"),
    DIVIDE("÷"),
}

enum class LengthUnit(val centimeters: Int, val token: String) {
    M(100, "{m}"),
    DM(10, "{dm}"),
    CM(1, "{cm}"),
}

data class Quantity(val amount: Int, val unit: LengthUnit)

/** Savol mazmuni. Matnli turlar UI'da tanlangan tilga tarjima qilinadi. */
sealed interface QuestionPrompt {
    /** `left operator right = ?` */
    data class Arithmetic(val left: Int, val operator: Operator, val right: Int) : QuestionPrompt

    /** `3 m 4 dm = ? dm` */
    data class UnitConversion(val parts: List<Quantity>, val target: LengthUnit) : QuestionPrompt

    data class SquarePerimeter(val side: Int) : QuestionPrompt

    data class RectanglePerimeter(val length: Int, val width: Int) : QuestionPrompt

    /** Perimetr va bir tomon berilgan, ikkinchi tomon so'raladi. */
    data class RectangleSideFromPerimeter(val perimeter: Int, val knownSide: Int) : QuestionPrompt

    data class SquareArea(val side: Int) : QuestionPrompt

    data class RectangleArea(val length: Int, val width: Int) : QuestionPrompt

    /** Yuza va bir tomon berilgan, ikkinchi tomon so'raladi. */
    data class RectangleSideFromArea(val area: Int, val knownSide: Int) : QuestionPrompt

    /** `2, 6, 12, 20, 30, ?` — keyingi hadni topish. */
    data class Sequence(val terms: List<Int>) : QuestionPrompt

    /** Kasr pitsasi: pitsa [slices] bo'lakka bo'lingan, buyurtma `numerator/denominator`; nechta bo'lak? */
    data class FractionPizza(val numerator: Int, val denominator: Int, val slices: Int) : QuestionPrompt

    /** Tarozi: `leftCount leftItem = rightCount rightItem`, bitta [rightItem] [rightWeight] g; bitta [leftItem] necha gramm? */
    data class Balance(
        val leftCount: Int,
        val leftItem: BalanceItem,
        val rightCount: Int,
        val rightItem: BalanceItem,
        val rightWeight: Int,
    ) : QuestionPrompt
}

enum class BalanceItem(val key: String) {
    APPLE("apple"),
    PEAR("pear"),
    ORANGE("orange"),
    PEACH("peach"),
    LEMON("lemon"),
}
