package com.example.educatorapp.StudentDashboard

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.educatorapp.domain.Model.Course
import com.example.educatorapp.ViewModel.StudentEnrollViewModel
import com.example.educatorapp.remote.dto.LoginResponse
import com.example.educatorapp.ui.screens.StudentHomeScreen
import com.example.educatorapp.ui.theme.EducatorAppTheme
import com.example.educatorapp.util.Resource
import com.example.educatorapp.util.SessionManager
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class StudentHomeFragment : Fragment() {
    private val viewModel: StudentEnrollViewModel by viewModels()
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setContent {
                EducatorAppTheme {
                    StudentHomeContent(
                        viewModel = viewModel,
                        fragment = this@StudentHomeFragment
                    )
                }
            }
        }
    }
}

@Composable
private fun StudentHomeContent(
    viewModel: StudentEnrollViewModel,
    fragment: StudentHomeFragment
) {
    val sessionManager = SessionManager(fragment.requireContext())
    val userName = sessionManager.getUserName() ?: "Student"
    val email = sessionManager.getUserEmail() ?: ""

    // Observe LiveData using observeAsState
    val usersResource = viewModel.users.observeAsState(initial = null)
    val enrolledBatchesResource = viewModel.enrolledBatches.observeAsState(initial = null)

    val courseList = remember { mutableStateOf<List<Course>>(emptyList()) }
    val enrolledCount = remember { mutableStateOf(0) }
    val isLoading = remember { mutableStateOf(false) }
    val userMap = remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    val dataLoaded = remember { mutableStateOf(false) }
    val usersProcessed = remember { mutableStateOf(false) }
    val batchesProcessed = remember { mutableStateOf(false) }

    // Process users data - only once
    if (!usersProcessed.value) {
        usersResource.value?.let { resource ->
            if (resource is Resource.Success) {
                val map = mutableMapOf<String, String>()
                resource.data?.forEach { user: LoginResponse ->
                    map[user.email] = user.name
                }
                userMap.value = map
                usersProcessed.value = true
            }
        }
    }

    // Process enrolled batches data - only once
    if (!batchesProcessed.value) {
        enrolledBatchesResource.value?.let { resource ->
            when (resource) {
                is Resource.Success -> {
                    isLoading.value = false
                    resource.data?.let { batches ->
                        enrolledCount.value = batches.size
                        val courses = batches.map { batch ->
                            val trainerName = userMap.value[batch.trainerName] ?: batch.trainerName ?: "N/A"
                            Course(
                                courseName = batch.courseName ?: "N/A",
                                batchCode = batch.batch_Code ?: "N/A",
                                trainerName = trainerName
                            )
                        }
                        courseList.value = courses
                        batchesProcessed.value = true
                    }
                }
                is Resource.Error -> {
                    isLoading.value = false
                    Toast.makeText(fragment.requireContext(), resource.message, Toast.LENGTH_SHORT).show()
                    batchesProcessed.value = true
                }
                is Resource.Loading -> {
                    isLoading.value = true
                }
            }
        }
    }

    // Fetch data only once on first composition
    LaunchedEffect(Unit) {
        if (!dataLoaded.value && email.isNotEmpty()) {
            viewModel.fetchUsers()
            viewModel.fetchEnrolledBatches(email)
            dataLoaded.value = true
        }
    }

    // Display StudentHomeScreen
    StudentHomeScreen(
        userName = userName,
        enrolledCount = enrolledCount.value,
        courses = courseList.value,
        isLoading = isLoading.value,
        onFeedbackClick = {
            fragment.openFeedbackUrl()
        },
        onConnectClick = {
            fragment.openTelegramUrl()
        },
        onCourseClick = { course ->
            val intent = Intent(fragment.requireContext(), com.example.educatorapp.StudentDashboard.BatchFragment.StudentBatchDetailActivity::class.java).apply {
                putExtra("BATCH_CODE", course.batchCode)
            }
            fragment.startActivity(intent)
        }
    )
}

// Extension functions to make them accessible from Composable
private fun StudentHomeFragment.openTelegramUrl() {
    val url = "https://web.telegram.org/a/"
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    try {
        startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(requireContext(), "No browser found", Toast.LENGTH_SHORT).show()
    }
}

private fun StudentHomeFragment.openFeedbackUrl() {
    val url = "https://www.google.com/search?sca_esv=2bbc76108a4ecd6f&aep=48&sxsrf=ANbL-n79oaUP0Ey8D7_8OPFk1t7-N9mYDA:1771243923292&si=AL3DRZFIhG6pAqfNLal55wUTwygCG0fClF3UxiOmgw9Hq7nbWTXxh5i5CFfOx1Bhnm5OdQTnwGYr1VVxp8O_sZndJI8MRIHLs5vBHQIXQxNBJ8Mw27jFLC9udTe5wE6cLMkBXPP4ZQu04YoSW4rKO9e6bdEodkc_4Dn_zb4ogRF7GYx7hR-KJ-bMig7mPCsW0U9uZZT0Gej9uIKlD-jACT8DDOerGE2rLbsWkp1KQQmLl_YjS_gcIK4%3D&q=ThinkNEXT+Technologies+-+digital+marketing+industrial+training+internship+chandigarh+mohali+Reviews&sa=X&ved=2ahUKEwjQ1u7m_d2SAxUWR2wGHXX_D98Q0bkNegQIPxAH&biw=1366&bih=641&dpr=1#lrd=0x390fec0fc0000001:0x2fe21eed866f0d52,3,,,,"
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    try {
        startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(requireContext(), "No browser found", Toast.LENGTH_SHORT).show()
    }
}

