package com.notes.domain.model

/**
 * Typed exception hierarchy for network failures.
 *
 * [BaseRepository][com.notes.data.remote.BaseRepository] maps raw exceptions and HTTP
 * status codes into these subtypes inside `safeApiCall()`. The presentation layer's
 * `ErrorMapper` then converts each subtype into a user-friendly string.
 *
 * This sealed class lives in the `:domain` module (pure Kotlin) so that use cases and
 * ViewModels can pattern-match on error types without depending on Retrofit or OkHttp.
 */
sealed class NetworkException(
    message: String,
    cause: Throwable? = null,
) : Exception(message, cause) {
    class UnauthorizedException(
        message: String = "Authentication required. Please log in again.",
    ) : NetworkException(message)

    class ForbiddenException(
        message: String = "You don't have permission to perform this action.",
    ) : NetworkException(message)

    class NotFoundException(
        message: String = "The requested resource was not found.",
    ) : NetworkException(message)

    class TimeoutException(
        message: String = "The request timed out. Please try again.",
    ) : NetworkException(message)

    class ServerException(
        message: String = "Server error. Please try again later.",
        val code: Int = 500,
    ) : NetworkException(message)

    class NoInternetException(
        message: String = "No internet connection. Please check your network.",
    ) : NetworkException(message)

    class UnknownException(
        message: String = "An unexpected error occurred.",
        cause: Throwable? = null,
    ) : NetworkException(message, cause)
}
