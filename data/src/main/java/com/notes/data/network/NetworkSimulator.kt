package com.notes.data.network

import com.notes.domain.model.NetworkException
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

/**
 * Development utility that injects configurable latency and random errors into
 * repository operations, simulating real network conditions without a live server.
 *
 * @property minDelayMs minimum simulated delay in milliseconds.
 * @property maxDelayMs maximum simulated delay in milliseconds.
 * @property errorRate probability (0.0–1.0) that a call throws a random [NetworkException].
 */
@Singleton
class NetworkSimulator
    @Inject
    constructor() {
        var minDelayMs: Long = 500L
        var maxDelayMs: Long = 1500L
        var errorRate: Float = 0.05f

        suspend fun <T> simulateNetworkCall(block: suspend () -> T): T {
            val delayMs = Random.nextLong(minDelayMs, maxDelayMs + 1)
            delay(delayMs)

            if (Random.nextFloat() < errorRate) {
                throw randomNetworkError()
            }

            return block()
        }

        suspend fun simulateNetworkDelay() {
            val delayMs = Random.nextLong(minDelayMs, maxDelayMs + 1)
            delay(delayMs)

            if (Random.nextFloat() < errorRate) {
                throw randomNetworkError()
            }
        }

        private fun randomNetworkError(): NetworkException =
            when (Random.nextInt(6)) {
                0 -> NetworkException.TimeoutException()
                1 -> NetworkException.ServerException()
                2 -> NetworkException.NoInternetException()
                3 -> NetworkException.UnauthorizedException()
                4 -> NetworkException.NotFoundException()
                else -> NetworkException.UnknownException()
            }
    }
