package uz.matharena.engine.iq

import kotlin.random.Random
import uz.matharena.core.model.Difficulty

enum class IqKind { MATRIX, ODD_ONE_OUT, ROTATION, ANALOGY }

/** Mantiq (IQ) masalasi. Bola [answerIndex] dagi variantni tanlashi kerak. */
sealed interface IqPuzzle {
    val kind: IqKind
    val difficulty: Difficulty
    val answerIndex: Int
    val optionCount: Int

    /** 3×3 naqsh: [cells] da 8 ta rasm, oxirgi (pastki o'ng) katak bo'sh. */
    data class Matrix(
        override val difficulty: Difficulty,
        val cells: List<Figure>,
        val options: List<Figure>,
        override val answerIndex: Int,
    ) : IqPuzzle {
        override val kind get() = IqKind.MATRIX
        override val optionCount get() = options.size
    }

    /** Ortiqchasini top: [items] ichidan biri qoidaga to'g'ri kelmaydi. */
    data class OddOneOut(
        override val difficulty: Difficulty,
        val items: List<Figure>,
        override val answerIndex: Int,
    ) : IqPuzzle {
        override val kind get() = IqKind.ODD_ONE_OUT
        override val optionCount get() = items.size
    }

    /** Xayolda aylantir: [options] ichidan [base] ning burilgani (ko'zgudagi aksi emas). */
    data class Rotation(
        override val difficulty: Difficulty,
        val base: Polyomino,
        val options: List<Polyomino>,
        override val answerIndex: Int,
    ) : IqPuzzle {
        override val kind get() = IqKind.ROTATION
        override val optionCount get() = options.size
    }

    /** O'xshatish: A B ga qanday bo'lsa, C ? ga shunday. */
    data class Analogy(
        override val difficulty: Difficulty,
        val a: Figure,
        val b: Figure,
        val c: Figure,
        val options: List<Figure>,
        override val answerIndex: Int,
    ) : IqPuzzle {
        override val kind get() = IqKind.ANALOGY
        override val optionCount get() = options.size
    }
}

/**
 * IQ masalalari generatori. Har masala yaratilgach [IqRules] bilan tekshiriladi: faqat bitta variant to'g'ri
 * bo'lmasa, masala tashlab yuboriladi va qaytadan yasaladi.
 */
object IqPuzzles {
    const val OPTION_COUNT = 4

    fun generate(kind: IqKind, difficulty: Difficulty, random: Random): IqPuzzle {
        while (true) {
            val puzzle = when (kind) {
                IqKind.MATRIX -> matrix(difficulty, random)
                IqKind.ODD_ONE_OUT -> oddOneOut(difficulty, random)
                IqKind.ROTATION -> rotation(difficulty, random)
                IqKind.ANALOGY -> analogy(difficulty, random)
            }
            if (puzzle != null && IqRules.correctOptions(puzzle) == listOf(puzzle.answerIndex)) return puzzle
        }
    }

    private fun randomFigure(random: Random) = Figure(
        FigShape.entries.random(random),
        FigColor.entries.random(random),
        Figure.COUNTS.random(random),
    )

    // --- 3×3 naqsh ---

    private enum class Rule { CONSTANT, BY_ROW, BY_COLUMN, LATIN }

