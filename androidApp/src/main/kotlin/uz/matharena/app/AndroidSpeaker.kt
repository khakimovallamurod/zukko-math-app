package uz.matharena.app

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import uz.matharena.core.model.AppLanguage
import uz.matharena.core.speech.Speaker

/** Qurilmadagi TextToSpeech. O'zbek ovozi ko'p qurilmalarda yo'q — u holda til ro'yxatda bo'lmaydi. */
class AndroidSpeaker(context: Context) : Speaker {
    private val available = MutableStateFlow(emptySet<AppLanguage>())
    override val availableLanguages: StateFlow<Set<AppLanguage>> = available.asStateFlow()

    private lateinit var tts: TextToSpeech

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                available.value = AppLanguage.entries.filter { isSupported(it) }.toSet()
            }
        }
    }

    private fun localeOf(language: AppLanguage): Locale = Locale.forLanguageTag(language.code)

    private fun isSupported(language: AppLanguage): Boolean =
        tts.isLanguageAvailable(localeOf(language)) >= TextToSpeech.LANG_AVAILABLE

    override fun speak(text: String, language: AppLanguage) {
        if (language !in available.value) return
        tts.language = localeOf(language)
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, UTTERANCE_ID)
    }

    override fun stop() {
        if (available.value.isNotEmpty()) tts.stop()
    }

    private companion object {
        const val UTTERANCE_ID = "matharena-question"
    }
}
