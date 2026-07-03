package com.example.educatorapp.remote.dto

data class BatchRequest(
    val batch_Id: Int = 0,
    val user_Id: Int,
    val batchCode: String,
    val course_Name: String,
    val trainer_Email: String,
    val created_At: String
)

data class BatchResponse(
    val message: String?,
    val success: Boolean?
)
