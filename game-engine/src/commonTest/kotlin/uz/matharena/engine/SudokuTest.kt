package uz.matharena.engine

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import uz.matharena.engine.puzzle.Sudoku
import uz.matharena.engine.puzzle.SudokuSize

class SudokuTest {
    private val samples = mapOf(SudokuSize.FOUR to 200, SudokuSize.SIX to 100, SudokuSize.NINE to 20)

    @Test
    fun generatedPuzzlesHaveUniqueValidSolution() {
        for ((size, count) in samples) {
            val random = Random(size.ordinal + 1)
            repeat(count) {
                val puzzle = Sudoku.generate(size, random)
                val context = "$size: ${puzzle.givens}"
                assertTrue(Sudoku.conflicts(size, puzzle.solution).isEmpty(), "Yechimda takror: $context")
                assertTrue(puzzle.solution.all { it in 1..size.n }, context)
                assertTrue(Sudoku.conflicts(size, puzzle.givens).isEmpty(), context)
                puzzle.givens.forEachIndexed { i, v -> if (v != 0) assertEquals(puzzle.solution[i], v, context) }
                assertEquals(1, Sudoku.countSolutions(size, puzzle.givens.toIntArray(), limit = 2), "Yagona emas: $context")
                assertTrue(puzzle.givens.count { it != 0 } in size.defaultClues..size.defaultClues + 4, context)
            }
        }
    }

    @Test
    fun conflictsAreDetected() {
        val size = SudokuSize.FOUR
        val grid = listOf(
            1, 0, 0, 1,
            0, 0, 0, 0,
            0, 0, 0, 0,
            2, 0, 0, 0,
        )
        assertEquals(setOf(0, 3), Sudoku.conflicts(size, grid))
        val boxClash = listOf(
            3, 0, 0, 0,
            0, 3, 0, 0,
            0, 0, 0, 0,
            0, 0, 0, 0,
        )
        assertEquals(setOf(0, 5), Sudoku.conflicts(size, boxClash))
    }

    @Test
    fun puzzleReportsSolved() {
        val puzzle = Sudoku.generate(SudokuSize.FOUR, Random(3))
        assertTrue(puzzle.isSolved(puzzle.solution))
        assertTrue(!puzzle.isSolved(puzzle.givens))
    }
}
