package com.example.educatorapp.domain.repository

import com.example.educatorapp.remote.api.ApiService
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
import retrofit2.http.Query
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EducatorRepository @Inject constructor(
    private val apiService: ApiService
) {

    // Remote functions
    suspend fun loginRemote(loginRequest: LoginRequest): Response<LoginResponse> {
        return apiService.login(loginRequest)
    }

    suspend fun registerRemote(registerRequest: RegisterRequest): Response<RegisterResponse> {
        return apiService.register(registerRequest)
    }

    suspend fun createBatchRemote(request: BatchRequest): Response<Void> {
        return apiService.createUpdateBatch(request)
    }

    suspend fun getAllUsersRemote(): Response<List<LoginResponse>> {
        return apiService.getAllUsers()
    }

    suspend fun getBatchesRemote(): Response<List<BatchRequest>> {
        return apiService.getBatches()
    }

    suspend fun addStudentToBatchRemote(request: AddStudentToBatchRequest): Response<BatchStudentsResponse> {
        return apiService.addStudentToBatch(request)
    }

    suspend fun markAttendanceRemote(request : AttendanceRequest): Response<AttendanceResponse> {
        return apiService.markAttendance(request)
    }

    suspend fun getAttendanceByBatchRemote(batchCode: String): Response<List<AttendanceResponse>> {
        return apiService.getAttendanceByBatch(batchCode)
    }

    suspend fun getAttendanceByStudentRemote(email: String): Response<List<AttendanceResponse>> {
        return apiService.getAttendanceByStudent(email)
    }


    suspend fun getBatchByIdRemote(id: Int): Response<BatchRequest> {
        return apiService.getBatchById(id)
    }


    suspend fun deleteBatchRemote(id: Int): Response<Void> {
        return apiService.deleteBatch(id)
    }

    suspend fun getStudentsInBatchRemote(batchCode: String): Response<List<BatchStudentsResponse>> {
        return apiService.getStudentsInBatchRemote(batchCode)
    }

    suspend fun getBatchStudentCountRemote(batchCode: String): Response<BatchStudentCountResponse> {
        return apiService.getBatchStudentCount(batchCode)
    }

    suspend fun getEnrolledBatchesRemote(email: String): Response<List<BatchStudentsResponse>> {
        return apiService.
        getStudentsInBatches(email)
    }

    suspend fun getAttendanceStatsRemote(studentEmail: String): Response<AttendanceStatsResponse> {
        return apiService.getAttendanceStats(studentEmail)
    }

    suspend fun getBatchByCodeRemote(batchCode: String): Response<BatchRequest> {
        return apiService.getBatchByCode(batchCode)
    }

    suspend fun updateBatchRemote(id: Int, request: BatchRequest): Response<Void> {
        // Assuming createUpdateBatch handles updates if ID is present
        return apiService.createUpdateBatch(request)
    }

    suspend fun deleteStudentByEmailRemote(studentEmail: String): Response<Void> {
        return apiService.deleteStudentbyEmail(studentEmail)
    }

    suspend fun updateLoginStatusRemote(request: LogoutRequest): Response<Void> {
        return apiService.updateLoginStatusRemote(request)
    }

    suspend fun getAttendanceByStudent(studentEmail: String): Response<List<AttendanceResponse>>{
        return apiService.getAttendanceByStudent(studentEmail)
    }
    suspend fun getPresentStudentsBetweenDates(startDate: String, endDate: String): Response<List<AttendanceResponse>> {
        return try {
            val response = apiService.getPresentStudentsBetweenDates(startDate, endDate)
            if (response.isSuccessful) {
                val body = response.body()
                val attendanceList = when (body) {
                    is List<*> -> {
                        // Direct list response - convert LinkedTreeMap items to AttendanceResponse
                        body.mapNotNull { item ->
                            try {
                                when (item) {
                                    is AttendanceResponse -> item
                                    is Map<*, *> -> {
                                        @Suppress("UNCHECKED_CAST")
                                        val map = item as Map<String, Any?>
                                        AttendanceResponse(
                                            id = (map["id"] as? Number)?.toInt() ?: 0,
                                            batch_Code = map["batch_Code"] as? String ?: "",
                                            student_Mail = map["student_Mail"] as? String ?: "",
                                            trainer_Mail = map["trainer_Mail"] as? String ?: "",
                                            attendance_date = map["attendance_date"] as? String ?: "",
                                            isPresent = map["isPresent"] as? Boolean ?: false,
                                            create_At = map["create_At"] as? String ?: ""
                                        )
                                    }
                                    else -> null
                                }
                            } catch (e: Exception) {
                                null
                            }
                        }
                    }
                    is Map<*, *> -> {
                        // Wrapped response - extract data or value field
                        @Suppress("UNCHECKED_CAST")
                        val map = body as Map<String, Any?>
                        val dataList = (map["data"] as? List<*>) ?: (map["value"] as? List<*>) ?: emptyList<Any>()
                        dataList.mapNotNull { item ->
                            try {
                                when (item) {
                                    is AttendanceResponse -> item
                                    is Map<*, *> -> {
                                        @Suppress("UNCHECKED_CAST")
                                        val itemMap = item as Map<String, Any?>
                                        AttendanceResponse(
                                            id = (itemMap["id"] as? Number)?.toInt() ?: 0,
                                            batch_Code = itemMap["batch_Code"] as? String ?: "",
                                            student_Mail = itemMap["student_Mail"] as? String ?: "",
                                            trainer_Mail = itemMap["trainer_Mail"] as? String ?: "",
                                            attendance_date = itemMap["attendance_date"] as? String ?: "",
                                            isPresent = itemMap["isPresent"] as? Boolean ?: false,
                                            create_At = itemMap["create_At"] as? String ?: ""
                                        )
                                    }
                                    else -> null
                                }
                            } catch (e: Exception) {
                                null
                            }
                        }
                    }
                    else -> emptyList()
                }
                Response.success(attendanceList)
            } else {
                Response.error(response.code(), response.errorBody() ?: okhttp3.ResponseBody.create(null, ""))
            }
        } catch (e: Exception) {
            Response.error(500, okhttp3.ResponseBody.create(null, "Error: ${e.message}"))
        }
    }

    suspend fun getMonthlyAttendance(month: Int, year: Int): Response<List<AttendanceResponse>>{
        return apiService.getMonthlyAttendance(month, year)

    }

}