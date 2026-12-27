package uz.matharena.games.series

import uz.matharena.core.audio.SoundEffect
import uz.matharena.designsystem.components.Confetti
import uz.matharena.designsystem.components.GameMusic
import uz.matharena.designsystem.components.PlaySoundOnce
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.matharena.designsystem.components.ErrorView
import uz.matharena.designsystem.components.Images
import uz.matharena.designsystem.components.LoadingView
import uz.matharena.designsystem.components.StarBurst
import uz.matharena.designsystem.components.XpBar
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.games.common.AnswerGrid
import uz.matharena.games.common.Encouragement
import uz.matharena.games.common.ExitGameDialog
import uz.matharena.games.common.GameBackHandler
import uz.matharena.games.common.GameHeader
import uz.matharena.games.common.GameResultContent
import uz.matharena.games.common.MistakeReview
import uz.matharena.games.common.QuestionCard
import uz.matharena.games.pizza.PizzaBoard

@Composable
fun SeriesScreen(viewModel: SeriesViewModel, onExit: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val strings = MathArena.strings
    GameMusic()
    when (state.phase) {
        SeriesPhase.LOADING -> LoadingView()
        SeriesPhase.ERROR -> ErrorView(onRetry = { viewModel.onIntent(SeriesIntent.PlayAgain) })
        SeriesPhase.PLAYING -> Playing(
            state,
            onChoose = { viewModel.onIntent(SeriesIntent.Choose(it)) },
            onSubmitValue = { viewModel.onIntent(SeriesIntent.SubmitValue(it)) },
            onExit = onExit,
        )
        SeriesPhase.FINISHED -> {
            val result = state.result ?: return
            if (state.showingReview) {
                MistakeReview(result, onBack = { viewModel.onIntent(SeriesIntent.CloseReview) })
            } else {
                GameResultContent(
                    title = when (result.won) {
                        true -> strings.bossWon
                        false -> strings.bossLost
                        null -> strings.finished
                    },
                    result = result,
                    saveStatus = state.saveStatus,
                    rewards = state.rewards,
                    onReview = { viewModel.onIntent(SeriesIntent.OpenReview) },
                    onPlayAgain = { viewModel.onIntent(SeriesIntent.PlayAgain) },
                    onHome = onExit,
                )
            }
        }
    }
}

@Composable
private fun Playing(state: SeriesState, onChoose: (Int) -> Unit, onSubmitValue: (Int) -> Unit, onExit: () -> Unit) {
    val strings = MathArena.strings
    val question = state.question ?: return
    var confirmExit by remember { mutableStateOf(false) }
    GameBackHandler(enabled = !confirmExit) { confirmExit = true }
    PlaySoundOnce(state.reveal, if (state.reveal?.isCorrect == true) SoundEffect.CORRECT else SoundEffect.WRONG)
    val current = (state.answeredCount + if (state.reveal == null) 1 else 0).coerceAtMost(state.questionCount)

    val scroll = rememberScrollState()
    val scrollable = state.kind == SeriesKind.PIZZA
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize()
                .then(if (scrollable) Modifier.verticalScroll(scroll) else Modifier)
                .padding(MathArena.dimensions.screenPadding),
            verticalArrangement = Arrangement.spacedBy(MathArena.dimensions.gap),
        ) {
            GameHeader(state.xp, onClose = { confirmExit = true }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(strings.questionProgress(current, state.questionCount), style = MaterialTheme.typography.titleLarge)
                    state.livesLeft?.let { Lives(it, state.kind.lives ?: it) }
                }
            }
            when (state.kind) {
                SeriesKind.BRIDGE -> Bridge(state.outcomes, state.questionCount)
                SeriesKind.BOSS -> BossBar(state)
                else -> Unit
            }
            if (state.kind == SeriesKind.PIZZA) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    QuestionCard(question, autoRead = true)
                    StarBurst(trigger = state.starBurstCount)
                }
                PizzaBoard(question, state.reveal, onSubmitValue)
            } else {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    QuestionCard(question, autoRead = true)
                    StarBurst(trigger = state.starBurstCount)
                }
                AnswerGrid(question, state.reveal, onChoose)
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
private fun Lives(left: Int, total: Int) {
    val description = MathArena.strings.livesLeft(left)
    Row(Modifier.clearAndSetSemantics { contentDescription = description }) {
        repeat(total) { index ->
            Image(Images.heart, contentDescription = null, modifier = Modifier.size(22.dp).alpha(if (index < left) 1f else 0.2f))
        }
    }
}

/** Ko'prik: har to'g'ri javob — taxta, xato — bo'sh joy (qizil chiziq). */
@Composable
private fun Bridge(outcomes: List<Boolean>, total: Int) {
    val extra = MathArena.extraColors
    val colors = MaterialTheme.colorScheme
    val built = outcomes.count { it }
    Row(
        Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = "$built / $total" },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        repeat(total) { index ->
            val outcome = outcomes.getOrNull(index)
            val shape = RoundedCornerShape(4.dp)
            val base = Modifier.weight(1f).height(28.dp).clip(shape)
            when (outcome) {
                true -> Box(base.background(extra.accent))
                false -> Box(base.border(2.dp, colors.error, shape))
                null -> Box(base.background(colors.surfaceVariant))
            }
        }
    }
}

@Composable
private fun BossBar(state: SeriesState) {
    val correct = state.outcomes.count { it }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Image(Images.boss, contentDescription = null, modifier = Modifier.size(72.dp))
        Column(Modifier.weight(1f)) {
            Text(MathArena.strings.bossHealth, style = MaterialTheme.typography.labelMedium)
            XpBar(1f - correct.toFloat() / state.questionCount)
        }
    }
}
