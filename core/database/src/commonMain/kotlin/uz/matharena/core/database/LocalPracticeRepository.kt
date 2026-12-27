package uz.matharena.core.database

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import uz.matharena.core.model.Difficulty
import uz.matharena.core.practice.PlayerProgress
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

    override fun observeProgress(): Flow<PlayerProgress> =
        database.progressQueries.selectProgress().asFlow().mapToOneOrNull(ioDispatcher)
            .map { it?.toModel() ?: PlayerProgress() }

    override suspend fun loadProgress(): PlayerProgress = withContext(ioDispatcher) {
        database.progressQueries.selectProgress().executeAsOneOrNull()?.toModel() ?: PlayerProgress()
    }

    override suspend fun saveResult(record: PracticeRecord, progress: PlayerProgress, bonusXp: Int, bonusCoins: Int) {
        withContext(ioDispatcher) { saveInTransaction(record, progress, bonusXp, bonusCoins) }
    }

    private fun saveInTransaction(record: PracticeRecord, progress: PlayerProgress, bonusXp: Int, bonusCoins: Int) {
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
            database.progressQueries.upsertProgress(progress.toRow())
            database.profileQueries.addRewards(
                xp = (record.estimatedXp + bonusXp).toLong(),
                coins = (record.estimatedCoins + bonusCoins).toLong(),
            )
        }
    }

    override suspend fun pendingCount(): Long = withContext(ioDispatcher) {
        database.practiceQueries.countSessions().executeAsOne()
    }

    private fun parseDifficulty(name: String): Difficulty =
        Difficulty.entries.firstOrNull { it.name == name } ?: Difficulty.EASY
}

private const val SEPARATOR = ","

private fun Set<String>.encode(): String = sorted().joinToString(SEPARATOR)

private fun String.decodeSet(): Set<String> = if (isEmpty()) emptySet() else split(SEPARATOR).toSet()

internal fun PlayerProgressRow.toModel() = PlayerProgress(
    totalCorrect = total_correct,
    hardCorrect = hard_correct,
    logicCorrect = logic_correct,
    gamesFinished = games_finished,
    dailyTasksDone = daily_tasks_done,
    streakDays = streak_days.toInt(),
    lastPlayedDay = last_played_day,
    freezeUsedWeek = freeze_used_week,
    today = today,
    todayGames = today_games.toInt(),
    todayCorrect = today_correct.toInt(),
    todayGameIds = today_game_ids.decodeSet(),
    todayTaskDone = today_task_done != 0L,
    playedTopics = played_topics.decodeSet(),
    badges = badges.decodeSet(),
)

internal fun PlayerProgress.toRow() = PlayerProgressRow(
    id = 1,
    total_correct = totalCorrect,
    hard_correct = hardCorrect,
    logic_correct = logicCorrect,
    games_finished = gamesFinished,
    daily_tasks_done = dailyTasksDone,
    streak_days = streakDays.toLong(),
    last_played_day = lastPlayedDay,
    freeze_used_week = freezeUsedWeek,
    today = today,
    today_games = todayGames.toLong(),
    today_correct = todayCorrect.toLong(),
    today_game_ids = todayGameIds.encode(),
    today_task_done = if (todayTaskDone) 1L else 0L,
    played_topics = playedTopics.encode(),
    badges = badges.encode(),
)
