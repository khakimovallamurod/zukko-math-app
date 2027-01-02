package uz.matharena.designsystem.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import uz.matharena.designsystem.theme.LocalReduceMotion
import uz.matharena.designsystem.theme.MathArena
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/** Qorong'i va yorug' mavzuda stiker soyasi (keskin qora ramka o'rniga yumshoq chuqur soya). */
@Composable
fun stickerShadowColor(): Color =
    if (MathArena.extraColors.isDark) Color(0xFF040711).copy(alpha = 0.62f)
    else Color(0xFF263E7A).copy(alpha = 0.14f)

/** Qorong'i va yorug' mavzuda yumshoq stiker ramkasi. */
@Composable
fun stickerBorderColor(): Color =
    if (MathArena.extraColors.isDark) Color(0xFF314570)
    else Color(0xFFD0DCF5)

/**
 * Jonli daftar qog'ozi foni: katak chiziqlari va bolalar uchun qiziqarli,
 * sekin suzib/aylanib/porlab turadigan rangli matematik shakllar (`+`, `−`, `×`, `÷`, `=`, uchburchak,
 * yulduz, kvadrat, nuqta va to'lqin chiziqlar).
 * [LocalReduceMotion] yoqilgan bo'lsa animatsiya to'xtaydi; bitta yengil Canvas'da 60 fps ishlaydi.
 */
