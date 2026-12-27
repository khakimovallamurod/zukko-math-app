package uz.matharena.engine.topic

import kotlin.random.Random
import uz.matharena.core.model.Difficulty
import uz.matharena.core.model.GradeLevel
import uz.matharena.engine.generator.QuestionGenerator
import uz.matharena.engine.generator.TopicCodes
import uz.matharena.engine.generator.addWithin100
import uz.matharena.engine.generator.addWithin20
import uz.matharena.engine.generator.area
import uz.matharena.engine.generator.division
import uz.matharena.engine.generator.fractionPizza
import uz.matharena.engine.generator.balanceScale
import uz.matharena.engine.generator.lengthUnits
import uz.matharena.engine.generator.numberSequence
import uz.matharena.engine.generator.multiplication
import uz.matharena.engine.generator.perimeter
import uz.matharena.engine.generator.subtractWithin100
import uz.matharena.engine.generator.subtractWithin20
import uz.matharena.engine.generator.trickMakeTen
import uz.matharena.engine.generator.trickRounding
import uz.matharena.engine.generator.trickSquareFive
import uz.matharena.engine.generator.trickTimesEleven
import uz.matharena.engine.generator.trickTimesFive
import uz.matharena.engine.generator.trickTimesNine
import uz.matharena.engine.question.Question

/** [grade] `null` — sinfga bog'lanmagan mantiq mavzusi (Ketma-ketlik, Tarozi). */
class Topic(
    val code: String,
    val grade: GradeLevel?,
    private val generator: QuestionGenerator,
) {
    fun generate(difficulty: Difficulty, random: Random): Question = generator.generate(difficulty, random)
}

/**
 * Mavzular katalogi. Ro'yxat O'zbekiston maktab dasturi bilan metodist tomonidan tasdiqlanishi kerak
 * (docs/00-reja.md, 5-bo'lim). 5–11-sinflar 5-bosqichda qo'shiladi.
 */
object TopicCatalog {
    val all: List<Topic> = listOf(
        Topic(TopicCodes.G1_ADD_20, GradeLevel(1), addWithin20),
        Topic(TopicCodes.G1_SUB_20, GradeLevel(1), subtractWithin20),
        Topic(TopicCodes.G2_ADD_100, GradeLevel(2), addWithin100),
        Topic(TopicCodes.G2_SUB_100, GradeLevel(2), subtractWithin100),
        Topic(TopicCodes.G2_LENGTH, GradeLevel(2), lengthUnits),
        Topic(TopicCodes.G3_MULTIPLY, GradeLevel(3), multiplication),
        Topic(TopicCodes.G3_DIVIDE, GradeLevel(3), division),
        Topic(TopicCodes.G4_PERIMETER, GradeLevel(4), perimeter),
        Topic(TopicCodes.G4_AREA, GradeLevel(4), area),
    )

    val logic: List<Topic> = listOf(
        Topic(TopicCodes.LOGIC_SEQUENCE, null, numberSequence),
        Topic(TopicCodes.LOGIC_BALANCE, null, balanceScale),
    )

    fun forGrade(grade: GradeLevel): List<Topic> = all.filter { it.grade == grade }

    /** Alohida o'yinlar uchun mavzular (Kasr pitsasi, 3–4-sinf). */
    val extra: List<Topic> = listOf(
        Topic(TopicCodes.FRACTION_PIZZA, null, fractionPizza),
    )

    /**
     * Tez hisoblash usullari. [Topic.grade] — usul ochiladigan eng kichik sinf; undan yuqori sinflarga ham ochiq.
     * Sinf mavzulariga ([forGrade]) kirmaydi, shuning uchun aralash o'yinlarga va "Kashfiyotchi" nishoniga ta'sir qilmaydi.
     */
    val tricks: List<Topic> = listOf(
        Topic(TopicCodes.TRICK_MAKE_TEN, GradeLevel(1), trickMakeTen),
        Topic(TopicCodes.TRICK_ROUNDING, GradeLevel(2), trickRounding),
        Topic(TopicCodes.TRICK_TIMES_FIVE, GradeLevel(3), trickTimesFive),
        Topic(TopicCodes.TRICK_TIMES_NINE, GradeLevel(3), trickTimesNine),
        Topic(TopicCodes.TRICK_TIMES_ELEVEN, GradeLevel(3), trickTimesEleven),
        Topic(TopicCodes.TRICK_SQUARE_FIVE, GradeLevel(4), trickSquareFive),
    )

    fun tricksFor(grade: GradeLevel): List<Topic> = tricks.filter { (it.grade?.value ?: 0) <= grade.value }

    fun byCode(code: String): Topic? = (all + logic + extra + tricks).firstOrNull { it.code == code }

    /** Mantiq masalalari (Mantiq ustasi nishoni uchun): Ketma-ketlik, Tarozi, Sudoku, Tangram, IQ masalalari. */
    fun isLogic(code: String): Boolean =
        logic.any { it.code == code } || code == TopicCodes.SUDOKU || code == TopicCodes.TANGRAM || code == TopicCodes.LOGIC_IQ

    fun hasContent(grade: GradeLevel): Boolean = all.any { it.grade == grade }
}
