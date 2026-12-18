package com.nano.sailfish.domain.model

data class ConnectionSettings(
    val apiBaseUrl: String = "",
    val apiKey: String = "",
    val connectionVerified: Boolean = false,
)