@Composable
fun GridPaperBackground(
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.background,
    gridColor: Color = MathArena.extraColors.gridLine,
    marginRuleColor: Color? = null,
    cellSize: Dp = 24.dp,
    animated: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val reduceMotion = LocalReduceMotion.current
    val extra = MathArena.extraColors
    val runAnimation = animated && !reduceMotion
    val phase = if (runAnimation) {
        val transition = rememberInfiniteTransition(label = "notebook_ambient")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = (PI * 2.0).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 15_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "doodle_phase",
        )
        value
    } else {
        0f
    }

    val doodles = remember { ambientNotebookDoodles() }
    val scratchPath = remember { Path() }
    val effectiveGrid = if (extra.isDark) Color(0xFF6B8EFF).copy(alpha = 0.10f) else Color(0xFF2F5BEA).copy(alpha = 0.085f)
    val accentPalette = if (extra.isDark) {
        listOf(
            Color(0xFF6B8EFF), // Cobalt Blue
            Color(0xFFFFD15C), // Warm Yellow
            Color(0xFF32D4AB), // Mint
            Color(0xFFFF7478), // Coral
            Color(0xFF56C2F5), // Sky
        )
    } else {
        listOf(
            Color(0xFF2F5BEA), // Cobalt Blue
            Color(0xFFE5A000), // Warm Yellow
            Color(0xFF17B890), // Mint
            Color(0xFFFF5A5F), // Coral
            Color(0xFF2FA4E7), // Sky
        )
    }
    val baseAlpha = if (extra.isDark) 0.36f else 0.28f

    Box(
        modifier
            .background(backgroundColor)
            .drawWithCache {
                val step = cellSize.toPx().coerceAtLeast(16f)
                val marginX = 28.dp.toPx()
                val drawGrid = if (gridColor == extra.gridLine) effectiveGrid else gridColor
                onDrawBehind {
                    var x = step
                    while (x < size.width) {
                        drawLine(drawGrid, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                        x += step
                    }
                    var y = step
                    while (y < size.height) {
                        drawLine(drawGrid, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                        y += step
                    }
                    if (marginRuleColor != null && size.width > marginX * 2) {
                        drawLine(marginRuleColor, Offset(marginX, 0f), Offset(marginX, size.height), strokeWidth = 1.6f)
                    }
                }
            },
    ) {
        if (animated) {
            Canvas(Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                if (w <= 0f || h <= 0f) return@Canvas
                val stroke = 2.6.dp.toPx()
                doodles.forEach { d ->
                    val angle = phase * d.freq + d.offset
                    val pulse = 0.88f + 0.16f * sin(angle * 2f)
                    val cx = d.nx * w + cos(angle) * d.driftX.dp.toPx()
                    val cy = d.ny * h + sin(angle) * d.driftY.dp.toPx()
                    val r = d.radius.dp.toPx() * pulse
                    val alphaFactor = 0.78f + 0.22f * sin(angle + d.offset)
                    val color = accentPalette[d.colorIndex].copy(alpha = (baseAlpha * d.alphaWeight * alphaFactor).coerceIn(0f, 0.55f))
                    val rot = d.baseRotation + sin(angle) * d.wobbleDeg
                    withTransform({
                        translate(left = cx, top = cy)
                        rotate(degrees = rot, pivot = Offset.Zero)
                    }) {
                        when (d.kind) {
                            DoodleKind.PLUS -> {
                                drawLine(color, Offset(-r, 0f), Offset(r, 0f), strokeWidth = stroke, cap = StrokeCap.Round)
                                drawLine(color, Offset(0f, -r), Offset(0f, r), strokeWidth = stroke, cap = StrokeCap.Round)
                            }
                            DoodleKind.MINUS -> {
                                drawLine(color, Offset(-r, 0f), Offset(r, 0f), strokeWidth = stroke * 1.1f, cap = StrokeCap.Round)
                            }
                            DoodleKind.MULTIPLY -> {
                                val k = r * 0.78f
                                drawLine(color, Offset(-k, -k), Offset(k, k), strokeWidth = stroke, cap = StrokeCap.Round)
                                drawLine(color, Offset(k, -k), Offset(-k, k), strokeWidth = stroke, cap = StrokeCap.Round)
                            }
                            DoodleKind.DIVIDE -> {
                                drawLine(color, Offset(-r, 0f), Offset(r, 0f), strokeWidth = stroke, cap = StrokeCap.Round)
                                drawCircle(color, radius = stroke * 0.9f, center = Offset(0f, -r * 0.62f))
                                drawCircle(color, radius = stroke * 0.9f, center = Offset(0f, r * 0.62f))
                            }
                            DoodleKind.EQUALS -> {
                                val dy = r * 0.36f
                                drawLine(color, Offset(-r * 0.92f, -dy), Offset(r * 0.92f, -dy), strokeWidth = stroke, cap = StrokeCap.Round)
                                drawLine(color, Offset(-r * 0.92f, dy), Offset(r * 0.92f, dy), strokeWidth = stroke, cap = StrokeCap.Round)
                            }
                            DoodleKind.CIRCLE -> {
                                drawCircle(color, radius = r * 0.85f, center = Offset.Zero, style = Stroke(width = stroke))
                            }
                            DoodleKind.DOT -> {
                                drawCircle(color, radius = r * 0.52f, center = Offset.Zero)
                            }
                            DoodleKind.ROUND_SQUARE -> {
                                val side = r * 1.45f
                                drawRoundRect(
                                    color = color,
                                    topLeft = Offset(-side / 2f, -side / 2f),
                                    size = Size(side, side),
                                    cornerRadius = CornerRadius(r * 0.36f, r * 0.36f),
                                    style = Stroke(width = stroke),
                                )
                            }
                            DoodleKind.TRIANGLE -> {
                                scratchPath.reset()
                                scratchPath.moveTo(0f, -r)
                                scratchPath.lineTo(r * 0.94f, r * 0.78f)
                                scratchPath.lineTo(-r * 0.94f, r * 0.78f)
                                scratchPath.close()
                                drawPath(scratchPath, color, style = Stroke(width = stroke, join = StrokeJoin.Round))
                            }
                            DoodleKind.SPARK -> {
                                scratchPath.reset()
                                val inner = r * 0.30f
                                scratchPath.moveTo(0f, -r)
                                scratchPath.lineTo(inner, -inner)
                                scratchPath.lineTo(r, 0f)
                                scratchPath.lineTo(inner, inner)
                                scratchPath.lineTo(0f, r)
                                scratchPath.lineTo(-inner, inner)
                                scratchPath.lineTo(-r, 0f)
                                scratchPath.lineTo(-inner, -inner)
                                scratchPath.close()
                                drawPath(scratchPath, color)
                            }
                            DoodleKind.WAVE -> {
                                scratchPath.reset()
                                scratchPath.moveTo(-r, 0f)
                                scratchPath.quadraticTo(-r * 0.5f, -r * 0.7f, 0f, 0f)
                                scratchPath.quadraticTo(r * 0.5f, r * 0.7f, r, 0f)
                                drawPath(scratchPath, color, style = Stroke(width = stroke, cap = StrokeCap.Round))
                            }
                        }
                    }
                }
            }
        }
        content()
    }
}

private enum class DoodleKind {
    PLUS, MINUS, MULTIPLY, DIVIDE, EQUALS, CIRCLE, DOT, ROUND_SQUARE, TRIANGLE, SPARK, WAVE
}

private class AmbientDoodle(
    val nx: Float,
    val ny: Float,
    val radius: Float,
    val kind: DoodleKind,
    val colorIndex: Int,
    val freq: Int,
    val offset: Float,
    val driftX: Float,
    val driftY: Float,
    val baseRotation: Float,
    val wobbleDeg: Float,
    val alphaWeight: Float = 1f,
)

private fun ambientNotebookDoodles(): List<AmbientDoodle> = listOf(
    // Yuqori qism va chekkalar
    AmbientDoodle(0.06f, 0.05f, 13f, DoodleKind.PLUS, 0, 1, 0.2f, 10f, 14f, 14f, 20f, 1.1f),
    AmbientDoodle(0.28f, 0.04f, 10f, DoodleKind.DOT, 1, 2, 1.7f, 8f, 12f, 0f, 0f, 1.0f),
    AmbientDoodle(0.64f, 0.05f, 11f, DoodleKind.SPARK, 1, 1, 0.9f, 11f, 10f, 0f, 26f, 1.2f),
    AmbientDoodle(0.92f, 0.07f, 14f, DoodleKind.TRIANGLE, 3, 1, 2.1f, 12f, 14f, 18f, 22f, 1.0f),
    // Yuqori-o'rta
    AmbientDoodle(0.04f, 0.20f, 13f, DoodleKind.CIRCLE, 2, 2, 1.1f, 9f, 13f, 0f, 0f, 1.0f),
    AmbientDoodle(0.95f, 0.21f, 12f, DoodleKind.MULTIPLY, 4, 1, 3.0f, 10f, 15f, 12f, 24f, 1.1f),
    AmbientDoodle(0.46f, 0.16f, 13f, DoodleKind.WAVE, 2, 1, 0.5f, 14f, 10f, -12f, 14f, 0.95f),
    // O'rta (kartalar orasida va chekkalarida ko'rinadi)
    AmbientDoodle(0.06f, 0.36f, 14f, DoodleKind.DIVIDE, 1, 1, 2.4f, 11f, 14f, -14f, 18f, 1.1f),
    AmbientDoodle(0.94f, 0.38f, 12f, DoodleKind.ROUND_SQUARE, 0, 2, 1.5f, 10f, 12f, 20f, 20f, 1.0f),
    AmbientDoodle(0.20f, 0.44f, 12f, DoodleKind.SPARK, 3, 2, 3.7f, 12f, 12f, 10f, 28f, 1.15f),
    AmbientDoodle(0.80f, 0.47f, 14f, DoodleKind.EQUALS, 4, 1, 4.1f, 10f, 14f, -10f, 16f, 1.0f),
    AmbientDoodle(0.05f, 0.54f, 10f, DoodleKind.DOT, 3, 1, 2.9f, 8f, 14f, 0f, 0f, 1.0f),
    AmbientDoodle(0.95f, 0.56f, 13f, DoodleKind.PLUS, 2, 2, 0.4f, 10f, 12f, 15f, 22f, 1.1f),
    // Pastki-o'rta
    AmbientDoodle(0.50f, 0.62f, 12f, DoodleKind.CIRCLE, 1, 1, 5.1f, 14f, 10f, 0f, 0f, 1.0f),
    AmbientDoodle(0.07f, 0.70f, 13f, DoodleKind.MULTIPLY, 0, 1, 1.9f, 11f, 15f, -18f, 24f, 1.1f),
    AmbientDoodle(0.93f, 0.72f, 13f, DoodleKind.SPARK, 1, 2, 3.2f, 12f, 11f, 0f, 30f, 1.2f),
    AmbientDoodle(0.32f, 0.77f, 13f, DoodleKind.WAVE, 3, 1, 2.2f, 12f, 10f, 14f, 16f, 0.95f),
    AmbientDoodle(0.74f, 0.80f, 13f, DoodleKind.TRIANGLE, 2, 2, 4.4f, 11f, 12f, -20f, 20f, 1.05f),
    // Pastki qism
    AmbientDoodle(0.08f, 0.87f, 14f, DoodleKind.MINUS, 1, 1, 5.3f, 12f, 10f, 16f, 16f, 1.1f),
    AmbientDoodle(0.91f, 0.89f, 14f, DoodleKind.ROUND_SQUARE, 4, 1, 0.7f, 10f, 12f, -14f, 20f, 1.0f),
    AmbientDoodle(0.45f, 0.92f, 12f, DoodleKind.PLUS, 3, 2, 3.8f, 13f, 11f, 8f, 24f, 1.1f),
    AmbientDoodle(0.22f, 0.95f, 9f, DoodleKind.DOT, 2, 1, 1.3f, 9f, 9f, 0f, 0f, 1.0f),
    AmbientDoodle(0.70f, 0.95f, 11f, DoodleKind.SPARK, 0, 1, 2.8f, 10f, 10f, 0f, 24f, 1.15f),
)

/**
 * Stiker uslubidagi bosiladigan yuza: aniq ramka va qattiq siljigan soya (blur emas).
 * Bosilganda prujina kabi siqilib, pastga cho'kadi va yengil tebranish beradi.
 */
@Composable
fun StickerSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = stickerBorderColor(),
    shadowColor: Color = stickerShadowColor(),
    borderWidth: Dp = 1.4.dp,
    shadowOffset: Dp = 3.dp,
    shape: Shape = MaterialTheme.shapes.medium,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val reduceMotion = LocalReduceMotion.current
    val haptics = rememberAppHaptics()

    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion && enabled) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 550f),
        label = "sticker_scale",
    )
    val pressShift by animateDpAsState(
        targetValue = if (pressed && !reduceMotion && enabled) shadowOffset else 0.dp,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 600f),
        label = "sticker_shift",
    )
    val drawShadow = shadowOffset > 0.dp && enabled

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.5f
            }
            .padding(end = shadowOffset, bottom = shadowOffset)
            .drawBehind {
                if (drawShadow) {
                    val shift = shadowOffset.toPx()
                    val outline = shape.createOutline(size, layoutDirection, this)
                    drawOutlineCompat(outline, shadowColor, Offset(shift, shift))
                }
            }
            .offset {
                val px = pressShift.toPx().roundToInt()
                IntOffset(px, px)
            }
            .clip(shape)
            .background(containerColor)
            .then(if (borderWidth > 0.dp) Modifier.border(borderWidth, borderColor, shape) else Modifier)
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
        content = content,
    )
}

