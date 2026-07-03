package com.example.educatorapp.ViewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.educatorapp.domain.Model.Attendance
import com.example.educatorapp.domain.Model.Batch
import com.example.educatorapp.domain.repository.EducatorRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import com.example.educatorapp.util.Resource
import androidx.lifecycle.MutableLiveData
import com.example.educatorapp.remote.dto.BatchRequest
import com.example.educatorapp.remote.dto.BatchStudentsResponse
import com.example.educatorapp.remote.dto.AttendanceStatsResponse
import com.example.educatorapp.remote.dto.AttendanceResponse
import com.example.educatorapp.remote.dto.LoginResponse
import javax.inject.Inject

@HiltViewModel
class StudentEnrollViewModel
    @Inject constructor(private val repository: EducatorRepository) : ViewModel() {
    
    private val _enrolledBatches = MutableLiveData<Resource<List<BatchStudentsResponse>>>()
    val enrolledBatches: LiveData<Resource<List<BatchStudentsResponse>>> = _enrolledBatches

    private val _availableBatches = MutableLiveData<Resource<List<BatchRequest>>>()
    val availableBatches: LiveData<Resource<List<BatchRequest>>> = _availableBatches

    private val _remoteAttendanceStats = MutableLiveData<Resource<AttendanceStatsResponse>>()
    val remoteAttendanceStats: LiveData<Resource<AttendanceStatsResponse>> = _remoteAttendanceStats

    private val _users = MutableLiveData<Resource<List<LoginResponse>>>()
    val users: LiveData<Resource<List<LoginResponse>>> = _users

    private val _enrollStatus = MutableLiveData<Resource<String>>()
    val enrollStatus: LiveData<Resource<String>> = _enrollStatus

    private val _attendanceHistory = MutableLiveData<Resource<List<AttendanceResponse>>>()
    val attendanceHistory: LiveData<Resource<List<AttendanceResponse>>> = _attendanceHistory

    private val _fullAttendanceHistory = MutableLiveData<Resource<List<AttendanceResponse>>>()
    val fullAttendanceHistory: LiveData<Resource<List<AttendanceResponse>>> = _fullAttendanceHistory

    private val _attendancePercentages = MutableLiveData<Resource<List<BatchStudentsResponse>>>()
    val attendancePercentages: LiveData<Resource<List<BatchStudentsResponse>>> = _attendancePercentages

    fun fetchEnrolledBatches(studentEmail: String) {
        viewModelScope.launch {
            _enrolledBatches.value = Resource.Loading()
            try {
                val response = repository.getEnrolledBatchesRemote(studentEmail)
                if (response.isSuccessful && response.body() != null) {
                    _enrolledBatches.value = Resource.Success(response.body()!!)
                } else {
                    _enrolledBatches.value = Resource.Error(response.message() ?: "Failed to fetch enrolled batches")
                }
            } catch (e: Exception) {
                _enrolledBatches.value = Resource.Error(e.message ?: "An error occurred")
            }
        }
    }
    
    fun enrollInBatchRemote(batchCode: String, studentEmail: String) {
        viewModelScope.launch {
            _enrollStatus.value = Resource.Loading()
            try {
                val request = com.example.educatorapp.remote.dto.AddStudentToBatchRequest(
                    batchCode = batchCode,
                    student_Email = studentEmail
                )
                val response = repository.addStudentToBatchRemote(request)
                if (response.isSuccessful) {
                    _enrollStatus.value = Resource.Success("Successfully enrolled")
                } else {
                    val error = response.errorBody()?.string() ?: response.message()
                    _enrollStatus.value = Resource.Error(error)
                }
            } catch (e: Exception) {
                _enrollStatus.value = Resource.Error(e.message ?: "Enrollment failed")
            }
        }
    }

    fun fetchAttendanceStats(studentEmail: String) {
        viewModelScope.launch {
            _remoteAttendanceStats.value = Resource.Loading()
            try {
                val response = repository.getAttendanceStatsRemote(studentEmail)
                if (response.isSuccessful && response.body() != null) {
                    _remoteAttendanceStats.value = Resource.Success(response.body()!!)
                } else {
                    _remoteAttendanceStats.value = Resource.Error(response.message() ?: "Failed to fetch attendance stats")
                }
            } catch (e: Exception) {
                _remoteAttendanceStats.value = Resource.Error(e.message ?: "An error occurred")
            }
        }
    }

        fun fetchAttendanceHistory(studentEmail: String, batchCode: String) {
        viewModelScope.launch {
            _attendanceHistory.value = Resource.Loading()
            try {
                val response = repository.getAttendanceByStudentRemote(studentEmail)
                if (response.isSuccessful && response.body() != null) {
                    val filtered = response.body()!!.filter { it.batch_Code == batchCode }
                    _attendanceHistory.value = Resource.Success(filtered)
                } else {
                    _attendanceHistory.value = Resource.Error(response.message() ?: "Failed to fetch attendance history")
                }
            } catch (e: Exception) {
                _attendanceHistory.value = Resource.Error(e.message ?: "An error occurred")
            }
        }
    }

    fun fetchFullAttendanceHistory(email: String) {
        viewModelScope.launch {
            _fullAttendanceHistory.value = Resource.Loading()
            try {
                val response = repository.getAttendanceByStudentRemote(email)
                if (response.isSuccessful && response.body() != null) {
                    _fullAttendanceHistory.value = Resource.Success(response.body()!!)
                } else {
                    _fullAttendanceHistory.value = Resource.Error(response.message() ?: "Failed to fetch attendance history")
                }
            } catch (e: Exception) {
                _fullAttendanceHistory.value = Resource.Error(e.message ?: "An error occurred")
            }
        }
    }

    fun fetchAttendancePercentages(email: String) {
        viewModelScope.launch {
            _attendancePercentages.value = Resource.Loading()
            try {
                val response = repository.getEnrolledBatchesRemote(email)
                if (response.isSuccessful && response.body() != null) {
                    _attendancePercentages.value = Resource.Success(response.body()!!)
                } else {
                    _attendancePercentages.value = Resource.Error(response.message() ?: "Failed to fetch attendance percentages")
                }
            } catch (e: Exception) {
                _attendancePercentages.value = Resource.Error(e.message ?: "An error occurred")
            }
        }
    }

    fun fetchUsers() {
        viewModelScope.launch {
            _users.value = Resource.Loading()
            try {
                val response = repository.getAllUsersRemote()
                if (response.isSuccessful && response.body() != null) {
                    _users.value = Resource.Success(response.body()!!)
                } else {
                    _users.value = Resource.Error(response.message() ?: "Failed to fetch users")
                }
            } catch (e: Exception) {
                _users.value = Resource.Error(e.message ?: "An error occurred")
            }
        }
    }

    fun fetchAllBatches() {
        viewModelScope.launch {
            _availableBatches.value = Resource.Loading()
            try {
                val response = repository.getBatchesRemote()
                if (response.isSuccessful && response.body() != null) {
                    _availableBatches.value = Resource.Success(response.body()!!)
                } else {
                    _availableBatches.value = Resource.Error(response.message() ?: "Failed to fetch batches")
                }
            } catch (e: Exception) {
                _availableBatches.value = Resource.Error(e.message ?: "An error occurred")
            }
        }
    }
}

class StudentEnrollViewModelFactory(private val repository: EducatorRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StudentEnrollViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return StudentEnrollViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}