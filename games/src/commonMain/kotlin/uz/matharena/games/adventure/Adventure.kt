package uz.matharena.games.adventure

import uz.matharena.core.model.Difficulty
import uz.matharena.core.model.GradeLevel
import uz.matharena.engine.topic.TopicCatalog

/** Har sinf o'z olamida: 1 — o'rmon, 2 — tog', 3 — dengiz, 4 — kosmos. */
enum class AdventureWorld { FOREST, MOUNTAIN, SEA, SPACE }

/** Xarita tuguni. Boss tugunida [topicCode] `null` — sinfning barcha mavzulari aralash. */
data class AdventureNode(val id: String, val topicCode: String?, val difficulty: Difficulty) {
    val isBoss: Boolean get() = topicCode == null
}

object Adventure {
    /** Keyingi tugun ochilishi uchun kerakli yulduzlar. */
    const val STARS_TO_UNLOCK = 1

    fun worldFor(grade: GradeLevel): AdventureWorld? = AdventureWorld.entries.getOrNull(grade.value - 1)

    /** Har mavzu uchun oson → o'rta → qiyin tugunlar, oxirida boss. */
    fun nodes(grade: GradeLevel): List<AdventureNode> {
        val topics = TopicCatalog.forGrade(grade)
        if (topics.isEmpty()) return emptyList()
        return topics.flatMap { topic ->
            Difficulty.entries.map { AdventureNode("adv.${topic.code}.${it.name}", topic.code, it) }
        } + AdventureNode("adv.g${grade.value}.boss", topicCode = null, difficulty = Difficulty.MEDIUM)
    }

    fun isUnlocked(nodes: List<AdventureNode>, index: Int, stars: Map<String, Int>): Boolean =
        index == 0 || (stars[nodes[index - 1].id] ?: 0) >= STARS_TO_UNLOCK
}
