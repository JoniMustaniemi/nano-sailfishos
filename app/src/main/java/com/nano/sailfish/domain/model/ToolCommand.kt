package com.nano.sailfish.domain.model

data class ToolCommand(
    val id: String,
    val label: String,
    val message: String,
    val category: String,
    val description: String,
)