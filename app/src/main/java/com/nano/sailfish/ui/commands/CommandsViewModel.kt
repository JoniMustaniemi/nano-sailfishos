package com.nano.sailfish.ui.commands

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nano.sailfish.data.remote.NanoApiException
import com.nano.sailfish.data.repository.SettingsRepository
import com.nano.sailfish.domain.model.ToolCommand
import com.nano.sailfish.domain.usecase.LoadToolCommandsUseCase
import com.nano.sailfish.domain.usecase.SendAgentMessageUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CommandsViewModel(
    private val settingsRepository: SettingsRepository,
    private val sendAgentMessage: SendAgentMessageUseCase,
    private val loadToolCommands: LoadToolCommandsUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(CommandsUiState())
    val uiState: StateFlow<CommandsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { connection ->
                _uiState.update { it.copy(connection = connection) }
            }
        }
    }

    fun refreshCommands() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, statusMessage = "") }
            try {
                val commands = loadToolCommands()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        groupedCommands = commands.groupBy(ToolCommand::category),
                        statusMessage = if (commands.isEmpty()) "No commands returned." else "",
                    )
                }
            } catch (error: NanoApiException) {
                _uiState.update {
                    it.copy(isLoading = false, statusMessage = error.message ?: "Could not load commands.")
                }
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, statusMessage = error.message ?: "Could not load commands.")
                }
            }
        }
    }

    fun runCommand(command: ToolCommand) {
        if (_uiState.value.isSending) {
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSending = true, statusMessage = "Sending…", lastResultPreview = "") }
            try {
                val response = sendAgentMessage(command.message)
                _uiState.update {
                    it.copy(
                        isSending = false,
                        statusMessage = "Sent: ${command.label}",
                        lastResultPreview = response.content,
                    )
                }
            } catch (error: NanoApiException) {
                _uiState.update {
                    it.copy(isSending = false, statusMessage = error.message ?: "Command failed.")
                }
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(isSending = false, statusMessage = error.message ?: "Command failed.")
                }
            }
        }
    }
}