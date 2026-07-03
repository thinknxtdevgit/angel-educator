package com.example.educatorapp.Reuseable

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import com.example.educatorapp.auth.LoginActivity
import com.example.educatorapp.ui.screens.SettingsScreen
import com.example.educatorapp.ui.theme.EducatorAppTheme
import com.example.educatorapp.util.SessionManager
import androidx.lifecycle.lifecycleScope
import com.example.educatorapp.EducatorApplication
import com.example.educatorapp.remote.dto.LogoutRequest
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sessionManager = SessionManager(this)
        if (!sessionManager.isLoggedIn()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        setContent {
            EducatorAppTheme {
                SettingsScreen(
                    onLogoutClick = {
                        performLogout(sessionManager)
                    },
                    onBackClick = {
                        onBackPressedDispatcher.onBackPressed()
                    }
                )
            }
        }
    }

    private fun performLogout(sessionManager: SessionManager) {
        val email = sessionManager.getUserEmail() ?: ""
        if (email.isNotEmpty()) {
            val app = application as EducatorApplication
            lifecycleScope.launch(Dispatchers.IO) {
                try {
                    app.repository.updateLoginStatusRemote(LogoutRequest(email, false))
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
        sessionManager.logout()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}