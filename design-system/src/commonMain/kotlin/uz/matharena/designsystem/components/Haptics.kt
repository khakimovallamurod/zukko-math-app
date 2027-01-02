package uz.matharena.designsystem.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

enum class HapticKind { LIGHT, CONFIRM, WRONG, SNAP }

/** Tebranish sozlamasi. O'chirilganda hech qanday tebranish bo'lmaydi. */
data class HapticsSettings(val enabled: Boolean = true)

val LocalHaptics = staticCompositionLocalOf { HapticsSettings(enabled = true) }

class AppHaptics(private val feedback: HapticFeedback, private val enabled: Boolean) {
    fun perform(kind: HapticKind) {
        if (!enabled) return
        val type = when (kind) {
            HapticKind.LIGHT, HapticKind.SNAP -> HapticFeedbackType.TextHandleMove
            HapticKind.CONFIRM -> HapticFeedbackType.LongPress
            HapticKind.WRONG -> HapticFeedbackType.TextHandleMove
        }
        feedback.performHapticFeedback(type)
    }
}

@Composable
fun rememberAppHaptics(): AppHaptics {
    val feedback = LocalHapticFeedback.current
    val settings = LocalHaptics.current
    return remember(feedback, settings.enabled) { AppHaptics(feedback, settings.enabled) }
}
