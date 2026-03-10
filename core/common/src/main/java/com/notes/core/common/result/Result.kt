package com.notes.core.common.result

/**
 * A discriminated union that encapsulates a successful outcome with a value of type [T],
 * a failed outcome with an [exception][Throwable], or a loading state.
 *
 * Used throughout the app as the standard return type for repository operations and
 * use cases, providing a type-safe alternative to throwing exceptions.
 *
 * Usage:
 * ```kotlin
 * when (val result = repository.getNotes()) {
 *     is Result.Success -> showNotes(result.data)
 *     is Result.Error   -> showError(result.message)
 *     is Result.Loading -> showSpinner()
 * }
 * ```
 *
 * @param T the type of the encapsulated value on success.
 */
sealed class Result<out T> {
    /** Represents a successful outcome containing [data]. */
    data class Success<T>(
        val data: T,
    ) : Result<T>()

    /** Represents a failed outcome containing the causing [exception] and optional [message]. */
    data class Error(
        val exception: Throwable,
        val message: String? = exception.message,
    ) : Result<Nothing>()

    /** Represents an in-progress operation with no data yet. */
    data object Loading : Result<Nothing>()

    /** Returns `true` if this is [Success]. */
    val isSuccess get() = this is Success

    /** Returns `true` if this is [Error]. */
    val isError get() = this is Error

    /** Returns `true` if this is [Loading]. */
    val isLoading get() = this is Loading

    /** Returns the encapsulated data if this is [Success], or `null` otherwise. */
    fun getOrNull(): T? = (this as? Success)?.data

    /**
     * Returns the encapsulated data if this is [Success], or throws the encapsulated
     * exception if [Error], or throws [IllegalStateException] if [Loading].
     */
    fun getOrThrow(): T =
        when (this) {
            is Success -> data
            is Error -> throw exception
            is Loading -> throw IllegalStateException("Result is still loading")
        }

    /**
     * Transforms the encapsulated data using [transform] if this is [Success],
     * preserving [Error] and [Loading] states unchanged.
     */
    fun <R> map(transform: (T) -> R): Result<R> =
        when (this) {
            is Success -> Success(transform(data))
            is Error -> Error(exception, message)
            is Loading -> Loading
        }
}

/**
 * Executes [block] and wraps the outcome in a [Result]: returns [Result.Success] on
 * success, or [Result.Error] if an exception is thrown.
 */
inline fun <T> runCatching(block: () -> T): Result<T> =
    try {
        Result.Success(block())
    } catch (e: Exception) {
        Result.Error(e)
    }
