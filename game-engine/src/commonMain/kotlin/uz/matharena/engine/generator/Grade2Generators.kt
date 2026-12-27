package uz.matharena.engine.generator

import uz.matharena.core.model.Difficulty
import uz.matharena.engine.question.LengthUnit
import uz.matharena.engine.question.Operator
import uz.matharena.engine.question.Quantity
import uz.matharena.engine.question.QuestionPrompt.Arithmetic
import uz.matharena.engine.question.QuestionPrompt.UnitConversion

/** 2-sinf: 100 ichida qo'shish. EASY: ikki xonali + bir xonali; MEDIUM: ikki xonali, o'tmasdan; HARD: o'nlikka o'tib. */
internal val addWithin100 = QuestionGenerator { difficulty, random ->
    val (a, b) = when (difficulty) {
        Difficulty.EASY -> {
            val units = random.between(0..8)
            (random.between(1..9) * 10 + units) to random.between(1..(9 - units))
        }
        Difficulty.MEDIUM -> {
            val tensA = random.between(1..8)
            val unitsA = random.between(0..9)
            (tensA * 10 + unitsA) to (random.between(1..(9 - tensA)) * 10 + random.between(0..(9 - unitsA)))
        }
        Difficulty.HARD -> {
            val tensA = random.between(1..7)
            val unitsA = random.between(1..9)
            (tensA * 10 + unitsA) to (random.between(1..(8 - tensA)) * 10 + random.between((10 - unitsA)..9))
        }
    }
    val sum = a + b
    val tens = a / 10 * 10 + b / 10 * 10
    val units = a % 10 + b % 10
    buildQuestion(
        topicCode = TopicCodes.G2_ADD_100,
        difficulty = difficulty,
        prompt = Arithmetic(a, Operator.PLUS, b),
        answer = sum,
        solution = if (b < 10) {
            listOf("$a + $b = ${a / 10 * 10} + (${a % 10} + $b)", "= ${a / 10 * 10} + $units", "= $sum")
        } else {
            listOf(
                "$a + $b = (${a / 10 * 10} + ${b / 10 * 10}) + (${a % 10} + ${b % 10})",
                "= $tens + $units",
                "= $sum",
            )
        },
        mistakes = listOf(sum + 1, sum - 1, sum + 10, sum - 10, tens + units % 10),
        random = random,
    )
}

/** 2-sinf: 100 ichida ayirish. EASY: ikki xonali − bir xonali; MEDIUM: o'nlikdan olmasdan; HARD: o'nlikdan olib. */
internal val subtractWithin100 = QuestionGenerator { difficulty, random ->
    val (a, b) = when (difficulty) {
        Difficulty.EASY -> {
            val units = random.between(1..9)
            (random.between(1..9) * 10 + units) to random.between(1..units)
        }
        Difficulty.MEDIUM -> {
            val tensA = random.between(2..9)
            val unitsA = random.between(0..9)
            (tensA * 10 + unitsA) to (random.between(1..(tensA - 1)) * 10 + random.between(0..unitsA))
        }
        Difficulty.HARD -> {
            val tensA = random.between(2..9)
            val unitsA = random.between(0..8)
            (tensA * 10 + unitsA) to (random.between(1..(tensA - 1)) * 10 + random.between((unitsA + 1)..9))
        }
    }
    val difference = a - b
    val bTens = b / 10 * 10
    val solution = if (bTens == 0) {
        listOf("$a − $b = $difference", "$difference + $b = $a")
    } else {
        listOf("$a − $b = $a − $bTens − ${b % 10}", "= ${a - bTens} − ${b % 10}", "= $difference")
    }
    val noBorrowMistake = (a / 10 - b / 10) * 10 + kotlin.math.abs(a % 10 - b % 10)
    buildQuestion(
        topicCode = TopicCodes.G2_SUB_100,
        difficulty = difficulty,
        prompt = Arithmetic(a, Operator.MINUS, b),
        answer = difference,
        solution = solution,
        mistakes = listOf(difference + 1, difference - 1, difference + 10, difference - 10, noBorrowMistake),
        random = random,
    )
}

/**
 * 2-sinf: uzunlik o'lchovlari (m, dm, sm).
 * EASY: `X dm = ? sm` yoki `X m = ? dm`; MEDIUM: `X dm Y sm = ? sm`; HARD: `X m Y dm = ? dm` yoki `Z sm = ? dm`.
 */
internal val lengthUnits = QuestionGenerator { difficulty, random ->
    val (parts, target) = when (difficulty) {
        Difficulty.EASY ->
            if (random.nextBoolean()) {
                listOf(Quantity(random.between(1..9), LengthUnit.DM)) to LengthUnit.CM
            } else {
                listOf(Quantity(random.between(1..9), LengthUnit.M)) to LengthUnit.DM
            }
        Difficulty.MEDIUM ->
            listOf(Quantity(random.between(1..9), LengthUnit.DM), Quantity(random.between(1..9), LengthUnit.CM)) to
                LengthUnit.CM
        Difficulty.HARD ->
            if (random.nextBoolean()) {
                listOf(Quantity(random.between(1..9), LengthUnit.M), Quantity(random.between(1..9), LengthUnit.DM)) to
                    LengthUnit.DM
            } else {
                listOf(Quantity(random.between(1..9) * 10, LengthUnit.CM)) to LengthUnit.DM
            }
    }
    val answer = parts.sumOf { it.amount * it.unit.centimeters } / target.centimeters
    val solution = buildList {
        for (part in parts) {
            if (part.unit != target) {
                val ratio = if (part.unit.centimeters > target.centimeters) {
                    "1 ${part.unit.token} = ${part.unit.centimeters / target.centimeters} ${target.token}"
                } else {
                    "1 ${target.token} = ${target.centimeters / part.unit.centimeters} ${part.unit.token}"
                }
                add(ratio)
            }
        }
        val converted = parts.map { it.amount * it.unit.centimeters / target.centimeters }
        val left = parts.joinToString(" ") { "${it.amount} ${it.unit.token}" }
        if (converted.size > 1) {
            add("$left = ${converted.joinToString(" + ") { "$it ${target.token}" }}")
            add("= $answer ${target.token}")
        } else {
            add("$left = $answer ${target.token}")
        }
    }
    val naiveConcatenation = parts.joinToString("") { it.amount.toString() }.toInt()
    buildQuestion(
        topicCode = TopicCodes.G2_LENGTH,
        difficulty = difficulty,
        prompt = UnitConversion(parts, target),
        answer = answer,
        solution = solution,
        mistakes = listOf(
            answer + 1,
            answer - 1,
            answer * 10,
            parts.sumOf { it.amount },
            naiveConcatenation,
            answer + 10,
        ),
        random = random,
    )
}
