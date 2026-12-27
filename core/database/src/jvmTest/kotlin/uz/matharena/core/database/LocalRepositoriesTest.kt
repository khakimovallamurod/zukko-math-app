package uz.matharena.core.database

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import uz.matharena.core.model.AppLanguage
import uz.matharena.core.model.Difficulty
import uz.matharena.core.model.GradeLevel
import uz.matharena.core.model.ThemeMode
import uz.matharena.core.practice.PracticeRecord

class LocalRepositoriesTest {
    private val database = MathArenaDatabase(createJvmDriver())
    private val profiles = LocalProfileRepository(database, Dispatchers.Unconfined)
    private val practice = LocalPracticeRepository(database, Dispatchers.Unconfined)

    @Test
    fun profileIsCreatedAndUpdated() = runTest {
        profiles.observeProfile().test {
            assertNull(awaitItem())
            profiles.createProfile("Lochin7", 3, GradeLevel(2), AppLanguage.UZBEK)
            val created = awaitItem()!!
            assertEquals("Lochin7", created.nickname)
            assertEquals(GradeLevel(2), created.grade)
            assertEquals(ThemeMode.SYSTEM, created.themeMode)
            assertEquals(0, created.totalXp)

            profiles.updateLanguage(AppLanguage.RUSSIAN)
            assertEquals(AppLanguage.RUSSIAN, awaitItem()!!.language)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun savingResultUpdatesTopicAndProfile() = runTest {
        profiles.createProfile("Burgut12", 1, GradeLevel(1), AppLanguage.UZBEK)
        val day = 20_000L
        assertEquals(Difficulty.EASY, practice.topicProgress("g1.add20", day).difficulty)

        practice.saveResult(record(id = "a", xp = 120, coins = 9, difficulty = Difficulty.MEDIUM, day = day))
        practice.saveResult(record(id = "b", xp = 30, coins = 2, difficulty = Difficulty.HARD, day = day))

        val today = practice.topicProgress("g1.add20", day)
        assertEquals(Difficulty.HARD, today.difficulty)
        assertEquals(150, today.xpToday)
        assertEquals(0, practice.topicProgress("g1.add20", day + 1).xpToday)
        assertEquals(2, practice.pendingCount())

        profiles.observeProfile().test {
            val profile = awaitItem()!!
            assertEquals(150, profile.totalXp)
            assertEquals(11, profile.coins)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun xpTodayResetsOnNewDay() = runTest {
        profiles.createProfile("Sher5", 1, GradeLevel(1), AppLanguage.UZBEK)
        practice.saveResult(record(id = "a", xp = 400, coins = 1, difficulty = Difficulty.EASY, day = 10))
        practice.saveResult(record(id = "b", xp = 50, coins = 1, difficulty = Difficulty.EASY, day = 11))
        assertEquals(50, practice.topicProgress("g1.add20", 11).xpToday)
    }

    private fun record(id: String, xp: Int, coins: Int, difficulty: Difficulty, day: Long) = PracticeRecord(
        clientSessionId = id,
        gameId = "quick_math",
        grade = GradeLevel(1),
        topicCode = "g1.add20",
        startedAtMillis = 0,
        durationMillis = 60_000,
        correctCount = 10,
        totalCount = 12,
        estimatedXp = xp,
        estimatedCoins = coins,
        finalDifficulty = difficulty,
        dayTashkent = day,
    )
}
