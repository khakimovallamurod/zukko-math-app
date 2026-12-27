package uz.matharena.app

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import uz.matharena.app.profile.ProfileIntent
import uz.matharena.app.profile.ProfileViewModel
import uz.matharena.core.model.AppLanguage
import uz.matharena.core.model.GradeLevel
import uz.matharena.core.practice.PlayerProgress
import uz.matharena.core.practice.PracticeRecord
import uz.matharena.core.practice.PracticeRepository
import uz.matharena.core.practice.TopicProgress
import uz.matharena.core.profile.PersonalInfo
import uz.matharena.core.time.AppClock

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private val progress = MutableStateFlow(PlayerProgress(totalCorrect = 42, gamesFinished = 5, badges = setOf("first_step", "hundred")))

    private val practice = object : PracticeRepository {
        override suspend fun topicProgress(topicCode: String, dayTashkent: Long) = TopicProgress(topicCode, uz.matharena.core.model.Difficulty.EASY, 0)
        override fun observeProgress(): Flow<PlayerProgress> = progress
        override suspend fun loadProgress() = progress.value
        override suspend fun saveResult(record: PracticeRecord, progress: PlayerProgress, bonusXp: Int, bonusCoins: Int) = Unit
        override suspend fun pendingCount() = 0L
    }

    private val clock = object : AppClock {
        override fun epochMillis() = 1_798_000_000_000L
    }

    @Test
    fun statsAndEditing() = runTest(dispatcher) {
        val profiles = AppViewModelTest.FakeProfiles()
        profiles.createProfile("Lochin7", 0, GradeLevel(2), AppLanguage.UZBEK, PersonalInfo("Ali", "", 8))
        val vm = ProfileViewModel(practice, profiles, clock)
        assertEquals(42, vm.state.value.stats.totalCorrect)
        assertEquals(5, vm.state.value.stats.gamesFinished)
        assertEquals(2, vm.state.value.stats.badges)

        vm.onIntent(ProfileIntent.ChangeAvatar(9))
        assertEquals(9, profiles.profile.value!!.avatarId)

        vm.onIntent(ProfileIntent.StartEdit(profiles.profile.value!!.personal))
        vm.onIntent(ProfileIntent.ChangeEditing(PersonalInfo("Ali", "Valiyev", null)))
        vm.onIntent(ProfileIntent.SaveEdit)
        assertNotNull(vm.state.value.editing, "yoshsiz saqlanmaydi")
        assertEquals(PersonalInfo("Ali", "", 8), profiles.profile.value!!.personal)

        vm.onIntent(ProfileIntent.ChangeEditing(PersonalInfo("Ali", "Valiyev", 9)))
        vm.onIntent(ProfileIntent.SaveEdit)
        assertNull(vm.state.value.editing)
        assertEquals(PersonalInfo("Ali", "Valiyev", 9), profiles.profile.value!!.personal)
    }
}
