package uz.matharena.games.brain

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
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
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.engine.game.GameId
import uz.matharena.engine.iq.IqPuzzle

@Composable
fun IqScreen(viewModel: IqViewModel, onExit: () -> Unit, workout: WorkoutStep? = null) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    GameMusic()
    val strings = MathArena.strings
    val playing = state.phase == BrainPhase.INPUT || state.phase == BrainPhase.FEEDBACK
    val requestExit = rememberExitGuard(playing, onExit)
    Column(Modifier.fillMaxSize()) {
        BackTopBar(brainTitle(GameId.IQ.key, workout), onBack = requestExit)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(MathArena.dimensions.screenPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            when (state.phase) {
                BrainPhase.INTRO -> BrainIntro(
                    gameId = GameId.IQ.key,
                    text = strings.iqIntro,
                    record = state.record.takeIf { it > 0 }?.let(strings::brainLevel),
                ) {
                    PrimaryButton(strings.brainStart, { viewModel.onIntent(IqIntent.Start) })
                }
                BrainPhase.FINISHED -> BrainFinished(
                    resultText = state.outcome?.best?.let { if (it > 0) strings.brainResultLevel(it) else strings.brainNoResult } ?: "",
                    outcome = state.outcome,
                    saveStatus = state.saveStatus,
                    onAgain = { viewModel.onIntent(IqIntent.Again) },
                    onHome = onExit,
                    workout = workout,
                )
                else -> {
                    val puzzle = state.puzzle ?: return@Column
                    Text(
                        strings.questionProgress(state.index + 1, state.total) + " · " + strings.brainLevel(state.level),
                        style = MaterialTheme.typography.titleMedium,
                        color = MathArena.extraColors.muted,
                    )
                    Text(strings.iqPrompt(puzzle.kind.ordinal), style = MaterialTheme.typography.titleLarge)
                    PuzzleBody(puzzle)
                    Options(puzzle, state.chosen, onChoose = { viewModel.onIntent(IqIntent.Choose(it)) })
                    if (state.phase == BrainPhase.FEEDBACK) {
                        BrainFeedback(state.chosen == puzzle.answerIndex, onNext = { viewModel.onIntent(IqIntent.Next) })
                    }
                }
            }
        }
    }
}

/** Masalaning savol qismi (variantlardan tashqari). Ortiqchasini topishda rasmlarning o'zi variant. */
@Composable
private fun PuzzleBody(puzzle: IqPuzzle) {
    when (puzzle) {
        is IqPuzzle.Matrix -> Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (row in 0..2) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (col in 0..2) {
                            val index = row * 3 + col
                            Box(
                                Modifier.weight(1f).aspectRatio(1f),
                                contentAlignment = Alignment.Center,
                            ) {
                                val figure = puzzle.cells.getOrNull(index)
                                if (figure != null) {
                                    FigureView(figure, Modifier.fillMaxSize().padding(6.dp))
                                } else {
                                    Text("?", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        }
        is IqPuzzle.Analogy -> Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                LabeledFigure("A") { FigureView(puzzle.a, it) }
                Text("→", style = MaterialTheme.typography.headlineSmall)
                LabeledFigure("B") { FigureView(puzzle.b, it) }
                Text("   ", style = MaterialTheme.typography.headlineSmall)
                LabeledFigure("C") { FigureView(puzzle.c, it) }
                Text("→ ?", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
            }
        }
        is IqPuzzle.Rotation -> Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            PolyominoView(puzzle.base, cellsPerSide(puzzle), description = "", modifier = Modifier.size(140.dp).padding(8.dp))
        }
        is IqPuzzle.OddOneOut -> Unit
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.LabeledFigure(label: String, content: @Composable (Modifier) -> Unit) {
    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.titleSmall, color = MathArena.extraColors.muted)
        content(Modifier.fillMaxWidth())
    }
}

private fun cellsPerSide(puzzle: IqPuzzle.Rotation): Int =
    (puzzle.options + puzzle.base).maxOf { maxOf(it.width, it.height) }

@Composable
private fun Options(puzzle: IqPuzzle, chosen: Int?, onChoose: (Int) -> Unit) {
    val strings = MathArena.strings
    val count = puzzle.optionCount
    val perRow = if (count == 5) 3 else 2
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        (0 until count).chunked(perRow).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { index ->
                    val border = when {
                        chosen == null -> BorderStroke(2.dp, MaterialTheme.colorScheme.outline)
                        index == puzzle.answerIndex -> BorderStroke(5.dp, MathArena.extraColors.success)
                        index == chosen -> BorderStroke(5.dp, MaterialTheme.colorScheme.error)
                        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    }
                    OutlinedCard(
                        onClick = { onChoose(index) },
                        enabled = chosen == null,
                        border = border,
                        modifier = Modifier.weight(1f).aspectRatio(1f),
                    ) {
                        Box(Modifier.fillMaxSize().padding(10.dp), contentAlignment = Alignment.Center) {
                            when (puzzle) {
                                is IqPuzzle.Matrix -> FigureView(puzzle.options[index], Modifier.fillMaxSize())
                                is IqPuzzle.Analogy -> FigureView(puzzle.options[index], Modifier.fillMaxSize())
                                is IqPuzzle.OddOneOut -> FigureView(puzzle.items[index], Modifier.fillMaxSize())
                                is IqPuzzle.Rotation -> PolyominoView(
                                    puzzle.options[index],
                                    cellsPerSide(puzzle),
                                    description = strings.iqOption(index + 1),
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }
                    }
                }
                repeat(perRow - row.size) { androidx.compose.foundation.layout.Spacer(Modifier.weight(1f)) }
            }
        }
    }
}
