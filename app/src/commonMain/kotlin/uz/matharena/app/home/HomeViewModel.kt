package uz.matharena.app.home

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import uz.matharena.core.mvi.MviViewModel
import uz.matharena.core.practice.PlayerProgress
import uz.matharena.core.practice.PracticeRepository
import uz.matharena.core.time.AppClock
import uz.matharena.rewards.DailyTask
import uz.matharena.rewards.StreakRules
import uz.matharena.rewards.progressOn

data class HomeState(
    val streakDays: Int = 0,
    val dailyTask: DailyTask,
    val dailyProgress: Int = 0,
    val dailyDone: Boolean = false,
    val badgesEarned: Int = 0,
)

/** Bosh ekran: streak, kunlik topshiriq, nishonlar soni. Profil ma'lumoti ilova holatidan olinadi. */
class HomeViewModel(practiceRepository: PracticeRepository, private val appClock: AppClock) :
    MviViewModel<HomeState, Nothing, Nothing>(HomeState(dailyTask = DailyTask.forDay(appClock.tashkentEpochDay()))) {

    init {
        practiceRepository.observeProgress()
            .onEach { progress -> setState { from(progress) } }
            .catch { /* Rivoj o'qilmasa bosh ekran standart qiymatlar bilan ishlayveradi. */ }
            .launchIn(viewModelScope)
    }

    override fun onIntent(intent: Nothing) = Unit

    private fun from(progress: PlayerProgress): HomeState {
        val today = appClock.tashkentEpochDay()
        val task = DailyTask.forDay(today)
        return HomeState(
            streakDays = StreakRules.current(progress, today),
            dailyTask = task,
            dailyProgress = task.progressOn(progress, today),
            dailyDone = progress.today == today && progress.todayTaskDone,
            badgesEarned = progress.badges.size,
        )
    }
}
