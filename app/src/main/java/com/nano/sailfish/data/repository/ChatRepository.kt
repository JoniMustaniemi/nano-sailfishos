package com.nano.sailfish.data.repository

import com.nano.sailfish.data.local.ChatMessageDao
import com.nano.sailfish.data.local.ChatMessageEntity
import com.nano.sailfish.domain.model.MessageRole
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class ChatRepository(
    private val dao: ChatMessageDao,
) {
    val messages: Flow<List<ChatMessageEntity>> = dao.observeAll()

    suspend fun appendUserMessage(body: String): ChatMessageEntity {
        return appendMessage(MessageRole.USER, body)
    }

    suspend fun appendAssistantMessage(body: String): ChatMessageEntity {
        return appendMessage(MessageRole.ASSISTANT, body)
    }

    suspend fun clearLocalHistory() {
        dao.clearAll()
    }

    private suspend fun appendMessage(role: MessageRole, body: String): ChatMessageEntity {
        val entity = ChatMessageEntity(
            id = UUID.randomUUID().toString(),
            role = role.storageValue,
            body = body,
            createdAt = System.currentTimeMillis(),
        )
        dao.insert(entity)
        dao.pruneOldMessages(MAX_STORED_MESSAGES)
        return entity
    }

    companion object {
        const val MAX_STORED_MESSAGES = 200
    }
}