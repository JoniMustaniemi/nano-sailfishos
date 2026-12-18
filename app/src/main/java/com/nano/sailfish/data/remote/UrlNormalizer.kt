package com.nano.sailfish.data.remote

object UrlNormalizer {
    fun normalizeApiBaseUrl(raw: String): String? {
        val trimmed = raw.trim().removeSuffix("/")
        if (trimmed.isEmpty()) {
            return null
        }
        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
            return null
        }
        return try {
            val url = java.net.URL(trimmed)
            if (url.host.isNullOrBlank()) {
                null
            } else {
                trimmed
            }
        } catch (_: Exception) {
            null
        }
    }
}