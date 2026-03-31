package com.notes.presentation.util

import com.notes.core.common.text.UiText
import com.notes.domain.model.InvalidNoteException
import com.notes.domain.model.NetworkException
import com.notes.presentation.R

/**
 * Maps domain exceptions to user-friendly error messages.
 *
 * Translates [NetworkException] subtypes and [InvalidNoteException] into [UiText]
 * instances that can be resolved at display time without requiring a [Context].
 */
object ErrorMapper {
    fun mapToUiText(throwable: Throwable): UiText =
        when (throwable) {
            is InvalidNoteException ->
                throwable.message?.let { UiText.DynamicString(it) }
                    ?: UiText.StringResource(R.string.error_unknown)
            else -> UiText.StringResource(mapToResId(throwable))
        }

    fun mapToResId(throwable: Throwable): Int =
        when (throwable) {
            is NetworkException.UnauthorizedException -> R.string.error_unauthorized
            is NetworkException.ForbiddenException -> R.string.error_forbidden
            is NetworkException.NotFoundException -> R.string.error_not_found
            is NetworkException.TimeoutException -> R.string.error_timeout
            is NetworkException.ServerException -> R.string.error_server
            is NetworkException.NoInternetException -> R.string.error_no_internet
            else -> R.string.error_unknown
        }
}
