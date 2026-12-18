package com.nano.sailfish.data.remote

object UrlNormalizer {
    fun normalizeApiBaseUrl(raw: String): String? {
        val trimmed = raw.trim().removeSuffix("/")
        if (trimmed.isEmpty()) {
            return null
        }
        val withScheme = when {
            trimmed.startsWith("http://") || trimmed.startsWith("https://") -> trimmed
            else -> "http://$trimmed"
        }
        return try {
            val url = java.net.URL(withScheme)
            if (url.host.isNullOrBlank()) {
                null
            } else {
                withScheme
            }
        } catch (_: Exception) {
            null
        }
    }
}