package uz.matharena.engine

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.fail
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

/** Har mavzu va har qiyinlikda 1000 tadan savol yaratib tekshiradi. */
class GeneratorTest {
    private val samplesPerDifficulty = 1000

    @Test
    fun everyTopicProducesValidQuestions() {
        for (topic in TopicCatalog.all) {
            for (difficulty in Difficulty.entries) {
                val random = Random(topic.code.hashCode() * 31 + difficulty.ordinal)
                repeat(samplesPerDifficulty) {
                    val question = topic.generate(difficulty, random)
                    val context = "${topic.code}/$difficulty: $question"
                    assertEquals(topic.code, question.topicCode, context)
                    assertEquals(difficulty, question.difficulty, context)
                    assertEquals(IndependentSolver.solve(question.prompt), question.answer, context)
                    assertTrue(question.choices.all { it >= 0 }, "Manfiy variant: $context")
                    assertTrue(question.solution.isNotEmpty(), "Yechim yo'q: $context")
                    assertTrue(question.solution.last().contains(question.answer.toString()), "Yechim javobga olib kelmaydi: $context")
                    checkTopicRules(question)
                }
            }
        }
    }

    @Test
    fun logicTopicsProduceValidQuestions() {
        for (topic in TopicCatalog.logic) {
            for (difficulty in Difficulty.entries) {
                val random = Random(topic.code.hashCode() + difficulty.ordinal)
                repeat(samplesPerDifficulty) {
                    val question = topic.generate(difficulty, random)
                    val context = "${topic.code}/$difficulty: $question"
                    assertEquals(IndependentSolver.solve(question.prompt), question.answer, context)
                    assertTrue(question.choices.all { it >= 0 }, "Manfiy variant: $context")
                    assertTrue(question.solution.last().contains(question.answer.toString()), "Yechim: $context")
                    when (val p = question.prompt) {
                        is QuestionPrompt.Sequence -> assertTrue(p.terms.all { it >= 0 } && question.answer <= 1000, context)
                        is QuestionPrompt.Balance -> {
                            assertTrue(p.leftItem != p.rightItem && p.leftCount != p.rightCount, context)
                            assertTrue(question.answer in 10..400 && p.rightWeight in 10..400, context)
                            assertEquals(0, question.answer % 10, context)
                            if (difficulty == EASY) assertEquals(1, p.leftCount, context)
                        }
                        else -> fail("Kutilmagan savol turi: $context")
                    }
                }
            }
        }
    }

    @Test
    fun fractionPizzaQuestionsAreValid() {
        val topic = TopicCatalog.byCode(TopicCodes.FRACTION_PIZZA)!!
        for (difficulty in Difficulty.entries) {
            val random = Random(77 + difficulty.ordinal)
            repeat(samplesPerDifficulty) {
                val q = topic.generate(difficulty, random)
                val p = q.prompt as QuestionPrompt.FractionPizza
                val context = "$difficulty: $q"
                assertEquals(IndependentSolver.solve(p), q.answer, context)
                assertTrue(p.numerator in 1 until p.denominator, context)
                assertTrue(p.slices <= 12 && q.answer in 1 until p.slices, context)
                assertTrue(q.choices.all { it >= 0 }, context)
                when (difficulty) {
                    EASY -> assertTrue(p.numerator == 1 && p.slices == p.denominator, context)
                    MEDIUM -> assertTrue(p.numerator >= 2 && p.slices == p.denominator, context)
                    HARD -> assertTrue(p.slices > p.denominator, context)
                }
            }
        }
        assertEquals(6, IndependentSolver.solve(QuestionPrompt.FractionPizza(3, 4, 8)))
    }

    @Test
    fun logicSamplesFromSpecification() {
        assertEquals(42, IndependentSolver.predictNext(listOf(2, 6, 12, 20, 30)))
        val balance = QuestionPrompt.Balance(3, uz.matharena.engine.question.BalanceItem.APPLE, 2, uz.matharena.engine.question.BalanceItem.PEAR, 150)
        assertEquals(100, IndependentSolver.solve(balance))
        val sequence = TopicCatalog.byCode(TopicCodes.LOGIC_SEQUENCE)!!
        val random = Random(5)
        assertTrue(List(20_000) { sequence.generate(HARD, random).prompt }.contains(QuestionPrompt.Sequence(listOf(2, 6, 12, 20, 30))))
    }

    @Test
    fun generatorIsDeterministicForSameSeed() {
        for (topic in TopicCatalog.all + TopicCatalog.logic + TopicCatalog.extra) {
            val first = List(50) { topic.generate(MEDIUM, Random(7 + it)) }
            val second = List(50) { topic.generate(MEDIUM, Random(7 + it)) }
            assertEquals(first, second, topic.code)
        }
    }

