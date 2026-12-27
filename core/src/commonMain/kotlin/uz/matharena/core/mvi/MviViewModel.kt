package uz.matharena.core.mvi

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

/**
 * MVI bazasi: ekran holati [state] orqali, bir martalik hodisalar (navigatsiya, tovush) [effects] orqali.
 * Holat faqat [onIntent] ichida o'zgaradi.
 */
abstract class MviViewModel<State, Intent, Effect>(initialState: State) : ViewModel() {
    private val mutableState = MutableStateFlow(initialState)
    val state: StateFlow<State> = mutableState.asStateFlow()

    private val effectChannel = Channel<Effect>(Channel.BUFFERED)
    val effects: Flow<Effect> = effectChannel.receiveAsFlow()

    abstract fun onIntent(intent: Intent)

    protected fun setState(reduce: State.() -> State) {
        mutableState.update(reduce)
    }

    protected fun sendEffect(effect: Effect) {
        effectChannel.trySend(effect)
    }
}
