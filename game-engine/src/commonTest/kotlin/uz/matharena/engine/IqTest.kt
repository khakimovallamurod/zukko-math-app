package uz.matharena.engine

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import uz.matharena.core.model.Difficulty
import uz.matharena.engine.brain.InkColor
import uz.matharena.engine.brain.Schulte
import uz.matharena.engine.brain.Stroop
import uz.matharena.engine.brain.StroopItem
import uz.matharena.engine.iq.Cell
import uz.matharena.engine.iq.Figure
import uz.matharena.engine.iq.IqKind
import uz.matharena.engine.iq.IqPuzzle
import uz.matharena.engine.iq.IqPuzzles

/**
 * IQ masalalari: har tur va har qiyinlikda 1000 tadan. Javob generatordan mustaqil yechuvchi bilan topiladi
 * va aynan bitta variant to'g'ri bo'lishi tekshiriladi.
 */
class IqTest {
    @Test
    fun everyPuzzleHasExactlyOneCorrectOption() {
        for (kind in IqKind.entries) {
            for (difficulty in Difficulty.entries) {
                val random = Random(kind.ordinal * 100 + difficulty.ordinal)
                repeat(1000) {
                    val puzzle = IqPuzzles.generate(kind, difficulty, random)
                    val context = "$kind/$difficulty: $puzzle"
                    assertEquals(kind, puzzle.kind, context)
                    assertEquals(listOf(puzzle.answerIndex), IndependentIqSolver.correct(puzzle), context)
                    checkShape(puzzle, context)
                }
            }
        }
    }

    private fun checkShape(puzzle: IqPuzzle, context: String) {
        when (puzzle) {
            is IqPuzzle.Matrix -> {
                assertEquals(8, puzzle.cells.size, context)
                assertEquals(4, puzzle.options.toSet().size, context)
                val varying = varyingAttributes(puzzle.cells)
                val expected = when (puzzle.difficulty) {
                    Difficulty.EASY -> 1
                    Difficulty.MEDIUM -> 2
                    Difficulty.HARD -> 3
                }
                assertEquals(expected, varying, "O'zgaruvchi belgilar soni: $context")
            }
            is IqPuzzle.OddOneOut -> assertEquals(if (puzzle.difficulty == Difficulty.EASY) 4 else 5, puzzle.items.size, context)
            is IqPuzzle.Rotation -> {
                val cells = when (puzzle.difficulty) {
                    Difficulty.EASY -> 4
                    Difficulty.MEDIUM -> 5
                    Difficulty.HARD -> 6
                }
                assertEquals(cells, puzzle.base.cells.size, context)
                assertTrue(puzzle.options.all { it.cells.size == cells }, context)
                assertEquals(4, puzzle.options.toSet().size, context)
                assertTrue(puzzle.options[puzzle.answerIndex] != puzzle.base, "Javob burilmagan bo'lmasligi kerak: $context")
            }
            is IqPuzzle.Analogy -> {
                assertEquals(4, puzzle.options.toSet().size, context)
                assertTrue(puzzle.a != puzzle.b && puzzle.a != puzzle.c, context)
            }
        }
    }

    private fun varyingAttributes(cells: List<Figure>): Int =
        listOf(cells.map { it.shape }.toSet(), cells.map { it.color }.toSet(), cells.map { it.count }.toSet()).count { it.size > 1 }

    @Test
    fun schulteIsAPermutation() {
        for (size in Schulte.sizes) {
            val random = Random(size)
            repeat(1000) {
                val cells = Schulte.generate(size, random)
                assertEquals((1..size * size).toList(), cells.sorted())
            }
        }
        assertEquals(3, Schulte.sizeForGrade(1))
        assertEquals(4, Schulte.sizeForGrade(5))
        assertEquals(5, Schulte.sizeForGrade(11))
    }

    @Test
    fun stroopItemsChangeAndAreMostlyIncongruent() {
        val random = Random(4)
        var previous: StroopItem? = null
        var congruent = 0
        repeat(1000) {
            val item = Stroop.next(previous, random)
            assertTrue(item.ink != previous?.ink, "Ketma-ket bir xil rang: $previous → $item")
            if (item.congruent) congruent++
            previous = item
        }
        assertTrue(congruent in 100..400, "Mos keladiganlar: $congruent / 1000")
        assertEquals(InkColor.entries.size, 4)
        assertEquals(0, Stroop.score(3, 7))
        assertEquals(5, Stroop.score(8, 3))
    }
}

/** Generator kodidan foydalanmaydigan yechuvchi. */
private object IndependentIqSolver {
    fun correct(puzzle: IqPuzzle): List<Int> = when (puzzle) {
        is IqPuzzle.Matrix -> puzzle.options.indices.filter { matrixOk(puzzle.cells + puzzle.options[it]) }
        is IqPuzzle.OddOneOut -> puzzle.items.indices.filter { i -> oddAt(puzzle.items, i) }
        is IqPuzzle.Rotation -> puzzle.options.indices.filter { sameUpToRotation(puzzle.base.cells, puzzle.options[it].cells) }
        is IqPuzzle.Analogy -> puzzle.options.indices.filter { analogyOk(puzzle.a, puzzle.b, puzzle.c, puzzle.options[it]) }
    }

    private val properties: List<(Figure) -> Any> = listOf({ it.shape }, { it.color }, { it.count })

    private fun matrixOk(grid: List<Figure>): Boolean = properties.all { property ->
        val g = Array(3) { r -> Array(3) { c -> property(grid[r * 3 + c]) } }
        val rowsSame = (0..2).all { r -> g[r][0] == g[r][1] && g[r][1] == g[r][2] }
        val colsSame = (0..2).all { c -> g[0][c] == g[1][c] && g[1][c] == g[2][c] }
        val firstRow = setOf(g[0][0], g[0][1], g[0][2])
        val latin = firstRow.size == 3 &&
            (0..2).all { r -> setOf(g[r][0], g[r][1], g[r][2]) == firstRow } &&
            (0..2).all { c -> setOf(g[0][c], g[1][c], g[2][c]) == firstRow }
        rowsSame || colsSame || latin
    }

    private fun oddAt(items: List<Figure>, i: Int): Boolean = properties.any { property ->
        val rest = items.indices.filter { it != i }.map { property(items[it]) }
        rest.distinct().size == 1 && property(items[i]) != rest.first()
    }

    private fun normalize(cells: Collection<Cell>): Set<Pair<Int, Int>> {
        val minX = cells.minOf { it.x }
        val minY = cells.minOf { it.y }
        return cells.map { (it.x - minX) to (it.y - minY) }.toSet()
    }

    private fun sameUpToRotation(base: Set<Cell>, option: Set<Cell>): Boolean {
        var current = base.toList()
        repeat(4) {
            if (normalize(current) == normalize(option)) return true
            current = current.map { Cell(it.y, -it.x) }
        }
        return false
    }

    private fun analogyOk(a: Figure, b: Figure, c: Figure, option: Figure): Boolean = properties.all { property ->
        if (property(a) == property(b)) property(option) == property(c) else property(option) == property(b)
    }
}

