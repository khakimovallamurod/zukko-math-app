package uz.matharena.engine.iq

enum class FigShape { CIRCLE, SQUARE, TRIANGLE, DIAMOND, STAR }

enum class FigColor { RED, BLUE, GREEN, ORANGE, PURPLE }

/** Rasm: [count] ta bir xil shakl. */
data class Figure(val shape: FigShape, val color: FigColor, val count: Int) {
    init {
        require(count in COUNTS) { "Soni $COUNTS oralig'ida: $count" }
    }

    fun with(attribute: Attribute, value: Int): Figure = when (attribute) {
        Attribute.SHAPE -> copy(shape = FigShape.entries[value])
        Attribute.COLOR -> copy(color = FigColor.entries[value])
        Attribute.COUNT -> copy(count = value)
    }

    fun valueOf(attribute: Attribute): Int = when (attribute) {
        Attribute.SHAPE -> shape.ordinal
        Attribute.COLOR -> color.ordinal
        Attribute.COUNT -> count
    }

    companion object {
        val COUNTS = 1..4
    }
}

/** Rasmning o'zgaruvchi belgilari. Qiymatlar: shakl va rang — tartib raqami, son — o'zi. */
enum class Attribute {
    SHAPE,
    COLOR,
    COUNT;

    val values: List<Int>
        get() = when (this) {
            SHAPE -> FigShape.entries.indices.toList()
            COLOR -> FigColor.entries.indices.toList()
            COUNT -> Figure.COUNTS.toList()
        }
}

data class Cell(val x: Int, val y: Int)

/** Kataklardan yasalgan shakl (polimino). Taqqoslash uchun har doim [normalized] ko'rinishda saqlanadi. */
class Polyomino private constructor(val cells: Set<Cell>) {
    override fun equals(other: Any?): Boolean = other is Polyomino && other.cells == cells

    override fun hashCode(): Int = cells.hashCode()

    override fun toString(): String = "Polyomino(${cells.sortedWith(compareBy({ it.y }, { it.x })).joinToString { "${it.x},${it.y}" }})"

    val width: Int get() = cells.maxOf { it.x } + 1
    val height: Int get() = cells.maxOf { it.y } + 1

    /** Soat yo'nalishida 90° burish. */
    fun rotated(): Polyomino = of(cells.map { Cell(-it.y, it.x) })

    fun rotated(quarterTurns: Int): Polyomino {
        var result = this
        repeat(quarterTurns.mod(4)) { result = result.rotated() }
        return result
    }

    /** Ko'zgudagi aksi (chap-o'ng). */
    fun mirrored(): Polyomino = of(cells.map { Cell(-it.x, it.y) })

    val rotations: List<Polyomino> get() = (0..3).map { rotated(it) }

    companion object {
        fun of(cells: Collection<Cell>): Polyomino {
            require(cells.isNotEmpty())
            val minX = cells.minOf { it.x }
            val minY = cells.minOf { it.y }
            return Polyomino(cells.map { Cell(it.x - minX, it.y - minY) }.toSet())
        }
    }
}
