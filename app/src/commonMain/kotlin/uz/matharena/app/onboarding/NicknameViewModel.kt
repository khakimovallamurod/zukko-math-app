package uz.matharena.app.onboarding

import androidx.lifecycle.viewModelScope
import kotlin.random.Random
import kotlinx.coroutines.launch
import uz.matharena.core.model.AppLanguage
import uz.matharena.core.model.GradeLevel
import uz.matharena.core.mvi.MviViewModel
import uz.matharena.core.profile.Nickname
import uz.matharena.core.profile.PersonalInfo
import uz.matharena.core.profile.ProfileRepository

data class NicknameState(
    val nickname: String,
    val avatarId: Int = NicknameViewModel.DEFAULT_AVATAR_ID,
    val personal: PersonalInfo = PersonalInfo(),
    /** Yuborishga urinilganmi (xatolarni shundan keyin ko'rsatamiz). */
    val submitAttempted: Boolean = false,
    val isSaving: Boolean = false,
    val saveFailed: Boolean = false,
) {
    val isValid: Boolean get() = Nickname.isValid(nickname)
    val canSubmit: Boolean get() = isValid && personal.isValid
}

sealed interface NicknameIntent {
    data class Change(val value: String) : NicknameIntent
    data object Regenerate : NicknameIntent
    data class SelectAvatar(val avatarId: Int) : NicknameIntent
    data class ChangePersonal(val personal: PersonalInfo) : NicknameIntent
    data class Submit(val language: AppLanguage) : NicknameIntent
}

sealed interface NicknameEffect {
    data object ProfileCreated : NicknameEffect
}

class NicknameViewModel(
    private val grade: GradeLevel,
    private val profileRepository: ProfileRepository,
    private val random: Random = Random.Default,
) : MviViewModel<NicknameState, NicknameIntent, NicknameEffect>(NicknameState(Nickname.generate(random))) {

    override fun onIntent(intent: NicknameIntent) {
        when (intent) {
            is NicknameIntent.Change -> setState { copy(nickname = intent.value.take(Nickname.MAX_LENGTH), saveFailed = false) }
            NicknameIntent.Regenerate -> setState { copy(nickname = Nickname.generate(random), saveFailed = false) }
            is NicknameIntent.SelectAvatar -> setState { copy(avatarId = intent.avatarId) }
            is NicknameIntent.ChangePersonal -> setState { copy(personal = intent.personal, saveFailed = false) }
            is NicknameIntent.Submit -> submit(intent.language)
        }
    }

    private fun submit(language: AppLanguage) {
        setState { copy(submitAttempted = true) }
        val current = state.value
        if (!current.canSubmit || current.isSaving) return
        setState { copy(isSaving = true, saveFailed = false) }
        viewModelScope.launch {
            try {
                profileRepository.createProfile(
                    current.nickname,
                    avatarId = current.avatarId,
                    grade = grade,
                    language = language,
                    personal = current.personal,
                )
                sendEffect(NicknameEffect.ProfileCreated)
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                setState { copy(isSaving = false, saveFailed = true) }
            }
        }
    }

    companion object {
        const val DEFAULT_AVATAR_ID = 0
    }
}
