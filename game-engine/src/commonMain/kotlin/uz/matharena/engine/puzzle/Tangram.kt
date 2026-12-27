package uz.matharena.engine.puzzle

/**
 * Tangram: maydon birlik kvadratlarga, har kvadrat diagonallari bo'yicha 4 ta chorak-uchburchakka bo'linadi
 * ([quarter]: 0 — tepa, 1 — o'ng, 2 — past, 3 — chap). Klassik 7 bo'lak shu uchburchaklardan tuziladi;
 * bo'laklar 90° ga buriladi (parallelogramm ag'dariladi ham) va butun qadamlar bilan suriladi.
 */
data class TriCell(val x: Int, val y: Int, val quarter: Int)

typealias Point = Pair<Int, Int>

/** Klassik tangram (4×4 kvadratdan) bo'laklari. */
enum class TangramPiece(val shape: List<Point>, val canFlip: Boolean = false) {
    L1(listOf(0 to 0, 4 to 0, 2 to 2)),
    L2(listOf(0 to 0, 2 to 2, 0 to 4)),
    M(listOf(4 to 2, 4 to 4, 2 to 4)),
    S1(listOf(4 to 0, 4 to 2, 3 to 1)),
    S2(listOf(2 to 2, 3 to 3, 1 to 3)),
    SQ(listOf(2 to 2, 3 to 1, 4 to 2, 3 to 3)),
    PL(listOf(0 to 4, 1 to 3, 3 to 3, 2 to 4), canFlip = true);

    /** Takrorlanmaydigan holatlar (burish va kerak bo'lsa ag'darish), har biri (0,0) burchakka siljitilgan. */
    val orientations: List<List<Point>> by lazy {
        val bases = listOf(shape) + if (canFlip) listOf(shape.map { (x, y) -> -x to y }) else emptyList()
        val seen = mutableSetOf<Set<TriCell>>()
        buildList {
            for (base in bases) {
                var current = base
                repeat(4) {
                    current = current.map { (x, y) -> -y to x }
                    val normalized = Tangram.normalize(current)
                    if (seen.add(Tangram.cells(normalized))) add(normalized)
                }
            }
        }
    }
}

data class TangramPlacement(val piece: TangramPiece, val vertices: List<Point>) {
    val cells: Set<TriCell> by lazy { Tangram.cells(vertices) }
}

/** Bosqich: [solution] — 7 bo'lakning bitta to'g'ri joylashuvi; nishon shakli shulardan olinadi. */
class TangramLevel(val id: String, val width: Int, val height: Int, val solution: List<TangramPlacement>) {
    val target: Set<TriCell> = solution.flatMap { it.cells }.toSet()
}

object Tangram {
    /** Chorak-uchburchak ichidagi nuqta (markazga yaqin, chegaradan uzoq). */
    private val probes = mapOf(0 to (0.5 to 0.2), 1 to (0.8 to 0.5), 2 to (0.5 to 0.8), 3 to (0.2 to 0.5))

    fun normalize(polygon: List<Point>): List<Point> {
        val minX = polygon.minOf { it.first }
        val minY = polygon.minOf { it.second }
        return polygon.map { (x, y) -> x - minX to y - minY }
    }

    fun translate(polygon: List<Point>, dx: Int, dy: Int): List<Point> = polygon.map { (x, y) -> x + dx to y + dy }

    fun cells(polygon: List<Point>): Set<TriCell> {
        val result = mutableSetOf<TriCell>()
        for (x in polygon.minOf { it.first } until polygon.maxOf { it.first }) {
            for (y in polygon.minOf { it.second } until polygon.maxOf { it.second }) {
                for ((quarter, probe) in probes) {
                    if (contains(polygon, x + probe.first, y + probe.second)) result += TriCell(x, y, quarter)
                }
            }
        }
        return result
    }

    private fun contains(polygon: List<Point>, px: Double, py: Double): Boolean {
        var inside = false
        for (i in polygon.indices) {
            val (x1, y1) = polygon[i]
            val (x2, y2) = polygon[(i + 1) % polygon.size]
            if ((y1 > py) != (y2 > py)) {
                val xi = x1 + (py - y1) * (x2 - x1) / (y2 - y1).toDouble()
                if (px < xi) inside = !inside
            }
        }
        return inside
    }

