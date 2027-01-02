package uz.matharena.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import uz.matharena.designsystem.theme.LocalReduceMotion
import uz.matharena.designsystem.theme.MathArena

/**
 * Zukko Boyqush — ilovaning yagona maskoti.
 * Holatga qarab tirik reaksiya beradi: nafas olish, o'ylashda egilish, nishonlashda sakrash.
 */
@Composable
fun ZukkoOwl(
    mood: OwlMood,
    modifier: Modifier = Modifier,
    size: Dp = 120.dp,
    reactionKey: Int = 0,
    contentDescription: String? = MathArena.strings.owlDescription,
) {
    val reduceMotion = LocalReduceMotion.current
    val hop = remember { Animatable(0f) }

    LaunchedEffect(reactionKey, mood) {
        if (reduceMotion) return@LaunchedEffect
        if (reactionKey > 0) {
            hop.snapTo(1f)
            hop.animateTo(0f, spring(dampingRatio = 0.38f, stiffness = 360f))
        }
    }

    val breathe = if (!reduceMotion) {
        val transition = rememberInfiniteTransition(label = "owl_idle")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(2200), RepeatMode.Reverse),
            label = "owl_breathe",
        )
        value
    } else {
        0f
    }

    val baseTilt = when (mood) {
        OwlMood.THINKING -> -5f + breathe * 3f
        OwlMood.HAPPY -> -1.5f + breathe * 3f
        OwlMood.ENCOURAGING -> 2f - breathe * 2f
    }

    Image(
        painter = Images.owl(mood),
        contentDescription = contentDescription,
        modifier = modifier
            .size(size)
            .graphicsLayer {
                val scale = 1f + breathe * 0.025f + hop.value * 0.1f
                scaleX = scale
                scaleY = if (hop.value > 0.3f) scale + 0.04f else scale
                translationY = -hop.value * 16.dp.toPx()
                rotationZ = baseTilt + if (mood == OwlMood.ENCOURAGING) hop.value * 6f else 0f
            },
    )
}
