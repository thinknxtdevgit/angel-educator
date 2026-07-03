package com.example.educatorapp.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.mutableStateOf
import com.example.educatorapp.ui.screens.RegisterScreen
import com.example.educatorapp.ui.theme.EducatorAppTheme
import com.example.educatorapp.util.Resource
import com.example.educatorapp.util.SessionManager
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RegisterActivity : ComponentActivity() {

    private val viewModel: AuthViewModel by viewModels()
    private lateinit var sessionManager: SessionManager
    private var isLoading = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        sessionManager = SessionManager(this)

        viewModel.remoteRegisterStatus.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    isLoading.value = true
                }

                is Resource.Success -> {
                    isLoading.value = false
                    val userData = resource.data
                    if (userData != null) {
                        sessionManager.createSession(
                            userData.name,
                            userData.email,
                            userData.role,
                            userData.id,
                            System.currentTimeMillis()
                        )
                        Toast.makeText(this, "Registration Successful", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this, LoginActivity::class.java))
                        finish()
                    }
                }

                is Resource.Error -> {
                    isLoading.value = false
                    Toast.makeText(
                        this,
                        resource.message ?: "Registration Failed",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        setContent {
            EducatorAppTheme {
                RegisterScreen(
                    isLoading = isLoading.value,
                    onRegisterClick = { fullName, emailOrId, password ->
                        if (fullName.isEmpty() || emailOrId.isEmpty() || password.isEmpty()) {
                            Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT)
                                .show()
                        } else if (!emailOrId.contains("@")) {
                            Toast.makeText(
                                this,
                                "Please enter a valid email including @ symbol",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else if (password.length < 10) {
                            Toast.makeText(
                                this,
                                "Password must be at least 10 characters long",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            viewModel.registerRemote(fullName, emailOrId, password, "student")
                        }
                    },
                    onLoginClick = {
                        startActivity(Intent(this@RegisterActivity, LoginActivity::class.java))
                    }
                )
            }
        }
    }
}
