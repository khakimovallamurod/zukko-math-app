package uz.matharena.designsystem.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import uz.matharena.designsystem.theme.LocalReduceMotion
import uz.matharena.designsystem.theme.MathArena
import kotlin.math.roundToInt

/**
 * Asosiy tugma: toza ko'k stiker (gradientsiz), siyoh ramka va prujinali bosilish.
 */
@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val extra = MathArena.extraColors
    val container = if (extra.isDark) Color(0xFF3E68F0) else Color(0xFF2F5BEA)
    val lip = if (extra.isDark) Color(0xFF1D3B9E) else Color(0xFF1E40B8)
    StickerSurface(
        onClick = onClick,
        enabled = enabled,
        containerColor = container,
        borderColor = if (extra.isDark) Color(0xFF6B8EFF).copy(alpha = 0.55f) else Color(0xFF254ED6),
        shadowColor = lip,
        borderWidth = 1.dp,
        shadowOffset = 4.dp,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth().heightIn(min = MathArena.dimensions.buttonHeight),
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center,
        )
    }
}

/** Ikkinchi darajali tugma: yumshoq ko'k-oq karta tugma. */
@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    StickerSurface(
        onClick = onClick,
        enabled = true,
        containerColor = colors.surface,
        borderColor = stickerBorderColor(),
        shadowColor = stickerShadowColor(),
        borderWidth = 1.2.dp,
        shadowOffset = 3.dp,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth().heightIn(min = MathArena.dimensions.buttonHeight),
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = colors.primary,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Bosiladigan stiker yuza: mavjud chaqiruvchilar bilan mos.
 * Prujina kabi siqilib pastga cho'kadi, yengil tebranish beradi va "Harakatni kamaytirish"ga amal qiladi.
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
    val haptics = rememberAppHaptics()
    val extra = MathArena.extraColors
    val shiftDp = if (shadowColor != null && enabled) 3.dp else 0.dp

    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion && enabled) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.48f, stiffness = 560f),
        label = "press_scale",
    )
    val pressShift by animateDpAsState(
        targetValue = if (pressed && !reduceMotion && enabled) shiftDp else 0.dp,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 620f),
        label = "press_shift",
    )
    val stampColor = stickerShadowColor()
    val borderColor = stickerBorderColor()

    Box(
        modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.48f
            }
            .padding(end = shiftDp, bottom = shiftDp)
            .drawBehind {
                if (shiftDp > 0.dp) {
                    val shift = shiftDp.toPx()
                    val outline = shape.createOutline(size, layoutDirection, this)
                    drawContext.canvas.save()
                    drawContext.canvas.translate(shift, shift)
                    when (outline) {
                        is Outline.Rounded -> drawPath(Path().apply { addRoundRect(outline.roundRect) }, stampColor)
                        is Outline.Rectangle -> drawRect(stampColor, outline.rect.topLeft, outline.rect.size)
                        is Outline.Generic -> drawPath(outline.path, stampColor)
                    }
                    drawContext.canvas.restore()
                }
            }
            .offset {
                val px = pressShift.toPx().roundToInt()
                IntOffset(px, px)
            }
            .clip(shape)
            .background(background)
            .border(1.2.dp, borderColor, shape)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                enabled = enabled,
                role = Role.Button,
                onClick = {
                    haptics.perform(HapticKind.LIGHT)
                    onClick()
                },
            )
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
 * Javob tugmasi: stiker bosilishi, siyoh ramka va aniq belgi (to'g'ri/noto'g'ri) + ekran o'quvchi matni.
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
    val (container, content, border) = when (state) {
        AnswerState.IDLE -> Triple(colors.surface, colors.onSurface, stickerBorderColor())
        AnswerState.CORRECT -> Triple(extra.success, extra.onSuccess, extra.success)
        AnswerState.WRONG -> Triple(colors.error, colors.onError, colors.error)
        AnswerState.DIMMED -> Triple(colors.surfaceVariant, colors.onSurfaceVariant.copy(alpha = 0.65f), colors.outline.copy(alpha = 0.4f))
    }
    val strings = MathArena.strings
    val stateLabel = when (state) {
        AnswerState.CORRECT -> strings.correctMark
        AnswerState.WRONG -> strings.wrongMark
        else -> null
    }
    StickerSurface(
        onClick = onClick,
        enabled = enabled,
        containerColor = container,
        borderColor = border,
        shadowColor = when (state) {
            AnswerState.DIMMED -> Color.Transparent
            AnswerState.CORRECT -> extra.success.blend(Color.Black, 0.28f)
            AnswerState.WRONG -> colors.error.blend(Color.Black, 0.25f)
            AnswerState.IDLE -> stickerShadowColor()
        },
        borderWidth = if (state == AnswerState.IDLE || state == AnswerState.DIMMED) 1.4.dp else 1.8.dp,
        shadowOffset = if (state == AnswerState.DIMMED) 0.dp else 3.5.dp,
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        modifier = modifier
            .heightIn(min = MathArena.dimensions.answerButtonHeight)
            .semantics { if (stateLabel != null) contentDescription = "$text, $stateLabel" },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            when (state) {
                AnswerState.CORRECT -> StateIcon(NotebookIcons.Check, content)
                AnswerState.WRONG -> StateIcon(NotebookIcons.Cross, content)
                else -> Unit
            }
            Text(text, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = content)
        }
    }
}

@Composable
private fun StateIcon(icon: ImageVector, tint: Color) {
    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
    Spacer(Modifier.width(8.dp))
}
