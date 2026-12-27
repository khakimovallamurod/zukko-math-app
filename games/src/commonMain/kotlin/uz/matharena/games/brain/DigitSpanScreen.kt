package uz.matharena.games.brain

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.matharena.designsystem.components.BackTopBar
import uz.matharena.designsystem.components.GameMusic
import uz.matharena.designsystem.components.PrimaryButton
import uz.matharena.designsystem.components.SecondaryButton
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.engine.game.GameId

@Composable
fun DigitSpanScreen(viewModel: DigitSpanViewModel, onExit: () -> Unit, workout: WorkoutStep? = null) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    GameMusic()
    val strings = MathArena.strings
    val playing = state.phase in setOf(BrainPhase.SHOWING, BrainPhase.INPUT, BrainPhase.FEEDBACK)
    val requestExit = rememberExitGuard(playing, onExit)
    Column(Modifier.fillMaxSize()) {
        BackTopBar(brainTitle(GameId.DIGIT_SPAN.key, workout), onBack = requestExit)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(MathArena.dimensions.screenPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (playing) {
                Text(
                    strings.spanDigits(state.length) + if (state.backward) " · " + strings.spanBackward else "",
                    style = MaterialTheme.typography.titleMedium,
                    color = MathArena.extraColors.muted,
                )
            }
            when (state.phase) {
                BrainPhase.INTRO -> BrainIntro(
                    gameId = GameId.DIGIT_SPAN.key,
                    text = strings.spanIntro,
                    record = listOfNotNull(
                        state.forwardRecord.takeIf { it > 0 }?.let { strings.spanForward + ": " + it },
                        state.backwardRecord.takeIf { it > 0 }?.let { strings.spanBackward + ": " + it },
                    ).joinToString(" · ").ifEmpty { null },
                ) {
                    PrimaryButton(strings.spanForward, { viewModel.onIntent(DigitSpanIntent.Start(backward = false)) })
                    SecondaryButton(strings.spanBackward, { viewModel.onIntent(DigitSpanIntent.Start(backward = true)) })
                    Text(strings.spanBackwardHint, style = MaterialTheme.typography.bodyMedium, color = MathArena.extraColors.muted)
                }
                BrainPhase.SHOWING -> FlashCard(
                    text = state.digits.getOrNull(state.shownIndex)?.toString(),
                    hint = if (state.shownIndex < 0) strings.brainWatch else null,
                )
                BrainPhase.INPUT -> {
                    Text(
                        strings.spanTypeDigits(state.length) + if (state.backward) " (" + strings.spanBackwardHint + ")" else "",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    AnswerDisplay(strings.brainYourAnswer, typed(state.input, state.length))
                    DigitKeypad(
                        onDigit = { viewModel.onIntent(DigitSpanIntent.Digit(it)) },
                        onErase = { viewModel.onIntent(DigitSpanIntent.Erase) },
                        action = null,
                    )
                }
                BrainPhase.FEEDBACK -> {
                    AnswerDisplay(strings.brainYourAnswer, state.input.joinToString(" "))
                    BrainFeedback(state.lastCorrect == true, onNext = { viewModel.onIntent(DigitSpanIntent.Next) }) {
                        if (state.lastCorrect != true) {
                            Text(strings.brainSolution, style = MaterialTheme.typography.titleMedium)
                            Text(state.expected.joinToString(" "), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                BrainPhase.FINISHED -> BrainFinished(
                    resultText = state.outcome?.best?.let { if (it > 0) strings.brainResultDigits(it) else strings.brainNoResult } ?: "",
                    outcome = state.outcome,
                    saveStatus = state.saveStatus,
                    onAgain = { viewModel.onIntent(DigitSpanIntent.Again) },
                    onHome = onExit,
                    workout = workout,
                )
            }
        }
    }
}

/** Terilganlar va qolgan joylar: `3 8 _ _`. */
private fun typed(input: List<Int>, length: Int): String =
    (input.map { it.toString() } + List(length - input.size) { "_" }).joinToString(" ")
