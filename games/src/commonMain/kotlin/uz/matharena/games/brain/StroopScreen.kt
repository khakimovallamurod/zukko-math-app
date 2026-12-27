package uz.matharena.games.brain

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.matharena.designsystem.components.BackTopBar
import uz.matharena.designsystem.components.GameMusic
import uz.matharena.designsystem.components.PrimaryButton
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.engine.brain.InkColor
import uz.matharena.engine.game.GameId

@Composable
fun StroopScreen(viewModel: StroopViewModel, onExit: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    GameMusic()
    val strings = MathArena.strings
    val requestExit = rememberExitGuard(state.phase == BrainPhase.INPUT, onExit)
    Column(Modifier.fillMaxSize()) {
        BackTopBar(strings.gameTitle(GameId.STROOP.key), onBack = requestExit)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(MathArena.dimensions.screenPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            when (state.phase) {
                BrainPhase.INTRO -> BrainIntro(
                    gameId = GameId.STROOP.key,
                    text = strings.stroopIntro,
                    record = state.record.takeIf { it > 0 }?.let { strings.stroopScore(it) },
                ) {
                    PrimaryButton(strings.brainStart, { viewModel.onIntent(StroopIntent.Start) })
                }
                BrainPhase.FINISHED -> BrainFinished(
                    resultText = strings.brainResultScore(state.score),
                    outcome = state.outcome,
                    saveStatus = state.saveStatus,
                    onAgain = { viewModel.onIntent(StroopIntent.Again) },
                    onHome = onExit,
                )
                else -> {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(strings.stroopScore(state.score), style = MaterialTheme.typography.titleLarge)
                        Text("⏱ ${(state.remainingMillis + 999) / 1000}", style = MaterialTheme.typography.titleLarge)
                    }
                    val item = state.item
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            if (item != null) {
                                Text(strings.inkName(item.word.ordinal), fontSize = 52.sp, fontWeight = FontWeight.Black, color = item.ink.toColor())
                            }
                        }
                    }
                    Text(
                        when (state.lastCorrect) {
                            true -> "✓"
                            false -> "✕"
                            null -> " "
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (state.lastCorrect == false) MaterialTheme.colorScheme.error else MathArena.extraColors.success,
                    )
                    InkColor.entries.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            row.forEach { color ->
                                Button(
                                    onClick = { viewModel.onIntent(StroopIntent.Choose(color)) },
                                    colors = ButtonDefaults.buttonColors(containerColor = color.toColor(), contentColor = if (color == InkColor.YELLOW) Color.Black else Color.White),
                                    modifier = Modifier.weight(1f).heightIn(min = MathArena.dimensions.answerButtonHeight),
                                ) {
                                    Text(strings.inkName(color.ordinal), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
