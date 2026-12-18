package com.nano.sailfish.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChatRequest(
    val message: String,
    val mode: String = "agent",
)

@Serializable
data class ChatResponse(
    val content: String,
    val speak: Boolean = true,
)

@Serializable
data class ToolCommandDto(
    val id: String = "",
    val label: String = "",
    val message: String = "",
    val category: String = "",
    val description: String = "",
    @SerialName("client_action")
    val clientAction: String = "",
)