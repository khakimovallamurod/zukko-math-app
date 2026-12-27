package uz.matharena.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * To'g'ri javobda yulduzlar sachrashi. [trigger] har o'zgarganda animatsiya qayta boshlanadi
 * (0 — animatsiya yo'q).
 */
@Composable
fun StarBurst(trigger: Int, modifier: Modifier = Modifier, starCount: Int = 8, distance: Float = 140f) {
    if (uz.matharena.designsystem.theme.LocalReduceMotion.current) return
    val progress = remember { Animatable(1f) }
    LaunchedEffect(trigger) {
        if (trigger == 0) return@LaunchedEffect
        progress.snapTo(0f)
        progress.animateTo(1f, tween(durationMillis = 650, easing = FastOutSlowInEasing))
    }
    val star = Images.star
    Box(modifier, contentAlignment = Alignment.Center) {
        if (progress.value < 1f) {
            repeat(starCount) { index ->
                val angle = 2 * PI * index / starCount
                Image(
                    star,
                    contentDescription = null,
                    modifier = Modifier
                        .size(28.dp)
                        .graphicsLayer {
                            val t = progress.value
                            translationX = (cos(angle) * distance * t).toFloat()
                            translationY = (sin(angle) * distance * t).toFloat()
                            alpha = 1f - t
                            scaleX = 0.6f + t * 0.6f
                            scaleY = scaleX
                            rotationZ = 180f * t
                        },
                )
            }
        }
    }
}