    @Test
    fun difficultiesProduceVariety() {
        for (topic in TopicCatalog.all) {
            for (difficulty in Difficulty.entries) {
                val random = Random(1)
                val distinct = List(200) { topic.generate(difficulty, random).prompt }.toSet()
                assertTrue(distinct.size >= 8, "${topic.code}/$difficulty juda kam xilma-xil: ${distinct.size}")
            }
        }
    }

    @Test
    fun promptSamplesFromSpecification() {
        assertEquals(12, IndependentSolver.solve(Arithmetic(7, Operator.PLUS, 5)))
        assertEquals(73, IndependentSolver.solve(Arithmetic(46, Operator.PLUS, 27)))
        assertEquals(24, IndependentSolver.solve(Arithmetic(96, Operator.DIVIDE, 4)))
        assertEquals(84, IndependentSolver.solve(QuestionPrompt.RectangleArea(12, 7)))
    }

    @Test
    fun specificationSampleQuestionsCanBeGenerated() {
        fun seen(code: String, difficulty: Difficulty, prompt: QuestionPrompt): Boolean {
            val topic = TopicCatalog.byCode(code)!!
            val random = Random(0)
            return List(20_000) { topic.generate(difficulty, random).prompt }.any { it == prompt }
        }
        assertTrue(seen(TopicCodes.G1_ADD_20, HARD, Arithmetic(7, Operator.PLUS, 5)))
        assertTrue(seen(TopicCodes.G2_ADD_100, HARD, Arithmetic(46, Operator.PLUS, 27)))
        assertTrue(seen(TopicCodes.G3_DIVIDE, HARD, Arithmetic(96, Operator.DIVIDE, 4)))
        assertTrue(seen(TopicCodes.G4_AREA, MEDIUM, QuestionPrompt.RectangleArea(12, 7)))
    }

    private fun checkTopicRules(q: Question) {
        val p = q.prompt
        val context = "${q.topicCode}/${q.difficulty}: $p"
        when (q.topicCode) {
            TopicCodes.G1_ADD_20 -> {
                p as Arithmetic
                assertEquals(Operator.PLUS, p.operator)
                when (q.difficulty) {
                    EASY -> assertTrue(q.answer <= 10, context)
                    MEDIUM -> assertTrue(q.answer in 11..20 && p.left % 10 + p.right < 10, context)
                    HARD -> assertTrue(q.answer in 11..20 && p.left < 10 && p.right < 10, context)
                }
            }
            TopicCodes.G1_SUB_20 -> {
                p as Arithmetic
                assertEquals(Operator.MINUS, p.operator)
                assertTrue(p.left <= 20 && q.answer >= 0, context)
                when (q.difficulty) {
                    EASY -> assertTrue(p.left <= 10, context)
                    MEDIUM -> assertTrue(p.left > 10 && p.right <= p.left % 10, context)
                    HARD -> assertTrue(p.left > 10 && p.right > p.left % 10, context)
                }
            }
            TopicCodes.G2_ADD_100 -> {
                p as Arithmetic
                assertTrue(q.answer <= 100, context)
                val carry = p.left % 10 + p.right % 10 >= 10
                when (q.difficulty) {
                    EASY -> assertTrue(p.right < 10 && !carry, context)
                    MEDIUM -> assertTrue(p.right >= 10 && !carry, context)
                    HARD -> assertTrue(p.right >= 10 && carry, context)
                }
            }
            TopicCodes.G2_SUB_100 -> {
                p as Arithmetic
                assertTrue(p.left < 100 && q.answer > 0, context)
                val borrow = p.left % 10 < p.right % 10
                when (q.difficulty) {
                    EASY -> assertTrue(p.right < 10 && !borrow, context)
                    MEDIUM -> assertTrue(p.right >= 10 && !borrow, context)
                    HARD -> assertTrue(p.right >= 10 && borrow, context)
                }
            }
            TopicCodes.G2_LENGTH -> {
                p as QuestionPrompt.UnitConversion
                assertTrue(q.answer in 1..100, context)
            }
            TopicCodes.G3_MULTIPLY -> {
                p as Arithmetic
                assertEquals(Operator.TIMES, p.operator)
                when (q.difficulty) {
                    EASY, MEDIUM -> assertTrue(p.left <= 10 && p.right <= 10, context)
                    HARD -> assertTrue(p.left in 11..30 && p.right in 2..9, context)
                }
            }
            TopicCodes.G3_DIVIDE -> {
                p as Arithmetic
                assertEquals(Operator.DIVIDE, p.operator)
                assertTrue(p.right in 2..9 && q.answer >= 1, context)
                if (q.difficulty == HARD) assertTrue(q.answer in 11..30, context)
            }
            TopicCodes.G4_PERIMETER, TopicCodes.G4_AREA -> assertTrue(q.answer > 0, context)
            else -> fail("Tekshiruvsiz mavzu: ${q.topicCode}")
        }
    }
}
