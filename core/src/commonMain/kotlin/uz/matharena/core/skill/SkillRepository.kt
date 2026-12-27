package uz.matharena.core.skill

import kotlinx.coroutines.flow.Flow

/** Aql mashqlari nomlari (bazadagi kalitlar). */
object Skills {
    const val ANZAN = "anzan"
    const val SPAN_FORWARD = "span.forward"
    const val SPAN_BACKWARD = "span.backward"
    const val GRID = "grid"
}

data class SkillPoint(val day: Long, val score: Int)

/** Aql mashqlari natijalari. Faqat telefonda saqlanadi. */
interface SkillRepository {
    /** Mashq → shaxsiy rekord. */
    fun observeBest(): Flow<Map<String, Int>>

    /** Kun bo'yicha faqat eng yaxshi natija qoladi. */
    suspend fun saveScore(skill: String, day: Long, score: Int)

    /** [fromDay] dan boshlab kunlik eng yaxshi natijalar, kun tartibida. */
    suspend fun history(skill: String, fromDay: Long): List<SkillPoint>
}
