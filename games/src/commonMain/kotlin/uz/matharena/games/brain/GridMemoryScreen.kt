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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.matharena.designsystem.components.BackTopBar
import uz.matharena.designsystem.components.GameMusic
import uz.matharena.designsystem.components.PrimaryButton
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.engine.game.GameId

@Composable
fun GridMemoryScreen(viewModel: GridMemoryViewModel, onExit: () -> Unit, workout: WorkoutStep? = null) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    GameMusic()
    val strings = MathArena.strings
    val playing = state.phase in setOf(BrainPhase.SHOWING, BrainPhase.INPUT, BrainPhase.FEEDBACK)
    val requestExit = rememberExitGuard(playing, onExit)
    Column(Modifier.fillMaxSize()) {
        BackTopBar(brainTitle(GameId.GRID_MEMORY.key, workout), onBack = requestExit)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(MathArena.dimensions.screenPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            when (state.phase) {
                BrainPhase.INTRO -> BrainIntro(
                    gameId = GameId.GRID_MEMORY.key,
                    text = strings.gridIntro,
                    record = state.record.takeIf { it > 0 }?.let(strings::brainLevel),
                ) {
                    PrimaryButton(strings.brainStart, { viewModel.onIntent(GridMemoryIntent.Start) })
                }
                BrainPhase.SHOWING, BrainPhase.INPUT, BrainPhase.FEEDBACK -> {
                    Text(strings.brainLevel(state.level), style = MaterialTheme.typography.titleMedium, color = MathArena.extraColors.muted)
                    Text(
                        when (state.phase) {
                            BrainPhase.SHOWING -> strings.brainWatch
                            else -> strings.gridTapCells(state.grid.cells)
                        },
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Grid(state, onTap = { viewModel.onIntent(GridMemoryIntent.Tap(it)) })
                    if (state.phase == BrainPhase.FEEDBACK) {
                        BrainFeedback(state.lastCorrect == true, onNext = { viewModel.onIntent(GridMemoryIntent.Next) })
                    }
                }
                BrainPhase.FINISHED -> BrainFinished(
                    resultText = state.outcome?.best?.let { if (it > 0) strings.brainResultLevel(it) else strings.brainNoResult } ?: "",
                    outcome = state.outcome,
                    saveStatus = state.saveStatus,
                    onAgain = { viewModel.onIntent(GridMemoryIntent.Again) },
                    onHome = onExit,
                    workout = workout,
                )
            }
        }
    }
}

@Composable
private fun Grid(state: GridMemoryState, onTap: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val extra = MathArena.extraColors
    val strings = MathArena.strings
    val size = state.grid.size
    Column(
        Modifier.fillMaxWidth().aspectRatio(1f),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        for (row in 0 until size) {
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (col in 0 until size) {
                    val cell = row * size + col
                    val lit = cell in state.lit
                    val showLit = when (state.phase) {
                        BrainPhase.SHOWING -> lit
                        BrainPhase.FEEDBACK -> lit
                        else -> false
                    }
                    val color = when {
                        cell == state.wrongTap -> colors.error
                        cell in state.tapped -> extra.success
                        // Xatodan keyin bosilmagan to'g'ri kataklar och rangda ko'rsatiladi.
                        showLit && state.phase == BrainPhase.FEEDBACK -> extra.successContainer
                        showLit -> colors.primary
                        else -> colors.surface
                    }
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .background(color, MaterialTheme.shapes.small)
                            .border(1.dp, colors.outline, MaterialTheme.shapes.small)
                            .semantics { contentDescription = strings.gridCell(row + 1, col + 1, showLit || cell in state.tapped) }
                            .clickable(enabled = state.phase == BrainPhase.INPUT && cell !in state.tapped, role = Role.Button) { onTap(cell) },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (cell == state.wrongTap) Text("✕", style = MaterialTheme.typography.titleLarge, color = colors.onError)
                    }
                }
            }
        }
    }
}
