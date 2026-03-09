package com.notes.presentation.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Base ViewModel implementing the MVI pattern with unified state, event, and effect handling.
 *
 * @param STATE  The UI state type (a data class holding all screen state)
 * @param EVENT  The user action/intent type (typically a sealed class)
 * @param EFFECT The one-time side-effect type (snackbar, navigation). Use [Nothing] if not needed.
 */
abstract class BaseViewModel<STATE, EVENT, EFFECT>(
    initialState: STATE,
) : ViewModel() {
    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<STATE> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<EFFECT>()
    val effect: SharedFlow<EFFECT> = _effect.asSharedFlow()

    protected val currentState: STATE get() = _state.value

    /**
     * Dispatch a UI event to be processed by the ViewModel.
     */
    abstract fun onEvent(event: EVENT)

    /**
     * Update the current state using a reducer function.
     */
    protected fun updateState(reducer: STATE.() -> STATE) {
        _state.update { it.reducer() }
    }

    /**
     * Emit a one-time UI side-effect (snackbar, navigation, etc.).
     */
    protected fun emitEffect(effect: EFFECT) {
        viewModelScope.launch {
            _effect.emit(effect)
        }
    }

    /**
     * Launch a coroutine in [viewModelScope].
     * Convenience wrapper for common async operations.
     */
    protected fun launch(block: suspend () -> Unit): Job = viewModelScope.launch { block() }

    /**
     * Collect a Flow and update state with each emission.
     * Cancels any previously active collection for the same [jobHolder].
     *
     * @param flow The source Flow to collect
     * @param jobHolder A function returning the current Job and accepting the new one.
     *                  Use a var property in the subclass for this.
     * @param onError Optional error handler that produces a new state from the error
     * @param onEach Called with each emission to produce the new state
     */
    protected fun <T> collectFlow(
        flow: Flow<T>,
        jobHolder: JobHolder,
        onError: (STATE.(Throwable) -> STATE)? = null,
        onEach: STATE.(T) -> STATE,
    ) {
        jobHolder.cancel()
        jobHolder.job =
            flow
                .onEach { value -> updateState { onEach(value) } }
                .catch { throwable ->
                    if (onError != null) {
                        updateState { onError(throwable) }
                    }
                }.launchIn(viewModelScope)
    }

    /**
     * Mutable holder for a coroutine Job, enabling cancel-and-resubscribe pattern.
     */
    protected class JobHolder {
        var job: Job? = null

        fun cancel() {
            job?.cancel()
            job = null
        }
    }
}
