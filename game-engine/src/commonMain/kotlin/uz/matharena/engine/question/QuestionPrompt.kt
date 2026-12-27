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
}
