package uz.matharena.core.practice

import kotlinx.coroutines.flow.Flow

interface PracticeRepository {
    /** Mavzu bo'yicha oxirgi qiyinlik va bugungi XP. Hech o'ynalmagan bo'lsa EASY va 0. */
    suspend fun topicProgress(topicCode: String, dayTashkent: Long): TopicProgress

    fun observeProgress(): Flow<PlayerProgress>

    suspend fun loadProgress(): PlayerProgress

    /**
     * Natijani, yangi [progress]ni, mavzu holatini va profil XP/tangasini bitta tranzaksiyada saqlaydi.
     * Profilga `record.estimatedXp + bonusXp` XP va `record.estimatedCoins + bonusCoins` tanga qo'shiladi.
     */
    suspend fun saveResult(record: PracticeRecord, progress: PlayerProgress, bonusXp: Int, bonusCoins: Int)

    /** Server bilan sinxronlanmagan natijalar soni (3-bosqichda sinxron). */
    suspend fun pendingCount(): Long
}
