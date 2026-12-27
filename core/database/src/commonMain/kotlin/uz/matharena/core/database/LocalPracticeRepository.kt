package uz.matharena.core.database

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import uz.matharena.core.model.Difficulty
import uz.matharena.core.practice.PracticeRecord
import uz.matharena.core.practice.PracticeRepository
import uz.matharena.core.practice.TopicProgress

class LocalPracticeRepository(
    private val database: MathArenaDatabase,
    private val ioDispatcher: CoroutineDispatcher,
) : PracticeRepository {

    override suspend fun topicProgress(topicCode: String, dayTashkent: Long): TopicProgress =
        withContext(ioDispatcher) {
            val row = database.practiceQueries.selectTopicState(topicCode).executeAsOneOrNull()
            TopicProgress(
                topicCode = topicCode,
                difficulty = row?.difficulty?.let(::parseDifficulty) ?: Difficulty.EASY,
                xpToday = if (row != null && row.xp_day == dayTashkent) row.xp_today.toInt() else 0,
            )
        }

    override suspend fun saveResult(record: PracticeRecord) {
        withContext(ioDispatcher) { saveInTransaction(record) }
    }

    private fun saveInTransaction(record: PracticeRecord) {
        database.transaction {
            database.practiceQueries.insertSession(
                PendingSession(
                    client_session_id = record.clientSessionId,
                    game_id = record.gameId,
                    grade = record.grade.value.toLong(),
                    topic_code = record.topicCode,
                    started_at = record.startedAtMillis,
                    duration_ms = record.durationMillis,
                    correct_count = record.correctCount.toLong(),
                    total_count = record.totalCount.toLong(),
                    estimated_xp = record.estimatedXp.toLong(),
                    estimated_coins = record.estimatedCoins.toLong(),
                    final_difficulty = record.finalDifficulty.name,
                    day_tashkent = record.dayTashkent,
                ),
            )
            val previous = database.practiceQueries.selectTopicState(record.topicCode).executeAsOneOrNull()
            val xpBefore = if (previous != null && previous.xp_day == record.dayTashkent) previous.xp_today else 0L
            database.practiceQueries.upsertTopicState(
                topic_code = record.topicCode,
                difficulty = record.finalDifficulty.name,
                xp_day = record.dayTashkent,
                xp_today = xpBefore + record.estimatedXp,
            )
            database.profileQueries.addRewards(xp = record.estimatedXp.toLong(), coins = record.estimatedCoins.toLong())
        }
    }

    override suspend fun pendingCount(): Long = withContext(ioDispatcher) {
        database.practiceQueries.countSessions().executeAsOne()
    }

    private fun parseDifficulty(name: String): Difficulty =
        Difficulty.entries.firstOrNull { it.name == name } ?: Difficulty.EASY
}
