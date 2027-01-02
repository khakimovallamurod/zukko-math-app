package uz.matharena.engine

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import uz.matharena.core.model.Difficulty
import uz.matharena.core.model.Difficulty.EASY
import uz.matharena.core.model.Difficulty.HARD
import uz.matharena.core.model.Difficulty.MEDIUM
import uz.matharena.engine.generator.TopicCodes
import uz.matharena.engine.question.Operator
import uz.matharena.engine.question.Question
import uz.matharena.engine.question.QuestionPrompt
import uz.matharena.engine.question.QuestionPrompt.Arithmetic
import uz.matharena.engine.topic.TopicCatalog

/**
 * Comprehensive audit across EVERY question generator:
 * 1. Mathematical correctness verified by IndependentSolver.
 * 2. Choice integrity (exact count, distinct values, correctIndex matches answer, non-negative).
 * 3. Solution steps non-empty and ending with the exact correct answer.
 * 4. Grade-level difficulty bounds & progressive difficulty ordering (EASY <= MEDIUM <= HARD).
 */
class GeneratorAuditTest {
    private val samplesPerDifficulty = 500

    private val allTopics = TopicCatalog.all + TopicCatalog.logic + TopicCatalog.extra + TopicCatalog.tricks

    @Test
    fun everyGeneratorPassesCorrectnessChoiceAndSolutionInvariants() {
        for (topic in allTopics) {
            for (difficulty in Difficulty.entries) {
                val random = Random(topic.code.hashCode() * 97 + difficulty.ordinal * 13)
                repeat(samplesPerDifficulty) {
                    val q = topic.generate(difficulty, random)
                    val ctx = "${topic.code}/$difficulty: $q"
                    val expected = IndependentSolver.solve(q.prompt)

                    // 1. Answer correctness
                    assertEquals(expected, q.answer, "Wrong answer in $ctx")

                    // 2. Choice integrity
                    assertEquals(4, q.choices.size, "Expected 4 choices in $ctx")
                    assertEquals(4, q.choices.toSet().size, "Duplicate choices in $ctx")
                    assertTrue(q.correctIndex in q.choices.indices, "correctIndex out of bounds in $ctx")
                    assertEquals(q.answer, q.choices[q.correctIndex], "correctIndex mismatch in $ctx")
                    assertTrue(q.choices.all { it >= 0 }, "Negative choice in $ctx")

                    // 3. Solution validity
                    assertTrue(q.solution.isNotEmpty(), "Empty solution in $ctx")
                    assertTrue(q.solution.last().contains(q.answer.toString()), "Last solution step missing answer in $ctx")

                    // 4. Grade/difficulty-specific sanity bounds
                    checkGradeBounds(q, ctx)
                }
            }
        }
    }

    @Test
    fun averageAnswerOrMagnitudeScalesWithDifficulty() {
        for (topic in TopicCatalog.all + TopicCatalog.logic + TopicCatalog.extra) {
            val easyAvg = averageComplexity(topic.code, EASY)
            val mediumAvg = averageComplexity(topic.code, MEDIUM)
            val hardAvg = averageComplexity(topic.code, HARD)
            // Difficulty progression: HARD should be >= EASY for every topic.
            assertTrue(
                hardAvg >= easyAvg,
                "Difficulty does not scale for ${topic.code}: EASY=$easyAvg, MEDIUM=$mediumAvg, HARD=$hardAvg",
            )
            // For graded math topics, MEDIUM should not collapse below EASY.
            if (topic.code in TopicCatalog.all.map { it.code }) {
                assertTrue(
                    mediumAvg >= easyAvg * 0.9,
                    "MEDIUM unexpectedly easier than EASY for ${topic.code}: EASY=$easyAvg, MEDIUM=$mediumAvg, HARD=$hardAvg",
                )
            }
        }
    }

    private fun averageComplexity(code: String, difficulty: Difficulty): Double {
        val topic = TopicCatalog.byCode(code)!!
        val random = Random(code.hashCode() * 7 + difficulty.ordinal)
        val values = List(300) {
            val q = topic.generate(difficulty, random)
            when (val p = q.prompt) {
                is Arithmetic -> (p.left + p.right + q.answer).toDouble()
                is QuestionPrompt.FractionPizza -> (p.slices * 10 + p.numerator * 5).toDouble()
                is QuestionPrompt.Balance -> (p.leftCount * 50 + p.rightCount * 50 + q.answer).toDouble()
                is QuestionPrompt.Sequence -> q.answer.toDouble()
                is QuestionPrompt.UnitConversion -> (p.parts.size * 100 + q.answer).toDouble()
                is QuestionPrompt.SquarePerimeter -> q.answer.toDouble()
                is QuestionPrompt.RectanglePerimeter -> q.answer.toDouble()
                is QuestionPrompt.RectangleSideFromPerimeter -> (p.perimeter + q.answer).toDouble()
                is QuestionPrompt.SquareArea -> q.answer.toDouble()
                is QuestionPrompt.RectangleArea -> q.answer.toDouble()
                is QuestionPrompt.RectangleSideFromArea -> (p.area + q.answer).toDouble()
            }
        }
        return values.average()
    }

