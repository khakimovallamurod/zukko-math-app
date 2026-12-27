package uz.matharena.games.tangram

import uz.matharena.core.audio.SoundEffect
import uz.matharena.designsystem.components.Confetti
import uz.matharena.designsystem.components.GameMusic
import uz.matharena.designsystem.components.PlaySoundOnce
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.matharena.designsystem.components.BackTopBar
import uz.matharena.designsystem.components.Images
import uz.matharena.designsystem.theme.MathArena
import uz.matharena.engine.puzzle.Tangram
import uz.matharena.engine.puzzle.TangramBoard
import uz.matharena.engine.puzzle.TangramPiece
import uz.matharena.engine.puzzle.TriCell
import uz.matharena.games.common.PuzzleSolved

/** Bo'laklar ranglari (ranglarga qo'shimcha ravishda har bo'lak shakli bilan ham farqlanadi). */
private val pieceColors = mapOf(
    TangramPiece.L1 to Color(0xFF5B4BDB),
    TangramPiece.L2 to Color(0xFF22B573),
    TangramPiece.M to Color(0xFFFFB020),
    TangramPiece.S1 to Color(0xFFF0616D),
    TangramPiece.S2 to Color(0xFF29B6F6),
    TangramPiece.SQ to Color(0xFF8D6E63),
    TangramPiece.PL to Color(0xFFAB47BC),
)

@Composable
fun TangramScreen(viewModel: TangramViewModel, onExit: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val strings = MathArena.strings
    val board = state.board
    val levelIndex = state.levelIndex
    GameMusic()
    Column(Modifier.fillMaxSize()) {
        if (board == null || levelIndex == null) {
            BackTopBar(strings.gameTitle("tangram"), onBack = onExit)
            LevelList(state.solvedLevels, onOpen = { viewModel.onIntent(TangramIntent.OpenLevel(it)) })
            return@Column
        }
        BackTopBar(
            strings.tangramLevelName(board.level.id),
            onBack = { if (state.singleLevel) onExit() else viewModel.onIntent(TangramIntent.BackToLevels) },
        )
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(MathArena.dimensions.screenPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BoardCanvas(board, onTap = { x, y -> viewModel.onIntent(TangramIntent.TapCell(x, y)) })
            if (board.isComplete) {
                val hasNext = levelIndex + 1 < Tangram.levels.size
                PuzzleSolved(
                    outcome = state.outcome,
                    saveStatus = state.saveStatus,
                    primaryLabel = when {
                        state.singleLevel -> strings.continueAction
                        hasNext -> strings.nextLevel
                        else -> strings.levelsTitle
                    },
                    onPrimary = {
                        when {
                            state.singleLevel -> onExit()
                            hasNext -> viewModel.onIntent(TangramIntent.OpenLevel(levelIndex + 1))
                            else -> viewModel.onIntent(TangramIntent.BackToLevels)
                        }
                    },
                    onHome = onExit,
                )
            } else {
                Text(strings.tangramHint, style = MaterialTheme.typography.bodyMedium)
                if (state.lastMoveRejected) {
                    Text(strings.pieceDoesNotFit, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.error)
                }
                Tray(state, board, onSelect = { viewModel.onIntent(TangramIntent.SelectPiece(it)) })
                OutlinedButton(
                    onClick = { viewModel.onIntent(TangramIntent.Rotate) },
                    enabled = state.selectedPiece != null,
                    modifier = Modifier.fillMaxWidth().height(MathArena.dimensions.buttonHeight),
                ) { Text("⟳ " + strings.rotate, style = MaterialTheme.typography.titleMedium) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LevelList(solved: Set<String>, onOpen: (Int) -> Unit) {
    val strings = MathArena.strings
    FlowRow(
        Modifier.padding(MathArena.dimensions.screenPadding),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Tangram.levels.forEachIndexed { index, level ->
            Card(
                onClick = { onOpen(index) },
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Silhouette(level.target, level.width, level.height, MaterialTheme.colorScheme.primary, Modifier.size(96.dp))
                    Text("${index + 1}. ${strings.tangramLevelName(level.id)}", style = MaterialTheme.typography.titleMedium)
                    if (TangramViewModel.stageId(level.id) in solved) {
                        Image(Images.star, contentDescription = strings.solved, modifier = Modifier.size(24.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun BoardCanvas(board: TangramBoard, onTap: (Int, Int) -> Unit) {
    val level = board.level
    val outline = MaterialTheme.colorScheme.surfaceVariant
    val description = MathArena.strings.tangramLevelName(level.id)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val unit = maxWidth / level.width.coerceAtLeast(4)
        Canvas(
            Modifier
                .size(unit * level.width, unit * level.height)
                .semantics { contentDescription = description }
                .pointerInput(level.id) {
                    detectTapGestures { offset ->
                        val cell = size.width.toFloat() / level.width
                        onTap((offset.x / cell).toInt(), (offset.y / cell).toInt())
                    }
                },
        ) {
            val cell = size.width / level.width
            level.target.forEach { drawTriangle(it, cell, outline) }
            board.placed.values.forEach { placement ->
                val color = pieceColors.getValue(placement.piece)
                placement.cells.forEach { drawTriangle(it, cell, color) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Tray(state: TangramState, board: TangramBoard, onSelect: (TangramPiece) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TangramPiece.entries.filter { it !in board.placed }.forEach { piece ->
            val selected = piece == state.selectedPiece
            val shape = piece.orientations[state.orientationOf(piece)]
            val cells = Tangram.cells(shape)
            Silhouette(
                cells,
                width = shape.maxOf { it.first },
                height = shape.maxOf { it.second },
                color = pieceColors.getValue(piece),
                modifier = Modifier
                    .size(64.dp)
                    .border(if (selected) 3.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                    .semantics { this.selected = selected; contentDescription = piece.name }
                    .clickable(role = Role.RadioButton) { onSelect(piece) }
                    .padding(6.dp),
            )
        }
    }
}

@Composable
private fun Silhouette(cells: Set<TriCell>, width: Int, height: Int, color: Color, modifier: Modifier) {
    Canvas(modifier) {
        val cell = minOf(size.width / width, size.height / height)
        cells.forEach { drawTriangle(it, cell, color) }
    }
}

private fun DrawScope.drawTriangle(cell: TriCell, unit: Float, color: Color) {
    val x = cell.x * unit
    val y = cell.y * unit
    val center = Offset(x + unit / 2, y + unit / 2)
    val (a, b) = when (cell.quarter) {
        0 -> Offset(x, y) to Offset(x + unit, y)
        1 -> Offset(x + unit, y) to Offset(x + unit, y + unit)
        2 -> Offset(x + unit, y + unit) to Offset(x, y + unit)
        else -> Offset(x, y + unit) to Offset(x, y)
    }
    val path = Path().apply {
        moveTo(a.x, a.y)
        lineTo(b.x, b.y)
        lineTo(center.x, center.y)
        close()
    }
    // Yonma-yon uchburchaklar orasida ingichka chiziq qolmasligi uchun bir oz kattaroq chizamiz.
    drawPath(path, color)
    drawPath(path, color, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 0.8f))
}

