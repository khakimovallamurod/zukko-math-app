package uz.matharena.designsystem.components

import androidx.compose.foundation.layout.Row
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

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth().heightIn(min = MathArena.dimensions.buttonHeight),
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
}

@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth().heightIn(min = MathArena.dimensions.buttonHeight),
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
}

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
