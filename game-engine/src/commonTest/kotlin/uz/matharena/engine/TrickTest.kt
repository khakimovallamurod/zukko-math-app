package uz.matharena.engine

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import uz.matharena.core.model.Difficulty
import uz.matharena.core.model.GradeLevel
import uz.matharena.engine.generator.TopicCodes
import uz.matharena.engine.question.Operator
import uz.matharena.engine.question.QuestionPrompt.Arithmetic
import uz.matharena.engine.topic.TopicCatalog

/** Tez hisoblash usullari: har usul va har qiyinlikda 1000 tadan savol. */
class TrickTest {
    @Test
    fun everyTrickProducesValidQuestions() {
        for (topic in TopicCatalog.tricks) {
            for (difficulty in Difficulty.entries) {
                val random = Random(topic.code.hashCode() * 17 + difficulty.ordinal)
                repeat(1000) {
                    val question = topic.generate(difficulty, random)
                    val context = "${topic.code}/$difficulty: $question"
                    assertEquals(topic.code, question.topicCode, context)
                    assertEquals(IndependentSolver.solve(question.prompt), question.answer, context)
                    assertTrue(question.answer > 0, context)
                    assertTrue(question.choices.all { it >= 0 }, "Manfiy variant: $context")
                    assertTrue(question.solution.last().contains(question.answer.toString()), "Yechim: $context")
                    val p = question.prompt as Arithmetic
                    checkTrickRules(topic.code, difficulty, p, context)
                }
            }
        }
    }

    private fun checkTrickRules(code: String, difficulty: Difficulty, p: Arithmetic, context: String) {
        when (code) {
            TopicCodes.TRICK_MAKE_TEN -> {
                assertEquals(Operator.PLUS, p.operator, context)
                assertTrue(p.left % 10 + p.right % 10 > 10, "10 orqali o'tish yo'q: $context")
            }
            TopicCodes.TRICK_ROUNDING -> {
                val near = if (p.operator == Operator.PLUS) p.left else p.right
                assertTrue(near % 10 == 8 || near % 10 == 9, context)
                if (difficulty == Difficulty.EASY) assertEquals(9, near % 10, context)
                if (difficulty == Difficulty.HARD) assertEquals(Operator.MINUS, p.operator, context)
            }
            TopicCodes.TRICK_TIMES_FIVE -> assertEquals(5, p.right, context)
            TopicCodes.TRICK_TIMES_NINE -> assertEquals(9, p.right, context)
            TopicCodes.TRICK_TIMES_ELEVEN -> {
                assertEquals(11, p.right, context)
                val digitSum = p.left / 10 % 10 + p.left % 10
                when (difficulty) {
                    Difficulty.EASY -> assertTrue(p.left in 10..99 && digitSum < 10, context)
                    Difficulty.MEDIUM -> assertTrue(p.left in 10..99 && digitSum >= 10, context)
                    Difficulty.HARD -> assertTrue(p.left in 100..999, context)
                }
            }
            TopicCodes.TRICK_SQUARE_FIVE -> assertTrue(p.left == p.right && p.left % 10 == 5, context)
            else -> error("Noma'lum usul: $context")
        }
    }

    @Test
    fun tricksOpenByGrade() {
        assertEquals(listOf(TopicCodes.TRICK_MAKE_TEN), TopicCatalog.tricksFor(GradeLevel(1)).map { it.code })
        assertEquals(6, TopicCatalog.tricksFor(GradeLevel(4)).size)
        assertEquals(6, TopicCatalog.tricksFor(GradeLevel(9)).size)
        assertTrue(TopicCatalog.forGrade(GradeLevel(3)).none { it.code.startsWith("trick.") })
    }
}
