package uz.matharena.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import uz.matharena.designsystem.theme.LocalReduceMotion

private val confettiColors = listOf(
    Color(0xFF2F5BEA),
    Color(0xFFFFC53D),
    Color(0xFF17B890),
    Color(0xFFFF5A5F),
    Color(0xFF2FA4E7),
    Color(0xFF0D9488),
)

private class Piece(
    val angle: Double,
    val speed: Float,
    val spin: Float,
    val size: Float,
    val color: Color,
    val round: Boolean,
    val fromLeft: Boolean,
)

/**
 * Konfetti: ikki pastki burchakdan (paqildoq kabi) rangli qog'ozchalar otilib chiqib, sekin tushadi.
 * [trigger] o'zgarganda qayta otiladi; `null` — hech narsa. "Harakatni kamaytirish" yoqilgan bo'lsa chizilmaydi.
 * Ota konteynerni to'liq egallashi uchun `Modifier.matchParentSize()` bilan qo'yiladi; bosishlarni to'smaydi.
 */
@Composable
fun Confetti(trigger: Any?, modifier: Modifier = Modifier, pieceCount: Int = 90) {
    if (trigger == null || LocalReduceMotion.current) return
    val progress = remember(trigger) { Animatable(0f) }
    val pieces = remember(trigger) {
        val random = Random(trigger.hashCode())
        List(pieceCount) { i ->
            val fromLeft = i % 2 == 0
            // Chapdan yuqori-o'ngga, o'ngdan yuqori-chapga otiladi.
            val base = if (fromLeft) -PI / 3 else -2 * PI / 3
            Piece(
                angle = base + (random.nextDouble() - 0.5) * 0.7,
                speed = 0.9f + random.nextFloat() * 0.8f,
                spin = (random.nextFloat() - 0.5f) * 1440f,
                size = 7f + random.nextFloat() * 9f,
                color = confettiColors[random.nextInt(confettiColors.size)],
                round = random.nextInt(4) == 0,
                fromLeft = fromLeft,
            )
        }
    }
    LaunchedEffect(trigger) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(DURATION_MILLIS, easing = LinearEasing))
    }
    Canvas(modifier) {
        val t = progress.value
        if (t >= 1f) return@Canvas
        val w = size.width
        val h = size.height
        val alpha = if (t > 0.75f) (1f - t) / 0.25f else 1f
        pieces.forEach { p ->
            // Oddiy fizika: boshlang'ich tezlik + og'irlik kuchi, havo qarshiligi uchun sekinlashuv.
            val v = p.speed * h * 1.6f
            val drag = 1f - t * 0.35f
            val x = (if (p.fromLeft) 0f else w) + cos(p.angle).toFloat() * v * t * drag
            val y = h + sin(p.angle).toFloat() * v * t * drag + 0.9f * h * t * t
            if (y > h + 40f) return@forEach
            val center = Offset(x, y)
            rotate(p.spin * t, center) {
                if (p.round) {
                    drawCircle(p.color.copy(alpha = alpha), p.size / 2, center)
                } else {
                    drawRect(p.color.copy(alpha = alpha), Offset(x - p.size / 2, y - p.size / 4), Size(p.size, p.size / 2))
                }
            }
        }
    }
}

private const val DURATION_MILLIS = 2600
