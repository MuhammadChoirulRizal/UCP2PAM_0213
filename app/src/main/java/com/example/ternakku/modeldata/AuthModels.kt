package com.example.ternakku.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class UserSession(
    val id: String,
    val username: String
)

@Serializable
data class UserProfile(
    val id: String,
    val username: String,
    val email: String,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

@Serializable
data class RegisterResponse(
    val message: String,
    val data: UserProfile? = null
)

@Serializable
data class LoginResponse(
    val message: String,
    val token: String,
    val user: UserSession
)
