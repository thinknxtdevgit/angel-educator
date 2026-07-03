package com.example.educatorapp.domain.Model

import androidx.room.Entity

@Entity(tableName = "batch_student_cross_ref", primaryKeys = ["batchCode", "studentEmail"])
data class BatchStudentCrossRef(
    val batchCode: String,
    val studentEmail: String
)
