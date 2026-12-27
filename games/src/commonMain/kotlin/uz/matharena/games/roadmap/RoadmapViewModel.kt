package uz.matharena.games.roadmap

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import uz.matharena.core.model.GradeLevel
import uz.matharena.core.mvi.MviViewModel
import uz.matharena.core.profile.ProfileRepository
import uz.matharena.core.stage.StageRepository
import uz.matharena.core.time.AppClock

data class RoadmapState(
    val stars: Map<String, Int> = emptyMap(),
    val worldIndex: Int,
    val today: List<Station> = emptyList(),
    /** Ochilgan sandiqdan chiqqan tangalar (oyna ko'rsatish uchun). */
    val chestReward: Int? = null,
)

sealed interface RoadmapIntent {
    data class SelectWorld(val index: Int) : RoadmapIntent
    data class OpenChest(val stationId: String) : RoadmapIntent
    data object DismissChest : RoadmapIntent
    /** "Bilib ol" kartochkalari oxirigacha ko'rildi. */
    data class CompleteLesson(val stationId: String) : RoadmapIntent
}

class RoadmapViewModel(
    private val grade: GradeLevel,
    private val stageRepository: StageRepository,
    private val profileRepository: ProfileRepository,
    private val appClock: AppClock,
) : MviViewModel<RoadmapState, RoadmapIntent, Nothing>(RoadmapState(worldIndex = Roadmap.homeWorld(grade).index)) {

    init {
        stageRepository.observeStars()
            .onEach { stars ->
                setState { copy(stars = stars, today = Roadmap.todayPath(grade, stars, appClock.tashkentEpochDay())) }
            }
            .catch { /* Yulduzlar o'qilmasa xarita boshlang'ich holatda ko'rinadi. */ }
            .launchIn(viewModelScope)
    }

    override fun onIntent(intent: RoadmapIntent) {
        when (intent) {
            is RoadmapIntent.SelectWorld -> if (intent.index in Roadmap.worlds.indices) setState { copy(worldIndex = intent.index) }
            is RoadmapIntent.OpenChest -> openChest(intent.stationId)
            RoadmapIntent.DismissChest -> setState { copy(chestReward = null) }
            is RoadmapIntent.CompleteLesson -> completeLesson(intent.stationId)
        }
    }

    private fun openChest(stationId: String) {
        val chest = Roadmap.station(stationId) as? Station.Chest ?: return
        val world = Roadmap.worldOf(stationId) ?: return
        val stars = state.value.stars
        val index = world.stations.indexOf(chest)
        if (Roadmap.isDone(chest, stars) || !Roadmap.isUnlocked(world, index, grade, stars)) return
        viewModelScope.launch {
            stageRepository.saveStars(chest.id, 3)
            profileRepository.addRewards(xp = 0, coins = chest.coins)
            setState { copy(chestReward = chest.coins) }
        }
    }

    private fun completeLesson(stationId: String) {
        val station = Roadmap.station(stationId) as? Station.Topic ?: return
        viewModelScope.launch { stageRepository.saveStars(station.learnKey, 1) }
    }
}
