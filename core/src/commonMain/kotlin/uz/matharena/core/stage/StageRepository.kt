package uz.matharena.core.stage

import kotlinx.coroutines.flow.Flow

/** Bosqich id → eng yaxshi yulduzlar (0–3). */
interface StageRepository {
    fun observeStars(): Flow<Map<String, Int>>

    /** Faqat avvalgisidan yaxshi natija saqlanadi. */
    suspend fun saveStars(stageId: String, stars: Int)
}
