package uz.matharena.games.brain

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.matharena.designsystem.components.BackTopBar
import uz.matharena.designsystem.components.GameMusic
import uz.matharena.designsystem.components.PrimaryButton
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.engine.game.GameId

@Composable
fun AnzanScreen(viewModel: AnzanViewModel, onExit: () -> Unit, workout: WorkoutStep? = null) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    GameMusic()
    val strings = MathArena.strings
    val playing = state.phase in setOf(BrainPhase.SHOWING, BrainPhase.INPUT, BrainPhase.FEEDBACK)
    val requestExit = rememberExitGuard(playing, onExit)
    Column(Modifier.fillMaxSize()) {
        BackTopBar(brainTitle(GameId.ANZAN.key, workout), onBack = requestExit)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(MathArena.dimensions.screenPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (state.phase != BrainPhase.INTRO && state.phase != BrainPhase.FINISHED) {
                Text(
                    strings.questionProgress(state.round, state.totalRounds) + " · " + strings.brainLevel(state.level),
                    style = MaterialTheme.typography.titleMedium,
                    color = MathArena.extraColors.muted,
                )
            }
            when (state.phase) {
                BrainPhase.INTRO -> BrainIntro(
                    gameId = GameId.ANZAN.key,
                    text = strings.anzanIntro,
                    record = state.record.takeIf { it > 0 }?.let(strings::brainLevel),
                ) {
                    Text(strings.brainLevel(state.level), style = MaterialTheme.typography.titleMedium)
                    PrimaryButton(strings.brainStart, { viewModel.onIntent(AnzanIntent.Start) })
                }
                BrainPhase.SHOWING -> FlashCard(
                    text = state.shown?.let { formatSigned(it, first = state.shownIndex == 0) },
                    hint = if (state.shownIndex < 0) strings.brainWatch else null,
                )
                BrainPhase.INPUT -> {
                    AnswerDisplay(strings.brainYourAnswer, state.input)
                    DigitKeypad(
                        onDigit = { viewModel.onIntent(AnzanIntent.Digit(it)) },
                        onErase = { viewModel.onIntent(AnzanIntent.Erase) },
                        action = strings.brainCheck to { viewModel.onIntent(AnzanIntent.Submit) },
                    )
                }
                BrainPhase.FEEDBACK -> {
                    AnswerDisplay(strings.brainYourAnswer, state.input)
                    BrainFeedback(state.lastCorrect == true, onNext = { viewModel.onIntent(AnzanIntent.Next) }) {
                        val task = state.task
                        if (state.lastCorrect != true && task != null) {
                            Text(strings.brainSolution, style = MaterialTheme.typography.titleMedium)
                            task.numbers.zip(task.runningSums).forEachIndexed { index, (number, sum) ->
                                Text(
                                    "${formatSigned(number, first = index == 0)}  →  $sum",
                                    style = MaterialTheme.typography.titleLarge,
                                )
                            }
                            Text(strings.correctAnswerWas(task.answer), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                BrainPhase.FINISHED -> BrainFinished(
                    resultText = state.outcome?.best?.let { if (it > 0) strings.brainResultLevel(it) else strings.brainNoResult } ?: "",
                    outcome = state.outcome,
                    saveStatus = state.saveStatus,
                    onAgain = { viewModel.onIntent(AnzanIntent.Again) },
                    onHome = onExit,
                    workout = workout,
                )
            }
        }
    }
}

/** Birinchi son ishorasiz, keyingilari `+7` yoki `−7`. */
private fun formatSigned(value: Int, first: Boolean): String = when {
    first -> value.toString()
    value < 0 -> "−${-value}"
    else -> "+$value"
}

/** Katta kartochkada bitta son. Son almashganda bo'sh holat ko'rinadi, shuning uchun bir xil sonlar ham ajraladi. */
@Composable
internal fun FlashCard(text: String?, hint: String?) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth().height(260.dp).semantics { liveRegion = LiveRegionMode.Assertive },
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            when {
                text != null -> Text(text, fontSize = 96.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                hint != null -> Text(hint, style = MaterialTheme.typography.headlineSmall)
            }
        }
    }
}

@Composable
internal fun AnswerDisplay(label: String, value: String) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.titleSmall, color = MathArena.extraColors.muted)
            Text(value.ifEmpty { "?" }, style = MaterialTheme.typography.displayMedium)
        }
    }
}
