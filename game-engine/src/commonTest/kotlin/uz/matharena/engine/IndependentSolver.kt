package uz.matharena.engine

import uz.matharena.engine.question.Operator
import uz.matharena.engine.question.QuestionPrompt

/** Generatordan mustaqil yechuvchi: savol matnidan javobni qayta hisoblaydi. */
object IndependentSolver {
    fun solve(prompt: QuestionPrompt): Int = when (prompt) {
        is QuestionPrompt.Arithmetic -> when (prompt.operator) {
            Operator.PLUS -> prompt.left + prompt.right
            Operator.MINUS -> prompt.left - prompt.right
            Operator.TIMES -> prompt.left * prompt.right
            Operator.DIVIDE -> {
                check(prompt.left % prompt.right == 0) { "Bo'linma butun emas: $prompt" }
                prompt.left / prompt.right
            }
        }
        is QuestionPrompt.UnitConversion -> {
            val cm = prompt.parts.sumOf { it.amount * it.unit.centimeters }
            check(cm % prompt.target.centimeters == 0) { "Butun bo'lmagan o'tkazish: $prompt" }
            cm / prompt.target.centimeters
        }
        is QuestionPrompt.SquarePerimeter -> 4 * prompt.side
        is QuestionPrompt.RectanglePerimeter -> 2 * (prompt.length + prompt.width)
        is QuestionPrompt.RectangleSideFromPerimeter -> prompt.perimeter / 2 - prompt.knownSide
        is QuestionPrompt.SquareArea -> prompt.side * prompt.side
        is QuestionPrompt.RectangleArea -> prompt.length * prompt.width
        is QuestionPrompt.RectangleSideFromArea -> {
            check(prompt.area % prompt.knownSide == 0)
            prompt.area / prompt.knownSide
        }
    }
}
