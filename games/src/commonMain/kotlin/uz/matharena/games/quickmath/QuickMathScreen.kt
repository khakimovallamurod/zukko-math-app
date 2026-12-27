package uz.matharena.games.quickmath

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.matharena.designsystem.components.AnswerButton
import uz.matharena.designsystem.components.AnswerState
import uz.matharena.designsystem.components.ErrorView
import uz.matharena.designsystem.components.Images
import uz.matharena.designsystem.components.LoadingView
import uz.matharena.designsystem.components.OwlMood
import uz.matharena.designsystem.components.StarBurst
import uz.matharena.designsystem.components.StatChip
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.engine.question.Question
import uz.matharena.games.common.isShort
import uz.matharena.games.common.questionText

@Composable
fun QuickMathScreen(viewModel: QuickMathViewModel, onExit: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    when (state.phase) {
        QuickMathPhase.LOADING -> LoadingView()
        QuickMathPhase.ERROR -> ErrorView(onRetry = { viewModel.onIntent(QuickMathIntent.PlayAgain) })
        QuickMathPhase.COUNTDOWN -> Countdown(state.countdown)
        QuickMathPhase.PLAYING -> PlayingContent(state, onChoose = { viewModel.onIntent(QuickMathIntent.Choose(it)) }, onExit = onExit)
        QuickMathPhase.FINISHED -> {
            val result = state.result ?: return
            if (state.showingReview) {
                MistakeReview(result, onBack = { viewModel.onIntent(QuickMathIntent.CloseReview) })
            } else {
                ResultContent(
                    result = result,
                    saveStatus = state.saveStatus,
                    onReview = { viewModel.onIntent(QuickMathIntent.OpenReview) },
                    onPlayAgain = { viewModel.onIntent(QuickMathIntent.PlayAgain) },
                    onHome = onExit,
                )
            }
        }
    }
}

@Composable
private fun Countdown(seconds: Int) {
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(Images.owl(OwlMood.HAPPY), contentDescription = MathArena.strings.owlDescription, modifier = Modifier.size(160.dp))
        Text(MathArena.strings.getReady, style = MaterialTheme.typography.headlineMedium)
        Text(
            seconds.toString(),
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
    }
}

@Composable
private fun PlayingContent(state: QuickMathState, onChoose: (Int) -> Unit, onExit: () -> Unit) {
    val strings = MathArena.strings
    val question = state.question ?: return
    var confirmExit by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().padding(MathArena.dimensions.screenPadding),
            verticalArrangement = Arrangement.spacedBy(MathArena.dimensions.gap),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { confirmExit = true }, modifier = Modifier.size(56.dp)) {
                    Icon(Images.close, contentDescription = strings.exitGameConfirm, modifier = Modifier.size(28.dp))
                }
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    TimerText(state.remainingMillis)
                }
                StatChip(Images.star, state.xp.toString(), strings.scoreDescription)
            }

            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                QuestionCard(question)
                StarBurst(trigger = state.starBurstCount)
            }

            AnswerGrid(question, state.reveal, onChoose)

            Row(
                Modifier.fillMaxWidth().heightIn(min = 40.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (state.streak > 0) {
                    Text(strings.streak(state.streak), style = MaterialTheme.typography.titleMedium)
                    Image(Images.fire, contentDescription = null, modifier = Modifier.padding(start = 6.dp).size(24.dp))
                }
            }
        }

        AnimatedVisibility(
            visible = state.encouragementIndex != null,
            enter = slideInVertically { it },
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            val reveal = state.reveal
            Encouragement(
                message = strings.encouragements[(state.encouragementIndex ?: 0) % strings.encouragements.size],
                correctAnswer = reveal?.let { question.choices[it.correctIndex] },
            )
        }
    }

    if (confirmExit) {
        AlertDialog(
            onDismissRequest = { confirmExit = false },
            title = { Text(strings.exitGameTitle) },
            text = { Text(strings.exitGameBody) },
            confirmButton = { TextButton(onClick = onExit) { Text(strings.exitGameConfirm) } },
            dismissButton = { TextButton(onClick = { confirmExit = false }) { Text(strings.exitGameCancel) } },
        )
    }
}

@Composable
private fun TimerText(remainingMillis: Long) {
    val seconds = ((remainingMillis + 999) / 1000).toInt()
    val text = "00:" + seconds.toString().padStart(2, '0')
    val color = if (seconds <= 10) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onBackground
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("⏱ ", style = MaterialTheme.typography.titleLarge)
        Text(text, style = MaterialTheme.typography.headlineSmall, color = color)
    }
}

@Composable
private fun QuestionCard(question: Question) {
    val text = MathArena.strings.questionText(question.prompt)
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text,
            style = if (question.prompt.isShort) MaterialTheme.typography.displayMedium else MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 36.dp),
        )
    }
}

@Composable
private fun AnswerGrid(question: Question, reveal: Reveal?, onChoose: (Int) -> Unit) {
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

@Composable
private fun Encouragement(message: String, correctAnswer: Int?) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth().padding(12.dp).semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(
                Images.owl(OwlMood.ENCOURAGING),
                contentDescription = MathArena.strings.owlDescription,
                modifier = Modifier.size(72.dp),
            )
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
