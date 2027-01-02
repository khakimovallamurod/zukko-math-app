package uz.matharena.designsystem.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import uz.matharena.core.audio.SoundEffect
import uz.matharena.core.audio.SoundPlayer

/** Ketma-ket to'g'ri javoblar (combo) ohangini sekin ko'taradi: 1.0 → 1.38. */
fun comboPitch(streak: Int): Float =
    (1f + (streak - 1).coerceAtLeast(0) * 0.045f).coerceAtMost(1.38f)

/** Ovoz sozlamalari: [effects] — qisqa ovozlar, [music] — o'yin paytidagi fon musiqasi. */
data class SoundSettings(val player: SoundPlayer?, val effects: Boolean, val music: Boolean) {
    fun play(effect: SoundEffect, pitch: Float = 1f) {
        if (effects) player?.play(effect, pitch)
    }
}

val LocalSound = staticCompositionLocalOf { SoundSettings(player = null, effects = false, music = false) }

/**
 * O'yin yoki test ekrani ochiq turganda sokin musiqa chaladi. Ekran yopilganda, ilova fonga o'tganda
 * yoki sozlamada o'chirilganda to'xtaydi.
 */
@Composable
fun GameMusic() {
    val sound = LocalSound.current
    val player = sound.player ?: return
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(player, sound.music, lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> if (sound.music) player.startMusic()
                Lifecycle.Event.ON_STOP -> player.stopMusic()
                else -> Unit
            }
        }
        if (sound.music && lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) player.startMusic()
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            player.stopMusic()
        }
    }
}

/** [key] o'zgarganda [effect] ni bir marta chaladi; `key == null` — hech narsa. */
@Composable
fun PlaySoundOnce(key: Any?, effect: SoundEffect, pitch: Float = 1f) {
    val sound = LocalSound.current
    LaunchedEffect(key) {
        if (key != null) sound.play(effect, pitch)
    }
}
