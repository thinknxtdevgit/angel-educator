package com.example.educatorapp.StudentDashboard.BatchFragment

import android.content.Intent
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
import com.example.educatorapp.domain.Model.Batch
import com.example.educatorapp.ViewModel.StudentEnrollViewModel
import com.example.educatorapp.remote.dto.LoginResponse
import com.example.educatorapp.util.Resource
import com.example.educatorapp.util.SessionManager
import com.example.educatorapp.ui.screens.StudentBatchScreen
import com.example.educatorapp.ui.theme.EducatorAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class StudentBatchFragment : Fragment() {

    private val viewModel: StudentEnrollViewModel by viewModels()

    enum class SortOrder {
        RECENTLY_ADDED,
        SORTED_A_Z
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        setContent {
            EducatorAppTheme {
                StudentBatchContent(
                    viewModel = viewModel,
                    fragment = this@StudentBatchFragment
                )
            }
        }
    }
}

@Composable
private fun StudentBatchContent(
    viewModel: StudentEnrollViewModel,
    fragment: StudentBatchFragment
) {
    val sessionManager = SessionManager(fragment.requireContext())
    val studentEmail = sessionManager.getUserEmail() ?: ""

    // Observe LiveData using observeAsState with initial values
    val usersResource = viewModel.users.observeAsState(initial = null)
    val enrolledBatchesResource = viewModel.enrolledBatches.observeAsState(initial = null)
    val fullAttendanceHistoryResource = viewModel.fullAttendanceHistory.observeAsState(initial = null)
    val attendancePercentagesResource = viewModel.attendancePercentages.observeAsState(initial = null)

    val fullBatchList = remember { mutableStateOf<List<Batch>>(emptyList()) }
    val filteredBatchList = remember { mutableStateOf<List<Batch>>(emptyList()) }
    val searchQuery = remember { mutableStateOf("") }
    val isLoading = remember { mutableStateOf(false) }
    val userMap = remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    val currentSortOrder = remember { mutableStateOf(StudentBatchFragment.SortOrder.RECENTLY_ADDED) }
    val dataLoaded = remember { mutableStateOf(false) }
    val usersProcessed = remember { mutableStateOf(false) }
    val batchesProcessed = remember { mutableStateOf(false) }
    val attendancePercentageMap = remember { mutableStateOf<Map<String, Double>>(emptyMap()) }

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
                        val batchList = batches.map { remoteBatch ->
                            val trainerName = userMap.value[remoteBatch.trainerName] ?: remoteBatch.trainerName ?: "N/A"
                            Batch(
                                batchCode = remoteBatch.batch_Code ?: "",
                                courseName = remoteBatch.courseName ?: "",
                                teacherName = trainerName,
                                attendancePercentage = remoteBatch.attendancePercentage
                            )
                        }
                        fullBatchList.value = batchList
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

    // Apply filtering and sorting when data or search/sort changes
    LaunchedEffect(fullBatchList.value, searchQuery.value, currentSortOrder.value) {
        filterAndSort(fullBatchList.value, searchQuery.value, currentSortOrder.value, filteredBatchList)
    }

    // Fetch data only once on first composition
    LaunchedEffect(Unit) {
        if (!dataLoaded.value && studentEmail.isNotEmpty()) {
            viewModel.fetchUsers()
            viewModel.fetchEnrolledBatches(studentEmail)
            viewModel.fetchFullAttendanceHistory(studentEmail)
            viewModel.fetchAttendancePercentages(studentEmail)
            dataLoaded.value = true
        }
    }

    // Display StudentBatchScreen
    StudentBatchScreen(
        batches = filteredBatchList.value,
        isLoading = isLoading.value,
        searchQuery = searchQuery.value,
        onSearchChange = { query ->
            searchQuery.value = query
            // LaunchedEffect will handle filtering
        },
        onFilterClick = {
            currentSortOrder.value = if (currentSortOrder.value == StudentBatchFragment.SortOrder.RECENTLY_ADDED) {
                StudentBatchFragment.SortOrder.SORTED_A_Z
            } else {
                StudentBatchFragment.SortOrder.RECENTLY_ADDED
            }
            // LaunchedEffect will handle sorting
        },
        onBatchClick = { batch ->
            val intent = Intent(fragment.requireContext(), StudentBatchDetailActivity::class.java)
            intent.putExtra("BATCH_CODE", batch.batchCode)
            intent.putExtra("BATCH_NAME", batch.courseName)
            fragment.startActivity(intent)
        }
    )
}

private fun filterAndSort(
    fullList: List<Batch>,
    query: String,
    sortOrder: StudentBatchFragment.SortOrder,
    filteredBatchList: androidx.compose.runtime.MutableState<List<Batch>>
) {
    val filtered = if (query.isBlank()) {
        fullList
    } else {
        val lowerQuery = query.lowercase()
        fullList.filter {
            it.courseName.lowercase().contains(lowerQuery) ||
            it.batchCode.lowercase().contains(lowerQuery)
        }
    }

    val sorted = when (sortOrder) {
        StudentBatchFragment.SortOrder.RECENTLY_ADDED -> {
            filtered.sortedByDescending { it.createdAt }
        }
        StudentBatchFragment.SortOrder.SORTED_A_Z -> {
            filtered.sortedBy { it.courseName.lowercase() }
        }
    }

    filteredBatchList.value = sorted
}