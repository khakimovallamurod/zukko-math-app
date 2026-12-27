package uz.matharena.engine.generator

import kotlin.random.Random
import uz.matharena.core.model.Difficulty
import uz.matharena.engine.question.Operator
import uz.matharena.engine.question.QuestionPrompt.Arithmetic

private data class Factors(val first: Int, val second: Int)

/** EASY: 2–5 ga ko'paytirish jadvali; MEDIUM: 6–9 jadvali; HARD: ikki xonali × bir xonali. */
private fun factorsFor(difficulty: Difficulty, random: Random): Factors = when (difficulty) {
    Difficulty.EASY -> Factors(random.between(2..5), random.between(1..10))
    Difficulty.MEDIUM -> Factors(random.between(6..9), random.between(2..10))
    Difficulty.HARD -> Factors(random.between(11..30), random.between(2..9))
}

internal val multiplication = QuestionGenerator { difficulty, random ->
    val (a, b) = factorsFor(difficulty, random)
    val product = a * b
    val (left, right) = if (difficulty != Difficulty.HARD && random.nextBoolean()) b to a else a to b
    val solution = if (a >= 10) {
        val tens = a / 10 * 10
        val units = a % 10
        if (units == 0) {
            listOf("$a × $b = ${a / 10} × $b × 10", "= ${a / 10 * b} × 10", "= $product")
        } else {
            listOf("$a × $b = $tens × $b + $units × $b", "= ${tens * b} + ${units * b}", "= $product")
        }
    } else {
        listOf("$left × $right = $product", "$product ÷ $right = $left")
    }
    buildQuestion(
        topicCode = TopicCodes.G3_MULTIPLY,
        difficulty = difficulty,
        prompt = Arithmetic(left, Operator.TIMES, right),
        answer = product,
        solution = solution,
        mistakes = listOf(product + a, product - a, product + b, product - b, a + b, product + 10),
        random = random,
    )
}

/** Ko'paytirishga teskari: bo'linma doim butun. HARD misol: 96 ÷ 4 = 24. */
internal val division = QuestionGenerator { difficulty, random ->
    val (quotient, divisor) = when (difficulty) {
        Difficulty.HARD -> Factors(random.between(11..30), random.between(2..9))
        else -> factorsFor(difficulty, random).let { Factors(it.second, it.first) }
    }
    val dividend = quotient * divisor
    val solution = if (quotient >= 10) {
        val tensPart = quotient / 10 * 10 * divisor
        val rest = dividend - tensPart
        if (rest == 0) {
            listOf("$dividend ÷ $divisor = $quotient", "$quotient × $divisor = $dividend")
        } else {
            listOf(
                "$dividend ÷ $divisor = ($tensPart + $rest) ÷ $divisor",
                "= $tensPart ÷ $divisor + $rest ÷ $divisor",
                "= ${tensPart / divisor} + ${rest / divisor}",
                "= $quotient",
            )
        }
    } else {
        listOf("$quotient × $divisor = $dividend", "$dividend ÷ $divisor = $quotient")
    }
    buildQuestion(
        topicCode = TopicCodes.G3_DIVIDE,
        difficulty = difficulty,
        prompt = Arithmetic(dividend, Operator.DIVIDE, divisor),
        answer = quotient,
        solution = solution,
        mistakes = listOf(quotient + 1, quotient - 1, quotient + 2, quotient + 10, quotient - 10, dividend - divisor),
        random = random,
    )
}
