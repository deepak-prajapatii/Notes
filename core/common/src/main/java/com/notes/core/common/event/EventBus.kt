package com.notes.core.common.event

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/** Marker interface for all application-level events dispatched via [EventBus]. */
interface AppEvent

/**
 * Application-wide event bus backed by a [MutableSharedFlow] with a 64-element buffer.
 *
 * Enables loosely-coupled communication between components that don't share a
 * direct dependency (e.g., a Repository signaling a ViewModel to refresh).
 * Collectors receive events only while actively collecting — there is no replay.
 *
 * Use [emit] from a coroutine context, or [tryEmit] for fire-and-forget from
 * non-suspending code (returns `false` if the buffer is full).
 */
object EventBus {
    private val _events = MutableSharedFlow<AppEvent>(extraBufferCapacity = 64)

    /** Observable stream of [AppEvent]s. Collect in a coroutine scope to receive events. */
    val events: SharedFlow<AppEvent> = _events.asSharedFlow()

    /** Suspends until the event is delivered to all current collectors. */
    suspend fun emit(event: AppEvent) {
        _events.emit(event)
    }

    /** Attempts to emit without suspending. Returns `false` if the buffer is full. */
    fun tryEmit(event: AppEvent): Boolean = _events.tryEmit(event)
}
