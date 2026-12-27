package uz.matharena.core.practice

interface PracticeRepository {
    /** Mavzu bo'yicha oxirgi qiyinlik va bugungi XP. Hech o'ynalmagan bo'lsa EASY va 0. */
    suspend fun topicProgress(topicCode: String, dayTashkent: Long): TopicProgress

    /** Natijani saqlaydi, profil XP/tangasini va mavzu holatini bitta tranzaksiyada yangilaydi. */
    suspend fun saveResult(record: PracticeRecord)

    /** Server bilan sinxronlanmagan natijalar soni (3-bosqichda sinxron). */
    suspend fun pendingCount(): Long
}
