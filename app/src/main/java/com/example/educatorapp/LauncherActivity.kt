package com.example.educatorapp

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import com.example.educatorapp.StudentDashboard.StudentDashboardActivity
import com.example.educatorapp.TeacherDashboard.TeacherDashboardActivity
import com.example.educatorapp.AdminDashboard.AdminDashboardActivity
import com.example.educatorapp.auth.LoginActivity
import com.example.educatorapp.ui.screens.LauncherScreen
import com.example.educatorapp.ui.theme.EducatorAppTheme
import com.example.educatorapp.util.SessionManager
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LauncherActivity : ComponentActivity() {

    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            EducatorAppTheme {
                LauncherScreen()
            }
        }

        sessionManager = SessionManager(this)

        // Delay for 2 seconds to show the splash screen
        Handler(Looper.getMainLooper()).postDelayed({
            checkSession()
        }, 2000)
    }

    private fun checkSession() {
        if (sessionManager.isLoggedIn()) {
            navigateToDashboard(sessionManager.getUserRole())
        } else {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun navigateToDashboard(role: String?) {
        val intent = when (role?.lowercase()) {
            "teacher", "trainer" -> Intent(this, TeacherDashboardActivity::class.java)
            "student" -> Intent(this, StudentDashboardActivity::class.java)
            "admin" -> Intent(this, AdminDashboardActivity::class.java)
            else -> Intent(this, LoginActivity::class.java)
        }
        startActivity(intent)
        finish()
    }
}