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
import com.example.educatorapp.StudentDashboard.StudentHomeFragment
import com.example.educatorapp.StudentDashboard.BatchFragment.StudentBatchFragment
import com.example.educatorapp.StudentDashboard.StudentStoreFragment
import com.example.educatorapp.StudentDashboard.ProfileFragment.StudentProfileFragment

sealed class StudentRoute(val route: String) {
    object Home : StudentRoute("home")
    object Batches : StudentRoute("batches")
    object Store : StudentRoute("store")
    object Profile : StudentRoute("profile")
}

@Composable
fun StudentNavHost(
    navController: NavHostController,
    startDestination: String = StudentRoute.Home.route,
    fragmentManager: FragmentManager? = null
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = Modifier.fillMaxSize()
    ) {
        composable(StudentRoute.Home.route) {
            FragmentContainer(
                fragment = StudentHomeFragment(),
                fragmentManager = fragmentManager
            )
        }
        composable(StudentRoute.Batches.route) {
            FragmentContainer(
                fragment = StudentBatchFragment(),
                fragmentManager = fragmentManager
            )
        }
        composable(StudentRoute.Store.route) {
            FragmentContainer(
                fragment = StudentStoreFragment(),
                fragmentManager = fragmentManager
            )
        }
        composable(StudentRoute.Profile.route) {
            FragmentContainer(
                fragment = StudentProfileFragment(),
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
