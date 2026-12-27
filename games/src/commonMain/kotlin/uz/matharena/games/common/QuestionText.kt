package uz.matharena.games.common

import uz.matharena.designsystem.i18n.Strings
import uz.matharena.engine.question.LengthUnit
import uz.matharena.engine.question.QuestionPrompt

fun Strings.unitSymbol(unit: LengthUnit): String = when (unit) {
    LengthUnit.M -> unitMeter
    LengthUnit.DM -> unitDecimeter
    LengthUnit.CM -> unitCentimeter
}

/** Savolni tanlangan tilda matnga aylantiradi. */
fun Strings.questionText(prompt: QuestionPrompt): String = when (prompt) {
    is QuestionPrompt.Arithmetic -> "${prompt.left} ${prompt.operator.symbol} ${prompt.right} = $questionUnknown"
    is QuestionPrompt.UnitConversion -> {
        val left = prompt.parts.joinToString(" ") { "${it.amount} ${unitSymbol(it.unit)}" }
        "$left = $questionUnknown ${unitSymbol(prompt.target)}"
    }
    is QuestionPrompt.SquarePerimeter -> squarePerimeter(prompt.side)
    is QuestionPrompt.RectanglePerimeter -> rectanglePerimeter(prompt.length, prompt.width)
    is QuestionPrompt.RectangleSideFromPerimeter -> rectangleSideFromPerimeter(prompt.perimeter, prompt.knownSide)
    is QuestionPrompt.SquareArea -> squareArea(prompt.side)
    is QuestionPrompt.RectangleArea -> rectangleArea(prompt.length, prompt.width)
    is QuestionPrompt.RectangleSideFromArea -> rectangleSideFromArea(prompt.area, prompt.knownSide)
    is QuestionPrompt.Sequence -> prompt.terms.joinToString(", ") + ", $questionUnknown"
    is QuestionPrompt.FractionPizza -> pizzaOrder(prompt.numerator, prompt.denominator)
    is QuestionPrompt.Balance ->
        balanceQuestion(prompt.leftCount, prompt.leftItem.key, prompt.rightCount, prompt.rightItem.key, prompt.rightWeight)
}

/** Ovoz chiqarib o'qish uchun matn: belgilar so'z bilan. */
fun Strings.spokenText(prompt: QuestionPrompt): String = when (prompt) {
    is QuestionPrompt.Arithmetic -> spokenArithmetic(prompt.left, prompt.operator.symbol, prompt.right)
    is QuestionPrompt.Sequence -> spokenSequence(prompt.terms)
    is QuestionPrompt.UnitConversion -> questionText(prompt).replace(questionUnknown, spokenUnknown)
    else -> questionText(prompt)
}

/** Qisqa (bir qatorli) misolmi yoki matnli masala. Matnli masala kichikroq shriftda chiqadi. */
val QuestionPrompt.isShort: Boolean
    get() = this is QuestionPrompt.Arithmetic || this is QuestionPrompt.UnitConversion

/** Yechim qatoridagi `{m}`, `{dm}`, `{cm}` belgilarini tarjima qiladi. */
fun Strings.localizeSolutionLine(line: String): String =
    LengthUnit.entries.fold(line) { text, unit -> text.replace(unit.token, unitSymbol(unit)) }
