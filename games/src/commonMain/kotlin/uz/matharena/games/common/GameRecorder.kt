package uz.matharena.games.common

import kotlin.random.Random
import uz.matharena.core.model.Difficulty
import uz.matharena.core.model.GradeLevel
import uz.matharena.core.practice.PracticeRecord
import uz.matharena.core.time.AppClock
import uz.matharena.engine.game.GameResult
import uz.matharena.engine.topic.TopicCatalog
import uz.matharena.rewards.GameSummary
import uz.matharena.rewards.ProgressionResult
import uz.matharena.rewards.RecordGameResult

/** Natija ekranida ko'rsatiladigan mukofotlar. */
data class RewardSummary(
    val newBadges: List<String>,
    val dailyTaskCompleted: Boolean,
    val streakBonusDays: Int?,
)

enum class SaveStatus { NONE, SAVED, FAILED }

/** O'yin natijasini offline yozuvga va rivoj qoidalariga aylantirib saqlaydi. */
class GameRecorder(
    private val recordGameResult: RecordGameResult,
    private val appClock: AppClock,
    private val random: Random = Random.Default,
) {
    suspend fun record(result: GameResult, grade: GradeLevel, startedAtEpochMillis: Long): RewardSummary {
        val day = appClock.tashkentEpochDay()
        val record = PracticeRecord(
            clientSessionId = newSessionId(),
            gameId = result.gameId.key,
            grade = grade,
            topicCode = result.topicCode,
            startedAtMillis = startedAtEpochMillis,
            durationMillis = result.durationMillis,
            correctCount = result.correctCount,
            totalCount = result.answers.size,
            estimatedXp = result.xp,
            estimatedCoins = result.coins,
            finalDifficulty = result.finalDifficulty,
            dayTashkent = day,
        )
        return recordGameResult(record, result.toSummary(grade)).toRewardSummary()
    }

    private fun GameResult.toSummary(grade: GradeLevel): GameSummary {
        val correct = answers.filter { it.isCorrect }
        return GameSummary(
            gameId = gameId.key,
            correct = correct.size,
            total = answers.size,
            hardCorrect = correct.count { it.question.difficulty == Difficulty.HARD },
            logicCorrect = correct.count { TopicCatalog.isLogic(it.question.topicCode) },
            bestStreak = bestStreak,
            topicsPlayed = answers.map { it.question.topicCode }.toSet(),
            gradeTopics = TopicCatalog.forGrade(grade).map { it.code }.toSet(),
            won = won,
        )
    }

    private fun ProgressionResult.toRewardSummary() = RewardSummary(
        newBadges = newBadges.map { it.code },
        dailyTaskCompleted = dailyTaskCompleted,
        streakBonusDays = if (streakBonus) progress.streakDays else null,
    )

    private fun newSessionId(): String =
        random.nextBytes(16).joinToString("") { (it.toInt() and 0xFF).toString(16).padStart(2, '0') }
}