/** Statik (bosilmaydigan) stiker karta — daftar sahifasi, dars, tahlil kartochkasi. */
@Composable
fun StickerCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = stickerBorderColor(),
    shadowColor: Color = stickerShadowColor(),
    borderWidth: Dp = 1.2.dp,
    shadowOffset: Dp = 3.dp,
    shape: Shape = MaterialTheme.shapes.large,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .padding(end = shadowOffset, bottom = shadowOffset)
            .drawBehind {
                if (shadowOffset > 0.dp) {
                    val shift = shadowOffset.toPx()
                    val outline = shape.createOutline(size, layoutDirection, this)
                    drawOutlineCompat(outline, shadowColor, Offset(shift, shift))
                }
            }
            .clip(shape)
            .background(containerColor)
            .border(borderWidth, borderColor, shape)
            .padding(contentPadding),
        content = content,
    )
}

/** Yopishqoq skotch bilan yopishtirilgan eslatma — kunlik maqsad va ustoz maslahati uchun. */
@Composable
fun TapedNoteCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MathArena.extraColors.yellowSoft,
    tapeColor: Color = MathArena.extraColors.accent.copy(alpha = 0.55f),
    rotationDegrees: Float = -1.2f,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    content: @Composable BoxScope.() -> Unit,
) {
    val ink = MathArena.extraColors.ink
    Box(
        modifier = modifier
            .padding(top = 8.dp)
            .graphicsLayer { rotationZ = rotationDegrees },
    ) {
        StickerCard(
            containerColor = containerColor,
            borderColor = stickerBorderColor(),
            shadowOffset = 3.dp,
            shape = RoundedCornerShape(14.dp),
            contentPadding = contentPadding,
            modifier = Modifier.fillMaxWidth(),
            content = content,
        )
        // Kichik skotch bo'lagi
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-8).dp)
                .size(width = 62.dp, height = 16.dp)
                .graphicsLayer { rotationZ = 2.5f }
                .clip(RoundedCornerShape(3.dp))
                .background(tapeColor)
                .border(1.dp, ink.copy(alpha = 0.18f), RoundedCornerShape(3.dp)),
        )
    }
}

