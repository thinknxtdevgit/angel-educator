package com.example.educatorapp.StudentDashboard.ProfileFragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.educatorapp.domain.Model.Batch
import com.example.educatorapp.StudentDashboard.BatchFragment.StudentBatchDetailActivity
import com.example.educatorapp.ViewModel.StudentEnrollViewModel
import com.example.educatorapp.remote.dto.LoginResponse
import com.example.educatorapp.ui.screens.StudentProfileBatchesScreen
import com.example.educatorapp.ui.theme.EducatorAppTheme
import com.example.educatorapp.util.Resource
import com.example.educatorapp.util.SessionManager
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class StudentProfileBatchesFragment : Fragment() {

    private val viewModel: StudentEnrollViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        setContent {
            EducatorAppTheme {
                StudentProfileBatchesContent(
                    viewModel = viewModel,
                    fragment = this@StudentProfileBatchesFragment
                )
            }
        }
    }
}

@Composable
private fun StudentProfileBatchesContent(
    viewModel: StudentEnrollViewModel,
    fragment: StudentProfileBatchesFragment
) {
    val sessionManager = SessionManager(fragment.requireContext())
    val studentEmail = sessionManager.getUserEmail() ?: ""

    // Observe LiveData using observeAsState with initial values
    val usersResource = viewModel.users.observeAsState(initial = null)
    val enrolledBatchesResource = viewModel.enrolledBatches.observeAsState(initial = null)

    val batchList = remember { mutableStateOf<List<Batch>>(emptyList()) }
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
                        val batchListData = batches.map { remoteBatch ->
                            val trainerName = userMap.value[remoteBatch.trainerName] ?: remoteBatch.trainerName ?: "N/A"
                            Batch(
                                batchCode = remoteBatch.batch_Code ?: "",
                                courseName = remoteBatch.courseName ?: "",
                                teacherName = trainerName
                            )
                        }
                        batchList.value = batchListData
                        batchesProcessed.value = true
                    }
                }
                is Resource.Error -> {
                    isLoading.value = false
                    batchesProcessed.value = true
                }
                is Resource.Loading -> {
                    isLoading.value = true
                }
            }
        }
    }

    // Fetch data only once
    LaunchedEffect(Unit) {
        if (!dataLoaded.value && studentEmail.isNotEmpty()) {
            viewModel.fetchUsers()
            viewModel.fetchEnrolledBatches(studentEmail)
            dataLoaded.value = true
        }
    }

    // Display UI
    StudentProfileBatchesScreen(
        batches = batchList.value,
        isLoading = isLoading.value,
        onBatchClick = { batch ->
            val intent = Intent(fragment.requireContext(), StudentBatchDetailActivity::class.java)
            intent.putExtra("BATCH_CODE", batch.batchCode)
            intent.putExtra("BATCH_NAME", batch.courseName)
            fragment.startActivity(intent)
        }
    )
}
