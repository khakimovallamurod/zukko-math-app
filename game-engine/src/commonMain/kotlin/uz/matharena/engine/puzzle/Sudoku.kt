package uz.matharena.engine.puzzle

import kotlin.random.Random

/** Mini-sudoku o'lchamlari: 4×4 (2×2 blok), 6×6 (2×3), 9×9 (3×3). */
enum class SudokuSize(val n: Int, val boxRows: Int, val boxCols: Int, val defaultClues: Int) {
    FOUR(4, 2, 2, 6),
    SIX(6, 2, 3, 16),
    NINE(9, 3, 3, 32);

    val cells: Int get() = n * n
}

/** [givens] — 0 bo'sh katak. [solution] — yagona yechim. */
class SudokuPuzzle(val size: SudokuSize, val givens: List<Int>, val solution: List<Int>) {
    init {
        require(givens.size == size.cells && solution.size == size.cells)
    }

    fun isGiven(index: Int): Boolean = givens[index] != 0

    /** Qatori, ustuni yoki blokida takrorlangan kataklar (0 hisobga olinmaydi). */
    fun conflicts(grid: List<Int>): Set<Int> = Sudoku.conflicts(size, grid)

    fun isSolved(grid: List<Int>): Boolean = grid == solution
}

object Sudoku {
    fun generate(size: SudokuSize, random: Random, clues: Int = size.defaultClues): SudokuPuzzle {
        val solution = IntArray(size.cells)
        check(fill(size, solution, random)) { "To'liq panjara yaratilmadi" }
        val puzzle = solution.copyOf()
        var filled = size.cells
        for (index in (0 until size.cells).shuffled(random)) {
            if (filled <= clues) break
            val saved = puzzle[index]
            puzzle[index] = 0
            if (countSolutions(size, puzzle.copyOf(), limit = 2) == 1) filled-- else puzzle[index] = saved
        }
        return SudokuPuzzle(size, puzzle.toList(), solution.toList())
    }

    fun conflicts(size: SudokuSize, grid: List<Int>): Set<Int> {
        val result = mutableSetOf<Int>()
        for (a in grid.indices) {
            if (grid[a] == 0) continue
            for (b in a + 1 until grid.size) {
                if (grid[a] == grid[b] && sameUnit(size, a, b)) {
                    result += a
                    result += b
                }
            }
        }
        return result
    }

    /** Yechimlar soni, [limit] dan oshsa to'xtaydi. */
    fun countSolutions(size: SudokuSize, grid: IntArray, limit: Int): Int {
        val cell = bestEmptyCell(size, grid) ?: return 1
        if (cell.second.isEmpty()) return 0
        var count = 0
        for (value in cell.second) {
            grid[cell.first] = value
            count += countSolutions(size, grid, limit - count)
            if (count >= limit) break
        }
        grid[cell.first] = 0
        return count
    }

    private fun fill(size: SudokuSize, grid: IntArray, random: Random): Boolean {
        val cell = bestEmptyCell(size, grid) ?: return true
        for (value in cell.second.shuffled(random)) {
            grid[cell.first] = value
            if (fill(size, grid, random)) return true
        }
        grid[cell.first] = 0
        return false
    }

    /** Eng kam nomzodli bo'sh katak va uning nomzodlari; bo'sh katak yo'q bo'lsa `null`. */
    private fun bestEmptyCell(size: SudokuSize, grid: IntArray): Pair<Int, List<Int>>? {
        var best: Pair<Int, List<Int>>? = null
        for (index in grid.indices) {
            if (grid[index] != 0) continue
            val candidates = (1..size.n).filter { canPlace(size, grid, index, it) }
            if (best == null || candidates.size < best.second.size) best = index to candidates
            if (candidates.isEmpty()) break
        }
        return best
    }

    /** Har katak uchun bir qator, ustun yoki blokdagi qo'shni kataklar. */
    private val peers: Map<SudokuSize, List<IntArray>> = SudokuSize.entries.associateWith { size ->
        List(size.cells) { i -> (0 until size.cells).filter { it != i && sameUnit(size, i, it) }.toIntArray() }
    }

    private fun canPlace(size: SudokuSize, grid: IntArray, index: Int, value: Int): Boolean =
        peers.getValue(size)[index].none { grid[it] == value }

    private fun sameUnit(size: SudokuSize, a: Int, b: Int): Boolean {
        val n = size.n
        val ra = a / n
        val ca = a % n
        val rb = b / n
        val cb = b % n
        return ra == rb || ca == cb || (ra / size.boxRows == rb / size.boxRows && ca / size.boxCols == cb / size.boxCols)
    }
}
