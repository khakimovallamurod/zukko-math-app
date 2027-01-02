package uz.matharena.app.settings

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import uz.matharena.core.model.AppLanguage
import uz.matharena.core.model.ThemeMode
import uz.matharena.core.mvi.MviViewModel
import uz.matharena.core.profile.ProfileRepository

sealed interface SettingsIntent {
    data class ChangeLanguage(val language: AppLanguage) : SettingsIntent
    data class ChangeTheme(val mode: ThemeMode) : SettingsIntent
    data class ChangeVoice(val enabled: Boolean) : SettingsIntent
    data class ChangeReduceMotion(val enabled: Boolean) : SettingsIntent
    data class ChangeSound(val enabled: Boolean) : SettingsIntent
    data class ChangeMusic(val enabled: Boolean) : SettingsIntent
    data class ChangeHaptics(val enabled: Boolean) : SettingsIntent
}

/** Sozlamalar profilda saqlanadi; ekran profilni ilova holatidan oladi, shuning uchun bu yerda holat yo'q. */
class SettingsViewModel(private val profileRepository: ProfileRepository) :
    MviViewModel<Unit, SettingsIntent, Nothing>(Unit) {

    override fun onIntent(intent: SettingsIntent) {
        viewModelScope.launch {
            when (intent) {
                is SettingsIntent.ChangeLanguage -> profileRepository.updateLanguage(intent.language)
                is SettingsIntent.ChangeTheme -> profileRepository.updateThemeMode(intent.mode)
                is SettingsIntent.ChangeVoice -> profileRepository.updateVoiceEnabled(intent.enabled)
                is SettingsIntent.ChangeReduceMotion -> profileRepository.updateReduceMotion(intent.enabled)
                is SettingsIntent.ChangeSound -> profileRepository.updateSoundEnabled(intent.enabled)
                is SettingsIntent.ChangeMusic -> profileRepository.updateMusicEnabled(intent.enabled)
                is SettingsIntent.ChangeHaptics -> profileRepository.updateHapticsEnabled(intent.enabled)
            }
        }
    }
}
