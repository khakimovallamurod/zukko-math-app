package uz.matharena.designsystem.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import uz.matharena.designsystem.theme.LocalReduceMotion
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import uz.matharena.designsystem.theme.MathArena

/**
 * Asosiy tugma: gradient fon, yumshoq soya, bosilganda biroz kichrayadi ("Harakatni kamaytirish"da kichraymaydi).
 */
@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val colors = MaterialTheme.colorScheme
    PressableSurface(
        onClick = onClick,
        enabled = enabled,
        background = Brush.horizontalGradient(listOf(colors.primary, colors.primary.blend(Color.White, 0.18f))),
        shadowColor = colors.primary,
        modifier = modifier.fillMaxWidth().heightIn(min = MathArena.dimensions.buttonHeight),
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = colors.onPrimary,
            textAlign = TextAlign.Center,
        )
    }
}

/** Ikkinchi darajali tugma: och fon (tonal), ramkasiz. */
@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    PressableSurface(
        onClick = onClick,
        enabled = true,
        background = SolidColor(colors.primaryContainer),
        shadowColor = null,
        modifier = modifier.fillMaxWidth().heightIn(min = MathArena.dimensions.buttonHeight),
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = colors.onPrimaryContainer,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Bosiladigan yuza: tugma va kartalar uchun umumiy. [shadowColor] `null` bo'lsa soyasiz.
 * Bosilganda 0,96 gacha kichrayadi; "Harakatni kamaytirish" yoqilgan bo'lsa o'lcham o'zgarmaydi.
 */
@Composable
fun PressableSurface(
    onClick: () -> Unit,
    background: Brush,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shadowColor: Color? = null,
    shape: Shape = MaterialTheme.shapes.medium,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val reduceMotion = LocalReduceMotion.current
    val scale by animateFloatAsState(if (pressed && !reduceMotion) 0.96f else 1f, label = "press")
    Box(
        modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.45f
            }
            .then(
                if (shadowColor != null && enabled) {
                    Modifier.shadow(8.dp, shape, ambientColor = shadowColor, spotColor = shadowColor)
                } else {
                    Modifier
                },
            )
            .clip(shape)
            .background(background)
            .clickable(interactionSource = interaction, indication = LocalIndication.current, enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(contentPadding),
        contentAlignment = contentAlignment,
    ) {
        content()
    }
}

/** Ikki rangni aralashtiradi: [fraction] 0 — o'zi, 1 — [other]. */
fun Color.blend(other: Color, fraction: Float): Color = Color(
    red = red + (other.red - red) * fraction,
    green = green + (other.green - green) * fraction,
    blue = blue + (other.blue - blue) * fraction,
    alpha = alpha,
)

enum class AnswerState { IDLE, CORRECT, WRONG, DIMMED }

/**
 * Javob tugmasi. Holat faqat rang bilan emas, belgi (✓/✕) va ekran o'quvchi uchun matn bilan ham ko'rsatiladi.
 */
@Composable
fun AnswerButton(
    text: String,
    state: AnswerState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val extra = MathArena.extraColors
    val colors = MaterialTheme.colorScheme
    val (container, content) = when (state) {
        AnswerState.IDLE -> colors.surface to colors.onSurface
        AnswerState.CORRECT -> extra.success to extra.onSuccess
        AnswerState.WRONG -> colors.error to colors.onError
        AnswerState.DIMMED -> colors.surfaceVariant to colors.onSurfaceVariant.copy(alpha = 0.6f)
    }
    val strings = MathArena.strings
    val stateLabel = when (state) {
        AnswerState.CORRECT -> strings.correctMark
        AnswerState.WRONG -> strings.wrongMark
        else -> null
    }
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = container,
            disabledContentColor = content,
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
        modifier = modifier
            .heightIn(min = MathArena.dimensions.answerButtonHeight)
            .semantics { if (stateLabel != null) contentDescription = "$text, $stateLabel" },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            when (state) {
                AnswerState.CORRECT -> StateIcon(Images.check, content)
                AnswerState.WRONG -> StateIcon(Images.close, content)
                else -> Unit
            }
            Text(text, style = MaterialTheme.typography.headlineMedium)
        }
    }
}

@Composable
private fun StateIcon(painter: androidx.compose.ui.graphics.painter.Painter, tint: Color) {
    Icon(painter, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
    Spacer(Modifier.width(8.dp))
}