/** Qo'lda chizilgandek to'lqinli tagchiziqli sarlavha. */
@Composable
fun HandUnderlineText(
    text: String,
    underlineColor: Color,
    style: TextStyle = MaterialTheme.typography.headlineSmall,
    color: Color = MaterialTheme.colorScheme.onBackground,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Text(text, style = style, color = color)
        Canvas(Modifier.fillMaxWidth(0.75f).height(6.dp)) {
            val path = Path().apply {
                moveTo(0f, size.height * 0.7f)
                quadraticTo(size.width * 0.28f, 0f, size.width * 0.55f, size.height * 0.65f)
                quadraticTo(size.width * 0.82f, size.height, size.width, size.height * 0.35f)
            }
            drawPath(path, underlineColor, style = Stroke(width = 3.5f, cap = StrokeCap.Round))
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawOutlineCompat(
    outline: androidx.compose.ui.graphics.Outline,
    color: Color,
    offset: Offset,
) {
    drawContext.canvas.save()
    drawContext.canvas.translate(offset.x, offset.y)
    when (outline) {
        is androidx.compose.ui.graphics.Outline.Rounded -> {
            val path = Path().apply { addRoundRect(outline.roundRect) }
            drawPath(path, color)
        }
        is androidx.compose.ui.graphics.Outline.Rectangle -> {
            drawRect(color, topLeft = outline.rect.topLeft, size = outline.rect.size)
        }
        is androidx.compose.ui.graphics.Outline.Generic -> {
            drawPath(outline.path, color)
        }
    }
    drawContext.canvas.restore()
}
