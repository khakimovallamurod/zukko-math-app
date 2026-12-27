package uz.matharena.games.brain

import uz.matharena.core.model.Difficulty
import uz.matharena.core.model.GradeLevel
import uz.matharena.core.skill.SkillRepository
import uz.matharena.core.time.AppClock
import uz.matharena.engine.game.GameId
import uz.matharena.games.common.GameRecorder
import uz.matharena.games.common.PuzzleOutcome

/** Aql mashqi yakuni: shaxsiy natija va mukofotlar. */
data class BrainOutcome(
    val best: Int,
    val previousRecord: Int,
    val rewards: PuzzleOutcome,
) {
    val isNewRecord: Boolean get() = best > previousRecord
}

/**
 * Mashq natijasini saqlaydi: kunlik eng yaxshi natija ([SkillRepository]) va XP/tanga ([GameRecorder]).
 * Mukofot: `10 + 5 × daraja` XP va `1 + daraja ÷ 3` tanga (mavzu bo'yicha kunlik limit bilan).
 */
class BrainSaver(
    private val recorder: GameRecorder,
    private val skillRepository: SkillRepository,
    private val appClock: AppClock,
) {
    suspend fun save(
        gameId: GameId,
        topicCode: String,
        skill: String,
        grade: GradeLevel,
        best: Int,
        previousRecord: Int,
        levels: IntRange,
        durationMillis: Long,
        startedAtEpochMillis: Long,
    ): BrainOutcome {
        if (best > 0) skillRepository.saveScore(skill, appClock.tashkentEpochDay(), best)
        val (xp, coins) = rewardFor(best)
        val rewards = recorder.recordPuzzle(
            gameId = gameId,
            topicCode = topicCode,
            grade = grade,
            solved = best > 0,
            baseXp = xp,
            baseCoins = coins,
            difficulty = difficultyOf(best, levels),
            durationMillis = durationMillis,
            startedAtEpochMillis = startedAtEpochMillis,
            countsAsLogic = false,
        )
        return BrainOutcome(best, previousRecord, rewards)
    }

    companion object {
        fun rewardFor(best: Int): Pair<Int, Int> = if (best <= 0) 0 to 0 else (10 + 5 * best) to (1 + best / 3)

        fun difficultyOf(best: Int, levels: IntRange): Difficulty {
            val span = levels.last - levels.first + 1
            val position = best - levels.first + 1
            return when {
                position * 3 <= span -> Difficulty.EASY
                position * 3 <= span * 2 -> Difficulty.MEDIUM
                else -> Difficulty.HARD
            }
        }
    }
}
