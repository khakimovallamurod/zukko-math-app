package uz.matharena.engine.generator

import uz.matharena.core.model.Difficulty
import uz.matharena.engine.question.Operator
import uz.matharena.engine.question.QuestionPrompt.Arithmetic

/*
 * Tez hisoblash usullari (aqliy hisob). Har generatorning yechim qatorlari usulning o'zini ko'rsatadi,
 * shuning uchun xatodan keyin bola usulni yana bir bor ko'radi.
 */

/** 10 gacha to'ldirish: `7 + 5 = 7 + 3 + 2 = 12`. EASY: bir xonali; MEDIUM: ikki xonali + bir xonali; HARD: ikki xonali + ikki xonali. */
internal val trickMakeTen = QuestionGenerator { difficulty, random ->
    val units = random.between(5..9)
    val a = when (difficulty) {
        Difficulty.EASY -> units
        Difficulty.MEDIUM, Difficulty.HARD -> random.between(1..7) * 10 + units
    }
    val bUnits = random.between(10 - units + 1..9)
    val b = if (difficulty == Difficulty.HARD) random.between(1..(9 - a / 10).coerceAtMost(4)) * 10 + bUnits else bUnits
    val toTen = 10 - units
    val sum = a + b
    val solution = if (b < 10) {
        listOf("$a + $b = $a + $toTen + ${b - toTen}", "= ${a + toTen} + ${b - toTen} = $sum")
    } else {
        val bTens = b / 10 * 10
        listOf("$a + $b = $a + $bTens + ${b - bTens}", "= ${a + bTens} + $toTen + ${b - bTens - toTen}", "= ${a + bTens + toTen} + ${b - bTens - toTen} = $sum")
    }
    buildQuestion(
        topicCode = TopicCodes.TRICK_MAKE_TEN,
        difficulty = difficulty,
        prompt = Arithmetic(a, Operator.PLUS, b),
        answer = sum,
        solution = solution,
        mistakes = listOf(sum - 10, sum + 10, sum + 1, sum - 1),
        random = random,
    )
}

/**
 * Yaxlitlab hisoblash: `49 + 27 = 50 + 27 − 1`.
 * EASY: …9 + ikki xonali; MEDIUM: …8 yoki …9 + ikki xonali; HARD: ayirish `73 − 29 = 73 − 30 + 1`.
 */
internal val trickRounding = QuestionGenerator { difficulty, random ->
    val gap = if (difficulty == Difficulty.EASY) 1 else random.between(1..2)
    val round = random.between(2..8) * 10
    val near = round - gap
    if (difficulty == Difficulty.HARD) {
        val start = random.between(round + 1..round + 60)
        val answer = start - near
        buildQuestion(
            topicCode = TopicCodes.TRICK_ROUNDING,
            difficulty = difficulty,
            prompt = Arithmetic(start, Operator.MINUS, near),
            answer = answer,
            solution = listOf("$near = $round − $gap", "$start − $near = $start − $round + $gap", "= ${start - round} + $gap = $answer"),
            mistakes = listOf(answer - 2 * gap, answer + 10, answer - 10, start - round),
            random = random,
        )
    } else {
        val other = random.between(11..59)
        val answer = near + other
        buildQuestion(
            topicCode = TopicCodes.TRICK_ROUNDING,
            difficulty = difficulty,
            prompt = Arithmetic(near, Operator.PLUS, other),
            answer = answer,
            solution = listOf("$near = $round − $gap", "$near + $other = $round + $other − $gap", "= ${round + other} − $gap = $answer"),
            mistakes = listOf(answer + 2 * gap, round + other, answer + 10, answer - 10),
            random = random,
        )
    }
}

/** 5 ga ko'paytirish: `a × 5 = a × 10 ÷ 2`. EASY: juft ikki xonali; MEDIUM: ikki xonali; HARD: uch xonali. */
internal val trickTimesFive = QuestionGenerator { difficulty, random ->
    val a = when (difficulty) {
        Difficulty.EASY -> random.between(6..49) * 2
        Difficulty.MEDIUM -> random.between(11..99)
        Difficulty.HARD -> random.between(101..499)
    }
    val answer = a * 5
    buildQuestion(
        topicCode = TopicCodes.TRICK_TIMES_FIVE,
        difficulty = difficulty,
        prompt = Arithmetic(a, Operator.TIMES, 5),
        answer = answer,
        solution = listOf("$a × 5 = $a × 10 ÷ 2", "= ${a * 10} ÷ 2 = $answer"),
        mistakes = listOf(a * 10, answer + 5, answer - 5, answer + 50),
        random = random,
    )
}

