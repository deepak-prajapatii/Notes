package com.notes.data.remote

import com.notes.core.common.result.Result
import com.notes.data.remote.model.ApiResponse
import com.notes.domain.model.NetworkException
import com.squareup.moshi.JsonDataException
import com.squareup.moshi.JsonEncodingException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import retrofit2.Response
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Base class for repositories that make network calls via Retrofit.
 *
 * Provides [safeApiCall] which:
 * 1. Executes the Retrofit call on [ioDispatcher]
 * 2. Unwraps [Response] and [ApiResponse] envelope
 * 3. Maps all possible errors to [NetworkException] subtypes
 * 4. Returns [Result] from core/common
 *
 * This ensures that ViewModels receive [NetworkException] instances,
 * which [ErrorMapper] already knows how to translate into user-friendly messages.
 */
abstract class BaseRepository(
    private val ioDispatcher: CoroutineDispatcher,
) {
    /**
     * Executes a Retrofit call that returns [Response]<[ApiResponse]<[T]>>,
     * unwraps the envelope, and maps all errors to [NetworkException].
     *
     * @param apiCall The suspend lambda that performs the Retrofit call.
     * @return [Result.Success] with the unwrapped data, or [Result.Error] with a [NetworkException].
     */
    protected suspend fun <T> safeApiCall(apiCall: suspend () -> Response<ApiResponse<T>>): Result<T> =
        withContext(ioDispatcher) {
            try {
                val response = apiCall()
                handleResponse(response)
            } catch (e: SocketTimeoutException) {
                Result.Error(NetworkException.TimeoutException())
            } catch (e: UnknownHostException) {
                Result.Error(NetworkException.NoInternetException())
            } catch (e: ConnectException) {
                Result.Error(NetworkException.NoInternetException())
            } catch (e: JsonDataException) {
                Result.Error(
                    NetworkException.UnknownException(
                        message = "Failed to parse response",
                        cause = e,
                    ),
                )
            } catch (e: JsonEncodingException) {
                Result.Error(
                    NetworkException.UnknownException(
                        message = "Malformed response",
                        cause = e,
                    ),
                )
            } catch (e: HttpException) {
                Result.Error(mapHttpCodeToNetworkException(e.code(), e.message()))
            } catch (e: Exception) {
                Result.Error(
                    NetworkException.UnknownException(
                        message = e.message ?: "An unexpected error occurred",
                        cause = e,
                    ),
                )
            }
        }

    /**
     * Convenience overload for API calls that return no meaningful data (e.g., DELETE, PUT).
     */
    protected suspend fun safeApiCallUnit(apiCall: suspend () -> Response<ApiResponse<Unit>>): Result<Unit> = safeApiCall(apiCall)

    /**
     * Handles a successful HTTP response by inspecting the [ApiResponse] envelope.
     */
    private fun <T> handleResponse(response: Response<ApiResponse<T>>): Result<T> =
        if (response.isSuccessful) {
            val body = response.body()
            when {
                body != null && body.success && body.data != null ->
                    Result.Success(body.data)

                body != null && !body.success -> {
                    val apiError = body.error
                    Result.Error(
                        mapApiErrorToNetworkException(
                            code = apiError?.code ?: response.code(),
                            message = apiError?.message ?: "Unknown API error",
                        ),
                    )
                }

                else ->
                    Result.Error(
                        NetworkException.UnknownException("Empty response body"),
                    )
            }
        } else {
            Result.Error(
                mapHttpCodeToNetworkException(
                    code = response.code(),
                    message = response.message(),
                ),
            )
        }

    /**
     * Maps HTTP status codes to the appropriate [NetworkException] subtype.
     */
    private fun mapHttpCodeToNetworkException(
        code: Int,
        message: String,
    ): NetworkException =
        when (code) {
            401 -> NetworkException.UnauthorizedException(message)
            403 -> NetworkException.ForbiddenException(message)
            404 -> NetworkException.NotFoundException(message)
            408 -> NetworkException.TimeoutException(message)
            in 500..599 -> NetworkException.ServerException(message, code)
            else -> NetworkException.UnknownException("HTTP $code: $message")
        }

    /**
     * Maps API-level error codes (from [ApiResponse.error]) to [NetworkException].
     *
     * Unlike [mapHttpCodeToNetworkException], unknown codes default to [NetworkException.ServerException]
     * because the server explicitly returned an error payload.
     */
    private fun mapApiErrorToNetworkException(
        code: Int,
        message: String,
    ): NetworkException =
        when (code) {
            401 -> NetworkException.UnauthorizedException(message)
            403 -> NetworkException.ForbiddenException(message)
            404 -> NetworkException.NotFoundException(message)
            408 -> NetworkException.TimeoutException(message)
            in 500..599 -> NetworkException.ServerException(message, code)
            else -> NetworkException.ServerException(message, code)
        }
}