    /** Yechuvchi bilan tekshirilgan 5 bosqich (tools/tangram yordamida tanlangan). */
    val levels: List<TangramLevel> = listOf(
        TangramLevel(
            "square", width = 4, height = 4,
            solution = listOf(
                TangramPlacement(TangramPiece.L1, listOf(4 to 0, 4 to 4, 2 to 2)),
                TangramPlacement(TangramPiece.L2, listOf(4 to 0, 2 to 2, 0 to 0)),
                TangramPlacement(TangramPiece.M, listOf(2 to 4, 0 to 4, 0 to 2)),
                TangramPlacement(TangramPiece.S1, listOf(3 to 3, 1 to 3, 2 to 2)),
                TangramPlacement(TangramPiece.S2, listOf(1 to 1, 0 to 2, 0 to 0)),
                TangramPlacement(TangramPiece.SQ, listOf(1 to 1, 2 to 2, 1 to 3, 0 to 2)),
                TangramPlacement(TangramPiece.PL, listOf(1 to 3, 2 to 4, 4 to 4, 3 to 3)),
            ),
        ),
        TangramLevel(
            "mountain", width = 8, height = 4,
            solution = listOf(
                TangramPlacement(TangramPiece.L1, listOf(4 to 4, 4 to 0, 6 to 2)),
                TangramPlacement(TangramPiece.L2, listOf(8 to 0, 6 to 2, 4 to 0)),
                TangramPlacement(TangramPiece.M, listOf(2 to 0, 4 to 0, 4 to 2)),
                TangramPlacement(TangramPiece.S1, listOf(0 to 0, 2 to 0, 1 to 1)),
                TangramPlacement(TangramPiece.S2, listOf(2 to 2, 3 to 1, 3 to 3)),
                TangramPlacement(TangramPiece.SQ, listOf(2 to 0, 3 to 1, 2 to 2, 1 to 1)),
                TangramPlacement(TangramPiece.PL, listOf(3 to 1, 4 to 2, 4 to 4, 3 to 3)),
            ),
        ),
        TangramLevel(
            "boat", width = 8, height = 6,
            solution = listOf(
                TangramPlacement(TangramPiece.L1, listOf(6 to 6, 2 to 6, 4 to 4)),
                TangramPlacement(TangramPiece.L2, listOf(8 to 4, 6 to 6, 4 to 4)),
                TangramPlacement(TangramPiece.M, listOf(6 to 4, 4 to 4, 4 to 2)),
                TangramPlacement(TangramPiece.S1, listOf(0 to 4, 2 to 4, 1 to 5)),
                TangramPlacement(TangramPiece.S2, listOf(2 to 4, 3 to 3, 3 to 5)),
                TangramPlacement(TangramPiece.SQ, listOf(2 to 4, 3 to 5, 2 to 6, 1 to 5)),
                TangramPlacement(TangramPiece.PL, listOf(3 to 5, 4 to 4, 4 to 2, 3 to 3)),
            ),
        ),
        TangramLevel(
            "fish", width = 8, height = 4,
            solution = listOf(
                TangramPlacement(TangramPiece.L1, listOf(0 to 1, 4 to 1, 2 to 3)),
                TangramPlacement(TangramPiece.L2, listOf(1 to 4, 3 to 2, 5 to 4)),
                TangramPlacement(TangramPiece.M, listOf(8 to 2, 6 to 2, 6 to 0)),
                TangramPlacement(TangramPiece.S1, listOf(3 to 2, 5 to 2, 4 to 3)),
                TangramPlacement(TangramPiece.S2, listOf(5 to 4, 4 to 3, 6 to 3)),
                TangramPlacement(TangramPiece.SQ, listOf(1 to 2, 2 to 3, 1 to 4, 0 to 3)),
                TangramPlacement(TangramPiece.PL, listOf(7 to 2, 6 to 3, 4 to 3, 5 to 2)),
            ),
        ),
        TangramLevel(
            "heart", width = 5, height = 4,
            solution = listOf(
                TangramPlacement(TangramPiece.L1, listOf(4 to 2, 0 to 2, 2 to 0)),
                TangramPlacement(TangramPiece.L2, listOf(4 to 2, 2 to 4, 0 to 2)),
                TangramPlacement(TangramPiece.M, listOf(4 to 2, 4 to 4, 2 to 4)),
                TangramPlacement(TangramPiece.S1, listOf(0 to 2, 0 to 0, 1 to 1)),
                TangramPlacement(TangramPiece.S2, listOf(1 to 1, 0 to 0, 2 to 0)),
                TangramPlacement(TangramPiece.SQ, listOf(4 to 0, 5 to 1, 4 to 2, 3 to 1)),
                TangramPlacement(TangramPiece.PL, listOf(4 to 4, 5 to 3, 5 to 1, 4 to 2)),
            ),
        ),
    )
}

/** O'yin holati: qaysi bo'lak qayerga qo'yilgan. O'zgarmas — har amal yangi holat qaytaradi. */
data class TangramBoard(val level: TangramLevel, val placed: Map<TangramPiece, TangramPlacement> = emptyMap()) {
    private val occupied: Set<TriCell> get() = placed.values.flatMap { it.cells }.toSet()

    val isComplete: Boolean get() = placed.size == TangramPiece.entries.size && occupied == level.target

    /**
     * [piece]ni [orientation] holatida, chap-yuqori burchagi ([x], [y]) kvadratga to'g'ri keladigan qilib qo'yadi.
     * Bo'lak nishondan chiqsa yoki boshqasiga ustma-ust tushsa `null`.
     */
    fun place(piece: TangramPiece, orientation: Int, x: Int, y: Int): TangramBoard? {
        if (piece in placed) return null
        val shape = piece.orientations[orientation.mod(piece.orientations.size)]
        val placement = TangramPlacement(piece, Tangram.translate(shape, x, y))
        val cells = placement.cells
        if (!level.target.containsAll(cells) || cells.any { it in occupied }) return null
        return copy(placed = placed + (piece to placement))
    }

    fun remove(piece: TangramPiece): TangramBoard = copy(placed = placed - piece)

    /** Kvadratga tegilganda qaysi qo'yilgan bo'lak u yerda turibdi. */
    fun pieceAt(x: Int, y: Int): TangramPiece? =
        placed.values.firstOrNull { p -> p.cells.any { it.x == x && it.y == y } }?.piece
}
