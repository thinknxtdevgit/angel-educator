package com.example.educatorapp.remote.dto

data class LoginRequest(
    val email: String,
    val password: String // Existing login uses email/id based on role
)

data class LoginResponse(
    val id: Int,
    val name: String,
    val email: String,
    val role: String,
    val message: String,
    val isLoggedIn: Boolean,
    val createdAt: String? = null
)

data class LogoutRequest(
    val email: String,
    val isLoggedIn: Boolean
)
