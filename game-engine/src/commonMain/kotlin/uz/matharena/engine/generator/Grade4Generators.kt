package uz.matharena.engine.generator

import uz.matharena.core.model.Difficulty
import uz.matharena.engine.question.QuestionPrompt

/** 4-sinf: perimetr. EASY: kvadrat; MEDIUM: to'g'ri to'rtburchak; HARD: perimetr va bir tomondan ikkinchi tomon. */
internal val perimeter = QuestionGenerator { difficulty, random ->
    when (difficulty) {
        Difficulty.EASY -> {
            val side = random.between(2..10)
            val p = 4 * side
            buildQuestion(
                TopicCodes.G4_PERIMETER, difficulty, QuestionPrompt.SquarePerimeter(side), p,
                solution = listOf("P = 4 × a", "P = 4 × $side = $p"),
                mistakes = listOf(side * side, 2 * side, p + 4, p - 4, p + 1),
                random = random,
            )
        }
        Difficulty.MEDIUM -> {
            val length = random.between(3..20)
            val width = random.between(2..(length - 1))
            val p = 2 * (length + width)
            buildQuestion(
                TopicCodes.G4_PERIMETER, difficulty, QuestionPrompt.RectanglePerimeter(length, width), p,
                solution = listOf("P = 2 × (a + b)", "P = 2 × ($length + $width) = 2 × ${length + width}", "P = $p"),
                mistakes = listOf(length + width, length * width, 2 * length + width, p + 2, p - 2),
                random = random,
            )
        }
        Difficulty.HARD -> {
            val known = random.between(3..20)
            val other = random.between(2..20)
            val p = 2 * (known + other)
            val half = known + other
            buildQuestion(
                TopicCodes.G4_PERIMETER, difficulty, QuestionPrompt.RectangleSideFromPerimeter(p, known), other,
                solution = listOf("a + b = P ÷ 2 = $p ÷ 2 = $half", "b = $half − $known = $other"),
                mistakes = listOf(p - known, half, p - 2 * known, other + 1, other - 1, other + 2),
                random = random,
            )
        }
    }
}

/** 4-sinf: yuza. EASY: kvadrat; MEDIUM: to'g'ri to'rtburchak (12 × 7 = 84); HARD: yuza va bir tomondan ikkinchi tomon. */
internal val area = QuestionGenerator { difficulty, random ->
    when (difficulty) {
        Difficulty.EASY -> {
            val side = random.between(2..10)
            val s = side * side
            buildQuestion(
                TopicCodes.G4_AREA, difficulty, QuestionPrompt.SquareArea(side), s,
                solution = listOf("S = a × a", "S = $side × $side = $s"),
                mistakes = listOf(4 * side, 2 * side, s + side, s - side, s + 1),
                random = random,
            )
        }
        Difficulty.MEDIUM -> {
            val length = random.between(3..15)
            val width = random.between(2..12)
            val s = length * width
            buildQuestion(
                TopicCodes.G4_AREA, difficulty, QuestionPrompt.RectangleArea(length, width), s,
                solution = listOf("S = a × b", "S = $length × $width = $s"),
                mistakes = listOf(2 * (length + width), length + width, s + length, s - width, s + 10),
                random = random,
            )
        }
        Difficulty.HARD -> {
            val known = random.between(3..15)
            val other = random.between(2..12)
            val s = known * other
            buildQuestion(
                TopicCodes.G4_AREA, difficulty, QuestionPrompt.RectangleSideFromArea(s, known), other,
                solution = listOf("S = a × b", "b = S ÷ a = $s ÷ $known = $other"),
                mistakes = listOf(s - known, other + 1, other - 1, other + 2, s / 2),
                random = random,
            )
        }
    }
}
