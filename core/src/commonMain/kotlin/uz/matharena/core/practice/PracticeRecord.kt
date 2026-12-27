package uz.matharena.core.practice

import uz.matharena.core.model.Difficulty
import uz.matharena.core.model.GradeLevel

/**
 * Offline o'ynalgan mashq natijasi. XP va tanga — klientdagi taxmin;
 * 3-bosqichda server qayta hisoblaydi va reytingga qo'shmaydi.
 */
data class PracticeRecord(
    val clientSessionId: String,
    val gameId: String,
    val grade: GradeLevel,
    val topicCode: String,
    val startedAtMillis: Long,
    val durationMillis: Long,
    val correctCount: Int,
    val totalCount: Int,
    val estimatedXp: Int,
    val estimatedCoins: Int,
    val finalDifficulty: Difficulty,
    val dayTashkent: Long,
)

data class TopicProgress(
    val topicCode: String,
    val difficulty: Difficulty,
    val xpToday: Int,
)
