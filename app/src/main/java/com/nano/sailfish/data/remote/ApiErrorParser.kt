package com.nano.sailfish.data.remote

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

object ApiErrorParser {
    fun parseDetail(body: String?): String? {
        if (body.isNullOrBlank()) {
            return null
        }
        return try {
            val element = Json.parseToJsonElement(body)
            when {
                element is JsonPrimitive && element.isString -> element.content
                else -> {
                    val obj = element as? JsonObject ?: return null
                    val detail = obj["detail"]
                    val content = obj["content"]
                    when {
                        detail is JsonPrimitive -> detail.content
                        content is JsonPrimitive -> content.content
                        else -> null
                    }
                }
            }
        } catch (_: Exception) {
            null
        }
    }
}