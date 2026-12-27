package uz.matharena.games.sudoku

import uz.matharena.core.audio.SoundEffect
import uz.matharena.designsystem.components.Confetti
import uz.matharena.designsystem.components.GameMusic
import uz.matharena.designsystem.components.PlaySoundOnce
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.matharena.designsystem.components.BackTopBar
import uz.matharena.designsystem.components.LoadingView
import uz.matharena.designsystem.components.PrimaryButton
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.engine.puzzle.SudokuSize
import uz.matharena.games.common.PuzzleSolved

@Composable
fun SudokuScreen(viewModel: SudokuViewModel, onExit: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val strings = MathArena.strings
    val puzzle = state.puzzle
    GameMusic()
    Column(Modifier.fillMaxSize()) {
        BackTopBar(strings.gameTitle("sudoku"), onBack = onExit)
        when {
            state.size == null -> SizeChooser { viewModel.onIntent(SudokuIntent.Start(it)) }
            state.generating || puzzle == null -> LoadingView()
            else -> Column(
                Modifier.verticalScroll(rememberScrollState()).padding(MathArena.dimensions.screenPadding),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("⏱ " + strings.elapsed(state.elapsedMillis / 1000), style = MaterialTheme.typography.titleLarge)
                Grid(state, onSelect = { viewModel.onIntent(SudokuIntent.Select(it)) })
                if (state.solved) {
                    PuzzleSolved(
                        outcome = state.outcome,
                        saveStatus = state.saveStatus,
                        primaryLabel = strings.playAgain,
                        onPrimary = { viewModel.onIntent(SudokuIntent.ChooseSize) },
                        onHome = onExit,
                    )
                } else {
                    NumberPad(puzzle.size.n, onNumber = { viewModel.onIntent(SudokuIntent.Enter(it)) }, onErase = { viewModel.onIntent(SudokuIntent.Erase) })
                }
            }
        }
    }
}

@Composable
private fun SizeChooser(onChoose: (SudokuSize) -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(MathArena.dimensions.screenPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(MathArena.strings.chooseSize, style = MaterialTheme.typography.headlineSmall)
        SudokuSize.entries.forEach { size -> PrimaryButton("${size.n} × ${size.n}", onClick = { onChoose(size) }) }
    }
}

@Composable
private fun Grid(state: SudokuState, onSelect: (Int) -> Unit) {
    val puzzle = state.puzzle ?: return
    val size = puzzle.size
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().aspectRatio(1f).border(3.dp, colors.onBackground).padding(3.dp),
    ) {
        for (row in 0 until size.n) {
            if (row > 0 && row % size.boxRows == 0) Spacer(Modifier.height(3.dp))
            Row(Modifier.weight(1f)) {
                for (col in 0 until size.n) {
                    if (col > 0 && col % size.boxCols == 0) Spacer(Modifier.width(3.dp))
                    val index = row * size.n + col
                    val value = state.grid[index]
                    val given = puzzle.isGiven(index)
                    val conflict = index in state.conflicts
                    val selected = state.selected == index
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .border(0.5.dp, colors.outline)
                            .background(if (selected) colors.primaryContainer else colors.surface)
                            .semantics {
                                this.selected = selected
                                contentDescription = "${row + 1}, ${col + 1}: " + if (value == 0) "—" else value.toString()
                            }
                            .clickable(enabled = !given && !state.solved, role = Role.Button) { onSelect(index) },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (value != 0) {
                            Text(
                                value.toString(),
                                style = if (size == SudokuSize.NINE) MaterialTheme.typography.titleMedium else MaterialTheme.typography.headlineMedium,
                                fontWeight = if (given) FontWeight.Black else FontWeight.SemiBold,
                                // Xato faqat rang bilan emas, tagiga chiziq bilan ham belgilanadi.
                                textDecoration = if (conflict) TextDecoration.Underline else null,
                                color = when {
                                    conflict -> colors.error
                                    given -> colors.onSurface
                                    else -> colors.primary
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NumberPad(n: Int, onNumber: (Int) -> Unit, onErase: () -> Unit) {
    val perRow = if (n > 6) 5 else n
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        (1..n).chunked(perRow).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { number ->
                    Button(onClick = { onNumber(number) }, modifier = Modifier.weight(1f).heightIn(min = MathArena.dimensions.buttonHeight)) {
                        Text(number.toString(), style = MaterialTheme.typography.headlineSmall)
                    }
                }
                repeat(perRow - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        OutlinedButton(onClick = onErase, modifier = Modifier.fillMaxWidth().heightIn(min = MathArena.dimensions.buttonHeight)) {
            Text(MathArena.strings.erase, style = MaterialTheme.typography.titleMedium)
        }
    }
}