/** 9 ga ko'paytirish: `a × 9 = a × 10 − a`. EASY: 2–10; MEDIUM: 11–30; HARD: 31–120. */
internal val trickTimesNine = QuestionGenerator { difficulty, random ->
    val a = when (difficulty) {
        Difficulty.EASY -> random.between(2..10)
        Difficulty.MEDIUM -> random.between(11..30)
        Difficulty.HARD -> random.between(31..120)
    }
    val answer = a * 9
    buildQuestion(
        topicCode = TopicCodes.TRICK_TIMES_NINE,
        difficulty = difficulty,
        prompt = Arithmetic(a, Operator.TIMES, 9),
        answer = answer,
        solution = listOf("$a × 9 = $a × 10 − $a", "= ${a * 10} − $a = $answer"),
        mistakes = listOf(a * 10, answer + a, answer + 9, answer - 9),
        random = random,
    )
}

/**
 * 11 ga ko'paytirish: raqamlar orasiga ularning yig'indisi yoziladi (`36 × 11 = 3 (3+6) 6 = 396`).
 * EASY: raqamlar yig'indisi 10 dan kichik; MEDIUM: yig'indi 10 va undan katta (o'tkazish bilan); HARD: uch xonali son.
 */
internal val trickTimesEleven = QuestionGenerator { difficulty, random ->
    val a = when (difficulty) {
        Difficulty.EASY -> random.between(1..8).let { tens -> tens * 10 + random.between(0..9 - tens) }
        Difficulty.MEDIUM -> random.between(2..9).let { tens -> tens * 10 + random.between(10 - tens..9) }
        Difficulty.HARD -> random.between(101..899)
    }
    val answer = a * 11
    buildQuestion(
        topicCode = TopicCodes.TRICK_TIMES_ELEVEN,
        difficulty = difficulty,
        prompt = Arithmetic(a, Operator.TIMES, 11),
        answer = answer,
        solution = elevenSolution(a),
        mistakes = listOf(answer - 100, answer + 100, a * 10, answer + 10, answer - 10),
        random = random,
    )
}

/** `78 × 11 = 7 | 7+8 | 8`, `= 7 | 15 | 8`, `= 858`: 10 dan oshgan yig'indining birligi chapdagi raqamga qo'shiladi. */
private fun elevenSolution(a: Int): List<String> {
    val digits = a.toString().map { it.digitToInt() }
    val expressions = buildList {
        add(digits.first().toString())
        for (i in 1 until digits.size) add("${digits[i - 1]}+${digits[i]}")
        add(digits.last().toString())
    }
    val sums = buildList {
        add(digits.first())
        for (i in 1 until digits.size) add(digits[i - 1] + digits[i])
        add(digits.last())
    }
    return listOf(
        "$a × 11 = ${expressions.joinToString(" | ")}",
        "= ${sums.joinToString(" | ")}",
        "= ${a * 11}",
    )
}

/** 5 bilan tugaydigan son kvadrati: `35 × 35 → 3 × 4 = 12, oxiriga 25 → 1225`. EASY: 15–45; MEDIUM: 55–95; HARD: 105–195. */
internal val trickSquareFive = QuestionGenerator { difficulty, random ->
    val head = when (difficulty) {
        Difficulty.EASY -> random.between(1..4)
        Difficulty.MEDIUM -> random.between(5..9)
        Difficulty.HARD -> random.between(10..19)
    }
    val n = head * 10 + 5
    val answer = n * n
    val front = head * (head + 1)
    buildQuestion(
        topicCode = TopicCodes.TRICK_SQUARE_FIVE,
        difficulty = difficulty,
        prompt = Arithmetic(n, Operator.TIMES, n),
        answer = answer,
        solution = listOf("$head × ${head + 1} = $front", "$front | 25", "$n × $n = $answer"),
        mistakes = listOf(head * head * 100 + 25, answer + 100, answer - 100, (head + 1) * (head + 1) * 100 + 25),
        random = random,
    )
}
