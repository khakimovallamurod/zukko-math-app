package uz.matharena.app

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import uz.matharena.app.onboarding.NicknameEffect
import uz.matharena.app.onboarding.NicknameIntent
import uz.matharena.app.onboarding.NicknameViewModel
import uz.matharena.app.root.AppIntent
import uz.matharena.app.root.AppState
import uz.matharena.app.root.AppViewModel
import uz.matharena.core.model.AppLanguage
import uz.matharena.core.model.GradeLevel
import uz.matharena.core.model.ThemeMode
import uz.matharena.core.profile.PersonalInfo
import uz.matharena.core.profile.Profile
import uz.matharena.core.profile.ProfileRepository

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    internal class FakeProfiles : ProfileRepository {
        val profile = MutableStateFlow<Profile?>(null)
        override fun observeProfile(): Flow<Profile?> = profile
        override suspend fun createProfile(
            nickname: String,
            avatarId: Int,
            grade: GradeLevel,
            language: AppLanguage,
            personal: PersonalInfo,
        ) {
            profile.value = Profile(nickname, avatarId, grade, language, ThemeMode.SYSTEM, totalXp = 0, coins = 0, personal = personal)
        }
        override suspend fun updatePersonalInfo(personal: PersonalInfo) = profile.update { it?.copy(personal = personal) }
        override suspend fun addRewards(xp: Int, coins: Int) = profile.update { it?.copy(totalXp = it.totalXp + xp, coins = it.coins + coins) }
        override suspend fun updateGrade(grade: GradeLevel) = profile.update { it?.copy(grade = grade) }
        override suspend fun updateLanguage(language: AppLanguage) = profile.update { it?.copy(language = language) }
        override suspend fun updateThemeMode(mode: ThemeMode) = profile.update { it?.copy(themeMode = mode) }
        override suspend fun updateAvatar(avatarId: Int) = profile.update { it?.copy(avatarId = avatarId) }
        override suspend fun updateVoiceEnabled(enabled: Boolean) = profile.update { it?.copy(voiceEnabled = enabled) }
        override suspend fun updateReduceMotion(enabled: Boolean) = profile.update { it?.copy(reduceMotion = enabled) }
        override suspend fun updateSoundEnabled(enabled: Boolean) = profile.update { it?.copy(soundEnabled = enabled) }
        override suspend fun updateMusicEnabled(enabled: Boolean) = profile.update { it?.copy(musicEnabled = enabled) }
        override suspend fun updateHapticsEnabled(enabled: Boolean) = profile.update { it?.copy(hapticsEnabled = enabled) }
    }

    @Test
    fun onboardingThenReady() = runTest(dispatcher) {
        val profiles = FakeProfiles()
        val app = AppViewModel(profiles)
        assertEquals(AppState.NeedsOnboarding(AppLanguage.UZBEK), app.state.value)

        app.onIntent(AppIntent.OnboardingLanguageChosen(AppLanguage.RUSSIAN))
        assertEquals(AppState.NeedsOnboarding(AppLanguage.RUSSIAN), app.state.value)

        val nickname = NicknameViewModel(profiles)
        nickname.onIntent(NicknameIntent.Change("Lochin7"))
        nickname.onIntent(NicknameIntent.SelectAvatar(5))
        nickname.onIntent(NicknameIntent.Submit(AppLanguage.RUSSIAN))
        assertEquals(null, profiles.profile.value, "ismsiz profil yaratilmaydi")
        assertEquals(true, nickname.state.value.submitAttempted)
        nickname.onIntent(NicknameIntent.ChangePersonal(PersonalInfo("Ali", "Valiyev", 8)))
        val effects = mutableListOf<NicknameEffect>()
        val job = launch { nickname.effects.collect { effects += it } }
        nickname.onIntent(NicknameIntent.Submit(AppLanguage.RUSSIAN))

        val ready = assertIs<AppState.Ready>(app.state.value)
        assertEquals("Lochin7", ready.profile.nickname)
        assertEquals(AppLanguage.RUSSIAN, ready.profile.language)
        assertEquals(GradeLevel(2), ready.profile.grade, "8 yosh — 2-sinf savollari")
        assertEquals(5, ready.profile.avatarId)
        assertEquals(PersonalInfo("Ali", "Valiyev", 8), ready.profile.personal)
        assertEquals(listOf<NicknameEffect>(NicknameEffect.ProfileCreated), effects)
        job.cancel()
    }

    @Test
    fun invalidNicknameIsNotSubmitted() = runTest(dispatcher) {
        val profiles = FakeProfiles()
        val nickname = NicknameViewModel(profiles)
        nickname.onIntent(NicknameIntent.Change("Ali Valiyev"))
        nickname.onIntent(NicknameIntent.ChangePersonal(PersonalInfo(age = 7)))
        assertEquals(false, nickname.state.value.isValid)
        nickname.onIntent(NicknameIntent.Submit(AppLanguage.UZBEK))
        assertEquals(null, profiles.profile.value)
    }
}
