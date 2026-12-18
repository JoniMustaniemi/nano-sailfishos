package com.nano.sailfish.domain.model

enum class MessageRole(val storageValue: String) {
    USER("user"),
    ASSISTANT("assistant"),
    ;

    companion object {
        fun fromStorage(value: String): MessageRole =
            entries.firstOrNull { it.storageValue == value } ?: ASSISTANT
    }
}