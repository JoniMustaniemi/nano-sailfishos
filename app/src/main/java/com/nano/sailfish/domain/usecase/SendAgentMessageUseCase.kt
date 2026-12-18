package com.nano.sailfish.domain.usecase

import com.nano.sailfish.data.remote.dto.ChatResponse
import com.nano.sailfish.data.repository.ChatRepository
import com.nano.sailfish.data.repository.NanoRepository

class SendAgentMessageUseCase(
    private val chatRepository: ChatRepository,
    private val nanoRepository: NanoRepository,
) {
    suspend operator fun invoke(message: String): ChatResponse {
        val trimmed = message.trim()
        require(trimmed.isNotEmpty())
        chatRepository.appendUserMessage(trimmed)
        val response = nanoRepository.sendChat(trimmed)
        chatRepository.appendAssistantMessage(response.content)
        return response
    }
}