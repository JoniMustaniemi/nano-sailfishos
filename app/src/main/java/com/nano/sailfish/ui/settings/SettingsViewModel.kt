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
        val url = _uiState.value.apiBaseUrl.trim()
        val key = _uiState.value.apiKey.trim()
        _uiState.update { it.copy(apiBaseUrl = url, apiKey = key) }
        val normalized = UrlNormalizer.normalizeApiBaseUrl(url)
        if (normalized == null) {
            _uiState.update { it.copy(statusMessage = "Enter the Pi address, e.g. 192.168.1.10:8080") }
            return
        }
        val host = runCatching { java.net.URL(normalized).host?.lowercase() }.getOrNull()
        if (host == "localhost" || host == "127.0.0.1") {
            _uiState.update {
                it.copy(statusMessage = "localhost only works on the Pi PC. Use the Pi Wi‑Fi IP from hostname -I.")
            }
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