package uz.matharena.designsystem.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import uz.matharena.designsystem.theme.LocalReduceMotion
import uz.matharena.designsystem.theme.MathArena

/** Rangli daftar nuqtalari bilan yuklanish ko'rinishi ("Harakatni kamaytirish"ni hurmat qiladi). */
@Composable
fun LoadingView(modifier: Modifier = Modifier) {
    val reduceMotion = LocalReduceMotion.current
    val extra = MathArena.extraColors
    val dotColors = listOf(MaterialTheme.colorScheme.primary, extra.accent, extra.success)
    val transition = if (!reduceMotion) rememberInfiniteTransition(label = "notebook_loading") else null

    Column(
        modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            dotColors.forEachIndexed { index, color ->
                val bounce = if (transition != null) {
                    val value by transition.animateFloat(
                        initialValue = 0f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 520, delayMillis = index * 140),
                            repeatMode = RepeatMode.Reverse,
                        ),
                        label = "dot_$index",
                    )
                    value
                } else {
                    0f
                }
                Box(
                    Modifier
                        .graphicsLayer {
                            translationY = -bounce * 10.dp.toPx()
                            val s = 1f + bounce * 0.14f
                            scaleX = s
                            scaleY = s
                        }
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(1.5.dp, extra.ink, CircleShape),
                )
            }
        }
        Text(
            MathArena.strings.loading,
            Modifier.padding(top = 18.dp),
            style = MaterialTheme.typography.bodyLarge,
            color = extra.muted,
        )
    }
}

@Composable
fun ErrorView(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    MascotMessage(
        mood = OwlMood.THINKING,
        title = MathArena.strings.errorTitle,
        body = MathArena.strings.errorBody,
        modifier = modifier,
    ) {
        PrimaryButton(MathArena.strings.retry, onRetry)
    }
}

@Composable
fun EmptyView(message: String, modifier: Modifier = Modifier) {
    MascotMessage(mood = OwlMood.HAPPY, title = message, body = null, modifier = modifier)
}

@Composable
fun MascotMessage(
    mood: OwlMood,
    title: String,
    body: String?,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier.fillMaxSize().padding(MathArena.dimensions.screenPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ZukkoOwl(mood = mood, size = 152.dp, contentDescription = MathArena.strings.owlDescription)
        Text(title, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        if (body != null) {
            Text(
                body,
                style = MaterialTheme.typography.bodyLarge,
                color = MathArena.extraColors.muted,
                textAlign = TextAlign.Center,
            )
        }
        action?.invoke()
    }
}
