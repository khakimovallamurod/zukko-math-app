package uz.matharena.engine.generator

import uz.matharena.core.model.Difficulty
import uz.matharena.engine.question.QuestionPrompt

/**
 * Kasr pitsasi (3–4-sinf, oddiy ulushlar). Bola pitsadan buyurtmaga teng bo'laklarni tanlaydi.
 * EASY: `1/d`, pitsa `d` bo'lak; MEDIUM: `n/d`, pitsa `d` bo'lak; HARD: teng kasr — pitsa `k·d` bo'lak (3/4 → 6/8).
 */
internal val fractionPizza = QuestionGenerator { difficulty, random ->
    val denominators = listOf(2, 3, 4, 6, 8)
    val (n, d, slices) = when (difficulty) {
        Difficulty.EASY -> random.between(0..4).let { Triple(1, denominators[it], denominators[it]) }
        Difficulty.MEDIUM -> {
            val d = listOf(3, 4, 6, 8)[random.nextInt(4)]
            Triple(random.between(2 until d), d, d)
        }
        Difficulty.HARD -> {
            val d = listOf(2, 3, 4, 6)[random.nextInt(4)]
            val k = if (d == 6) 2 else random.between(2..(12 / d))
            Triple(random.between(1 until d), d, d * k)
        }
    }
    val answer = n * slices / d
    val solution = if (slices == d) {
        listOf("$n/$d", "$slices ÷ $d × $n = $answer")
    } else {
        listOf("$slices ÷ $d = ${slices / d}", "$n/$d = ${n * slices / d}/$slices", "$answer")
    }
    buildQuestion(
        topicCode = TopicCodes.FRACTION_PIZZA,
        difficulty = difficulty,
        prompt = QuestionPrompt.FractionPizza(n, d, slices),
        answer = answer,
        solution = solution,
        mistakes = listOf(n, d, slices - answer, answer + 1, answer - 1),
        random = random,
    )
}
