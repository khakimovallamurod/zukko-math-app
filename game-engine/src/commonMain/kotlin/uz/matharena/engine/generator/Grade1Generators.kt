package uz.matharena.engine.generator

import uz.matharena.core.model.Difficulty
import uz.matharena.engine.question.Operator
import uz.matharena.engine.question.QuestionPrompt.Arithmetic

/** 1-sinf: 20 ichida qo'shish. EASY: yig'indi ≤ 10; MEDIUM: 11–19, o'nlikdan o'tmasdan; HARD: o'nlikdan o'tib. */
internal val addWithin20 = QuestionGenerator { difficulty, random ->
    val (a, b) = when (difficulty) {
        Difficulty.EASY -> {
            val a = random.between(1..9)
            a to random.between(1..(10 - a))
        }
        Difficulty.MEDIUM -> {
            val units = random.between(0..8)
            (10 + units) to random.between(1..(9 - units))
        }
        Difficulty.HARD -> {
            val a = random.between(2..9)
            a to random.between((11 - a)..9)
        }
    }
    val sum = a + b
    val solution = when (difficulty) {
        Difficulty.EASY -> listOf("$a + $b = $sum")
        Difficulty.MEDIUM -> listOf("$a + $b = 10 + ${a - 10} + $b", "= 10 + ${a - 10 + b}", "= $sum")
        Difficulty.HARD -> {
            val toTen = 10 - a
            listOf("$a + $b = $a + $toTen + ${b - toTen}", "= 10 + ${b - toTen}", "= $sum")
        }
    }
    buildQuestion(
        topicCode = TopicCodes.G1_ADD_20,
        difficulty = difficulty,
        prompt = Arithmetic(a, Operator.PLUS, b),
        answer = sum,
        solution = solution,
        mistakes = listOf(sum + 1, sum - 1, sum + 2, sum - 2, sum - 10, kotlin.math.abs(a - b)),
        random = random,
    )
}

/** 1-sinf: 20 ichida ayirish. EASY: kamayuvchi ≤ 10; MEDIUM: o'nlikdan o'tmasdan; HARD: o'nlikdan o'tib. */
internal val subtractWithin20 = QuestionGenerator { difficulty, random ->
    val (a, b) = when (difficulty) {
        Difficulty.EASY -> {
            val a = random.between(2..10)
            a to random.between(1..a)
        }
        Difficulty.MEDIUM -> {
            val a = random.between(11..19)
            a to random.between(1..(a % 10))
        }
        Difficulty.HARD -> {
            val a = random.between(11..18)
            a to random.between((a % 10 + 1)..9)
        }
    }
    val difference = a - b
    val solution = when (difficulty) {
        Difficulty.EASY, Difficulty.MEDIUM -> listOf("$a − $b = $difference", "$difference + $b = $a")
        Difficulty.HARD -> {
            val toTen = a - 10
            listOf("$a − $b = $a − $toTen − ${b - toTen}", "= 10 − ${b - toTen}", "= $difference")
        }
    }
    buildQuestion(
        topicCode = TopicCodes.G1_SUB_20,
        difficulty = difficulty,
        prompt = Arithmetic(a, Operator.MINUS, b),
        answer = difference,
        solution = solution,
        mistakes = listOf(difference + 1, difference - 1, difference + 2, difference + 10, a + b),
        random = random,
    )
}
