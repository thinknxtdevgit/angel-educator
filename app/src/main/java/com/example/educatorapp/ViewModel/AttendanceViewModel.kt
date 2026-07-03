package com.example.educatorapp.ViewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.educatorapp.domain.Model.User
import com.example.educatorapp.domain.Model.Attendance
import com.example.educatorapp.domain.Model.AttendanceWithStudentName
import com.example.educatorapp.domain.Model.StudentPresentCount
import com.example.educatorapp.domain.repository.EducatorRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import com.example.educatorapp.remote.dto.AttendanceRequest
import com.example.educatorapp.util.Resource
import androidx.lifecycle.MutableLiveData
import javax.inject.Inject

@HiltViewModel
class AttendanceViewModel
    @Inject constructor(private val repository: EducatorRepository) : ViewModel() {
    
    private val _attendanceStatus = MutableLiveData<Resource<Unit>>()
    val attendanceStatus: LiveData<Resource<Unit>> = _attendanceStatus

    private val _remoteAttendance = MutableLiveData<Resource<List<com.example.educatorapp.remote.dto.AttendanceResponse>>>()
    val remoteAttendance: LiveData<Resource<List<com.example.educatorapp.remote.dto.AttendanceResponse>>> = _remoteAttendance

    private val _remoteBatchStudents = MutableLiveData<Resource<List<com.example.educatorapp.remote.dto.BatchStudentsResponse>>>()
    val remoteBatchStudents: LiveData<Resource<List<com.example.educatorapp.remote.dto.BatchStudentsResponse>>> = _remoteBatchStudents



    fun saveOrUpdateAttendance(attendanceList: List<AttendanceWithStudentName>, trainerEmail: String) {
        viewModelScope.launch {
            _attendanceStatus.value = Resource.Loading()
            try {
                var allSuccess = true
                val sdf = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.getDefault())
                val createdAt = sdf.format(java.util.Date())
                
                attendanceList.forEach { record ->
                    val request = AttendanceRequest(
                        id = record.remoteId,
                        batch_Code = record.batchCode,
                        student_Mail = record.studentEmail,
                        trainer_Mail = trainerEmail,
                        attendance_date = record.date,
                        isPresent = record.isPresent,
                        create_At = createdAt
                    )
                    
                    val response = repository.markAttendanceRemote(request)
                    if (!response.isSuccessful) {
                        allSuccess = false
                    }
                }
                
                if (allSuccess) {
                    _attendanceStatus.value = Resource.Success(Unit)
                } else {
                    _attendanceStatus.value = Resource.Error("Some attendance records failed to sync")
                }
            } catch (e: Exception) {
                _attendanceStatus.value = Resource.Error(e.message ?: "Remote sync failed")
            }
        }
    }



    fun fetchBatchStudentsRemote( batchCode: String) {
        viewModelScope.launch {
            _remoteBatchStudents.value = Resource.Loading()
            try {
                val response = repository.getStudentsInBatchRemote(batchCode)
                if (response.isSuccessful && response.body() != null) {
                    _remoteBatchStudents.value = Resource.Success(response.body()!!)
                    
                    // Optional: sync these students to local DB to ensure names are available
                    // We might need to fetch full user details if the BatchStudentsResponse only has emails
                } else {
                    _remoteBatchStudents.value = Resource.Error(response.message() ?: "Failed to fetch remote students")
                }
            } catch (e: Exception) {
                _remoteBatchStudents.value = Resource.Error(e.message ?: "An error occurred")
            }
        }
    }

    fun fetchAttendanceHistoryRemote(batchCode: String) {
        viewModelScope.launch {
            _remoteAttendance.value = Resource.Loading()
            try {
                val response = repository.getAttendanceByBatchRemote(batchCode)
                if (response.isSuccessful && response.body() != null) {
                    _remoteAttendance.value = Resource.Success(response.body()!!)
                } else {
                    _remoteAttendance.value = Resource.Error(response.message() ?: "Failed to fetch remote attendance")
                }
            } catch (e: Exception) {
                _remoteAttendance.value = Resource.Error(e.message ?: "An error occurred")
            }
        }
    }

    fun fetchAttendanceByStudentForBatch(studentEmail: String, batchCode: String) {
        viewModelScope.launch {
            _remoteAttendance.value = Resource.Loading()
            try {
                val response = repository.getAttendanceByStudent(studentEmail)
                if (response.isSuccessful && response.body() != null) {
                    val filtered = response.body()!!.filter { it.batch_Code == batchCode }
                    _remoteAttendance.value = Resource.Success(filtered)
                } else {
                    _remoteAttendance.value = Resource.Error(response.message() ?: "Failed to fetch attendance")
                }
            } catch (e: Exception) {
                _remoteAttendance.value = Resource.Error(e.message ?: "An error occurred")
            }
        }
    }

    fun fetchPresentStudentsBetweenDates(startDate: String, endDate: String, batchCode: String) {
        viewModelScope.launch {
            _remoteAttendance.value = Resource.Loading()
            try {
                val response = repository.getPresentStudentsBetweenDates(startDate, endDate)
                if (response.isSuccessful && response.body() != null) {
                    // Filter by batch code only - don't filter by isPresent for date range
                    val filtered = response.body()!!.filter { it.batch_Code == batchCode }
                    _remoteAttendance.value = Resource.Success(filtered)
                } else {
                    val errorMsg = response.errorBody()?.string() ?: response.message() ?: "Failed to fetch attendance"
                    _remoteAttendance.value = Resource.Error(errorMsg)
                }
            } catch (e: Exception) {
                _remoteAttendance.value = Resource.Error("Error: ${e.message ?: "Unknown error"}")
            }
        }
    }



}

class AttendanceViewModelFactory(private val repository: EducatorRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AttendanceViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AttendanceViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
