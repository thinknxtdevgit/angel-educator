package com.example.educatorapp.Reuseable

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

import com.example.educatorapp.AdminDashboard.AdminDashboardActivity
import com.example.educatorapp.StudentDashboard.StudentDashboardActivity
import com.example.educatorapp.TeacherDashboard.TeacherDashboardActivity
import com.example.educatorapp.domain.Model.NotificationItem
import com.example.educatorapp.ui.screens.NotificationScreen
import com.example.educatorapp.ui.theme.EducatorAppTheme
import com.example.educatorapp.util.Constants
import com.example.educatorapp.util.SessionManager
import com.example.educatorapp.auth.LoginActivity

class NotificationActivity : ComponentActivity() {

    private var userType: String? = null
    private val notificationList = mutableListOf<NotificationItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sessionManager = SessionManager(this)
        if (!sessionManager.isLoggedIn()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        userType = intent.getStringExtra("USER_TYPE")

        setContent {
            EducatorAppTheme {
                NotificationScreen(
                    notifications = notificationList,
                    onBackClick = {
                        onBackPressedDispatcher.onBackPressed()
                    }
                )
            }
        }

        // Example: simulate push notification
        addNotification(
            NotificationItem(
                "New Batch Added",
                "Batch A101 has been created"
            )
        )
    }

    private fun addNotification(notification: NotificationItem) {
        notificationList.add(0, notification)
    }

    @Deprecated("This method has been deprecated in favor of using the\n      {@link OnBackPressedDispatcher} via {@link #getOnBackPressedDispatcher()}.\n      The OnBackPressedDispatcher controls how back button events are dispatched\n      to one or more {@link OnBackPressedCallback} objects.")
    @SuppressLint("MissingSuperCall")
    override fun onBackPressed() {
        navigateBack()
    }

    private fun navigateBack() {
        val intent = when (userType) {
            Constants.USER_STUDENT -> Intent(this, StudentDashboardActivity::class.java)
            Constants.USER_TEACHER -> Intent(this, TeacherDashboardActivity::class.java)
            Constants.USER_ADMIN -> Intent(this, AdminDashboardActivity::class.java)
            else -> null
        }

        intent?.apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(this)
            finish()
        }
    }
}