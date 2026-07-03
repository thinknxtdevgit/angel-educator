package com.example.educatorapp.TeacherDashboard

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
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
import com.example.educatorapp.ui.navigation.TeacherNavHost
import com.example.educatorapp.ui.navigation.TeacherRoute
import com.example.educatorapp.ui.screens.DrawerMenuItem
import com.example.educatorapp.ui.screens.DrawerMenuScreen
import com.example.educatorapp.ui.screens.TeacherDashboardScreen
import com.example.educatorapp.ui.theme.EducatorAppTheme
import com.example.educatorapp.util.Constants.USER_TEACHER
import com.example.educatorapp.util.SessionManager
import dagger.Component
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class TeacherDashboardActivity : AppCompatActivity() {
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
                    DrawerMenuItem("videos", "Videos"),
                    DrawerMenuItem("notice", "Notice Board"),
                    DrawerMenuItem("assignments", "Assignments"),
                    DrawerMenuItem("tests", "Tests"),
                    DrawerMenuItem("privacy", "Privacy Policy")
                )

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        DrawerMenuScreen(
                            userName = sessionManager.getUserName() ?: "Trainer Name",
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
                    TeacherDashboardScreen(
                        trainerName = sessionManager.getUserName() ?: "Trainer Name",
                        onDrawerClick = {
                            scope.launch {
                                drawerState.open()
                            }
                        },
                        onNotificationClick = {
                            val intent = Intent(this@TeacherDashboardActivity, NotificationActivity::class.java)
                            intent.putExtra("USER_TYPE", USER_TEACHER)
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
                            TeacherNavHost(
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
            "settings" -> {
                startActivity(Intent(this, com.example.educatorapp.Reuseable.SettingsActivity::class.java))
            }
            "videos" -> {
                startActivity(Intent(this, com.example.educatorapp.TeacherDashboard.DrawerLayout.TeacherVideosActivity::class.java))
            }
            "notice" -> {
                startActivity(Intent(this, com.example.educatorapp.TeacherDashboard.DrawerLayout.TeacherAnnouncementsActivity::class.java))
            }
            "assignments" -> {
                startActivity(Intent(this, com.example.educatorapp.TeacherDashboard.DrawerLayout.TeacherAssignmentActivity::class.java))
            }
            "tests" -> {
                startActivity(Intent(this, com.example.educatorapp.TeacherDashboard.DrawerLayout.TeacherTestActivity::class.java))
            }
        }
    }
}