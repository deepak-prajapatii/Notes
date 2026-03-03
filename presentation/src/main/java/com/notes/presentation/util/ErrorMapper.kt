package com.notes.presentation.util

import android.content.Context
import com.notes.domain.model.InvalidNoteException
import com.notes.domain.model.NetworkException
import com.notes.presentation.R

object ErrorMapper {

    fun mapToMessage(throwable: Throwable, context: Context): String {
        return when (throwable) {
            is NetworkException.UnauthorizedException ->
                context.getString(R.string.error_unauthorized)
            is NetworkException.ForbiddenException ->
                context.getString(R.string.error_forbidden)
            is NetworkException.NotFoundException ->
                context.getString(R.string.error_not_found)
            is NetworkException.TimeoutException ->
                context.getString(R.string.error_timeout)
            is NetworkException.ServerException ->
                context.getString(R.string.error_server)
            is NetworkException.NoInternetException ->
                context.getString(R.string.error_no_internet)
            is InvalidNoteException ->
                throwable.message ?: context.getString(R.string.error_unknown)
            else ->
                context.getString(R.string.error_unknown)
        }
    }

    fun mapToResId(throwable: Throwable): Int {
        return when (throwable) {
            is NetworkException.UnauthorizedException -> R.string.error_unauthorized
            is NetworkException.ForbiddenException -> R.string.error_forbidden
            is NetworkException.NotFoundException -> R.string.error_not_found
            is NetworkException.TimeoutException -> R.string.error_timeout
            is NetworkException.ServerException -> R.string.error_server
            is NetworkException.NoInternetException -> R.string.error_no_internet
            else -> R.string.error_unknown
        }
    }
}
