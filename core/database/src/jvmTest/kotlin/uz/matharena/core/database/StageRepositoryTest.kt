package uz.matharena.core.database

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class StageRepositoryTest {
    private val stages = LocalStageRepository(MathArenaDatabase(createJvmDriver()), Dispatchers.Unconfined)

    @Test
    fun keepsBestStars() = runTest {
        assertEquals(emptyMap(), stages.observeStars().first())
        stages.saveStars("tangram.square", 2)
        stages.saveStars("tangram.square", 1)
        stages.saveStars("adv.g2.boss", 0)
        assertEquals(mapOf("tangram.square" to 2, "adv.g2.boss" to 0), stages.observeStars().first())
        stages.saveStars("tangram.square", 3)
        assertEquals(3, stages.observeStars().first()["tangram.square"])
    }
}
