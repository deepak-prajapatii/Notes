package com.notes.core.common.dispatcher

import kotlinx.coroutines.CoroutineDispatcher

/**
 * Abstraction over [kotlinx.coroutines.Dispatchers] to allow deterministic testing.
 *
 * Production code injects [DefaultDispatcherProvider]. Unit tests can supply a
 * test implementation backed by [kotlinx.coroutines.test.StandardTestDispatcher]
 * or [kotlinx.coroutines.test.UnconfinedTestDispatcher] so that coroutines execute
 * synchronously without `runBlocking`.
 */
interface DispatcherProvider {
    /** Main thread dispatcher for UI work. */
    val main: CoroutineDispatcher

    /** IO dispatcher for disk and network operations. */
    val io: CoroutineDispatcher

    /** Default dispatcher for CPU-intensive work. */
    val default: CoroutineDispatcher

    /** Unconfined dispatcher that starts coroutines in the caller's context. */
    val unconfined: CoroutineDispatcher
}
