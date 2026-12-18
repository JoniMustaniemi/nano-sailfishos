package com.nano.sailfish.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nano.sailfish.data.remote.NanoApiException
import com.nano.sailfish.data.repository.SettingsRepository
import com.nano.sailfish.domain.usecase.SendAgentMessageUseCase
import com.nano.sailfish.data.local.ChatMessageEntity
import com.nano.sailfish.data.repository.ChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ChatViewModel(
    settingsRepository: SettingsRepository,
    private val sendAgentMessage: SendAgentMessageUseCase,
    chatRepository: ChatRepository,
) : ViewModel() {
    val messages: StateFlow<List<ChatMessageEntity>> =
        chatRepository.messages.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { connection ->
                _uiState.update { it.copy(connection = connection) }
            }
        }
    }

    fun onDraftChange(value: String) {
        _uiState.update { it.copy(draft = value, errorMessage = "") }
    }

    fun sendDraft() {
        sendMessage(_uiState.value.draft)
    }

    fun sendMessage(message: String) {
        val trimmed = message.trim()
        if (trimmed.isEmpty() || _uiState.value.isSending) {
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSending = true, errorMessage = "", draft = "") }
            try {
                sendAgentMessage(trimmed)
            } catch (error: NanoApiException) {
                _uiState.update { it.copy(errorMessage = error.message ?: "Request failed.", draft = trimmed) }
            } catch (error: Exception) {
                _uiState.update { it.copy(errorMessage = error.message ?: "Request failed.", draft = trimmed) }
            } finally {
                _uiState.update { it.copy(isSending = false) }
            }
        }
    }
}