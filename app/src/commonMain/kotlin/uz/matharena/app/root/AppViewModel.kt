package uz.matharena.app.root

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import uz.matharena.core.model.AppLanguage
import uz.matharena.core.mvi.MviViewModel
import uz.matharena.core.profile.Profile
import uz.matharena.core.profile.ProfileRepository

sealed interface AppState {
    data object Loading : AppState
    data object LoadFailed : AppState
    /** Profil yo'q: onboarding. [language] — onboardingda tanlangan til. */
    data class NeedsOnboarding(val language: AppLanguage) : AppState
    data class Ready(val profile: Profile) : AppState
}

sealed interface AppIntent {
    data class OnboardingLanguageChosen(val language: AppLanguage) : AppIntent
    data object Retry : AppIntent
}

/** Ilova darajasidagi holat: profil bormi, qaysi til va mavzu. */
class AppViewModel(private val profileRepository: ProfileRepository) :
    MviViewModel<AppState, AppIntent, Nothing>(AppState.Loading) {

    private var onboardingLanguage = AppLanguage.UZBEK

    init {
        observe()
    }

    override fun onIntent(intent: AppIntent) {
        when (intent) {
            is AppIntent.OnboardingLanguageChosen -> {
                onboardingLanguage = intent.language
                setState { if (this is AppState.NeedsOnboarding) AppState.NeedsOnboarding(intent.language) else this }
            }
            AppIntent.Retry -> {
                setState { AppState.Loading }
                observe()
            }
        }
    }

    private fun observe() {
        profileRepository.observeProfile()
            .onEach { profile ->
                setState { if (profile == null) AppState.NeedsOnboarding(onboardingLanguage) else AppState.Ready(profile) }
            }
            .catch { setState { AppState.LoadFailed } }
            .launchIn(viewModelScope)
    }
}
