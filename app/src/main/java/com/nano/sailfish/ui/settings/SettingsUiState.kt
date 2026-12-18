package com.nano.sailfish.ui.settings

import com.nano.sailfish.domain.model.ConnectionSettings

data class SettingsUiState(
    val apiBaseUrl: String = "",
    val apiKey: String = "",
    val statusMessage: String = "",
    val isBusy: Boolean = false,
    val savedSettings: ConnectionSettings = ConnectionSettings(),
)