package com.example.ternakku.repositori

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

class SessionManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _isAuthenticated = MutableStateFlow(getToken() != null)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    private val _sessionExpiredEvents = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val sessionExpiredEvents: SharedFlow<String> = _sessionExpiredEvents.asSharedFlow()

    fun saveSession(token: String, userId: String, username: String, email: String) {
        prefs.edit()
            .putString(KEY_JWT_TOKEN, token)
            .putString(KEY_USER_ID, userId)
            .putString(KEY_USERNAME, username)
            .putString(KEY_EMAIL, email)
            .apply()
        _isAuthenticated.value = true
    }

    fun getToken(): String? = prefs.getString(KEY_JWT_TOKEN, null)?.takeIf { it.isNotBlank() }

    fun getUsername(): String = prefs.getString(KEY_USERNAME, "Peternak") ?: "Peternak"

    fun getUserId(): String = prefs.getString(KEY_USER_ID, "") ?: ""

    fun getEmail(): String = prefs.getString(KEY_EMAIL, "") ?: ""

    fun getBaseUrl(): String =
        prefs.getString(KEY_BASE_URL, DEFAULT_BASE_URL)?.takeIf { it.isNotBlank() }
            ?: DEFAULT_BASE_URL

    fun saveBaseUrl(url: String) {
        val normalized = normalizeBaseUrl(url)
        prefs.edit().putString(KEY_BASE_URL, normalized).apply()
    }

    fun clearSession() {
        prefs.edit()
            .remove(KEY_JWT_TOKEN)
            .remove(KEY_USER_ID)
            .remove(KEY_USERNAME)
            .remove(KEY_EMAIL)
            .apply()
        _isAuthenticated.value = false
    }

    fun expireSession(reason: String = "Sesi JWT berakhir, silakan masuk kembali") {
        clearSession()
        _sessionExpiredEvents.tryEmit(reason)
    }

    companion object {
        private const val PREFS_NAME = "ternakku_auth_prefs"
        private const val KEY_JWT_TOKEN = "jwt_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USERNAME = "username"
        private const val KEY_EMAIL = "email"
        private const val KEY_BASE_URL = "base_url"

        const val DEFAULT_BASE_URL = "http://10.0.2.2:3000/api/v1/"

        fun normalizeBaseUrl(rawUrl: String): String {
            var trimmed = rawUrl.trim()
            if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
                trimmed = "http://$trimmed"
            }
            if (!trimmed.endsWith("/")) {
                trimmed = "$trimmed/"
            }
            if (!trimmed.endsWith("api/v1/")) {
                trimmed = if (trimmed.endsWith("api/")) {
                    "${trimmed}v1/"
                } else {
                    "${trimmed}api/v1/"
                }
            }
            return trimmed
        }
    }
}
