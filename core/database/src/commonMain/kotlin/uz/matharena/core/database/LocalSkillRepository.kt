package uz.matharena.core.database

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import uz.matharena.core.skill.SkillPoint
import uz.matharena.core.skill.SkillRepository

class LocalSkillRepository(
    private val database: MathArenaDatabase,
    private val ioDispatcher: CoroutineDispatcher,
) : SkillRepository {
    override fun observeBest(): Flow<Map<String, Int>> =
        database.skillQueries.selectBest().asFlow().mapToList(ioDispatcher)
            .map { rows -> rows.mapNotNull { row -> row.best?.let { row.skill to it.toInt() } }.toMap() }

    override suspend fun saveScore(skill: String, day: Long, score: Int) {
        require(score >= 0)
        withContext(ioDispatcher) {
            database.transaction {
                val previous = database.skillQueries.selectScore(skill, day).executeAsOneOrNull() ?: -1L
                if (score > previous) database.skillQueries.replaceScore(skill, day, score.toLong())
            }
        }
    }

    override suspend fun history(skill: String, fromDay: Long): List<SkillPoint> = withContext(ioDispatcher) {
        database.skillQueries.selectHistory(skill, fromDay).executeAsList().map { SkillPoint(it.day, it.score.toInt()) }
    }
}
