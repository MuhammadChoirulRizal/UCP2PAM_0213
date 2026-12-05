package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.repositori.AuthRepository
import com.example.ternakku.repositori.SessionManager
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val serverUrl: String = SessionManager.DEFAULT_BASE_URL,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isLoginSuccess: Boolean = false
)

class LoginViewModel(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    var uiState by mutableStateOf(
        LoginUiState(serverUrl = sessionManager.getBaseUrl())
    )
        private set

    fun onEmailChange(email: String) {
        uiState = uiState.copy(email = email, errorMessage = null)
    }

    fun onPasswordChange(password: String) {
        uiState = uiState.copy(password = password, errorMessage = null)
    }

    fun updateServerUrl(rawUrl: String) {
        sessionManager.saveBaseUrl(rawUrl)
        uiState = uiState.copy(serverUrl = sessionManager.getBaseUrl(), errorMessage = null)
    }

    fun resetServerUrl() {
        sessionManager.saveBaseUrl(SessionManager.DEFAULT_BASE_URL)
        uiState = uiState.copy(serverUrl = sessionManager.getBaseUrl(), errorMessage = null)
    }

    fun login() {
        val email = uiState.email.trim()
        val password = uiState.password

        if (email.isBlank() || !email.contains("@")) {
            uiState = uiState.copy(errorMessage = "Masukkan alamat email yang valid")
            return
        }
        if (password.isBlank()) {
            uiState = uiState.copy(errorMessage = "Password wajib diisi")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            authRepository.login(email, password)
                .onSuccess {
                    uiState = uiState.copy(isLoading = false, isLoginSuccess = true)
                }
                .onFailure { err ->
                    uiState = uiState.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal login"
                    )
                }
        }
    }

    fun consumeLoginSuccess() {
        uiState = uiState.copy(isLoginSuccess = false)
    }
}
