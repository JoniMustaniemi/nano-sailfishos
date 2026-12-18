package com.nano.sailfish.ui.chat

import com.nano.sailfish.domain.model.ConnectionSettings

data class ChatUiState(
    val draft: String = "",
    val isSending: Boolean = false,
    val errorMessage: String = "",
    val connection: ConnectionSettings = ConnectionSettings(),
)