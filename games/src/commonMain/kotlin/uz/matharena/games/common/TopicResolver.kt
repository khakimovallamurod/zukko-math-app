package uz.matharena.games.common

import uz.matharena.core.model.GradeLevel
import uz.matharena.engine.topic.Topic
import uz.matharena.engine.topic.TopicCatalog

/** Mavzu kodini savol manbalariga aylantiradi: oddiy kod yoki `gN.mixed` (sinfning barcha mavzulari). */
object TopicResolver {
    private val mixed = Regex("""g(\d+)\.mixed""")

    fun mixedCode(grade: GradeLevel) = "g${grade.value}.mixed"

    fun topicsFor(code: String): List<Topic> {
        TopicCatalog.byCode(code)?.let { return listOf(it) }
        val match = mixed.matchEntire(code)
        val topics = match?.let { TopicCatalog.forGrade(GradeLevel(it.groupValues[1].toInt())) }.orEmpty()
        require(topics.isNotEmpty()) { "Mavzu topilmadi: $code" }
        return topics
    }
}
