package uz.matharena.app.profile

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import uz.matharena.core.mvi.MviViewModel
import uz.matharena.core.practice.PracticeRepository
import uz.matharena.core.profile.PersonalInfo
import uz.matharena.core.profile.ProfileRepository
import uz.matharena.core.time.AppClock
import uz.matharena.rewards.StreakRules

data class ProfileStats(
    val totalCorrect: Long = 0,
    val gamesFinished: Long = 0,
    val streakDays: Int = 0,
    val badges: Int = 0,
)

data class ProfileState(
    val stats: ProfileStats = ProfileStats(),
    /** Tahrirlash oynasi ochiq bo'lsa — tahrirlanayotgan ma'lumot. */
    val editing: PersonalInfo? = null,
    val editAttempted: Boolean = false,
    val saveFailed: Boolean = false,
)

sealed interface ProfileIntent {
    data class ChangeAvatar(val avatarId: Int) : ProfileIntent
    data class StartEdit(val current: PersonalInfo) : ProfileIntent
    data class ChangeEditing(val personal: PersonalInfo) : ProfileIntent
    data object SaveEdit : ProfileIntent
    data object CancelEdit : ProfileIntent
}

/** Profil oynasi: avatar, ism/yosh (faqat telefonda), statistika. Profilning o'zi ilova holatidan olinadi. */
class ProfileViewModel(
    practiceRepository: PracticeRepository,
    private val profileRepository: ProfileRepository,
    private val appClock: AppClock,
) : MviViewModel<ProfileState, ProfileIntent, Nothing>(ProfileState()) {

    init {
        practiceRepository.observeProgress()
            .onEach { p ->
                val stats = ProfileStats(
                    totalCorrect = p.totalCorrect,
                    gamesFinished = p.gamesFinished,
                    streakDays = StreakRules.current(p, appClock.tashkentEpochDay()),
                    badges = p.badges.size,
                )
                setState { copy(stats = stats) }
            }
            .catch { /* Statistika o'qilmasa nol qiymatlar ko'rsatiladi. */ }
            .launchIn(viewModelScope)
    }

    override fun onIntent(intent: ProfileIntent) {
        when (intent) {
            is ProfileIntent.ChangeAvatar -> viewModelScope.launch { profileRepository.updateAvatar(intent.avatarId) }
            is ProfileIntent.StartEdit -> setState { copy(editing = intent.current, editAttempted = false, saveFailed = false) }
            is ProfileIntent.ChangeEditing -> setState { copy(editing = intent.personal) }
            ProfileIntent.CancelEdit -> setState { copy(editing = null) }
            ProfileIntent.SaveEdit -> save()
        }
    }

    private fun save() {
        setState { copy(editAttempted = true) }
        val personal = state.value.editing ?: return
        if (!personal.isValid) return
        viewModelScope.launch {
            try {
                profileRepository.updatePersonalInfo(personal.normalized())
                profileRepository.updateGrade(personal.levelGrade())
                setState { copy(editing = null) }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                setState { copy(saveFailed = true) }
            }
        }
    }
}
