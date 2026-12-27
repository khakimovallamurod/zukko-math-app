package uz.matharena.engine

import kotlin.math.abs
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import uz.matharena.engine.brain.Anzan
import uz.matharena.engine.brain.DigitSpan
import uz.matharena.engine.brain.GridMemory
import uz.matharena.engine.brain.Ladder

class BrainTest {
    @Test
    fun anzanTasksFollowTheirLevel() {
        for (number in Anzan.levelRange) {
            val level = Anzan.level(number)
            val random = Random(number * 101)
            repeat(1000) {
                val task = Anzan.generate(level, random)
                val context = "daraja $number: ${task.numbers}"
                assertEquals(level.count, task.numbers.size, context)
                assertTrue(task.numbers.first() > 0, context)
                assertTrue(task.numbers.none { it == 0 }, context)
                val low = if (level.digits == 1) 1 else listOf(1, 10, 100)[level.digits - 1]
                val high = listOf(9, 99, 999)[level.digits - 1]
                assertTrue(task.numbers.all { abs(it) in low..high }, "Xona soni: $context")
                if (!level.subtraction) assertTrue(task.numbers.all { it > 0 }, context)
                assertTrue(task.numbers.zipWithNext().none { (a, b) -> a == b }, "Ketma-ket teng: $context")
                // Mustaqil hisob: oraliq yig'indilar manfiy emas, oxirgisi javob.
                var sum = 0
                for (n in task.numbers) {
                    sum += n
                    assertTrue(sum >= 0, "Manfiy oraliq yig'indi: $context")
                }
                assertEquals(sum, task.answer, context)
                assertEquals(sum, task.runningSums.last(), context)
            }
        }
    }

    @Test
    fun anzanLevelsGetHarder() {
        val levels = Anzan.levels
        assertEquals(3, levels.first().count)
        assertEquals(15, levels.maxOf { it.count })
        assertEquals(3, levels.maxOf { it.digits })
        assertEquals(1500L, levels.maxOf { it.flashMillis })
        assertEquals(400L, levels.minOf { it.flashMillis })
        assertTrue(levels.any { it.subtraction })
    }

    @Test
    fun digitSpanHasNoRepeatsOrRuns() {
        for (length in DigitSpan.lengths) {
            val random = Random(length)
            repeat(1000) {
                val digits = DigitSpan.generate(length, random)
                val context = "$length: $digits"
                assertEquals(length, digits.size, context)
                assertTrue(digits.all { it in 0..9 }, context)
                assertTrue(digits.zipWithNext().none { (a, b) -> a == b }, context)
                assertTrue(digits.windowed(3).none { (a, b, c) -> b - a == c - b && abs(b - a) == 1 }, context)
                assertEquals(digits.reversed(), DigitSpan.expected(digits, backward = true))
                assertEquals(digits, DigitSpan.expected(digits, backward = false))
            }
        }
    }

    @Test
    fun gridCellsAreDistinctAndInside() {
        for (number in GridMemory.levelRange) {
            val level = GridMemory.level(number)
            assertTrue(level.size in 3..6 && level.cells in 3..12)
            val random = Random(number)
            repeat(1000) {
                val cells = GridMemory.generate(level, random)
                assertEquals(level.cells, cells.size)
                assertTrue(cells.all { it in 0 until level.size * level.size })
            }
        }
    }

    @Test
    fun ladderClimbsAndStopsAfterTwoFails() {
        val ladder = Ladder(start = 3, levels = 3..12, downOnFail = false, maxFailsInRow = 2)
        ladder.onResult(true)
        ladder.onResult(true)
        assertEquals(5, ladder.level)
        assertEquals(4, ladder.best)
        ladder.onResult(false)
        assertEquals(5, ladder.level)
        assertFalse(ladder.finished)
        ladder.onResult(true)
        ladder.onResult(false)
        assertFalse(ladder.finished, "Xatolar ketma-ket emas")
        ladder.onResult(false)
        assertTrue(ladder.finished)
        assertEquals(5, ladder.best)
    }

    @Test
    fun ladderFinishesAtTopLevel() {
        val ladder = Ladder(start = 12, levels = 3..12, downOnFail = false, maxFailsInRow = 2)
        ladder.onResult(true)
        assertTrue(ladder.finished)
        assertEquals(12, ladder.best)
    }

    @Test
    fun anzanLadderGoesDownOnFail() {
        val ladder = Ladder(start = 1, levels = Anzan.levelRange, downOnFail = true)
        ladder.onResult(false)
        assertEquals(1, ladder.level, "Eng pastdan tushmaydi")
        ladder.onResult(true)
        ladder.onResult(true)
        ladder.onResult(false)
        assertEquals(2, ladder.level)
        assertEquals(2, ladder.best)
        assertFalse(ladder.finished)
    }
}
