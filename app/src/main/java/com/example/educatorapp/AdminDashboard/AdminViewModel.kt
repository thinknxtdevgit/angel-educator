package com.example.educatorapp.AdminDashboard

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
import kotlinx.coroutines.launch

class AdminViewModel(private val repository: EducatorRepository) : ViewModel() {
    
    private val _batchCreationStatus = MutableLiveData<Resource<Unit>>()
    val batchCreationStatus: LiveData<Resource<Unit>> = _batchCreationStatus
    
    private val _deleteStatus = MutableLiveData<Resource<String>>()
    val deleteStatus: LiveData<Resource<String>> = _deleteStatus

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

    fun createBatchRemote(request: BatchRequest) {
        viewModelScope.launch {
            _batchCreationStatus.value = Resource.Loading()
            try {
                val response = repository.createBatchRemote(request)
                if (response.isSuccessful) {
                    _batchCreationStatus.value = Resource.Success(Unit)
                } else {
                    _batchCreationStatus.value = Resource.Error(response.message() ?: "Failed to create batch")
                }
            } catch (e: Exception) {
                _batchCreationStatus.value = Resource.Error(e.message ?: "An error occurred")
            }
        }
    }

    private val _batchStudentCount = MutableLiveData<Resource<com.example.educatorapp.remote.dto.BatchStudentCountResponse>>()
    val batchStudentCount: LiveData<Resource<com.example.educatorapp.remote.dto.BatchStudentCountResponse>> = _batchStudentCount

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
    // AdminViewModelFactory
    class AdminViewModelFactory(private val repository: EducatorRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AdminViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return AdminViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
}
