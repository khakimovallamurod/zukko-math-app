package uz.matharena.core.time

import kotlin.time.TimeSource

/** O'yin taymerlari uchun monoton soat (tizim vaqti o'zgarsa ham orqaga ketmaydi). */
fun interface MonotonicClock {
    fun nowMillis(): Long
}

class SystemMonotonicClock : MonotonicClock {
    private val start = TimeSource.Monotonic.markNow()
    override fun nowMillis(): Long = start.elapsedNow().inWholeMilliseconds
}
