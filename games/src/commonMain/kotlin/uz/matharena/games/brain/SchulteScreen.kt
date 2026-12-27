package uz.matharena.games.brain

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.matharena.designsystem.components.BackTopBar
import uz.matharena.designsystem.components.GameMusic
import uz.matharena.designsystem.components.PrimaryButton
import uz.matharena.designsystem.components.SecondaryButton
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.engine.brain.Schulte
import uz.matharena.engine.game.GameId

@Composable
fun SchulteScreen(viewModel: SchulteViewModel, onExit: () -> Unit, workout: WorkoutStep? = null) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    GameMusic()
    val strings = MathArena.strings
    val requestExit = rememberExitGuard(state.phase == BrainPhase.INPUT, onExit)
    Column(Modifier.fillMaxSize()) {
        BackTopBar(brainTitle(GameId.SCHULTE.key, workout), onBack = requestExit)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(MathArena.dimensions.screenPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            when (state.phase) {
                BrainPhase.INTRO -> BrainIntro(
                    gameId = GameId.SCHULTE.key,
                    text = strings.schulteIntro,
                    record = state.records[state.suggestedSize]?.let { "${state.suggestedSize} × ${state.suggestedSize}: " + strings.brainSeconds(it) },
                ) {
                    Schulte.sizes.forEach { size ->
                        val label = "$size × $size" + (state.records[size]?.let { " · " + strings.brainSeconds(it) } ?: "")
                        if (size == state.suggestedSize) {
                            PrimaryButton(label, { viewModel.onIntent(SchulteIntent.Start(size)) })
                        } else {
                            SecondaryButton(label, { viewModel.onIntent(SchulteIntent.Start(size)) })
                        }
                    }
                }
                BrainPhase.FINISHED -> BrainFinished(
                    resultText = strings.brainResultTime(strings.brainSeconds(state.elapsedTenths)),
                    outcome = state.outcome,
                    saveStatus = state.saveStatus,
                    onAgain = { viewModel.onIntent(SchulteIntent.Again) },
                    onHome = onExit,
                    workout = workout,
                )
                else -> {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(strings.schulteFind(state.next), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text("⏱ " + strings.brainSeconds(state.elapsedTenths), style = MaterialTheme.typography.titleLarge)
                    }
                    SchulteGrid(state, onTap = { viewModel.onIntent(SchulteIntent.Tap(it)) })
                }
            }
        }
    }
}

@Composable
private fun SchulteGrid(state: SchulteState, onTap: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val extra = MathArena.extraColors
    val strings = MathArena.strings
    val size = state.size
    Column(Modifier.fillMaxWidth().aspectRatio(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        for (row in 0 until size) {
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (col in 0 until size) {
                    val cell = row * size + col
                    val number = state.numbers[cell]
                    val found = number < state.next
                    val description = strings.schulteCell(number)
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .background(
                                when {
                                    cell == state.wrongCell -> extra.errorSoft
                                    found -> extra.successContainer
                                    else -> colors.surface
                                },
                                MaterialTheme.shapes.small,
                            )
                            .border(1.dp, colors.outline, MaterialTheme.shapes.small)
                            .semantics { contentDescription = description }
                            .clickable(enabled = !found, role = Role.Button) { onTap(cell) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            number.toString(),
                            style = if (size >= 5) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                            color = if (found) extra.muted else colors.onSurface,
                        )
                    }
                }
            }
        }
    }
}
