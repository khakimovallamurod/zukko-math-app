package uz.matharena.core.speech

import kotlinx.coroutines.flow.StateFlow
import uz.matharena.core.model.AppLanguage

/** Matnni ovoz chiqarib o'qish (Android'da TextToSpeech). */
interface Speaker {
    /** Qurilmada ovozi bor tillar. Dvigatel ishga tushguncha bo'sh. */
    val availableLanguages: StateFlow<Set<AppLanguage>>

    fun speak(text: String, language: AppLanguage)

    fun stop()
}
