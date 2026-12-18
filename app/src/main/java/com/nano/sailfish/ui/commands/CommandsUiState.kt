package com.nano.sailfish.ui.commands

import com.nano.sailfish.domain.model.ConnectionSettings
import com.nano.sailfish.domain.model.ToolCommand

data class CommandsUiState(
    val connection: ConnectionSettings = ConnectionSettings(),
    val isLoading: Boolean = false,
    val isSending: Boolean = false,
    val groupedCommands: Map<String, List<ToolCommand>> = emptyMap(),
    val statusMessage: String = "",
    val lastResultPreview: String = "",
)