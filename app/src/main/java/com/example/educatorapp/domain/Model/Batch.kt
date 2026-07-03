package com.example.educatorapp.domain.Model

import androidx.room.Entity
import androidx.room.PrimaryKey

data class Batch(

    val id: Long = 0,
    val batchCode: String,
    val courseName: String,
    val teacherName: String,
    val timing: String = "",
    val startDate: String = "",
    val studentCount: Int = 0,
    val attendancePercentage: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis()
)
