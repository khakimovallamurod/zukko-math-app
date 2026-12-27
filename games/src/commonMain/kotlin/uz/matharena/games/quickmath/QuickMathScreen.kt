package uz.matharena.games.quickmath

import uz.matharena.core.audio.SoundEffect
import uz.matharena.designsystem.components.Confetti
import uz.matharena.designsystem.components.GameMusic
import uz.matharena.designsystem.components.PlaySoundOnce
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.matharena.designsystem.components.ErrorView
import uz.matharena.designsystem.components.Images
import uz.matharena.designsystem.components.LoadingView
import uz.matharena.designsystem.components.OwlMood
import uz.matharena.designsystem.components.StarBurst
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.games.common.AnswerGrid
import uz.matharena.games.common.Encouragement
import uz.matharena.games.common.ExitGameDialog
import uz.matharena.games.common.GameBackHandler
import uz.matharena.games.common.GameHeader
import uz.matharena.games.common.GameResultContent
import uz.matharena.games.common.MistakeReview
import uz.matharena.games.common.QuestionCard

@Composable
fun QuickMathScreen(viewModel: QuickMathViewModel, onExit: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    GameMusic()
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
                GameResultContent(
                    title = MathArena.strings.timeUp,
                    result = result,
                    saveStatus = state.saveStatus,
                    rewards = state.rewards,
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
    GameBackHandler(enabled = !confirmExit) { confirmExit = true }
    PlaySoundOnce(state.reveal, if (state.reveal?.isCorrect == true) SoundEffect.CORRECT else SoundEffect.WRONG)

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().padding(MathArena.dimensions.screenPadding),
            verticalArrangement = Arrangement.spacedBy(MathArena.dimensions.gap),
        ) {
            GameHeader(state.xp, onClose = { confirmExit = true }) { TimerText(state.remainingMillis) }
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                // Vaqtli o'yinda savol avtomatik o'qilmaydi, faqat tugma orqali.
                QuestionCard(question, autoRead = false)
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
            Encouragement(
                message = strings.encouragements[(state.encouragementIndex ?: 0) % strings.encouragements.size],
                correctAnswer = state.reveal?.let { question.choices[it.correctIndex] },
            )
        }
    }

    if (confirmExit) ExitGameDialog(onConfirm = onExit, onDismiss = { confirmExit = false })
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
