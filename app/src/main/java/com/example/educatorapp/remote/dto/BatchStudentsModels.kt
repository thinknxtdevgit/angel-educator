package com.example.educatorapp.remote.dto

data class AddStudentToBatchRequest(
    val batchCode: String,
    val student_Email: String
)

data class BatchStudentsResponse(
    val id: Int? = null,
    val batch_Code: String? = null,
    val courseName : String? = null,
    val trainerName: String? = null,
    val attendancePercentage: Double,
    val student_Email: String? = null
)

data class BatchStudentCountResponse(
    val totalStudents: Int,
    var batchCode: String = ""
)

