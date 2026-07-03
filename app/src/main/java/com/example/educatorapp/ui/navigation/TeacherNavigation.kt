package com.example.educatorapp.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.fragment.app.FragmentContainerView
import androidx.fragment.app.FragmentManager
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.educatorapp.TeacherDashboard.TeacherHomeFragment
import com.example.educatorapp.TeacherDashboard.BatchFragment.TeacherBatchFragment
import com.example.educatorapp.TeacherDashboard.ProfileFragment.TeacherProfileFragment

sealed class TeacherRoute(val route: String) {
    object Home : TeacherRoute("home")
    object Batches : TeacherRoute("batches")
    object Profile : TeacherRoute("profile")
}

@Composable
fun TeacherNavHost(
    navController: NavHostController,
    startDestination: String = TeacherRoute.Home.route,
    fragmentManager: FragmentManager? = null
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = Modifier.fillMaxSize()
    ) {
        composable(TeacherRoute.Home.route) {
            FragmentContainer(
                fragment = TeacherHomeFragment(),
                fragmentManager = fragmentManager
            )
        }
        composable(TeacherRoute.Batches.route) {
            FragmentContainer(
                fragment = TeacherBatchFragment(),
                fragmentManager = fragmentManager
            )
        }
        composable(TeacherRoute.Profile.route) {
            FragmentContainer(
                fragment = TeacherProfileFragment(),
                fragmentManager = fragmentManager
            )
        }
    }
}

@Composable
private fun FragmentContainer(
    fragment: androidx.fragment.app.Fragment,
    fragmentManager: FragmentManager?
) {
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { context ->
            FragmentContainerView(context).apply {
                id = android.view.View.generateViewId()
                fragmentManager?.beginTransaction()?.apply {
                    replace(id, fragment)
                    commit()
                }
            }
        }
    )
}
