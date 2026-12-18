package com.nano.sailfish.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nano.sailfish.data.remote.NanoApiException
import com.nano.sailfish.data.remote.UrlNormalizer
import com.nano.sailfish.data.repository.ChatRepository
import com.nano.sailfish.data.repository.SettingsRepository
import com.nano.sailfish.domain.usecase.ProbeConnectionUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val chatRepository: ChatRepository,
    private val probeConnection: ProbeConnectionUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { saved ->
                _uiState.update { current ->
                    current.copy(
                        apiBaseUrl = if (saved.apiBaseUrl.isNotBlank()) saved.apiBaseUrl else current.apiBaseUrl,
                        apiKey = if (saved.apiKey.isNotBlank()) saved.apiKey else current.apiKey,
                        savedSettings = saved,
                    )
                }
            }
        }
    }

    fun onApiUrlChange(value: String) {
        _uiState.update { it.copy(apiBaseUrl = value, statusMessage = "") }
    }

    fun onApiKeyChange(value: String) {
        _uiState.update { it.copy(apiKey = value, statusMessage = "") }
    }

    fun testAndSave() {
        val url = _uiState.value.apiBaseUrl
        val key = _uiState.value.apiKey
        if (UrlNormalizer.normalizeApiBaseUrl(url) == null) {
            _uiState.update { it.copy(statusMessage = "Enter a valid http:// or https:// API URL.") }
            return
        }
        if (key.isBlank()) {
            _uiState.update { it.copy(statusMessage = "Enter the API key from nano-core .env.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, statusMessage = "Testing connection…") }
            try {
                probeConnection(url, key)
                _uiState.update {
                    it.copy(isBusy = false, statusMessage = "Connected. Nano is ready.")
                }
            } catch (error: NanoApiException) {
                _uiState.update {
                    it.copy(isBusy = false, statusMessage = error.message ?: "Connection failed.")
                }
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(isBusy = false, statusMessage = error.message ?: "Connection failed.")
                }
            }
        }
    }

    fun clearConnection() {
        settingsRepository.clear()
        _uiState.update {
            SettingsUiState(statusMessage = "Connection cleared.")
        }
    }

    fun clearLocalChatHistory() {
        viewModelScope.launch {
            chatRepository.clearLocalHistory()
            _uiState.update {
                it.copy(statusMessage = "Local chat history cleared on this phone.")
            }
        }
    }
}