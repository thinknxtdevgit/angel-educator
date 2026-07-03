package com.example.educatorapp.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.educatorapp.domain.repository.EducatorRepository
import com.example.educatorapp.remote.dto.LoginRequest
import com.example.educatorapp.remote.dto.LoginResponse
import com.example.educatorapp.remote.dto.RegisterRequest
import com.example.educatorapp.remote.dto.RegisterResponse
import com.example.educatorapp.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: EducatorRepository
) : ViewModel() {

    private val _remoteLoginStatus = MutableLiveData<Resource<LoginResponse>>()
    val remoteLoginStatus: LiveData<Resource<LoginResponse>> = _remoteLoginStatus

    private val _remoteRegisterStatus = MutableLiveData<Resource<RegisterResponse>>()
    val remoteRegisterStatus: LiveData<Resource<RegisterResponse>> = _remoteRegisterStatus

    fun loginRemote(email: String, password: String) {
        viewModelScope.launch {
            _remoteLoginStatus.value = Resource.Loading()
            try {
                val response = repository.loginRemote(LoginRequest(email, password))
                if (response.isSuccessful && response.body() != null) {
                    _remoteLoginStatus.value = Resource.Success(response.body()!!)
                } else {
                    _remoteLoginStatus.value = Resource.Error(response.message())
                }
            } catch (e: Exception) {
                _remoteLoginStatus.value = Resource.Error(e.message ?: "An error occurred")
            }
        }
    }

    fun registerRemote(name: String, email: String, password: String, role: String) {
        viewModelScope.launch {
            _remoteRegisterStatus.value = Resource.Loading()
            try {
                val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                val createdAt = sdf.format(java.util.Date())
                
                val request = RegisterRequest(
                    name = name,
                    email = email,
                    password = password,
                    role = role,
                    isLoggedIn = false,
                    createdAt = createdAt
                )
                val response = repository.registerRemote(request)
                if (response.isSuccessful && response.body() != null) {
                    _remoteRegisterStatus.value = Resource.Success(response.body()!!)
                } else {
                    _remoteRegisterStatus.value = Resource.Error(response.message())
                }
            } catch (e: Exception) {
                _remoteRegisterStatus.value = Resource.Error(e.message ?: "An error occurred")
            }
        }
    }
}
