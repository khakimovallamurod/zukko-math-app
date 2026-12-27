package uz.matharena.core.database

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import uz.matharena.core.stage.StageRepository

class LocalStageRepository(
    private val database: MathArenaDatabase,
    private val ioDispatcher: CoroutineDispatcher,
) : StageRepository {
    override fun observeStars(): Flow<Map<String, Int>> =
        database.stageQueries.selectAll().asFlow().mapToList(ioDispatcher)
            .map { rows -> rows.associate { it.stage_id to it.stars.toInt() } }

    override suspend fun saveStars(stageId: String, stars: Int) {
        require(stars in 0..3)
        withContext(ioDispatcher) {
            database.transaction {
                val previous = database.stageQueries.selectStars(stageId).executeAsOneOrNull() ?: -1L
                if (stars > previous) database.stageQueries.upsertStars(stageId, stars.toLong())
            }
        }
    }
}
