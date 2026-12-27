package uz.matharena.engine.generator

import uz.matharena.core.model.Difficulty
import uz.matharena.engine.question.BalanceItem
import uz.matharena.engine.question.QuestionPrompt

private const val SHOWN_TERMS = 5

/**
 * Ketma-ketlik: keyingi hadni topish.
 * EASY: `+k`; MEDIUM: `−k`, katta qadam yoki `×2`; HARD: farqi o'sib boruvchi (2, 6, 12, 20, 30 → 42), almashinuvchi `+a −b`, kvadratlar.
 */
internal val numberSequence = QuestionGenerator { difficulty, random ->
    val pattern = when (difficulty) {
        Difficulty.EASY -> SequencePattern.Arithmetic(start = random.between(0..20), step = random.between(1..5))
        Difficulty.MEDIUM -> when (random.nextInt(3)) {
            0 -> random.between(2..9).let { step -> SequencePattern.Arithmetic(start = step * SHOWN_TERMS + random.between(0..30), step = -step) }
            1 -> SequencePattern.Arithmetic(start = random.between(1..30), step = random.between(6..15))
            else -> SequencePattern.Doubling(start = random.between(1..5))
        }
        Difficulty.HARD -> when (random.nextInt(3)) {
            0 -> SequencePattern.GrowingStep(start = random.between(1..10), firstStep = random.between(1..5), increment = random.between(1..3))
            1 -> random.between(2..6).let { down -> SequencePattern.Alternating(start = random.between(down..20), up = random.between(down + 1..9), down = down) }
            else -> SequencePattern.Squares(firstBase = random.between(1..6))
        }
    }
    val terms = List(SHOWN_TERMS + 1) { pattern.term(it) }
    val shown = terms.take(SHOWN_TERMS)
    val answer = terms.last()
    val last = shown.last()
    val lastStep = shown[SHOWN_TERMS - 1] - shown[SHOWN_TERMS - 2]
    buildQuestion(
        topicCode = TopicCodes.LOGIC_SEQUENCE,
        difficulty = difficulty,
        prompt = QuestionPrompt.Sequence(shown),
        answer = answer,
        solution = pattern.explain(terms),
        mistakes = listOf(last + lastStep, answer + 1, answer - 1, answer + lastStep, answer - 2, last + 1),
        random = random,
    )
}

internal sealed interface SequencePattern {
    fun term(index: Int): Int
    fun explain(terms: List<Int>): List<String>

    data class Arithmetic(val start: Int, val step: Int) : SequencePattern {
        override fun term(index: Int) = start + step * index
        override fun explain(terms: List<Int>): List<String> {
            val sign = if (step >= 0) "+$step" else "−${-step}"
            val op = if (step >= 0) "+ $step" else "− ${-step}"
            return listOf(List(terms.size - 2) { sign }.joinToString(", ") + " → $sign", "${terms[terms.size - 2]} $op = ${terms.last()}")
        }
    }

    data class Doubling(val start: Int) : SequencePattern {
        override fun term(index: Int) = start shl index
        override fun explain(terms: List<Int>) =
            listOf(List(terms.size - 2) { "×2" }.joinToString(", ") + " → ×2", "${terms[terms.size - 2]} × 2 = ${terms.last()}")
    }

    /** Har qadam oldingisidan [increment] ga katta. */
    data class GrowingStep(val start: Int, val firstStep: Int, val increment: Int) : SequencePattern {
        override fun term(index: Int) = start + firstStep * index + increment * index * (index - 1) / 2
        override fun explain(terms: List<Int>): List<String> {
            val steps = terms.zipWithNext { a, b -> "+${b - a}" }
            return listOf(steps.dropLast(1).joinToString(", ") + " → " + steps.last(), "${terms[terms.size - 2]} ${steps.last().replace("+", "+ ")} = ${terms.last()}")
        }
    }

    data class Alternating(val start: Int, val up: Int, val down: Int) : SequencePattern {
        override fun term(index: Int) = start + (index + 1) / 2 * up - index / 2 * down
        override fun explain(terms: List<Int>): List<String> {
            val steps = terms.zipWithNext { a, b -> if (b >= a) "+${b - a}" else "−${a - b}" }
            val lastOp = steps.last().replace("+", "+ ").replace("−", "− ")
            return listOf(steps.dropLast(1).joinToString(", ") + " → " + steps.last(), "${terms[terms.size - 2]} $lastOp = ${terms.last()}")
        }
    }

    data class Squares(val firstBase: Int) : SequencePattern {
        override fun term(index: Int) = (firstBase + index) * (firstBase + index)
        override fun explain(terms: List<Int>): List<String> {
            val bases = terms.indices.map { firstBase + it }
            return listOf(bases.dropLast(1).joinToString(", ") { "$it²" } + " → ${bases.last()}²", "${bases.last()} × ${bases.last()} = ${terms.last()}")
        }
    }
}

/**
 * Tarozi: `L × x = R × w`, `x` topiladi. Javob va og'irlik 10 ga karrali.
 * EASY: 1 ta chapda; MEDIUM: 2–3 ta; HARD: 3–5 ta, sonlar o'zaro tub (3 olma = 2 nok, nok 150 g → 100 g).
 */
internal val balanceScale = QuestionGenerator { difficulty, random ->
    var left: Int
    var right: Int
    do {
        left = when (difficulty) {
            Difficulty.EASY -> 1
            Difficulty.MEDIUM -> random.between(2..3)
            Difficulty.HARD -> random.between(3..5)
        }
        right = when (difficulty) {
            Difficulty.EASY -> random.between(2..3)
            Difficulty.MEDIUM -> random.between(1..3)
            Difficulty.HARD -> random.between(2..5)
        }
    } while (left == right || (difficulty == Difficulty.HARD && gcd(left, right) != 1))
    val maxUnit = 400 / (10 * maxOf(left, right))
    val unit = 10 * random.between(1..maxOf(1, maxUnit))
    val answer = right * unit
    val weight = left * unit
    val items = BalanceItem.entries.shuffled(random).take(2)
    val total = right * weight
    buildQuestion(
        topicCode = TopicCodes.LOGIC_BALANCE,
        difficulty = difficulty,
        prompt = QuestionPrompt.Balance(left, items[0], right, items[1], weight),
        answer = answer,
        solution = listOf("$left × x = $right × $weight", "$right × $weight = $total", "x = $total ÷ $left = $answer"),
        mistakes = listOf(weight, total, answer + 10, answer - 10, weight * left, answer * 2),
        random = random,
    )
}

private tailrec fun gcd(a: Int, b: Int): Int = if (b == 0) a else gcd(b, a % b)
