package uz.matharena.games

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import uz.matharena.core.model.AppLanguage
import uz.matharena.core.model.GradeLevel
import uz.matharena.core.model.ThemeMode
import uz.matharena.core.profile.PersonalInfo
import uz.matharena.core.profile.Profile
import uz.matharena.core.profile.ProfileRepository
import uz.matharena.engine.topic.TopicCatalog
import uz.matharena.games.roadmap.Lessons
import uz.matharena.games.roadmap.Roadmap
import uz.matharena.games.roadmap.RoadmapIntent
import uz.matharena.games.roadmap.RoadmapViewModel
import uz.matharena.games.roadmap.Station

@OptIn(ExperimentalCoroutinesApi::class)
class RoadmapTest {
    private val dispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun worldsCoverAllPrimaryTopics() {
        assertEquals(4, Roadmap.worlds.size)
        for (world in Roadmap.worlds) {
            val topics = world.stations.filterIsInstance<Station.Topic>().map { it.topicCode }.toSet()
            assertEquals(TopicCatalog.forGrade(world.grade).map { it.code }.toSet(), topics, "olam ${world.index}")
            assertTrue(world.stations.last() is Station.Boss)
            assertTrue(world.stations.any { it is Station.Chest })
            assertTrue(world.stations.any { it is Station.Logic })
        }
        val ids = Roadmap.worlds.flatMap { it.stations }.map { it.id }
        assertEquals(ids.size, ids.toSet().size, "bekat id'lari takrorlanmasligi kerak")
    }

    @Test
    fun everyTopicHasLessonsInAllLanguages() {
        for (topic in TopicCatalog.all + TopicCatalog.tricks) {
            for (language in AppLanguage.entries) {
                val cards = Lessons.forTopic(topic.code, language)
                assertTrue(cards.size >= 3, "${topic.code}/$language")
                assertTrue(cards.all { it.title.isNotBlank() && it.body.isNotBlank() && it.example.isNotEmpty() }, "${topic.code}/$language")
            }
        }
    }

    @Test
    fun topicStationNeedsAllThreeSteps() {
        val station = Roadmap.worlds[0].stations.first() as Station.Topic
        assertEquals(0, Roadmap.stars(station, mapOf(station.practiceKey to 3, station.gameKey to 3)))
        assertEquals(0, Roadmap.stars(station, mapOf(station.learnKey to 1, station.practiceKey to 3)))
        assertEquals(2, Roadmap.stars(station, mapOf(station.learnKey to 1, station.practiceKey to 3, station.gameKey to 2)))
    }

    @Test
    fun unlockingFollowsThePath() {
        val grade1 = GradeLevel(1)
        val world = Roadmap.worlds[0]
        val first = world.stations[0] as Station.Topic
        assertTrue(Roadmap.isUnlocked(world, 0, grade1, emptyMap()))
        assertFalse(Roadmap.isUnlocked(world, 1, grade1, emptyMap()))
        val done = mapOf(first.learnKey to 1, first.practiceKey to 1, first.gameKey to 1)
        assertTrue(Roadmap.isUnlocked(world, 1, grade1, done))
        // Yuqori olam yopiq, pastkisi doim ochiq.
        assertFalse(Roadmap.isWorldOpen(Roadmap.worlds[1], grade1, emptyMap()))
        assertTrue(Roadmap.isWorldOpen(Roadmap.worlds[0], GradeLevel(3), emptyMap()))
        assertTrue(Roadmap.isWorldOpen(Roadmap.worlds[1], grade1, mapOf(world.stations.last().id to 1)))
    }

    @Test
    fun todayPathSuggestsNextAndWeakTopics() {
        val grade = GradeLevel(2)
        val first = Roadmap.todayPath(grade, emptyMap(), day = 1)
        assertEquals(listOf(Roadmap.homeWorld(grade).stations.first()), first)

        val world = Roadmap.homeWorld(grade)
        val t0 = world.stations[0] as Station.Topic
        val saved = mapOf(t0.learnKey to 1, t0.practiceKey to 1, t0.gameKey to 3)
        val path = Roadmap.todayPath(grade, saved, day = 1)
        assertEquals(world.stations[1], path.first(), "keyingi yangi bekat")
        assertTrue(t0 in path, "kuchsiz mavzu takrorlashga tushadi")
    }

    private class FakeProfiles : ProfileRepository {
        val profile = MutableStateFlow<Profile?>(
            Profile("Ali", 0, GradeLevel(1), AppLanguage.UZBEK, ThemeMode.SYSTEM, totalXp = 0, coins = 5),
        )
        override fun observeProfile() = profile
        override suspend fun createProfile(nickname: String, avatarId: Int, grade: GradeLevel, language: AppLanguage, personal: PersonalInfo) = Unit
        override suspend fun updateGrade(grade: GradeLevel) = Unit
        override suspend fun updateLanguage(language: AppLanguage) = Unit
        override suspend fun updateThemeMode(mode: ThemeMode) = Unit
        override suspend fun updateAvatar(avatarId: Int) = Unit
        override suspend fun updateVoiceEnabled(enabled: Boolean) = Unit
        override suspend fun updateReduceMotion(enabled: Boolean) = Unit
        override suspend fun updateSoundEnabled(enabled: Boolean) = Unit
        override suspend fun updateMusicEnabled(enabled: Boolean) = Unit
        override suspend fun updateHapticsEnabled(enabled: Boolean) = Unit
        override suspend fun updatePersonalInfo(personal: PersonalInfo) = Unit
        override suspend fun addRewards(xp: Int, coins: Int) = profile.update { it?.copy(coins = it.coins + coins) }
    }

    @Test
    fun chestOpensOnceAfterPreviousStations() = runTest(dispatcher) {
        val stages = FakeStageRepository()
        val profiles = FakeProfiles()
        val vm = RoadmapViewModel(GradeLevel(1), stages, profiles, FixedClock)
        val world = Roadmap.worlds[0]
        val chest = world.stations.first { it is Station.Chest } as Station.Chest

        vm.onIntent(RoadmapIntent.OpenChest(chest.id))
        assertNull(vm.state.value.chestReward, "yopiq sandiq ochilmaydi")

        val before = world.stations.takeWhile { it != chest }
        for (station in before) {
            when (station) {
                is Station.Topic -> {
                    vm.onIntent(RoadmapIntent.CompleteLesson(station.id))
                    stages.saveStars(station.practiceKey, 2)
                    stages.saveStars(station.gameKey, 3)
                }
                else -> stages.saveStars(station.id, 3)
            }
        }
        vm.onIntent(RoadmapIntent.OpenChest(chest.id))
        assertEquals(chest.coins, vm.state.value.chestReward)
        assertEquals(5L + chest.coins, profiles.profile.value!!.coins)

        vm.onIntent(RoadmapIntent.DismissChest)
        vm.onIntent(RoadmapIntent.OpenChest(chest.id))
        assertNull(vm.state.value.chestReward, "sandiq ikkinchi marta ochilmaydi")
        assertEquals(5L + chest.coins, profiles.profile.value!!.coins)
    }
}
