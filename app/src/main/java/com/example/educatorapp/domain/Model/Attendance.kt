package com.example.educatorapp.domain.Model


data class Attendance(
    val batchCode: String,
    val date: String, // Format: YYYY-MM-DD
    val isPresent: Boolean,
    val topicCovered: String = "",
    val studentEmail: String,
    val remoteId: Int = 0
)
