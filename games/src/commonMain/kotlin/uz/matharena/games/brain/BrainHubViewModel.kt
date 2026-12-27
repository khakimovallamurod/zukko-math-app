package uz.matharena.games.brain

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import uz.matharena.core.mvi.MviViewModel
import uz.matharena.core.skill.SkillPoint
import uz.matharena.core.skill.SkillRepository
import uz.matharena.core.skill.Skills
import uz.matharena.core.time.AppClock

data class BrainHubState(
    val records: Map<String, Int> = emptyMap(),
    val workoutDoneToday: Boolean = false,
    val workoutDays: Int = 0,
)

/** Aql mashqlari bo'limi: rekordlar va kunlik miya mashqi holati. */
class BrainHubViewModel(
    private val skillRepository: SkillRepository,
    private val appClock: AppClock,
) : MviViewModel<BrainHubState, Nothing, Nothing>(BrainHubState()) {
    init {
        viewModelScope.launch {
            skillRepository.observeBest().catch { emit(emptyMap()) }.collect { records ->
                val days = workoutDays()
                val today = appClock.tashkentEpochDay()
                setState { copy(records = records, workoutDays = days.size, workoutDoneToday = days.any { it.day == today }) }
            }
        }
    }

    private suspend fun workoutDays(): List<SkillPoint> = try {
        skillRepository.history(Skills.WORKOUT, 0)
    } catch (e: Exception) {
        if (e is CancellationException) throw e
        emptyList()
    }

    override fun onIntent(intent: Nothing) = Unit
}

/** Kunlik miya mashqi yakuni: bugungi kun "bajarildi" deb belgilanadi. */
class WorkoutDoneViewModel(
    private val skillRepository: SkillRepository,
    private val appClock: AppClock,
) : MviViewModel<BrainHubState, Nothing, Nothing>(BrainHubState()) {
    init {
        viewModelScope.launch {
            try {
                skillRepository.saveScore(Skills.WORKOUT, appClock.tashkentEpochDay(), 1)
                val days = skillRepository.history(Skills.WORKOUT, 0).size
                setState { copy(workoutDoneToday = true, workoutDays = days) }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                setState { copy(workoutDoneToday = true) }
            }
        }
    }

    override fun onIntent(intent: Nothing) = Unit
}

/** Bitta mashqning o'sish grafigi. [lowerIsBetter] — vaqt (Schulte). */
data class GrowthSeries(
    val skill: String,
    val record: Int,
    val points: List<SkillPoint>,
    val lowerIsBetter: Boolean,
)

data class GrowthState(
    val loading: Boolean = true,
    val today: Long = 0,
    val series: List<GrowthSeries> = emptyList(),
)

/** "Mening o'sishim": oxirgi 30 kunlik natijalar va rekordlar. Faqat natijasi bor mashqlar ko'rsatiladi. */
class GrowthViewModel(
    private val skillRepository: SkillRepository,
    private val appClock: AppClock,
) : MviViewModel<GrowthState, Nothing, Nothing>(GrowthState()) {
    init {
        viewModelScope.launch {
            val today = appClock.tashkentEpochDay()
            val from = today - DAYS + 1
            val series = try {
                val records = skillRepository.observeBestOnce()
                SKILLS.mapNotNull { skill ->
                    val record = records[skill] ?: return@mapNotNull null
                    GrowthSeries(skill, record, skillRepository.history(skill, from), Skills.lowerIsBetter(skill))
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                emptyList()
            }
            setState { GrowthState(loading = false, today = today, series = series) }
        }
    }

    private suspend fun SkillRepository.observeBestOnce(): Map<String, Int> = observeBest().first()

    override fun onIntent(intent: Nothing) = Unit

    companion object {
        const val DAYS = 30
        val SKILLS = listOf(
            Skills.ANZAN,
            Skills.SPAN_FORWARD,
            Skills.SPAN_BACKWARD,
            Skills.GRID,
            Skills.schulte(3),
            Skills.schulte(4),
            Skills.schulte(5),
            Skills.STROOP,
            Skills.LOGIC,
        )
    }
}
