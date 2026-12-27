package uz.matharena.games.pizza

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import uz.matharena.designsystem.components.PrimaryButton
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.engine.question.Question
import uz.matharena.engine.question.QuestionPrompt
import uz.matharena.games.common.Reveal

private val Crust = Color(0xFFE9A94B)
private val Cheese = Color(0xFFFFE08A)
private val Topping = Color(0xFFF0616D)

/**
 * Pitsa: bo'lakka tegilsa ustiga qo'shimcha qo'yiladi (yoki olinadi). Tanlangan bo'laklar
 * rang bilan va ustidagi doiralar bilan ajralib turadi.
 */
@Composable
fun PizzaBoard(question: Question, reveal: Reveal?, onSubmit: (Int) -> Unit) {
    val prompt = question.prompt as QuestionPrompt.FractionPizza
    val strings = MathArena.strings
    var selected by remember(question) { mutableStateOf(emptySet<Int>()) }
    val slices = prompt.slices
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Canvas(
            Modifier
                .fillMaxWidth(0.8f)
                .aspectRatio(1f)
                .semantics { contentDescription = strings.pizzaSelected(selected.size, slices) }
                .pointerInput(question, reveal) {
                    if (reveal != null) return@pointerInput
                    detectTapGestures { offset ->
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val dx = offset.x - center.x
                        val dy = offset.y - center.y
                        if (hypot(dx, dy) > size.width / 2f) return@detectTapGestures
                        val angle = (atan2(dy, dx) + PI / 2 + 2 * PI) % (2 * PI)
                        val slice = (angle / (2 * PI / slices)).toInt().coerceIn(0, slices - 1)
                        selected = if (slice in selected) selected - slice else selected + slice
                    }
                },
        ) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(Crust, radius, center)
            drawCircle(Cheese, radius * 0.88f, center)
            val sweep = 360f / slices
            for (i in 0 until slices) {
                val start = -90f + i * sweep
                if (i in selected) {
                    drawArc(Topping.copy(alpha = 0.35f), start, sweep, useCenter = true, topLeft = center - Offset(radius * 0.88f, radius * 0.88f), size = Size(radius * 1.76f, radius * 1.76f))
                    val mid = (start + sweep / 2) * PI / 180
                    for (r in listOf(0.35f, 0.62f)) {
                        drawCircle(Topping, radius * 0.07f, center + Offset((cos(mid) * radius * r).toFloat(), (sin(mid) * radius * r).toFloat()))
                    }
                }
                val edge = (start * PI / 180)
                drawLine(Crust, center, center + Offset((cos(edge) * radius).toFloat(), (sin(edge) * radius).toFloat()), strokeWidth = 4f)
            }
            drawCircle(Crust, radius, center, style = Stroke(width = 6f))
        }
        Text(strings.pizzaSelected(selected.size, slices), style = MaterialTheme.typography.titleLarge)
        PrimaryButton(strings.ready, onClick = { onSubmit(selected.size) }, enabled = reveal == null)
    }
}