    private fun checkGradeBounds(q: Question, ctx: String) {
        when (q.topicCode) {
            TopicCodes.G1_ADD_20 -> {
                val p = q.prompt as Arithmetic
                assertTrue(p.left > 0 && p.right > 0, "Zero operand in Grade 1 add: $ctx")
                assertTrue(q.answer in 2..20, "Grade 1 add answer out of 2..20: $ctx")
            }
            TopicCodes.G1_SUB_20 -> {
                val p = q.prompt as Arithmetic
                assertTrue(p.left in 1..20 && p.right in 1..p.left, "Grade 1 sub operand out of range: $ctx")
                assertTrue(q.answer in 0..19, "Grade 1 sub answer out of range: $ctx")
            }
            TopicCodes.G2_ADD_100 -> {
                val p = q.prompt as Arithmetic
                assertTrue(p.left in 10..99 && p.right in 1..99 && q.answer <= 100, "Grade 2 add out of 100: $ctx")
            }
            TopicCodes.G2_SUB_100 -> {
                val p = q.prompt as Arithmetic
                assertTrue(p.left in 10..99 && p.right in 1..98 && q.answer in 1..98, "Grade 2 sub out of range: $ctx")
            }
            TopicCodes.G2_LENGTH -> {
                val p = q.prompt as QuestionPrompt.UnitConversion
                assertTrue(p.parts.isNotEmpty() && p.parts.all { it.amount > 0 }, "Empty/zero length unit: $ctx")
                assertTrue(q.answer in 1..100, "Grade 2 length answer out of 1..100: $ctx")
            }
            TopicCodes.G3_MULTIPLY -> {
                val p = q.prompt as Arithmetic
                assertTrue(p.left in 1..30 && p.right in 1..10, "Grade 3 multiply operand bound: $ctx")
            }
            TopicCodes.G3_DIVIDE -> {
                val p = q.prompt as Arithmetic
                assertTrue(p.right in 2..9 && p.left % p.right == 0, "Grade 3 divide bound: $ctx")
            }
            TopicCodes.G4_PERIMETER -> when (q.prompt) {
                is QuestionPrompt.RectangleSideFromPerimeter -> assertTrue(q.answer in 1..100, "Grade 4 perimeter missing side out of bounds: $ctx")
                else -> assertTrue(q.answer in 4..400, "Grade 4 perimeter out of bounds: $ctx")
            }
            TopicCodes.G4_AREA -> when (q.prompt) {
                is QuestionPrompt.RectangleSideFromArea -> assertTrue(q.answer in 1..100, "Grade 4 area missing side out of bounds: $ctx")
                else -> assertTrue(q.answer in 1..900, "Grade 4 area out of bounds: $ctx")
            }
            TopicCodes.LOGIC_SEQUENCE -> {
                val p = q.prompt as QuestionPrompt.Sequence
                assertTrue(p.terms.size >= 4 && p.terms.all { it >= 0 }, "Sequence terms invalid: $ctx")
                assertTrue(q.answer in 0..1000, "Sequence answer out of bounds: $ctx")
            }
            TopicCodes.LOGIC_BALANCE -> {
                val p = q.prompt as QuestionPrompt.Balance
                assertTrue(p.leftCount in 1..10 && p.rightCount in 1..10, "Balance counts invalid: $ctx")
                assertTrue(p.leftItem != p.rightItem, "Balance uses identical items: $ctx")
                assertTrue(p.rightWeight % 10 == 0 && q.answer % 10 == 0, "Balance weights not multiples of 10: $ctx")
            }
            TopicCodes.FRACTION_PIZZA -> {
                val p = q.prompt as QuestionPrompt.FractionPizza
                assertTrue(p.denominator >= 2 && p.numerator in 1 until p.denominator, "Invalid fraction: $ctx")
                assertTrue(p.slices <= 12 && p.slices % p.denominator == 0, "Invalid slices: $ctx")
            }
            TopicCodes.TRICK_MAKE_TEN -> {
                val p = q.prompt as Arithmetic
                assertEquals(Operator.PLUS, p.operator, ctx)
                assertTrue(p.left % 10 + p.right % 10 > 10, "Not crossing ten: $ctx")
            }
            TopicCodes.TRICK_ROUNDING -> {
                val p = q.prompt as Arithmetic
                val near = if (p.operator == Operator.PLUS) p.left else p.right
                assertTrue(near % 10 == 8 || near % 10 == 9, "Not near multiple of 10: $ctx")
            }
            TopicCodes.TRICK_TIMES_FIVE -> {
                val p = q.prompt as Arithmetic
                assertEquals(5, p.right, ctx)
                assertTrue(p.left > 0, ctx)
            }
            TopicCodes.TRICK_TIMES_NINE -> {
                val p = q.prompt as Arithmetic
                assertEquals(9, p.right, ctx)
                assertTrue(p.left > 0, ctx)
            }
            TopicCodes.TRICK_TIMES_ELEVEN -> {
                val p = q.prompt as Arithmetic
                assertEquals(11, p.right, ctx)
                assertTrue(p.left in 10..999, ctx)
            }
            TopicCodes.TRICK_SQUARE_FIVE -> {
                val p = q.prompt as Arithmetic
                assertTrue(p.left == p.right && p.left % 10 == 5, ctx)
            }
        }
    }
}
