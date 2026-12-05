package com.example.ternakku.repositori

import com.example.ternakku.apiservice.ServiceApiTernak
import com.example.ternakku.modeldata.ApiErrorParser
import com.example.ternakku.modeldata.LoginRequest
import com.example.ternakku.modeldata.LoginResponse
import com.example.ternakku.modeldata.RegisterRequest
import com.example.ternakku.modeldata.RegisterResponse

interface AuthRepository {
    suspend fun login(email: String, password: String): Result<LoginResponse>
    suspend fun register(username: String, email: String, password: String): Result<RegisterResponse>
    fun logout()
}

class NetworkAuthRepository(
    private val apiService: ServiceApiTernak,
    private val sessionManager: SessionManager
) : AuthRepository {

    override suspend fun login(email: String, password: String): Result<LoginResponse> {
        return try {
            val normalizedEmail = email.trim().lowercase()
            val response = apiService.login(
                LoginRequest(email = normalizedEmail, password = password)
            )
            sessionManager.saveSession(
                token = response.token,
                userId = response.user.id,
                username = response.user.username,
                email = normalizedEmail
            )
            Result.success(response)
        } catch (t: Throwable) {
            Result.failure(Exception(ApiErrorParser.toUserMessage(t), t))
        }
    }

    override suspend fun register(
        username: String,
        email: String,
        password: String
    ): Result<RegisterResponse> {
        return try {
            val response = apiService.register(
                RegisterRequest(
                    username = username.trim(),
                    email = email.trim().lowercase(),
                    password = password
                )
            )
            Result.success(response)
        } catch (t: Throwable) {
            Result.failure(Exception(ApiErrorParser.toUserMessage(t), t))
        }
    }

    override fun logout() {
        sessionManager.clearSession()
    }
}
