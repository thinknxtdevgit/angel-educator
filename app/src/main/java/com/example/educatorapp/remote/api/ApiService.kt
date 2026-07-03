package com.example.educatorapp.remote.api

import com.example.educatorapp.remote.dto.AddStudentToBatchRequest
import com.example.educatorapp.remote.dto.AttendanceRequest
import com.example.educatorapp.remote.dto.AttendanceResponse
import com.example.educatorapp.remote.dto.AttendanceStatsResponse
import com.example.educatorapp.remote.dto.BatchRequest
import com.example.educatorapp.remote.dto.BatchStudentCountResponse
import com.example.educatorapp.remote.dto.BatchStudentsResponse
import com.example.educatorapp.remote.dto.LoginRequest
import com.example.educatorapp.remote.dto.LoginResponse
import com.example.educatorapp.remote.dto.LogoutRequest
import com.example.educatorapp.remote.dto.RegisterRequest
import com.example.educatorapp.remote.dto.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService{
//User
    @POST("api/User/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    // Add more endpoints here
    @POST("api/User/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<RegisterResponse>

    @GET("api/User")
    suspend fun getAllUsers(): Response<List<LoginResponse>>

    @POST("api/User/logout")
    suspend fun updateLoginStatusRemote(
        @Body request: LogoutRequest
    ): Response<Void>
//Batches
    @POST("api/Batches/Upsert")
    suspend fun createUpdateBatch(
        @Body request: BatchRequest
    ): Response<Void>
    @GET("api/Batches")
    suspend fun getBatches(): Response<List<BatchRequest>>

    @GET("api/Batches/{id}")
    suspend fun getBatchById(
        @Path("id") id: Int
    ): Response<BatchRequest>

    @GET("api/Batches/by-code/{batchCode}")
    suspend fun getBatchByCode(
        @Path("batchCode") batchCode: String
        ): Response<BatchRequest>


    @DELETE("api/Batches/{id}")
    suspend fun deleteBatch(
        @Path("id") id: Int
    ): Response<Void>


    //BatchStudents

    @POST("api/BatchStudents/add")
    suspend fun addStudentToBatch(
        @Body request: AddStudentToBatchRequest
    ): Response<BatchStudentsResponse>

    @GET("api/BatchStudents/batch/{batchCode}")
    suspend fun getStudentsInBatchRemote(
        @Path("batchCode") batchId: String,
    ): Response<List<BatchStudentsResponse>>

    @GET("api/BatchStudents/attendance-percentage/{email}")
    suspend fun getStudentsInBatches(
        @Path("email") email :String
    ): Response<List<BatchStudentsResponse>>

    @GET("api/BatchStudents/count/{batchCode}")
    suspend fun getBatchStudentCount(
        @Path("batchCode") batchCode: String
    ): Response<BatchStudentCountResponse>
    @DELETE("api/BatchStudents/delete/{email}")
    suspend fun deleteStudentbyEmail(
        @Path("email") studentEmail: String
    ): Response<Void>
// Attendance
    @POST("api/Attendance/Save")
    suspend fun markAttendance(
        @Body request: AttendanceRequest
    ): Response<AttendanceResponse>

    @GET("api/Attendance/ByBatch/{batchcode}")
    suspend fun getAttendanceByBatch(
        @Path("batchcode") batchCode: String
    ): Response<List<AttendanceResponse>>

    @GET("api/Attendance/ByStudent/{studentEmail}")
    suspend fun getAttendanceByStudent(
        @Path("studentEmail") studentEmail: String
    ): Response<List<AttendanceResponse>>

    @GET("api/Attendance/GetAll")
    suspend fun getAttendanceDetails(
        @Body  request: AttendanceRequest
    ) : Response<AttendanceResponse>

    @GET("api/Attendance/present-students-between-dates")
    suspend fun getPresentStudentsBetweenDates(
        @Query("fromDate") startDate: String,
        @Query("toDate") endDate: String
    ): Response<Any>
    @GET("api/Attendance/stats/{studentEmail}")
    suspend fun getAttendanceStats(
        @Path("studentEmail") studentEmail: String
    ): Response<AttendanceStatsResponse>

    @GET("api/Attendance/monthly-attendance")
    suspend fun getMonthlyAttendance(
        @Query("month") month: Int,
        @Query("year") year: Int
        ): Response<List<AttendanceResponse>>

}


