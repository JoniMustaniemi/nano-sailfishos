package com.nano.sailfish.data.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.nano.sailfish.data.remote.UrlNormalizer
import com.nano.sailfish.domain.model.ConnectionSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepository(context: Context) {
    private val prefs: SharedPreferences = createPrefs(context.applicationContext)

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<ConnectionSettings> = _settings.asStateFlow()

    fun save(apiBaseUrl: String, apiKey: String, verified: Boolean) {
        val normalized = UrlNormalizer.normalizeApiBaseUrl(apiBaseUrl) ?: ""
        prefs.edit()
            .putString(KEY_API_URL, normalized)
            .putString(KEY_API_KEY, apiKey.trim())
            .putBoolean(KEY_VERIFIED, verified)
            .apply()
        _settings.value = ConnectionSettings(
            apiBaseUrl = normalized,
            apiKey = apiKey.trim(),
            connectionVerified = verified,
        )
    }

    fun clear() {
        prefs.edit().clear().apply()
        _settings.value = ConnectionSettings()
    }

    fun snapshot(): ConnectionSettings = _settings.value

    private fun readSettings(): ConnectionSettings {
        return ConnectionSettings(
            apiBaseUrl = prefs.getString(KEY_API_URL, "") ?: "",
            apiKey = prefs.getString(KEY_API_KEY, "") ?: "",
            connectionVerified = prefs.getBoolean(KEY_VERIFIED, false),
        )
    }

    companion object {
        private const val PREFS_NAME = "nano_connection"
        private const val KEY_API_URL = "api_base_url"
        private const val KEY_API_KEY = "api_key"
        private const val KEY_VERIFIED = "connection_verified"

        private fun createPrefs(context: Context): SharedPreferences {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            return EncryptedSharedPreferences.create(
                context,
                PREFS_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
            )
        }
    }
}