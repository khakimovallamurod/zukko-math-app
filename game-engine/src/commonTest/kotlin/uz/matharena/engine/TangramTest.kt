package uz.matharena.engine

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import uz.matharena.engine.puzzle.Tangram
import uz.matharena.engine.puzzle.TangramBoard
import uz.matharena.engine.puzzle.TangramPiece

class TangramTest {
    @Test
    fun piecesCoverTheClassicSquare() {
        assertEquals(64, TangramPiece.entries.sumOf { Tangram.cells(it.shape).size })
        assertEquals(16, Tangram.cells(TangramPiece.L1.shape).size)
        assertEquals(8, Tangram.cells(TangramPiece.M.shape).size)
        assertEquals(4, Tangram.cells(TangramPiece.S1.shape).size)
        assertEquals(4, TangramPiece.PL.orientations.size, "parallelogramm 180° simmetrik: 2 burilish × 2 ag‘darish")
        assertEquals(1, TangramPiece.SQ.orientations.size, "romb 90° burilganda o‘zgarmaydi")
        assertEquals(4, TangramPiece.L1.orientations.size)
    }

    @Test
    fun everyLevelIsAValidExactCover() {
        assertEquals(5, Tangram.levels.size)
        for (level in Tangram.levels) {
            assertEquals(TangramPiece.entries.toSet(), level.solution.map { it.piece }.toSet(), level.id)
            assertEquals(64, level.solution.sumOf { it.cells.size }, level.id)
            assertEquals(64, level.target.size, "${level.id}: bo'laklar ustma-ust tushmasligi kerak")
            assertTrue(level.target.all { it.x in 0 until level.width && it.y in 0 until level.height }, level.id)
            for (placement in level.solution) {
                assertTrue(
                    Tangram.cells(Tangram.normalize(placement.vertices)) in placement.piece.orientations.map { Tangram.cells(it) },
                    "${level.id}: ${placement.piece} ruxsat etilgan holatda emas",
                )
            }
        }
    }

    @Test
    fun boardAcceptsSolutionAndRejectsBadMoves() {
        for (level in Tangram.levels) {
            var board = TangramBoard(level)
            for (placement in level.solution) {
                val normalized = Tangram.normalize(placement.vertices)
                val orientation = placement.piece.orientations.indexOfFirst { Tangram.cells(it) == Tangram.cells(normalized) }
                val x = placement.vertices.minOf { it.first }
                val y = placement.vertices.minOf { it.second }
                board = assertNotNull(board.place(placement.piece, orientation, x, y), "${level.id}: ${placement.piece}")
            }
            assertTrue(board.isComplete, level.id)
        }
        val square = Tangram.levels.first()
        val one = assertNotNull(TangramBoard(square).place(TangramPiece.SQ, 0, 0, 1))
        assertNull(one.place(TangramPiece.SQ, 0, 0, 1), "bir bo'lak ikki marta qo'yilmaydi")
        assertNull(one.place(TangramPiece.S2, 0, 0, 1), "ustma-ust")
        assertNull(TangramBoard(square).place(TangramPiece.L1, 0, 3, 3), "nishondan tashqari")
        assertEquals(TangramPiece.SQ, one.pieceAt(1, 1))
        assertNull(one.remove(TangramPiece.SQ).pieceAt(1, 1))
    }
}
