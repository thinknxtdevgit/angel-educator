package com.example.educatorapp.domain.Model

data class BatchWithStats(
    val batch: Batch,
    val presentCount: Int = 0,
    val totalClasses: Int = 0,
    val attendanceHistory: List<Attendance> = emptyList()
) {
    val attendancePercentage: Float
        get() = if (totalClasses > 0) (presentCount.toFloat() / totalClasses) * 100 else 0f
}
