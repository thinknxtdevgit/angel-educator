package com.example.educatorapp.StudentDashboard

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.educatorapp.Reuseable.NotificationActivity
import com.example.educatorapp.ui.navigation.StudentNavHost
import com.example.educatorapp.ui.navigation.StudentRoute
import com.example.educatorapp.ui.screens.DrawerMenuItem
import com.example.educatorapp.ui.screens.DrawerMenuScreen
import com.example.educatorapp.ui.screens.StudentDashboardScreen
import com.example.educatorapp.ui.theme.EducatorAppTheme
import com.example.educatorapp.util.Constants.USER_STUDENT
import com.example.educatorapp.util.SessionManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class StudentDashboardActivity: AppCompatActivity() {
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        sessionManager = SessionManager(this)
        if (!sessionManager.isLoggedIn()) {
            startActivity(Intent(this, com.example.educatorapp.auth.LoginActivity::class.java))
            finish()
            return
        }

        setContent {
            EducatorAppTheme {
                val drawerState = rememberDrawerState(DrawerValue.Closed)
                val scope = rememberCoroutineScope()
                val navController = rememberNavController()

                val drawerMenuItems = listOf(
                    DrawerMenuItem("offline", "Offline Downloads"),
                    DrawerMenuItem("payment", "Payments"),
                    DrawerMenuItem("material", "Free Material"),
                    DrawerMenuItem("testimonial", "Testimonial"),
                    DrawerMenuItem("privacy", "Privacy Policy")
                )

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        DrawerMenuScreen(
                            userName = sessionManager.getUserName() ?: "Student Name",
                            orgCode = "EDU_APP_2026",
                            menuItems = drawerMenuItems,
                            onMenuItemClick = { itemId ->
                                scope.launch {
                                    drawerState.close()
                                }
                                handleDrawerMenuClick(itemId)
                            }
                        )
                    }
                ) {
                    StudentDashboardScreen(
                        userName = sessionManager.getUserName() ?: "Student Name",
                        onDrawerClick = {
                            scope.launch {
                                drawerState.open()
                            }
                        },
                        onNotificationClick = {
                            val intent = Intent(this@StudentDashboardActivity, NotificationActivity::class.java)
                            intent.putExtra("USER_TYPE", USER_STUDENT)
                            startActivity(intent)
                        },
                        onNavigate = { route ->
                            // Ensure graph is set before accessing it
                            navController.graph.let { graph ->
                                navController.navigate(route) {
                                    popUpTo(graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        navController = navController,
                        content = {
                            StudentNavHost(
                                navController = navController,
                                fragmentManager = supportFragmentManager
                            )
                        }
                    )
                }
            }
        }
    }

    private fun handleDrawerMenuClick(itemId: String) {
        when (itemId) {
            "offline" -> {
                startActivity(Intent(this, com.example.educatorapp.StudentDashboard.DrawerLayout.OfflineDownloads::class.java))
            }
            "settings" -> {
                startActivity(Intent(this, com.example.educatorapp.Reuseable.SettingsActivity::class.java))
            }
            "payment" -> {
                startActivity(Intent(this, com.example.educatorapp.StudentDashboard.DrawerLayout.StudentPayments::class.java))
            }
            "material" -> {
                startActivity(Intent(this, com.example.educatorapp.StudentDashboard.DrawerLayout.FreeMaterial::class.java))
            }
            "testimonial" -> {
                startActivity(Intent(this, com.example.educatorapp.StudentDashboard.DrawerLayout.StudentTestimonal::class.java))
            }
        }
    }
}