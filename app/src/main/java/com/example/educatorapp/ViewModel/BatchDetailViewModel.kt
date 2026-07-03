package com.example.educatorapp.ViewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.educatorapp.domain.Model.Attendance
import com.example.educatorapp.domain.Model.Batch
import com.example.educatorapp.domain.repository.EducatorRepository
import com.example.educatorapp.remote.dto.BatchRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BatchDetailViewModel
    @Inject constructor(private val repository: EducatorRepository) : ViewModel() {

    private val _batch = MutableLiveData<Batch?>()
    val batch: LiveData<Batch?> = _batch

    private val _attendanceHistory = MutableLiveData<com.example.educatorapp.util.Resource<List<com.example.educatorapp.remote.dto.AttendanceResponse>>>()
    val attendanceHistory: LiveData<com.example.educatorapp.util.Resource<List<com.example.educatorapp.remote.dto.AttendanceResponse>>> = _attendanceHistory

    private val _batchStudentCount = MutableLiveData<com.example.educatorapp.util.Resource<com.example.educatorapp.remote.dto.BatchStudentCountResponse>>()
    val batchStudentCount: LiveData<com.example.educatorapp.util.Resource<com.example.educatorapp.remote.dto.BatchStudentCountResponse>> = _batchStudentCount



    fun fetchAttendanceHistory(studentEmail: String, batchCode: String) {
        viewModelScope.launch {
            _attendanceHistory.value = com.example.educatorapp.util.Resource.Loading()
            try {
                val response = repository.getAttendanceByStudentRemote(studentEmail)
                if (response.isSuccessful && response.body() != null) {
                    val filtered = response.body()!!.filter { it.batch_Code == batchCode }
                    _attendanceHistory.value = com.example.educatorapp.util.Resource.Success(filtered)
                } else {
                    _attendanceHistory.value = com.example.educatorapp.util.Resource.Error(response.message() ?: "Failed to fetch attendance")
                }
            } catch (e: Exception) {
                _attendanceHistory.value = com.example.educatorapp.util.Resource.Error(e.message ?: "Error")
            }
        }
    }

    fun fetchAttendanceByStudentForBatch(studentEmail: String, batchCode: String) {
        fetchAttendanceHistory(studentEmail, batchCode)
    }

    fun fetchPresentStudentsBetweenDates(startDate: String, endDate: String, batchCode: String) {
        viewModelScope.launch {
            _attendanceHistory.value = com.example.educatorapp.util.Resource.Loading()
            try {
                val response = repository.getPresentStudentsBetweenDates(startDate, endDate)
                if (response.isSuccessful && response.body() != null) {
                    // Filter by batch code only - don't filter by isPresent for date range
                    val filtered = response.body()!!.filter { it.batch_Code == batchCode }
                    _attendanceHistory.value = com.example.educatorapp.util.Resource.Success(filtered)
                } else {
                    val errorMsg = response.errorBody()?.string() ?: response.message() ?: "Failed to fetch attendance"
                    _attendanceHistory.value = com.example.educatorapp.util.Resource.Error(errorMsg)
                }
            } catch (e: Exception) {
                _attendanceHistory.value = com.example.educatorapp.util.Resource.Error("Error: ${e.message ?: "Unknown error"}")
            }
        }
    }

    fun fetchMonthlyAttendance(month: Int, year: Int, batchCode: String) {
        viewModelScope.launch {
            _attendanceHistory.value = com.example.educatorapp.util.Resource.Loading()
            try {
                val response = repository.getMonthlyAttendance(month, year)
                if (response.isSuccessful && response.body() != null) {
                    val filtered = response.body()!!.filter { it.batch_Code == batchCode }
                    _attendanceHistory.value = com.example.educatorapp.util.Resource.Success(filtered)
                } else {
                    val errorMsg = response.errorBody()?.string() ?: response.message() ?: "Failed to fetch monthly attendance"
                    _attendanceHistory.value = com.example.educatorapp.util.Resource.Error(errorMsg)
                }
            } catch (e: Exception) {
                _attendanceHistory.value = com.example.educatorapp.util.Resource.Error("Error: ${e.message ?: "Unknown error"}")
            }
        }
    }

    fun fetchBatchStudentCountRemote(batchCode: String) {
        viewModelScope.launch {
            _batchStudentCount.value = com.example.educatorapp.util.Resource.Loading()
            try {
                val response = repository.getBatchStudentCountRemote(batchCode)
                if (response.isSuccessful && response.body() != null) {
                    val countInfo = response.body()!!
                    countInfo.batchCode = batchCode
                    _batchStudentCount.value = com.example.educatorapp.util.Resource.Success(countInfo)
                } else {
                    _batchStudentCount.value = com.example.educatorapp.util.Resource.Error(response.message() ?: "Failed")
                }
            } catch (e: Exception) {
                _batchStudentCount.value = com.example.educatorapp.util.Resource.Error(e.message ?: "Error")
            }
        }
    }

    fun fetchBatch(batchCode: String) {
        viewModelScope.launch {
            try {
                val response = repository.getBatchByCodeRemote(batchCode)
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    _batch.value = Batch(
                        id = body.batch_Id.toLong(),
                        batchCode = body.batchCode,
                        courseName = body.course_Name,
                        teacherName = body.trainer_Email, // Assuming trainer email is used as name for now or fetched elsewhere
                        startDate = body.created_At,
                        createdAt = 0L // or parse from body.created_At
                    )
                } else {
                    _batch.value = null
                }
            } catch (e: Exception) {
                _batch.value = null
            }
        }
    }
}
class BatchDetailViewModelFactory(private val repository: EducatorRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BatchDetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BatchDetailViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
