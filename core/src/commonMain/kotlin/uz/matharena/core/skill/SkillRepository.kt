package uz.matharena.core.skill

import kotlinx.coroutines.flow.Flow

/** Aql mashqlari nomlari (bazadagi kalitlar). */
object Skills {
    const val ANZAN = "anzan"
    const val SPAN_FORWARD = "span.forward"
    const val SPAN_BACKWARD = "span.backward"
    const val GRID = "grid"
    const val STROOP = "stroop"
    const val LOGIC = "logic"

    /** Kunlik miya mashqi bajarilgan kunlar (natija 1). */
    const val WORKOUT = "workout"

    /** Schulte jadvali vaqti (soniyaning o'ndan bir ulushlarida), o'lcham bo'yicha. */
    fun schulte(size: Int) = "schulte.$size"

    /** Vaqt o'lchanadigan mashqlarda kichik natija yaxshiroq. */
    fun lowerIsBetter(skill: String): Boolean = skill.startsWith("schulte.")

    fun isBetter(skill: String, candidate: Int, current: Int): Boolean =
        if (lowerIsBetter(skill)) candidate < current else candidate > current
}

data class SkillPoint(val day: Long, val score: Int)

/** Aql mashqlari natijalari. Faqat telefonda saqlanadi. */
interface SkillRepository {
    /** Mashq → shaxsiy rekord. */
    fun observeBest(): Flow<Map<String, Int>>

    /** Kun bo'yicha faqat eng yaxshi natija qoladi ([Skills.isBetter]). */
    suspend fun saveScore(skill: String, day: Long, score: Int)

    /** [fromDay] dan boshlab kunlik eng yaxshi natijalar, kun tartibida. */
    suspend fun history(skill: String, fromDay: Long): List<SkillPoint>
}
