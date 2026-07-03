package com.example.educatorapp.domain.Model




data class User(

    val email: String,
    val name: String,
    val role: String = "Student", // "Trainer", "Teacher", "Student", "Admin"
    val password: String,
    val dateJoined: Long = System.currentTimeMillis(),
    val isLoggedIn: Boolean = false,
)
