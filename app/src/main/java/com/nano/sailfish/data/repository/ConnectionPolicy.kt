package com.nano.sailfish.data.repository

import com.nano.sailfish.data.remote.UrlNormalizer
import com.nano.sailfish.domain.model.ConnectionSettings

object ConnectionPolicy {
    fun isConfigured(settings: ConnectionSettings): Boolean =
        UrlNormalizer.normalizeApiBaseUrl(settings.apiBaseUrl) != null && settings.apiKey.isNotBlank()

    fun isReady(settings: ConnectionSettings): Boolean =
        isConfigured(settings) && settings.connectionVerified
}