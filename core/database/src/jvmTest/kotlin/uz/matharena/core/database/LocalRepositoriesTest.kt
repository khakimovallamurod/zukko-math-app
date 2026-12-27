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
import uz.matharena.core.practice.PlayerProgress
import uz.matharena.core.profile.PersonalInfo
import uz.matharena.core.practice.PracticeRecord

class LocalRepositoriesTest {
    private val database = MathArenaDatabase(createJvmDriver())
    private val profiles = LocalProfileRepository(database, Dispatchers.Unconfined)
    private val practice = LocalPracticeRepository(database, Dispatchers.Unconfined)

    @Test
    fun profileIsCreatedAndUpdated() = runTest {
        profiles.observeProfile().test {
            assertNull(awaitItem())
            profiles.createProfile("Lochin7", 3, GradeLevel(2), AppLanguage.UZBEK, PersonalInfo(age = 8))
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
        profiles.createProfile("Burgut12", 1, GradeLevel(1), AppLanguage.UZBEK, PersonalInfo(age = 8))
        val day = 20_000L
        assertEquals(Difficulty.EASY, practice.topicProgress("g1.add20", day).difficulty)

        practice.saveResult(record(id = "a", xp = 120, coins = 9, difficulty = Difficulty.MEDIUM, day = day), PlayerProgress(), 0, 0)
        practice.saveResult(record(id = "b", xp = 30, coins = 2, difficulty = Difficulty.HARD, day = day), PlayerProgress(), 0, 0)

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
        profiles.createProfile("Sher5", 1, GradeLevel(1), AppLanguage.UZBEK, PersonalInfo(age = 8))
        practice.saveResult(record(id = "a", xp = 400, coins = 1, difficulty = Difficulty.EASY, day = 10), PlayerProgress(), 0, 0)
        practice.saveResult(record(id = "b", xp = 50, coins = 1, difficulty = Difficulty.EASY, day = 11), PlayerProgress(), 0, 0)
        assertEquals(50, practice.topicProgress("g1.add20", 11).xpToday)
    }

    @Test
    fun progressRoundTripsAndBonusGoesToProfile() = runTest {
        profiles.createProfile("Yulduz3", 1, GradeLevel(1), AppLanguage.UZBEK, PersonalInfo(age = 8))
        assertEquals(PlayerProgress(), practice.loadProgress())
        val progress = PlayerProgress(
            totalCorrect = 12, hardCorrect = 3, logicCorrect = 4, gamesFinished = 2, dailyTasksDone = 1,
            streakDays = 5, lastPlayedDay = 100, freezeUsedWeek = 14, today = 100, todayGames = 2, todayCorrect = 12,
            todayGameIds = setOf("bridge", "quick_math"), todayTaskDone = true,
            playedTopics = setOf("g1.add20", "logic.balance"), badges = setOf("first_step"),
        )
        practice.saveResult(record(id = "c", xp = 40, coins = 4, difficulty = Difficulty.EASY, day = 100), progress, bonusXp = 50, bonusCoins = 20)
        assertEquals(progress, practice.loadProgress())
        practice.observeProgress().test {
            assertEquals(progress, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
        profiles.observeProfile().test {
            val profile = awaitItem()!!
            assertEquals(90, profile.totalXp)
            assertEquals(24, profile.coins)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun avatarAndVoiceSettings() = runTest {
        profiles.createProfile("Sher5", 0, GradeLevel(1), AppLanguage.UZBEK, PersonalInfo(age = 8))
        profiles.updateAvatar(7)
        profiles.updateVoiceEnabled(false)
        profiles.observeProfile().test {
            val profile = awaitItem()!!
            assertEquals(7, profile.avatarId)
            assertEquals(false, profile.voiceEnabled)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun personalInfoStaysOnProfile() = runTest {
        profiles.createProfile("Kamalak9", 2, GradeLevel(3), AppLanguage.UZBEK, PersonalInfo("Ali", "Valiyev", 9))
        profiles.updatePersonalInfo(PersonalInfo("Ali", "Karimov", 10))
        profiles.observeProfile().test {
            val personal = awaitItem()!!.personal
            assertEquals("Ali Karimov", personal.fullName)
            assertEquals(10, personal.age)
            cancelAndIgnoreRemainingEvents()
        }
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
