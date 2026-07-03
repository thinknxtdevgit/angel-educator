package com.example.educatorapp.remote.dto

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val role: String,
    val isLoggedIn: Boolean = false,
    val createdAt: String
)

data class RegisterResponse(
    val id: Int,
    val name: String,
    val email: String,
    val password: String,
    val role: String,
    val isLoggedIn: Boolean,
    val createdAt: String
)