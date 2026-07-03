package com.example.educatorapp.domain.Model

data class AttendanceWithStudentName(
    val batchCode: String,
    val studentEmail: String,
    val studentName: String,
    val date: String,
    val isPresent: Boolean,
    val topicCovered: String = "",
    val remoteId: Int = 0
)
