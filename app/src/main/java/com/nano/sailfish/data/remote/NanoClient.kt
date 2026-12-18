package com.nano.sailfish.data.remote

import com.nano.sailfish.data.remote.dto.ChatRequest
import com.nano.sailfish.data.remote.dto.ChatResponse
import com.nano.sailfish.data.remote.dto.ToolCommandDto
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import java.io.IOException

class NanoClient(
    baseUrl: String,
    private val apiKey: String,
    connectTimeoutMs: Long = CONNECT_TIMEOUT_MS,
    requestTimeoutMs: Long = REQUEST_TIMEOUT_MS,
) {
    private val base = baseUrl.removeSuffix("/")

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val http = HttpClient(Android) {
        install(ContentNegotiation) {
            json(json)
        }
        install(HttpTimeout) {
            requestTimeoutMillis = requestTimeoutMs
            connectTimeoutMillis = connectTimeoutMs
            socketTimeoutMillis = requestTimeoutMs
        }
    }

    suspend fun healthCheck() {
        try {
            val response = http.get("$base/api/health")
            if (response.status != HttpStatusCode.OK) {
                throw NanoApiException.Network(
                    "Health check failed (HTTP ${response.status.value}). Is Nano running?",
                )
            }
        } catch (e: NanoApiException) {
            throw e
        } catch (_: IOException) {
            throw NanoApiException.Network()
        }
    }

    suspend fun wake(): ChatResponse {
        return authorizedGetJson("/api/chat/wake")
    }

    suspend fun listToolCommands(): List<ToolCommandDto> {
        return authorizedGetJson("/api/tool-commands")
    }

    suspend fun chat(message: String): ChatResponse {
        return try {
            val response = http.post("$base/api/chat") {
                header("Authorization", bearer())
                contentType(ContentType.Application.Json)
                setBody(ChatRequest(message = message, mode = "agent"))
            }
            val text = response.bodyAsText()
            when (response.status) {
                HttpStatusCode.Unauthorized, HttpStatusCode.Forbidden ->
                    throw NanoApiException.Unauthorized()
                HttpStatusCode.OK -> json.decodeFromString<ChatResponse>(text)
                HttpStatusCode.InternalServerError -> {
                    val parsed = runCatching { json.decodeFromString<ChatResponse>(text) }.getOrNull()
                    if (parsed != null && parsed.content.isNotBlank()) {
                        parsed
                    } else {
                        throw NanoApiException.HttpError(
                            response.status.value,
                            ApiErrorParser.parseDetail(text) ?: "Nano encountered an error.",
                        )
                    }
                }
                else -> throw NanoApiException.HttpError(
                    response.status.value,
                    ApiErrorParser.parseDetail(text) ?: "Request failed (${response.status.value}).",
                )
            }
        } catch (e: NanoApiException) {
            throw e
        } catch (e: IOException) {
            throw NanoApiException.Network()
        }
    }

    private suspend inline fun <reified T> authorizedGetJson(path: String): T {
        return try {
            val response = http.get("$base$path") {
                header("Authorization", bearer())
            }
            val text = response.bodyAsText()
            when (response.status) {
                HttpStatusCode.Unauthorized, HttpStatusCode.Forbidden ->
                    throw NanoApiException.Unauthorized()
                HttpStatusCode.OK -> json.decodeFromString<T>(text)
                else -> throw NanoApiException.HttpError(
                    response.status.value,
                    ApiErrorParser.parseDetail(text) ?: "Request failed (${response.status.value}).",
                )
            }
        } catch (e: NanoApiException) {
            throw e
        } catch (e: IOException) {
            throw NanoApiException.Network()
        }
    }

    private fun bearer(): String = "Bearer ${apiKey.trim()}"

    fun close() {
        http.close()
    }

    companion object {
        private const val CONNECT_TIMEOUT_MS = 30_000L
        private const val REQUEST_TIMEOUT_MS = 120_000L
        const val PROBE_CONNECT_TIMEOUT_MS = 12_000L
        const val PROBE_REQUEST_TIMEOUT_MS = 20_000L

        fun fromSettings(apiBaseUrl: String, apiKey: String): NanoClient? {
            val base = UrlNormalizer.normalizeApiBaseUrl(apiBaseUrl) ?: return null
            if (apiKey.isBlank()) {
                return null
            }
            return NanoClient(base, apiKey)
        }
    }
}