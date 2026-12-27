package uz.matharena.core.time

import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/** Vaqt manbai. Testlarda soxta soat bilan almashtiriladi. */
interface AppClock {
    /** Unix epoch millisekundlari (saqlash uchun). */
    fun epochMillis(): Long

    /** Toshkent vaqti bo'yicha kun raqami (epoch kunlari). Kunlik limitlar shu kun bo'yicha hisoblanadi. */
    fun tashkentEpochDay(): Long = (epochMillis() + TASHKENT_OFFSET_MILLIS).floorDiv(MILLIS_PER_DAY)

    companion object {
        /** O'zbekistonda yozgi vaqt yo'q, doimiy UTC+5. */
        const val TASHKENT_OFFSET_MILLIS: Long = 5L * 60 * 60 * 1000
        const val MILLIS_PER_DAY: Long = 24L * 60 * 60 * 1000
    }
}

@OptIn(ExperimentalTime::class)
object SystemAppClock : AppClock {
    override fun epochMillis(): Long = Clock.System.now().toEpochMilliseconds()
}
