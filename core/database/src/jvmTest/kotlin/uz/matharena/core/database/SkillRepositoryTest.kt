package uz.matharena.core.database

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import uz.matharena.core.skill.SkillPoint
import uz.matharena.core.skill.Skills

class SkillRepositoryTest {
    private val skills = LocalSkillRepository(MathArenaDatabase(createJvmDriver()), Dispatchers.Unconfined)

    @Test
    fun keepsBestPerDayAndOverall() = runTest {
        assertEquals(emptyMap(), skills.observeBest().first())
        skills.saveScore(Skills.ANZAN, 100, 4)
        skills.saveScore(Skills.ANZAN, 100, 2)
        skills.saveScore(Skills.ANZAN, 101, 6)
        skills.saveScore(Skills.ANZAN, 103, 5)
        skills.saveScore(Skills.GRID, 101, 3)
        assertEquals(mapOf(Skills.ANZAN to 6, Skills.GRID to 3), skills.observeBest().first())
        assertEquals(
            listOf(SkillPoint(101, 6), SkillPoint(103, 5)),
            skills.history(Skills.ANZAN, fromDay = 101),
        )
        assertEquals(listOf(SkillPoint(100, 4)), skills.history(Skills.ANZAN, 0).take(1))
    }

    @Test
    fun schulteKeepsFastestTime() = runTest {
        val skill = Skills.schulte(4)
        skills.saveScore(skill, 200, 312)
        skills.saveScore(skill, 200, 405)
        skills.saveScore(skill, 201, 280)
        assertEquals(280, skills.observeBest().first()[skill])
        assertEquals(listOf(SkillPoint(200, 312), SkillPoint(201, 280)), skills.history(skill, 0))
    }
}
