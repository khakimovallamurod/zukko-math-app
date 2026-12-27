package uz.matharena.engine.generator

import kotlin.random.Random
import uz.matharena.core.model.Difficulty
import uz.matharena.engine.question.Question
import uz.matharena.engine.question.QuestionPrompt

/**
 * Savolni yig'adi: odatiy xatolardan kelib chiqqan [mistakes] variantlaridan chalg'ituvchi javoblar tanlaydi,
 * yetmasa javobga yaqin sonlar bilan to'ldiradi. Barcha variantlar manfiy emas va takrorlanmaydi.
 */
internal fun buildQuestion(
    topicCode: String,
    difficulty: Difficulty,
    prompt: QuestionPrompt,
    answer: Int,
    solution: List<String>,
    mistakes: List<Int>,
    random: Random,
): Question {
    val wrongCount = Question.CHOICE_COUNT - 1
    val distractors = mistakes
        .filter { it >= 0 && it != answer }
        .distinct()
        .shuffled(random)
        .take(wrongCount)
        .toMutableList()

    var offset = 1
    while (distractors.size < wrongCount) {
        val candidates = listOf(answer + offset, answer - offset).shuffled(random)
        for (candidate in candidates) {
            if (distractors.size < wrongCount && candidate >= 0 && candidate != answer && candidate !in distractors) {
                distractors += candidate
            }
        }
        offset++
    }

    val choices = (distractors + answer).shuffled(random)
    return Question(topicCode, difficulty, prompt, answer, choices, solution)
}

internal fun Random.between(range: IntRange): Int = nextInt(range.first, range.last + 1)