    private fun matrix(difficulty: Difficulty, random: Random): IqPuzzle.Matrix? {
        val attributes = Attribute.entries.shuffled(random)
        val varying = when (difficulty) {
            Difficulty.EASY -> 1
            Difficulty.MEDIUM -> 2
            Difficulty.HARD -> 3
        }
        val rules = attributes.mapIndexed { i, attribute ->
            attribute to when {
                i >= varying -> Rule.CONSTANT
                difficulty == Difficulty.EASY -> listOf(Rule.BY_ROW, Rule.BY_COLUMN).random(random)
                difficulty == Difficulty.HARD && i == 0 -> Rule.LATIN
                else -> listOf(Rule.BY_ROW, Rule.BY_COLUMN, Rule.LATIN).random(random)
            }
        }.toMap()
        val pools = Attribute.entries.associateWith { attribute ->
            val pool = attribute.values.shuffled(random).take(3)
            if (attribute == Attribute.COUNT) pool.sorted() else pool
        }
        val latinShift = if (random.nextBoolean()) 1 else 2
        fun valueAt(attribute: Attribute, row: Int, col: Int): Int {
            val pool = pools.getValue(attribute)
            return when (rules.getValue(attribute)) {
                Rule.CONSTANT -> pool[0]
                Rule.BY_ROW -> pool[row]
                Rule.BY_COLUMN -> pool[col]
                Rule.LATIN -> pool[(row + latinShift * col) % 3]
            }
        }
        val grid = (0 until 9).map { index ->
            val row = index / 3
            val col = index % 3
            Attribute.entries.fold(randomFigure(random)) { figure, attribute -> figure.with(attribute, valueAt(attribute, row, col)) }
        }
        val answer = grid.last()
        // Chalg'ituvchilar: javobdan bitta belgisi bilan farq qiladi. O'zgaruvchi belgilar oldin olinadi.
        val ordered = attributes.take(varying).shuffled(random) + attributes.drop(varying)
        val candidates = ordered.flatMap { attribute ->
            attribute.values.filter { it != answer.valueOf(attribute) }.shuffled(random).take(2).map { answer.with(attribute, it) }
        }.distinct()
        if (candidates.size < OPTION_COUNT - 1) return null
        val distractors = candidates.take(OPTION_COUNT - 1)
        val options = (distractors + answer).shuffled(random)
        return IqPuzzle.Matrix(difficulty, grid.dropLast(1), options, options.indexOf(answer))
    }

    // --- Ortiqchasini top ---

    private fun oddOneOut(difficulty: Difficulty, random: Random): IqPuzzle.OddOneOut {
        val size = if (difficulty == Difficulty.EASY) 4 else 5
        val attributes = Attribute.entries.shuffled(random)
        val key = attributes[0]
        val noisy = when (difficulty) {
            Difficulty.EASY -> emptyList()
            Difficulty.MEDIUM -> attributes.subList(1, 2)
            Difficulty.HARD -> attributes.subList(1, 3)
        }
        val base = randomFigure(random)
        val common = key.values.random(random)
        val odd = key.values.filter { it != common }.random(random)
        val oddIndex = random.nextInt(size)
        val items = List(size) { i ->
            noisy.fold(base.with(key, if (i == oddIndex) odd else common)) { figure, attribute ->
                figure.with(attribute, attribute.values.random(random))
            }
        }
        return IqPuzzle.OddOneOut(difficulty, items, oddIndex)
    }

    // --- Xayolda aylantir ---

    private fun rotation(difficulty: Difficulty, random: Random): IqPuzzle.Rotation? {
        val cellCount = when (difficulty) {
            Difficulty.EASY -> 4
            Difficulty.MEDIUM -> 5
            Difficulty.HARD -> 6
        }
        val base = randomPolyomino(cellCount, random)
        if (!IqRules.isChiral(base) || base.rotations.toSet().size != 4) return null
        val answer = base.rotated(random.nextInt(1, 4))
        val mirror = base.mirrored()
        val distractors = (0..3).shuffled(random).take(OPTION_COUNT - 1).map { mirror.rotated(it) }
        val options = (distractors + answer).shuffled(random)
        return IqPuzzle.Rotation(difficulty, base, options, options.indexOf(answer))
    }

    private fun randomPolyomino(cellCount: Int, random: Random): Polyomino {
        val cells = mutableSetOf(Cell(0, 0))
        while (cells.size < cellCount) {
            val from = cells.random(random)
            val next = listOf(Cell(1, 0), Cell(-1, 0), Cell(0, 1), Cell(0, -1)).random(random).let { Cell(from.x + it.x, from.y + it.y) }
            cells += next
        }
        return Polyomino.of(cells)
    }

    // --- O'xshatish ---

