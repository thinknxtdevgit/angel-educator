package com.example.educatorapp.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.mutableStateOf
import com.example.educatorapp.AdminDashboard.AdminDashboardActivity
import com.example.educatorapp.StudentDashboard.StudentDashboardActivity
import com.example.educatorapp.TeacherDashboard.TeacherDashboardActivity
import com.example.educatorapp.ui.screens.LoginScreen
import com.example.educatorapp.ui.theme.EducatorAppTheme
import com.example.educatorapp.util.Resource
import com.example.educatorapp.util.SessionManager
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LoginActivity : ComponentActivity() {

    private val viewModel: AuthViewModel by viewModels()
    private lateinit var sessionManager: SessionManager
    private var isLoading = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()


        sessionManager = SessionManager(this)

        viewModel.remoteLoginStatus.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    isLoading.value = true
                }
                is Resource.Success -> {
                    isLoading.value = false
                    val loginData = resource.data
                    if (loginData != null) {
                        sessionManager.createSession(
                            loginData.name,
                            loginData.email,
                            loginData.role,
                            loginData.id,
                            System.currentTimeMillis()
                        )
                        showToast("${loginData.role} Login Successful")
                        navigateToDashboard(loginData.role)
                    }
                }
                is Resource.Error -> {
                    isLoading.value = false
                    showToast(resource.message ?: "Login Failed")
                }
            }
        }
        setContent {
            EducatorAppTheme {
                LoginScreen(
                    isLoading = isLoading.value,
                    onLoginClick = { emailOrId, pass ->
                        if (emailOrId.isEmpty() || pass.isEmpty()) {
                            showToast("All fields are required")
                        } else if (!emailOrId.contains("@")) {
                            showToast("Please enter a valid email including @ symbol")
                        } else {
                            viewModel.loginRemote(emailOrId, pass)
                        }
                    },
                    onRegisterClick = {
                        startActivity(Intent(this@LoginActivity, RegisterActivity::class.java))
                    }
                )
            }
        }
    }

    private fun navigateToDashboard(role: String?) {
        val trimmedRole = role?.lowercase()?.trim()
        val intent = when (trimmedRole) {
            "teacher", "trainer" -> Intent(this, TeacherDashboardActivity::class.java)
            "student" -> Intent(this, StudentDashboardActivity::class.java)
            "admin" -> Intent(this, AdminDashboardActivity::class.java)
            else -> {
                showToast("Unauthorized role: $role")
                return
            }
        }
        startActivity(intent)
        finish()
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
