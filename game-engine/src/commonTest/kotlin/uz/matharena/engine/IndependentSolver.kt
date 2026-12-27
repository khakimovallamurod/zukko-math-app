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
        is QuestionPrompt.Balance -> {
            val total = prompt.rightCount * prompt.rightWeight
            check(total % prompt.leftCount == 0) { "Butun bo'lmagan og'irlik: $prompt" }
            total / prompt.leftCount
        }
        is QuestionPrompt.Sequence -> predictNext(prompt.terms)
        is QuestionPrompt.FractionPizza -> {
            check(prompt.slices % prompt.denominator == 0) { "Bo'laklar maxrajga bo'linmaydi: $prompt" }
            prompt.slices / prompt.denominator * prompt.numerator
        }
    }

    /**
     * Ketma-ketlikka mos keladigan barcha qoidalarni sinaydi. Kamida bittasi mos kelishi va
     * mos kelganlarning hammasi bir xil javob berishi shart (aks holda savol ikki ma'noli).
     */
    fun predictNext(terms: List<Int>): Int {
        val diffs = terms.zipWithNext { a, b -> b - a }
        val second = diffs.zipWithNext { a, b -> b - a }
        val predictions = buildList {
            if (diffs.toSet().size == 1) add(terms.last() + diffs.first())
            if (second.toSet().size == 1) add(terms.last() + diffs.last() + second.first())
            if (diffs.size >= 4 && diffs.filterIndexed { i, _ -> i % 2 == 0 }.toSet().size == 1 &&
                diffs.filterIndexed { i, _ -> i % 2 == 1 }.toSet().size == 1
            ) {
                add(terms.last() + diffs[diffs.size - 2])
            }
            val first = terms.first()
            if (first != 0 && terms.all { it % first == 0 }) {
                val ratio = terms[1] / first
                if (ratio >= 2 && terms.zipWithNext().all { (a, b) -> b == a * ratio }) add(terms.last() * ratio)
            }
        }
        check(predictions.isNotEmpty()) { "Qoida topilmadi: $terms" }
        check(predictions.toSet().size == 1) { "Ikki ma'noli ketma-ketlik: $terms -> $predictions" }
        return predictions.first()
    }
}
