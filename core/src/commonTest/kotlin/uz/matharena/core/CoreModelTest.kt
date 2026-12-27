package uz.matharena.core

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import uz.matharena.core.model.Difficulty
import uz.matharena.core.model.GradeLevel
import uz.matharena.core.profile.Nickname
import uz.matharena.core.time.AppClock

class CoreModelTest {
    @Test
    fun difficultyStepsStayInRange() {
        assertEquals(Difficulty.MEDIUM, Difficulty.EASY.harder())
        assertEquals(Difficulty.HARD, Difficulty.HARD.harder())
        assertEquals(Difficulty.EASY, Difficulty.EASY.easier())
        assertEquals(Difficulty.MEDIUM, Difficulty.HARD.easier())
    }

    @Test
    fun gradeLevelRejectsOutOfRange() {
        assertFailsWith<IllegalArgumentException> { GradeLevel(0) }
        assertFailsWith<IllegalArgumentException> { GradeLevel(12) }
        assertTrue(GradeLevel(4).isPrimary)
        assertFalse(GradeLevel(5).isPrimary)
    }

    @Test
    fun generatedNicknamesAreValid() {
        val random = Random(42)
        repeat(1000) { assertTrue(Nickname.isValid(Nickname.generate(random))) }
    }

    @Test
    fun nicknameValidation() {
        assertTrue(Nickname.isValid("Lochin7"))
        assertFalse(Nickname.isValid("ab"))
        assertFalse(Nickname.isValid("Ali Valiyev"))
        assertFalse(Nickname.isValid("a".repeat(21)))
    }

    @Test
    fun tashkentDayChangesAtLocalMidnight() {
        // 2026-12-27T18:59:59Z = Toshkentda 23:59:59; 19:00:00Z = ertasi kun 00:00
        val beforeMidnight = clockAt(1_798_397_999_000L)
        val afterMidnight = clockAt(1_798_398_000_000L)
        assertEquals(beforeMidnight.tashkentEpochDay() + 1, afterMidnight.tashkentEpochDay())
    }

    private fun clockAt(millis: Long) = object : AppClock {
        override fun epochMillis() = millis
    }
}

class PersonalInfoTest {
    @Test
    fun namesAndAge() {
        kotlin.test.assertTrue(uz.matharena.core.profile.PersonalInfo("Ali", "Valiyev", 9).isValid)
        kotlin.test.assertTrue(uz.matharena.core.profile.PersonalInfo("O‘tkir", "G‘ulomov", 12).isValid)
        kotlin.test.assertTrue(uz.matharena.core.profile.PersonalInfo("Анна", "Иванова-Петрова", 7).isValid)
        kotlin.test.assertFalse(uz.matharena.core.profile.PersonalInfo("", "", 6).isValid, "ism majburiy")
        kotlin.test.assertTrue(uz.matharena.core.profile.PersonalInfo("Ali", "", null).isValid, "yosh ixtiyoriy")
        kotlin.test.assertFalse(uz.matharena.core.profile.PersonalInfo("Ali", "", 4).isValid)
        kotlin.test.assertFalse(uz.matharena.core.profile.PersonalInfo("Ali7", "", 9).isValid)
        kotlin.test.assertTrue(uz.matharena.core.profile.PersonalInfo("Xakimov ", "Allamurod ", 12).isValid, "klaviatura qo'ygan bo'shliq")
        kotlin.test.assertEquals(
            uz.matharena.core.profile.PersonalInfo("Ali", "Valiyev", 9),
            uz.matharena.core.profile.PersonalInfo(" Ali ", "Valiyev  ", 9).normalized(),
        )
        kotlin.test.assertFalse(uz.matharena.core.profile.PersonalInfo("   ", "", 9).isValid, "faqat bo'shliq — ism yo'q")
        kotlin.test.assertEquals(1, uz.matharena.core.profile.PersonalInfo("Ali").levelGrade().value)
        kotlin.test.assertEquals(1, uz.matharena.core.profile.PersonalInfo("Ali", age = 6).levelGrade().value)
        kotlin.test.assertEquals(2, uz.matharena.core.profile.PersonalInfo("Ali", age = 8).levelGrade().value)
        kotlin.test.assertEquals(4, uz.matharena.core.profile.PersonalInfo("Ali", age = 15).levelGrade().value)
        kotlin.test.assertFalse(uz.matharena.core.profile.PersonalInfo("a".repeat(31), "", 9).isValid)
        kotlin.test.assertEquals("Ali Valiyev", uz.matharena.core.profile.PersonalInfo("Ali", "Valiyev", 9).fullName)
        kotlin.test.assertEquals("", uz.matharena.core.profile.PersonalInfo().fullName)
    }
}
