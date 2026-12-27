package uz.matharena.games.brain

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.engine.brain.InkColor
import uz.matharena.engine.iq.FigColor
import uz.matharena.engine.iq.FigShape
import uz.matharena.engine.iq.Figure
import uz.matharena.engine.iq.Polyomino

internal fun FigColor.toColor(): Color = when (this) {
    FigColor.RED -> Color(0xFFE53935)
    FigColor.BLUE -> Color(0xFF1E88E5)
    FigColor.GREEN -> Color(0xFF43A047)
    FigColor.ORANGE -> Color(0xFFFB8C00)
    FigColor.PURPLE -> Color(0xFF8E24AA)
}

/** "Rang va so'z" ranglari: oq va qora fonda ham o'qiladigan to'q tuslar. */
internal fun InkColor.toColor(): Color = when (this) {
    InkColor.RED -> Color(0xFFE53935)
    InkColor.BLUE -> Color(0xFF1E88E5)
    InkColor.GREEN -> Color(0xFF2E7D32)
    InkColor.YELLOW -> Color(0xFFF9A825)
}

/** Rasm: [Figure.count] ta shakl (1 — markazda, 2 — yonma-yon, 3 — uchburchak, 4 — 2×2). */
@Composable
internal fun FigureView(figure: Figure, modifier: Modifier = Modifier) {
    val strings = MathArena.strings
    val description = strings.figureDescription(figure.shape.ordinal, figure.color.ordinal, figure.count)
    val color = figure.color.toColor()
    Canvas(modifier.aspectRatio(1f).semantics { contentDescription = description }) {
        val unit = size.minDimension
        val slots = when (figure.count) {
            1 -> listOf(0.5f to 0.5f)
            2 -> listOf(0.28f to 0.5f, 0.72f to 0.5f)
            3 -> listOf(0.5f to 0.28f, 0.28f to 0.72f, 0.72f to 0.72f)
            else -> listOf(0.28f to 0.28f, 0.72f to 0.28f, 0.28f to 0.72f, 0.72f to 0.72f)
        }
        val radius = unit * if (figure.count == 1) 0.36f else 0.19f
        slots.forEach { (x, y) -> drawShape(figure.shape, Offset(x * unit, y * unit), radius, color) }
    }
}

private fun DrawScope.drawShape(shape: FigShape, center: Offset, r: Float, color: Color) {
    when (shape) {
        FigShape.CIRCLE -> drawCircle(color, r, center)
        FigShape.SQUARE -> drawRect(color, Offset(center.x - r * 0.85f, center.y - r * 0.85f), Size(r * 1.7f, r * 1.7f))
        FigShape.TRIANGLE -> drawPath(polygon(center, r, 3, -PI / 2), color)
        FigShape.DIAMOND -> drawPath(polygon(center, r, 4, -PI / 2), color)
        FigShape.STAR -> drawPath(star(center, r), color)
    }
}

private fun polygon(center: Offset, r: Float, sides: Int, start: Double): Path = Path().apply {
    for (i in 0 until sides) {
        val angle = start + 2 * PI * i / sides
        val point = Offset(center.x + r * cos(angle).toFloat(), center.y + r * sin(angle).toFloat())
        if (i == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
    }
    close()
}

private fun star(center: Offset, r: Float): Path = Path().apply {
    for (i in 0 until 10) {
        val radius = if (i % 2 == 0) r else r * 0.45f
        val angle = -PI / 2 + PI * i / 5
        val point = Offset(center.x + radius * cos(angle).toFloat(), center.y + radius * sin(angle).toFloat())
        if (i == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
    }
    close()
}

/** Kataklardan iborat shakl; [cellsPerSide] — barcha variantlar bir xil masshtabda chizilishi uchun. */
@Composable
internal fun PolyominoView(shape: Polyomino, cellsPerSide: Int, description: String, modifier: Modifier = Modifier) {
    val fill = MathArena.extraColors.accent
    val outline = Color(0xFF2E2580)
    Canvas(modifier.aspectRatio(1f).semantics { contentDescription = description }) {
        val cell = size.minDimension / (cellsPerSide + 1)
        val offsetX = (size.width - shape.width * cell) / 2
        val offsetY = (size.height - shape.height * cell) / 2
        shape.cells.forEach { c ->
            val topLeft = Offset(offsetX + c.x * cell, offsetY + c.y * cell)
            drawRect(fill, topLeft, Size(cell, cell))
            drawRect(outline, topLeft, Size(cell, cell), style = Stroke(width = min(cell * 0.08f, 4f)))
        }
    }
}