    private fun analogy(difficulty: Difficulty, random: Random): IqPuzzle.Analogy? {
        val attributes = Attribute.entries.shuffled(random)
        val (changed, differing) = when (difficulty) {
            Difficulty.EASY -> attributes.subList(0, 1) to attributes.subList(1, 2)
            Difficulty.MEDIUM -> attributes.subList(0, 1) to attributes.subList(1, 3)
            Difficulty.HARD -> attributes.subList(0, 2) to attributes.subList(2, 3)
        }
        val a = randomFigure(random)
        val b = changed.fold(a) { figure, attribute -> figure.with(attribute, attribute.values.filter { it != a.valueOf(attribute) }.random(random)) }
        // C A dan faqat o'zgarmaydigan belgilarda farq qiladi, shuning uchun qoida bir ma'noli.
        val c = differing.fold(a) { figure, attribute -> figure.with(attribute, attribute.values.filter { it != a.valueOf(attribute) }.random(random)) }
        val answer = changed.fold(c) { figure, attribute -> figure.with(attribute, b.valueOf(attribute)) }
        val candidates = buildList {
            add(c)
            add(b)
            changed.forEach { add(answer.with(it, c.valueOf(it))) }
            differing.forEach { add(answer.with(it, a.valueOf(it))) }
            changed.forEach { attribute ->
                attribute.values.filter { it != answer.valueOf(attribute) && it != c.valueOf(attribute) }.shuffled(random).take(1)
                    .forEach { add(answer.with(attribute, it)) }
            }
        }.filter { it != answer }.distinct().shuffled(random)
        if (candidates.size < OPTION_COUNT - 1) return null
        val options = (candidates.take(OPTION_COUNT - 1) + answer).shuffled(random)
        return IqPuzzle.Analogy(difficulty, a, b, c, options, options.indexOf(answer))
    }
}

/** Masalalarning qoidalari: qaysi variantlar to'g'ri ekanini hisoblaydi (generator yagonalikni shu bilan tekshiradi). */
object IqRules {
    fun correctOptions(puzzle: IqPuzzle): List<Int> = when (puzzle) {
        is IqPuzzle.Matrix -> puzzle.options.indices.filter { matrixFits(puzzle.cells + puzzle.options[it]) }
        is IqPuzzle.OddOneOut -> puzzle.items.indices.filter { isOdd(puzzle.items, it) }
        is IqPuzzle.Rotation -> puzzle.options.indices.filter { puzzle.options[it] in puzzle.base.rotations }
        is IqPuzzle.Analogy -> {
            val expected = analogyAnswer(puzzle.a, puzzle.b, puzzle.c)
            puzzle.options.indices.filter { puzzle.options[it] == expected }
        }
    }

    /**
     * Har belgi uchun quyidagilardan biri bajarilishi kerak: har qatorda bir xil; har ustunda bir xil;
     * har qator va har ustunda 3 xil qiymat va barcha qatorlar bir xil qiymatlar to'plamidan.
     */
    fun matrixFits(grid: List<Figure>): Boolean = Attribute.entries.all { attribute ->
        val v = grid.map { it.valueOf(attribute) }
        val rows = (0..2).map { r -> (0..2).map { c -> v[r * 3 + c] } }
        val cols = (0..2).map { c -> (0..2).map { r -> v[r * 3 + c] } }
        val rowConstant = rows.all { it.toSet().size == 1 }
        val colConstant = cols.all { it.toSet().size == 1 }
        val latin = rows.all { it.toSet().size == 3 } && cols.all { it.toSet().size == 3 } && rows.map { it.toSet() }.toSet().size == 1
        rowConstant || colConstant || latin
    }

    /** [index] dagi rasm qaysidir belgida yolg'iz farq qiladi, qolganlari shu belgida bir xil. */
    fun isOdd(items: List<Figure>, index: Int): Boolean = Attribute.entries.any { attribute ->
        val others = items.filterIndexed { i, _ -> i != index }.map { it.valueOf(attribute) }.toSet()
        others.size == 1 && items[index].valueOf(attribute) !in others
    }

    fun isChiral(shape: Polyomino): Boolean = shape.mirrored() !in shape.rotations

    /** A dan B ga o'zgargan belgilar C da ham B dagidek bo'ladi. */
    fun analogyAnswer(a: Figure, b: Figure, c: Figure): Figure =
        Attribute.entries.fold(c) { figure, attribute ->
            if (a.valueOf(attribute) != b.valueOf(attribute)) figure.with(attribute, b.valueOf(attribute)) else figure
        }
}
