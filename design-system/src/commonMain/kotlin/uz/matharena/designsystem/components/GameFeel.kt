package uz.matharena.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import uz.matharena.designsystem.theme.BrandColors
import uz.matharena.designsystem.theme.LocalReduceMotion
import uz.matharena.designsystem.theme.MathArena
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** Combo darajasiga qarab energiya rangi (oddiy → iliq sariq → yorqin korall). */
@Composable
fun comboEnergyColor(streak: Int): Color = when {
    streak >= 7 -> BrandColors.Coral
    streak >= 4 -> BrandColors.Yellow
    streak >= 2 -> BrandColors.Mint
    else -> MaterialTheme.colorScheme.primary
}

/**
 * Xato javobda yumshoq gorizontal silkinish (hech qachon qo'rqitmaydi).
 * [trigger] oshganda (0 dan katta) silkinadi; `reduceMotion` yoqilgan bo'lsa harakatsiz.
 */
fun Modifier.gentleShake(trigger: Int, amplitude: Dp = 8.dp): Modifier = composed {
    val reduceMotion = LocalReduceMotion.current
    val offset = remember { Animatable(0f) }
    LaunchedEffect(trigger) {
        if (trigger <= 0 || reduceMotion) return@LaunchedEffect
        offset.snapTo(0f)
        offset.animateTo(
            targetValue = 0f,
            animationSpec = androidx.compose.animation.core.keyframes {
                durationMillis = 360
                1f at 45
                -0.85f at 110
                0.55f at 175
                -0.3f at 240
                0.1f at 300
                0f at 360
            },
        )
    }
    graphicsLayer {
        translationX = offset.value * amplitude.toPx()
    }
}

private data class BurstParticle(
    val angle: Float,
    val distance: Float,
    val size: Float,
    val spin: Float,
    val colorIndex: Int,
    val isStar: Boolean,
)

/**
 * To'g'ri javobda qisqa, yengil zarra portlashi (daftar yulduzchalari va nuqtalari).
 * [pieceCount] kam (20 ta) — arzon telefonlarda ham 60 fps.
 */
@Composable
fun ParticleBurst(
    trigger: Int,
    modifier: Modifier = Modifier,
    colors: List<Color> = listOf(BrandColors.Yellow, BrandColors.Mint, BrandColors.Blue, BrandColors.Coral),
    pieceCount: Int = 20,
    maxRadius: Dp = 110.dp,
) {
    val reduceMotion = LocalReduceMotion.current
    if (trigger <= 0 || reduceMotion) return
    val progress = remember(trigger) { Animatable(0f) }
    val particles = remember(trigger) {
        val rng = Random(trigger * 31 + pieceCount)
        List(pieceCount) { i ->
            val baseAngle = (2f * PI.toFloat() * i) / pieceCount
            BurstParticle(
                angle = baseAngle + (rng.nextFloat() - 0.5f) * 0.45f,
                distance = 0.55f + rng.nextFloat() * 0.45f,
                size = 6f + rng.nextFloat() * 7f,
                spin = (rng.nextFloat() - 0.5f) * 280f,
                colorIndex = i % colors.size,
                isStar = i % 2 == 0,
            )
        }
    }
    LaunchedEffect(trigger) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(600, easing = FastOutSlowInEasing))
    }
    Canvas(modifier) {
        val t = progress.value
        if (t >= 1f) return@Canvas
        val center = Offset(size.width / 2f, size.height / 2f)
        val radiusPx = maxRadius.toPx()
        val alpha = (1f - t * t).coerceIn(0f, 1f)
        particles.forEach { p ->
            val dist = radiusPx * p.distance * t
            val x = center.x + cos(p.angle) * dist
            val y = center.y + sin(p.angle) * dist + (t * t * 26f)
            val color = colors[p.colorIndex].copy(alpha = alpha)
            val s = p.size * (1f - 0.35f * t)
            if (p.isStar) {
                rotate(p.spin * t, Offset(x, y)) {
                    val path = Path().apply {
                        for (k in 0..7) {
                            val r = if (k % 2 == 0) s else s * 0.42f
                            val a = (k * PI / 4).toFloat()
                            val px = x + cos(a) * r
                            val py = y + sin(a) * r
                            if (k == 0) moveTo(px, py) else lineTo(px, py)
                        }
                        close()
                    }
                    drawPath(path, color)
                }
            } else {
                drawCircle(color, radius = s * 0.65f, center = Offset(x, y))
            }
        }
    }
}

/**
 * To'g'ri javobda "+10 XP" stikerining yuqoriga uchib ketishi.
 */
@Composable
fun FlyingXpBadge(
    trigger: Int,
    text: String,
    modifier: Modifier = Modifier,
    accentColor: Color = BrandColors.Yellow,
) {
    val reduceMotion = LocalReduceMotion.current
    if (trigger <= 0 || reduceMotion) return
    val progress = remember(trigger) { Animatable(0f) }
    val pop = remember(trigger) { Animatable(0.6f) }
    LaunchedEffect(trigger) {
        pop.snapTo(0.6f)
        progress.snapTo(0f)
        pop.animateTo(1.1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 420f))
        progress.animateTo(1f, tween(850, easing = LinearEasing))
    }
    val t = progress.value
    if (t >= 1f) return
    Box(
        modifier = modifier.graphicsLayer {
            translationY = -t * 110.dp.toPx()
            scaleX = pop.value * (1f - t * 0.2f)
            scaleY = scaleX
            alpha = if (t < 0.65f) 1f else (1f - (t - 0.65f) / 0.35f).coerceIn(0f, 1f)
        },
    ) {
        Box(
            Modifier
                .background(accentColor, CircleShape)
                .border(1.5.dp, MathArena.extraColors.ink, CircleShape)
                .padding(horizontal = 12.dp, vertical = 5.dp),
        ) {
            Text(
                text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Black,
                color = BrandColors.Ink,
            )
        }
    }
}
