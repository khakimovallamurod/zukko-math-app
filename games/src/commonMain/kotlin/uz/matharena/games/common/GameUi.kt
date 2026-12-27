package uz.matharena.games.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import uz.matharena.designsystem.components.AnswerButton
import uz.matharena.designsystem.components.AnswerState
import uz.matharena.designsystem.components.AutoRead
import uz.matharena.designsystem.components.Images
import uz.matharena.designsystem.components.OwlMood
import uz.matharena.designsystem.components.SpeakButton
import uz.matharena.designsystem.components.StatChip
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.engine.question.Question
import uz.matharena.engine.question.QuestionPrompt

/** O'yin tepasidagi qator: chiqish, o'rtadagi ma'lumot (taymer yoki 3/10), XP. */
@Composable
internal fun GameHeader(xp: Int, onClose: () -> Unit, center: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onClose, modifier = Modifier.size(56.dp)) {
            Icon(Images.close, contentDescription = MathArena.strings.exitGameConfirm, modifier = Modifier.size(28.dp))
        }
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { center() }
        StatChip(Images.star, xp.toString(), MathArena.strings.scoreDescription)
    }
}

/** Savol kartasi. [autoRead] — yangi savolni ovoz chiqarib o'qish (vaqtli bo'lmagan o'yinlarda). */
@Composable
internal fun QuestionCard(question: Question, autoRead: Boolean, modifier: Modifier = Modifier) {
    val strings = MathArena.strings
    val text = strings.questionText(question.prompt)
    val spoken = strings.spokenText(question.prompt)
    AutoRead(spoken, enabled = autoRead)
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(Modifier.fillMaxWidth()) {
            Text(
                text,
                style = when {
                    question.prompt is QuestionPrompt.Sequence -> MaterialTheme.typography.headlineLarge
                    question.prompt.isShort -> MaterialTheme.typography.displayMedium
                    else -> MaterialTheme.typography.headlineSmall
                },
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 36.dp),
            )
            SpeakButton(spoken, Modifier.align(Alignment.TopEnd))
        }
    }
}

@Composable
internal fun AnswerGrid(question: Question, reveal: Reveal?, onChoose: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(MathArena.dimensions.gap)) {
        for (row in 0 until 2) {
            Row(horizontalArrangement = Arrangement.spacedBy(MathArena.dimensions.gap)) {
                for (col in 0 until 2) {
                    val index = row * 2 + col
                    val answerState = when {
                        reveal == null -> AnswerState.IDLE
                        index == reveal.correctIndex -> AnswerState.CORRECT
                        index == reveal.chosenIndex -> AnswerState.WRONG
                        else -> AnswerState.DIMMED
                    }
                    AnswerButton(
                        text = question.choices[index].toString(),
                        state = answerState,
                        onClick = { onChoose(index) },
                        enabled = reveal == null,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

/** Xatodan keyin boyqush daldasi va to'g'ri javob. */
@Composable
internal fun Encouragement(message: String, correctAnswer: Int?) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth().padding(12.dp).semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(Images.owl(OwlMood.ENCOURAGING), contentDescription = MathArena.strings.owlDescription, modifier = Modifier.size(72.dp))
            Column(Modifier.padding(start = 12.dp)) {
                Text(message, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                if (correctAnswer != null) {
                    Text(
                        MathArena.strings.correctAnswerWas(correctAnswer),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
        }
    }
}

@Composable
internal fun ExitGameDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val strings = MathArena.strings
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.exitGameTitle) },
        text = { Text(strings.exitGameBody) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(strings.exitGameConfirm) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.exitGameCancel) } },
    )
}
