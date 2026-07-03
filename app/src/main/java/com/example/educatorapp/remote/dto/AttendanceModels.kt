package com.example.educatorapp.remote.dto

data class AttendanceRequest(
    val id: Int = 0,
    val batch_Code: String,
    val student_Mail: String,
    val trainer_Mail: String,
    val attendance_date: String,
    val isPresent: Boolean,
    val create_At: String
)

data class AttendanceResponse(
    val id: Int,
    val batch_Code: String,
    val student_Mail: String,
    val trainer_Mail: String,
    val attendance_date: String,
    val isPresent: Boolean,
    val create_At: String
)

data class AttendanceStatsResponse(
    val totalClasses: Int,
    val presentCount: Int,
    val absentCount: Int,
    val attendancePercentage: Double
)

data class AttendanceUpdateRequest(
    val id: Int,
    val batch_Code: String,
    val student_Mail: String,
    val trainer_Mail: String,
    val attendance_date: String, // Use String for ISO dates, or a custom Date adapter
    val isPresent: Boolean,
    val create_At: String
)


data class AttendanceListResponse(
    val data: List<AttendanceResponse>? = null,
    val value: List<AttendanceResponse>? = null
) {
    fun getList(): List<AttendanceResponse> = data ?: value ?: emptyList()
}
