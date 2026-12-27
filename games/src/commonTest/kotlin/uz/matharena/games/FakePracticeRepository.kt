package uz.matharena.games

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import uz.matharena.core.model.Difficulty
import uz.matharena.core.practice.PlayerProgress
import uz.matharena.core.practice.PracticeRecord
import uz.matharena.core.practice.PracticeRepository
import uz.matharena.core.practice.TopicProgress
import uz.matharena.core.time.AppClock

class FakePracticeRepository(
    var failLoad: Boolean = false,
    private val difficulty: Difficulty = Difficulty.MEDIUM,
) : PracticeRepository {
    val saved = mutableListOf<PracticeRecord>()
    val progress = MutableStateFlow(PlayerProgress())
    var bonusXp = 0

    override suspend fun topicProgress(topicCode: String, dayTashkent: Long): TopicProgress {
        if (failLoad) error("baza xatosi")
        return TopicProgress(topicCode, difficulty, xpToday = 0)
    }

    override fun observeProgress(): Flow<PlayerProgress> = progress
    override suspend fun loadProgress(): PlayerProgress = progress.value

    override suspend fun saveResult(record: PracticeRecord, progress: PlayerProgress, bonusXp: Int, bonusCoins: Int) {
        saved += record
        this.progress.value = progress
        this.bonusXp += bonusXp
    }

    override suspend fun pendingCount(): Long = saved.size.toLong()
}

object FixedClock : AppClock {
    override fun epochMillis() = 1_798_000_000_000L
}

class FakeStageRepository : uz.matharena.core.stage.StageRepository {
    val stars = MutableStateFlow(emptyMap<String, Int>())
    override fun observeStars(): Flow<Map<String, Int>> = stars
    override suspend fun saveStars(stageId: String, stars: Int) {
        val previous = this.stars.value[stageId] ?: -1
        if (stars > previous) this.stars.value = this.stars.value + (stageId to stars)
    }
}
