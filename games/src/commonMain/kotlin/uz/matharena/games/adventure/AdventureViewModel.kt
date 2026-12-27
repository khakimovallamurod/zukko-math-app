package uz.matharena.games.adventure

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import uz.matharena.core.stage.StageRepository

/** Xarita holati: faqat tugunlar yulduzlari (tugunlar ro'yxati sinfdan kelib chiqadi). */
class AdventureViewModel(stageRepository: StageRepository) : ViewModel() {
    val stars: StateFlow<Map<String, Int>> = stageRepository.observeStars()
        .catch { emit(emptyMap()) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())
}
