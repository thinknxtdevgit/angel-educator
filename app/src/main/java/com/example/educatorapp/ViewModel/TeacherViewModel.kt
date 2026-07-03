package com.example.educatorapp.ViewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.educatorapp.domain.Model.Batch
import com.example.educatorapp.domain.Model.User
import com.example.educatorapp.domain.repository.EducatorRepository
import com.example.educatorapp.remote.dto.BatchRequest
import com.example.educatorapp.util.Resource
import androidx.lifecycle.MutableLiveData
import com.example.educatorapp.remote.dto.AttendanceRequest
import com.example.educatorapp.remote.dto.AttendanceResponse
import com.example.educatorapp.remote.dto.BatchStudentsResponse
import com.example.educatorapp.remote.dto.BatchStudentCountResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import com.example.educatorapp.remote.dto.LoginResponse
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TeacherViewModel
    @Inject constructor(private val repository: EducatorRepository) : ViewModel() {

    private val _batchCreationStatus = MutableLiveData<Resource<Unit>>()
    val batchCreationStatus: LiveData<Resource<Unit>> = _batchCreationStatus

    private val _remoteUsers = MutableLiveData<Resource<List<LoginResponse>>>()
    val remoteUsers: LiveData<Resource<List<LoginResponse>>> = _remoteUsers

    private val _remoteBatches = MutableLiveData<Resource<List<BatchRequest>>>()
    val remoteBatches: LiveData<Resource<List<BatchRequest>>> = _remoteBatches

    private val _addStudentStatus = MutableLiveData<Resource<BatchStudentsResponse>?>()
    val addStudentStatus: LiveData<Resource<BatchStudentsResponse>?> = _addStudentStatus

    private val _remoteBatchStudents = MutableLiveData<Resource<List<BatchStudentsResponse>>>()
    val remoteBatchStudents: LiveData<Resource<List<BatchStudentsResponse>>> = _remoteBatchStudents

    private val _batchUpdateStatus = MutableLiveData<Resource<Unit>>()
    val batchUpdateStatus: LiveData<Resource<Unit>> = _batchUpdateStatus

    private val _batchDeleteStatus = MutableLiveData<Resource<Unit>>()
    val batchDeleteStatus: LiveData<Resource<Unit>> = _batchDeleteStatus

    private val _batchStudentCount = MutableLiveData<Resource<BatchStudentCountResponse>>()
    val batchStudentCount: LiveData<Resource<BatchStudentCountResponse>> = _batchStudentCount
    
    private val _deleteStatus = MutableLiveData<Resource<String>>()
    val deleteStatus: LiveData<Resource<String>> = _deleteStatus





    fun createBatchRemote(request: BatchRequest) {
        viewModelScope.launch {
            _batchCreationStatus.value = Resource.Loading()
            try {
                val response = repository.createBatchRemote(request)
                if (response.isSuccessful) {
                    _batchCreationStatus.value = Resource.Success(Unit)
                } else {
                    _batchCreationStatus.value =
                        Resource.Error(response.message() ?: "Failed to create batch")
                }
            } catch (e: Exception) {
                _batchCreationStatus.value = Resource.Error(e.message ?: "An error occurred")
            }
        }
    }

    fun fetchBatchesRemote(trainerEmail: String) {
        viewModelScope.launch {
            _remoteBatches.value = Resource.Loading()
            try {
                val response = repository.getBatchesRemote()
                if (response.isSuccessful && response.body() != null) {
                    val filtered = response.body()!!.filter {
                        it.trainer_Email.trim().lowercase() == trainerEmail.trim().lowercase()
                    }
                    _remoteBatches.value = Resource.Success(filtered)
                } else {
                    _remoteBatches.value = Resource.Error(response.message())
                }
            } catch (e: Exception) {
                _remoteBatches.value = Resource.Error(e.message ?: "An error occurred")
            }
        }
    }

    fun fetchRemoteStudents() {
        viewModelScope.launch {
            _remoteUsers.value = Resource.Loading()
            try {
                val response = repository.getAllUsersRemote()
                if (response.isSuccessful && response.body() != null) {
                    val students = response.body()!!.filter { it.role.lowercase() == "student" }
                    _remoteUsers.value = Resource.Success(students)
                } else {
                    _remoteUsers.value = Resource.Error(response.message())
                }
            } catch (e: Exception) {
                _remoteUsers.value = Resource.Error(e.message ?: "An error occurred")
            }
        }
    }

    fun fetchRemoteUsers() {
        viewModelScope.launch {
            _remoteUsers.value = Resource.Loading()
            try {
                val response = repository.getAllUsersRemote()
                if (response.isSuccessful && response.body() != null) {
                    _remoteUsers.value = Resource.Success(response.body()!!)
                } else {
                    _remoteUsers.value = Resource.Error(response.message())
                }
            } catch (e: Exception) {
                _remoteUsers.value = Resource.Error(e.message ?: "An error occurred")
            }
        }
    }

    fun deleteUser(email: String) {
        viewModelScope.launch {
            _deleteStatus.value = Resource.Loading()
            try {
                val response = repository.deleteStudentByEmailRemote(email)
                if (response.isSuccessful) {
                    _deleteStatus.value = Resource.Success("Deleted successfully")
                } else {
                    val errorMsg = response.errorBody()?.string() ?: response.message()
                    _deleteStatus.value = Resource.Error(errorMsg)
                }
            } catch (e: Exception) {
                _deleteStatus.value = Resource.Error(e.message ?: "An error occurred")
            }
        }
    }

    fun removeStudentFromBatchRemote(email: String) {
        viewModelScope.launch {
            _deleteStatus.value = Resource.Loading()
            try {
                val response = repository.deleteStudentByEmailRemote(email)
                if (response.isSuccessful) {
                    _deleteStatus.value = Resource.Success("Removed from batch successfully")
                } else {
                    val errorMsg = response.errorBody()?.string() ?: response.message()
                    _deleteStatus.value = Resource.Error(errorMsg)
                }
            } catch (e: Exception) {
                _deleteStatus.value = Resource.Error(e.message ?: "An error occurred")
            }
        }
    }


    fun addStudentToBatchRemote(batchCode: String, studentEmail: String) {
        viewModelScope.launch {
            _addStudentStatus.value = Resource.Loading()
            try {
                val request = com.example.educatorapp.remote.dto.AddStudentToBatchRequest(
                    batchCode = batchCode,
                    student_Email = studentEmail
                )
                val response = repository.addStudentToBatchRemote(request)
                if (response.isSuccessful && response.body() != null) {
                    _addStudentStatus.value = Resource.Success(response.body()!!)
                } else {
                    _addStudentStatus.value =
                        Resource.Error(response.message() ?: "Failed to add student")
                }
            } catch (e: Exception) {
                _addStudentStatus.value = Resource.Error(e.message ?: "An error occurred")
            }
        }
    }
    fun resetAddStudentStatus() {
        _addStudentStatus.value = null
    }


    fun fetchStudentsInBatchRemote(batchCode: String) {
        viewModelScope.launch {
            _remoteBatchStudents.value = Resource.Loading()
            try {
                val response = repository.getStudentsInBatchRemote(batchCode)
                if (response.isSuccessful && response.body() != null) {
                    _remoteBatchStudents.value = Resource.Success(response.body()!!)
                } else {
                    _remoteBatchStudents.value = Resource.Error(response.message() ?: "Failed to fetch students")
                }
            } catch (e: Exception) {
                _remoteBatchStudents.value = Resource.Error(e.message ?: "An error occurred")
            }
        }
    }

    fun updateBatchRemote(id: Int, request: BatchRequest) {
        viewModelScope.launch {
            _batchUpdateStatus.value = Resource.Loading()
            try {
                val response = repository.updateBatchRemote(id, request)
                if (response.isSuccessful) {
                    _batchUpdateStatus.value = Resource.Success(Unit)
                } else {
                    _batchUpdateStatus.value = Resource.Error(response.message() ?: "Failed to update batch")
                }
            } catch (e: Exception) {
                _batchUpdateStatus.value = Resource.Error(e.message ?: "An error occurred")
            }
        }
    }

    fun deleteBatchRemote(id: Int) {
        viewModelScope.launch {
            _batchDeleteStatus.value = Resource.Loading()
            try {
                val response = repository.deleteBatchRemote(id)
                if (response.isSuccessful) {
                    _batchDeleteStatus.value = Resource.Success(Unit)
                } else {
                    _batchDeleteStatus.value = Resource.Error(response.message() ?: "Failed to delete batch")
                }
            } catch (e: Exception) {
                _batchDeleteStatus.value = Resource.Error(e.message ?: "An error occurred")
            }
        }
    }

    suspend fun fetchEnrolledBatchCodes(email: String): List<String> {
        return try {
            val response = repository.getEnrolledBatchesRemote(email)
            if (response.isSuccessful) {
                response.body()?.mapNotNull { it.batch_Code } ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getEnrolledBatchCodes(email: String): List<String> = fetchEnrolledBatchCodes(email)

    fun fetchAllBatchesRemote() {
        viewModelScope.launch {
            _remoteBatches.value = Resource.Loading()
            try {
                val response = repository.getBatchesRemote()
                if (response.isSuccessful && response.body() != null) {
                    _remoteBatches.value = Resource.Success(response.body()!!)
                } else {
                    _remoteBatches.value = Resource.Error(response.message())
                }
            } catch (e: Exception) {
                _remoteBatches.value = Resource.Error(e.message ?: "An error occurred")
            }
        }
    }

    fun fetchBatchStudentCountRemote(batchCode: String) {
        viewModelScope.launch {
            _batchStudentCount.value = Resource.Loading()
            try {
                val response = repository.getBatchStudentCountRemote(batchCode)
                if (response.isSuccessful && response.body() != null) {
                    val countInfo = response.body()!!
                    countInfo.batchCode = batchCode
                    _batchStudentCount.value = Resource.Success(countInfo)
                } else {
                    _batchStudentCount.value = Resource.Error(response.message() ?: "Failed to fetch student count")
                }
            } catch (e: Exception) {
                _batchStudentCount.value = Resource.Error(e.message ?: "An error occurred")
            }
        }
    }
}
