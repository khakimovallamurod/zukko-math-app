package uz.matharena.games.brain

import uz.matharena.core.model.Difficulty
import uz.matharena.core.model.GradeLevel
import uz.matharena.core.skill.SkillRepository
import uz.matharena.core.skill.Skills
import uz.matharena.core.time.AppClock
import uz.matharena.engine.game.GameId
import uz.matharena.games.common.GameRecorder
import uz.matharena.games.common.PuzzleOutcome

/** Aql mashqi yakuni: shaxsiy natija va mukofotlar. */
data class BrainOutcome(
    val best: Int,
    val isNewRecord: Boolean,
    val rewards: PuzzleOutcome,
)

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
        /** Mukofot va qiyinlik darajasi ([levels] ichida); odatda natijaning o'zi. */
        rewardLevel: Int = best,
        /** Mantiq masalalari "Mantiq ustasi" nishoniga hisoblanadi. */
        countsAsLogic: Boolean = false,
    ): BrainOutcome {
        if (best > 0) skillRepository.saveScore(skill, appClock.tashkentEpochDay(), best)
        val isNewRecord = best > 0 && (previousRecord <= 0 || Skills.isBetter(skill, best, previousRecord))
        val (xp, coins) = rewardFor(rewardLevel)
        val rewards = recorder.recordPuzzle(
            gameId = gameId,
            topicCode = topicCode,
            grade = grade,
            solved = rewardLevel > 0,
            baseXp = xp,
            baseCoins = coins,
            difficulty = difficultyOf(rewardLevel, levels),
            durationMillis = durationMillis,
            startedAtEpochMillis = startedAtEpochMillis,
            countsAsLogic = countsAsLogic,
        )
        return BrainOutcome(best, isNewRecord, rewards)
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
