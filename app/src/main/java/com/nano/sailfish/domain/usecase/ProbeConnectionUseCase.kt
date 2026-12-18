package com.nano.sailfish.domain.usecase

import com.nano.sailfish.data.repository.NanoRepository
import com.nano.sailfish.data.repository.SettingsRepository
import com.nano.sailfish.data.remote.UrlNormalizer

class ProbeConnectionUseCase(
    private val nanoRepository: NanoRepository,
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(apiBaseUrl: String, apiKey: String) {
        nanoRepository.probeConnection(apiBaseUrl, apiKey)
        val normalized = UrlNormalizer.normalizeApiBaseUrl(apiBaseUrl) ?: return
        settingsRepository.save(normalized, apiKey, verified = true)
    }
}