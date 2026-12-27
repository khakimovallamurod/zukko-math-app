package uz.matharena.games.common

import kotlin.random.Random
import uz.matharena.core.model.Difficulty
import uz.matharena.core.model.GradeLevel
import uz.matharena.core.practice.PracticeRecord
import uz.matharena.core.practice.PracticeRepository
import uz.matharena.core.time.AppClock
import uz.matharena.engine.game.GameId
import uz.matharena.engine.score.ScoreRules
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

/** Boshqotirma (Sudoku, Tangram) yoki aql mashqi natijasi. */
data class PuzzleOutcome(val xp: Int, val coins: Int, val rewards: RewardSummary)

/** O'yin natijasini offline yozuvga va rivoj qoidalariga aylantirib saqlaydi. */
class GameRecorder(
    private val recordGameResult: RecordGameResult,
    private val practiceRepository: PracticeRepository,
    private val appClock: AppClock,
    private val random: Random = Random.Default,
) {
    /**
     * Savol-javobsiz boshqotirmani saqlaydi. Yechilganda [baseXp]/[baseCoins] beriladi
     * (mavzu bo'yicha kunlik limit bilan). Mantiq masalasi sifatida hisoblanadi.
     */
    suspend fun recordPuzzle(
        gameId: GameId,
        topicCode: String,
        grade: GradeLevel,
        solved: Boolean,
        baseXp: Int,
        baseCoins: Int,
        difficulty: Difficulty,
        durationMillis: Long,
        startedAtEpochMillis: Long,
        /** Aql mashqlari (hisob, xotira) mantiq masalasi emas: "Mantiq ustasi" nishoniga hisoblanmaydi. */
        countsAsLogic: Boolean = true,
    ): PuzzleOutcome {
        val day = appClock.tashkentEpochDay()
        val xpToday = practiceRepository.topicProgress(topicCode, day).xpToday
        val xp = if (solved) ScoreRules.applyTopicDailyLimit(xpToday, baseXp) else 0
        val coins = if (solved) baseCoins else 0
        val record = PracticeRecord(
            clientSessionId = newSessionId(),
            gameId = gameId.key,
            grade = grade,
            topicCode = topicCode,
            startedAtMillis = startedAtEpochMillis,
            durationMillis = durationMillis,
            correctCount = if (solved) 1 else 0,
            totalCount = 1,
            estimatedXp = xp,
            estimatedCoins = coins,
            finalDifficulty = difficulty,
            dayTashkent = day,
        )
        val summary = GameSummary(
            gameId = gameId.key,
            correct = if (solved) 1 else 0,
            total = 1,
            hardCorrect = if (solved && difficulty == Difficulty.HARD) 1 else 0,
            logicCorrect = if (solved && countsAsLogic) 1 else 0,
            bestStreak = 0,
            topicsPlayed = setOf(topicCode),
            gradeTopics = TopicCatalog.forGrade(grade).map { it.code }.toSet(),
        )
        return PuzzleOutcome(xp, coins, recordGameResult(record, summary).toRewardSummary())
    }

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
