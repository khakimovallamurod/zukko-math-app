package uz.matharena.games.roadmap

import uz.matharena.core.model.GradeLevel
import uz.matharena.engine.puzzle.SudokuSize
import uz.matharena.engine.topic.TopicCatalog

/** Mantiq bekatlaridagi o'yinlar. */
sealed interface LogicGame {
    data object Sequence : LogicGame
    data object Balance : LogicGame
    data object Pizza : LogicGame
    data class Sudoku(val size: SudokuSize) : LogicGame
    data class Tangram(val levelIndex: Int) : LogicGame

    /** Yonib o'chgan kataklar (xotira). */
    data object Memory : LogicGame

    /** Mantiq (IQ) masalalari. */
    data object Iq : LogicGame
}

/** Mavzu bekatidagi o'yin qadami. */
enum class TopicGame { BRIDGE, QUICK_MATH }

sealed interface Station {
    val id: String

    /** Bilib ol → Mashq → O'yin. */
    data class Topic(override val id: String, val topicCode: String, val game: TopicGame) : Station {
        val learnKey get() = "$id.learn"
        val practiceKey get() = "$id.practice"
        val gameKey get() = "$id.game"
    }

    data class Logic(override val id: String, val game: LogicGame) : Station

    data class Chest(override val id: String, val coins: Int) : Station

    data class Boss(override val id: String) : Station
}

/** Olam = bitta sinf: 1 — o'rmon, 2 — tog', 3 — dengiz, 4 — kosmos. */
data class World(val index: Int, val grade: GradeLevel, val stations: List<Station>)

object Roadmap {
    private val logicByGrade: Map<Int, List<LogicGame>> = mapOf(
        1 to listOf(LogicGame.Sequence, LogicGame.Tangram(0), LogicGame.Sudoku(SudokuSize.FOUR)),
        2 to listOf(LogicGame.Balance, LogicGame.Tangram(1), LogicGame.Sudoku(SudokuSize.FOUR), LogicGame.Sequence),
        3 to listOf(LogicGame.Pizza, LogicGame.Sudoku(SudokuSize.SIX), LogicGame.Tangram(2), LogicGame.Balance),
        4 to listOf(LogicGame.Pizza, LogicGame.Tangram(3), LogicGame.Sudoku(SudokuSize.SIX), LogicGame.Tangram(4)),
    )

    /** Hozircha savollari tayyor sinflar (1–4) olamlari. */
    val worlds: List<World> = (1..4).map { grade ->
        val g = GradeLevel(grade)
        val stations = buildList {
            TopicCatalog.forGrade(g).forEachIndexed { i, topic ->
                add(Station.Topic("r.g$grade.t$i", topic.code, if (i % 2 == 0) TopicGame.BRIDGE else TopicGame.QUICK_MATH))
                val logic = logicByGrade.getValue(grade)
                add(Station.Logic("r.g$grade.l$i", logic[i % logic.size]))
                add(Station.Chest("r.g$grade.c$i", coins = 20 + 10 * grade))
            }
            // Olam oxirida, bossdan oldin: xotira va IQ bekatlari.
            add(Station.Logic("r.g$grade.memory", LogicGame.Memory))
            add(Station.Logic("r.g$grade.iq", LogicGame.Iq))
            add(Station.Boss("r.g$grade.boss"))
        }
        World(index = grade - 1, grade = g, stations = stations)
    }

    private val byId: Map<String, Station> = worlds.flatMap { it.stations }.associateBy { it.id }

    fun station(id: String): Station? = byId[id]

    fun worldOf(stationId: String): World? = worlds.firstOrNull { w -> w.stations.any { it.id == stationId } }

    /** Bekat yulduzlari (0–3). Mavzu bekati: mashq va o'yindan kichigi, "Bilib ol"siz 0. */
    fun stars(station: Station, saved: Map<String, Int>): Int = when (station) {
        is Station.Topic ->
            if ((saved[station.learnKey] ?: 0) == 0) 0
            else minOf(saved[station.practiceKey] ?: 0, saved[station.gameKey] ?: 0)
        else -> saved[station.id] ?: 0
    }

    fun isDone(station: Station, saved: Map<String, Int>): Boolean = stars(station, saved) >= 1

    /**
     * O'z sinfi va undan pastki olamlar doim ochiq (takrorlash uchun); yuqori olam oldingisining
     * bossi yengilganda ochiladi. Olam ichida bekat oldingisi tugaganda ochiladi.
     */
    fun isWorldOpen(world: World, childGrade: GradeLevel, saved: Map<String, Int>): Boolean {
        if (world.grade.value <= childGrade.value) return true
        val previous = worlds.getOrNull(world.index - 1) ?: return true
        return isDone(previous.stations.last(), saved)
    }

    fun isUnlocked(world: World, index: Int, childGrade: GradeLevel, saved: Map<String, Int>): Boolean =
        isWorldOpen(world, childGrade, saved) && (index == 0 || isDone(world.stations[index - 1], saved))

    /** Bola uchun boshlang'ich olam: o'z sinfi (1–4 dan tashqarida — eng yaqini). */
    fun homeWorld(childGrade: GradeLevel): World = worlds[(childGrade.value - 1).coerceIn(0, worlds.lastIndex)]

    /**
     * Bugungi yo'l: 1 ta keyingi yangi bekat va 2 ta takrorlash (yulduzi eng kam tugagan mavzu bekatlari).
     * Takrorlash tanlovi kun bo'yicha almashadi.
     */
    fun todayPath(childGrade: GradeLevel, saved: Map<String, Int>, day: Long): List<Station> {
        val home = homeWorld(childGrade)
        val ordered = worlds.drop(home.index) + worlds.take(home.index)
        val next = ordered.asSequence()
            .flatMap { world -> world.stations.indices.asSequence().map { world to it } }
            .firstOrNull { (world, i) ->
                val station = world.stations[i]
                station !is Station.Chest && isUnlocked(world, i, childGrade, saved) && !isDone(station, saved)
            }
            ?.let { (world, i) -> world.stations[i] }
        val weakest = worlds.flatMap { it.stations }
            .filterIsInstance<Station.Topic>()
            .filter { isDone(it, saved) }
            .sortedWith(compareBy({ stars(it, saved) }, { it.id }))
            .take(REVIEW_POOL)
        val review = if (weakest.isEmpty()) weakest else {
            val shift = day.mod(weakest.size.toLong()).toInt()
            weakest.drop(shift) + weakest.take(shift)
        }
        return listOfNotNull(next) + review.take(REVIEW_COUNT)
    }

    private const val REVIEW_POOL = 4
    private const val REVIEW_COUNT = 2
}
