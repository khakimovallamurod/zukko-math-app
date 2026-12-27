package uz.matharena.rewards

import uz.matharena.core.practice.PlayerProgress

/**
 * Streak: har kuni o'ynalsa oshadi. Bir ISO-haftada bitta o'tkazib yuborilgan kun kechiriladi
 * (prompt, 7-bo'lim). Kunlar Toshkent vaqti bo'yicha epoch kunlari.
 */
object StreakRules {
    const val BONUS_EVERY_DAYS = 7
    const val BONUS_XP = 150
    const val BONUS_COINS = 50

    /** Dushanbadan boshlanadigan hafta raqami (1970-01-01 payshanba edi). */
    fun weekOf(day: Long): Long = (day + 3).floorDiv(7)

    data class Advance(val streakDays: Int, val freezeUsedWeek: Long?, val reachedBonus: Boolean)

    fun advance(progress: PlayerProgress, day: Long): Advance {
        val last = progress.lastPlayedDay
        val (streak, freeze) = when {
            last == null -> 1 to progress.freezeUsedWeek
            day <= last -> progress.streakDays to progress.freezeUsedWeek
            day - last == 1L -> progress.streakDays + 1 to progress.freezeUsedWeek
            day - last == 2L && progress.freezeUsedWeek != weekOf(last + 1) -> progress.streakDays + 1 to weekOf(last + 1)
            else -> 1 to progress.freezeUsedWeek
        }
        val firstGameOfDay = last == null || day > last
        return Advance(streak, freeze, reachedBonus = firstGameOfDay && streak % BONUS_EVERY_DAYS == 0)
    }

    /** Bugun ko'rsatiladigan streak: uzilgan bo'lsa 0. */
    fun current(progress: PlayerProgress, today: Long): Int {
        val last = progress.lastPlayedDay ?: return 0
        return when {
            today - last <= 1 -> progress.streakDays
            today - last == 2L && progress.freezeUsedWeek != weekOf(last + 1) -> progress.streakDays
            else -> 0
        }
    }
}
