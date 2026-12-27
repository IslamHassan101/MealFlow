package com.themeal.core.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.logging.SIMPLE
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

const val THEMEAL_BASE_URL = "https://www.themealdb.com/api/json/v1/1/"

/**
 * Platform-specific Ktor engine:
 * - Android uses OkHttp
 * - iOS uses Darwin (NSURLSession)
 */
expect fun createHttpClientEngine(): HttpClientEngine

fun createAppJson(): Json = Json {
    ignoreUnknownKeys = true
    isLenient = true
    explicitNulls = false
}

fun createHttpClient(
    engine: HttpClientEngine,
    json: Json,
): HttpClient = HttpClient(engine) {
    expectSuccess = true

    install(ContentNegotiation) {
        json(json)
    }

    install(HttpTimeout) {
        requestTimeoutMillis = 15_000
        connectTimeoutMillis = 15_000
        socketTimeoutMillis = 15_000
    }

    install(Logging) {
        logger = Logger.SIMPLE
        level = LogLevel.INFO
    }

    defaultRequest {
        url(THEMEAL_BASE_URL)
        contentType(ContentType.Application.Json)
    }
}
