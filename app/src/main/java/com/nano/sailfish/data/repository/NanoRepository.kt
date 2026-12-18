package com.nano.sailfish.data.repository

import com.nano.sailfish.data.remote.NanoApiException
import com.nano.sailfish.data.remote.NanoClient
import com.nano.sailfish.data.remote.UrlNormalizer
import com.nano.sailfish.data.remote.dto.ChatResponse
import com.nano.sailfish.domain.mapper.ToolCommandMapper
import com.nano.sailfish.domain.model.ToolCommand
class NanoRepository(
    private val settingsRepository: SettingsRepository,
) {
    suspend fun sendChat(message: String): ChatResponse =
        withAuthenticatedClient { it.chat(message) }

    suspend fun loadToolCommands(): List<ToolCommand> =
        withAuthenticatedClient { client ->
            client.listToolCommands()
                .mapNotNull(ToolCommandMapper::fromDto)
                .sortedWith(compareBy({ it.category.lowercase() }, { it.label.lowercase() }))
        }

    suspend fun probeConnection(apiBaseUrl: String, apiKey: String) {
        val normalized = UrlNormalizer.normalizeApiBaseUrl(apiBaseUrl)
            ?: throw NanoApiException.NotConfigured("Enter a valid http:// or https:// API URL.")
        if (apiKey.isBlank()) {
            throw NanoApiException.NotConfigured("Enter the API key from nano-core .env.")
        }
        val client = NanoClient(
            normalized,
            apiKey,
            connectTimeoutMs = NanoClient.PROBE_CONNECT_TIMEOUT_MS,
            requestTimeoutMs = NanoClient.PROBE_REQUEST_TIMEOUT_MS,
        )
        try {
            client.healthCheck()
            client.wake()
        } finally {
            client.close()
        }
    }

    suspend fun <T> withAuthenticatedClient(block: suspend (NanoClient) -> T): T {
        val client = openAuthenticatedClient()
        try {
            return block(client)
        } finally {
            client.close()
        }
    }

    private fun openAuthenticatedClient(): NanoClient {
        val connection = settingsRepository.snapshot()
        if (!ConnectionPolicy.isConfigured(connection)) {
            throw NanoApiException.NotConfigured("Configure API URL and key in Settings.")
        }
        if (!connection.connectionVerified) {
            throw NanoApiException.NotConfigured("Run Test & save in Settings before chatting.")
        }
        return NanoClient.fromSettings(connection.apiBaseUrl, connection.apiKey)
            ?: throw NanoApiException.NotConfigured("Invalid connection settings.")
    }
}