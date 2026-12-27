package com.themeal.core.result

import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException

/**
 * Typed result wrapper used across data, domain, and presentation layers.
 * Avoids throwing unchecked exceptions across layer boundaries.
 */
sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>
    data class Error(val error: AppError) : AppResult<Nothing>
}

sealed interface AppError {
    val message: String

    data class Network(
        override val message: String = "No internet connection. Check your network and try again.",
    ) : AppError

    data class Server(
        val statusCode: Int,
        override val message: String = "Server error ($statusCode). Please try again shortly.",
    ) : AppError

    data class Serialization(
        override val message: String = "Could not read the recipe data from the server.",
    ) : AppError

    data class NotFound(
        override val message: String = "The requested recipe could not be found.",
    ) : AppError

    data class Storage(
        override val message: String = "Could not update your saved recipes. Please try again.",
    ) : AppError

    data class Unknown(
        override val message: String = "Something went wrong. Please try again.",
    ) : AppError
}

/**
 * Executes a suspending network call and maps known failures into [AppError].
 * Always rethrows [CancellationException] so structured concurrency keeps working.
 */
suspend inline fun <T> safeApiCall(crossinline block: suspend () -> T): AppResult<T> = try {
    AppResult.Success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: ClientRequestException) {
    if (e.response.status.value == 404) {
        AppResult.Error(AppError.NotFound())
    } else {
        AppResult.Error(AppError.Server(e.response.status.value))
    }
} catch (e: ServerResponseException) {
    AppResult.Error(AppError.Server(e.response.status.value))
} catch (e: SerializationException) {
    AppResult.Error(AppError.Serialization())
} catch (e: IOException) {
    AppResult.Error(AppError.Network())
} catch (e: Exception) {
    AppResult.Error(AppError.Unknown(e.message ?: "Something went wrong. Please try again."))
}
