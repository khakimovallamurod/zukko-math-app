package uz.matharena.designsystem.components

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import kotlinx.coroutines.flow.MutableStateFlow
import uz.matharena.core.model.AppLanguage
import uz.matharena.core.speech.Speaker
import uz.matharena.designsystem.theme.MathArena

/** Ovozli o'qish sozlamasi: [autoRead] — savollar o'zi o'qiladimi (1–4-sinf va sozlama yoqilgan). */
data class SpeechSettings(val speaker: Speaker?, val language: AppLanguage, val autoRead: Boolean)

val LocalSpeech = staticCompositionLocalOf { SpeechSettings(speaker = null, language = AppLanguage.UZBEK, autoRead = false) }

private val noLanguages = MutableStateFlow(emptySet<AppLanguage>())

@Composable
fun rememberSpeechAvailable(): Boolean {
    val speech = LocalSpeech.current
    val available by (speech.speaker?.availableLanguages ?: noLanguages).collectAsState()
    return speech.language in available
}

/** [text] o'zgarganda (yangi savol) avtomatik o'qiydi, agar sozlama yoqilgan va ovoz bor bo'lsa. */
@Composable
fun AutoRead(text: String, enabled: Boolean = true) {
    val speech = LocalSpeech.current
    val available = rememberSpeechAvailable()
    LaunchedEffect(text, available, enabled) {
        if (enabled && speech.autoRead && available) speech.speaker?.speak(text, speech.language)
    }
    DisposableEffect(Unit) { onDispose { speech.speaker?.stop() } }
}

/** Savolni qayta o'qish tugmasi. Ovoz bo'lmasa ko'rsatilmaydi. */
@Composable
fun SpeakButton(text: String, modifier: Modifier = Modifier) {
    val speech = LocalSpeech.current
    if (!rememberSpeechAvailable()) return
    IconButton(onClick = { speech.speaker?.speak(text, speech.language) }, modifier = modifier.size(56.dp)) {
        Icon(Images.speaker, contentDescription = MathArena.strings.readAloud, modifier = Modifier.size(28.dp))
    }
}
