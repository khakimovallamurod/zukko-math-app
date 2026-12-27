package uz.matharena.engine.question

import uz.matharena.core.model.Difficulty

/**
 * Generator yaratgan savol. [solution] qatorlari tilga bog'liq emas;
 * uzunlik birliklari `{m}`, `{dm}`, `{cm}` belgilari bilan yoziladi va UI ularni tarjima qiladi.
 */
data class Question(
    val topicCode: String,
    val difficulty: Difficulty,
    val prompt: QuestionPrompt,
    val answer: Int,
    val choices: List<Int>,
    val solution: List<String>,
) {
    init {
        require(choices.size == CHOICE_COUNT) { "Variantlar soni $CHOICE_COUNT bo'lishi kerak" }
        require(choices.count { it == answer } == 1) { "To'g'ri javob variantlarda aynan bir marta bo'lishi kerak" }
        require(choices.toSet().size == CHOICE_COUNT) { "Variantlar takrorlanmasligi kerak" }
    }

    val correctIndex: Int get() = choices.indexOf(answer)

    companion object {
        const val CHOICE_COUNT = 4
    }
}
