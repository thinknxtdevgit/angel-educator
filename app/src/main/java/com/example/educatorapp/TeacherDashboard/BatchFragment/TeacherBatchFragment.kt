package com.example.educatorapp.TeacherDashboard.BatchFragment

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
import com.example.educatorapp.ViewModel.TeacherViewModel
import com.example.educatorapp.util.Resource
import com.example.educatorapp.util.SessionManager
import com.example.educatorapp.ui.screens.TeacherBatchScreen
import com.example.educatorapp.ui.theme.EducatorAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TeacherBatchFragment : Fragment() {
    private val viewModel: TeacherViewModel by viewModels()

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
                TeacherBatchContent(
                    viewModel = viewModel,
                    fragment = this@TeacherBatchFragment
                )
            }
        }
    }
}

@Composable
private fun TeacherBatchContent(
    viewModel: TeacherViewModel,
    fragment: TeacherBatchFragment
) {
    val sessionManager = SessionManager(fragment.requireContext())
    
    // Observe LiveData using observeAsState
    val remoteBatchesResource = viewModel.remoteBatches.observeAsState()
    val batchStudentCountResource = viewModel.batchStudentCount.observeAsState()

    val fullBatchList = remember { mutableStateOf<List<Batch>>(emptyList()) }
    val filteredBatchList = remember { mutableStateOf<List<Batch>>(emptyList()) }
    val searchQuery = remember { mutableStateOf("") }
    val isLoading = remember { mutableStateOf(false) }
    val studentCounts = remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    val currentSortOrder = remember { mutableStateOf(TeacherBatchFragment.SortOrder.RECENTLY_ADDED) }
    val dataLoaded = remember { mutableStateOf(false) }
    val fetchedBatchCodes = remember { mutableStateOf(setOf<String>()) }

    // Process remote batches data
    remoteBatchesResource.value?.let { resource ->
        when (resource) {
            is Resource.Loading -> {
                isLoading.value = true
            }
            is Resource.Success -> {
                isLoading.value = false
                resource.data?.let { remoteList ->
                    val batches = remoteList.map {
                        Batch(
                            id = it.batch_Id.toLong(),
                            batchCode = it.batchCode,
                            courseName = it.course_Name,
                            teacherName = sessionManager.getUserName() ?: ""
                        )
                    }
                    fullBatchList.value = batches
                    
                    // Only fetch student counts for batches we haven't fetched yet
                    batches.forEach { batch ->
                        if (!fetchedBatchCodes.value.contains(batch.batchCode)) {
                            viewModel.fetchBatchStudentCountRemote(batch.batchCode)
                            fetchedBatchCodes.value = fetchedBatchCodes.value + batch.batchCode
                        }
                    }
                }
            }
            is Resource.Error -> {
                isLoading.value = false
                Toast.makeText(fragment.requireContext(), "Failed to load batches: ${resource.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Apply filtering and sorting when data or search/sort changes
    LaunchedEffect(fullBatchList.value, searchQuery.value, currentSortOrder.value) {
        filterAndSort(fullBatchList.value, searchQuery.value, currentSortOrder.value, filteredBatchList)
    }

    // Process student count updates
    batchStudentCountResource.value?.let { resource ->
        if (resource is Resource.Success) {
            val remoteStat = resource.data
            if (remoteStat != null) {
                val updatedCounts = studentCounts.value.toMutableMap()
                updatedCounts[remoteStat.batchCode] = remoteStat.totalStudents
                studentCounts.value = updatedCounts
            }
        }
    }

    // Fetch data on first composition only (rate limiting)
    LaunchedEffect(Unit) {
        if (!dataLoaded.value) {
            val name = sessionManager.getUserName() ?: ""
            sessionManager.getUserEmail()?.let {
                viewModel.fetchBatchesRemote(it)
                dataLoaded.value = true
            }
        }
    }

    // Display TeacherBatchScreen with filtered and sorted batches
    TeacherBatchScreen(
        batches = filteredBatchList.value.map { batch ->
            batch.copy(
                courseName = "${batch.courseName} \n (${studentCounts.value[batch.batchCode] ?: 0} students)"
            )
        },
        isLoading = isLoading.value,
        searchQuery = searchQuery.value,
        onSearchChange = { query ->
            searchQuery.value = query
            // LaunchedEffect will handle filtering
        },
        onFilterClick = {
            currentSortOrder.value = if (currentSortOrder.value == TeacherBatchFragment.SortOrder.RECENTLY_ADDED) {
                TeacherBatchFragment.SortOrder.SORTED_A_Z
            } else {
                TeacherBatchFragment.SortOrder.RECENTLY_ADDED
            }
            // LaunchedEffect will handle sorting
        },
        onBatchClick = { batch ->
            val intent = Intent(fragment.requireContext(), TeacherBatchDetailActivity::class.java)
            intent.putExtra("BATCH_CODE", batch.batchCode)
            intent.putExtra("BATCH_ID", batch.id)
            fragment.startActivity(intent)
        }
    )
}

private fun filterAndSort(
    fullList: List<Batch>,
    query: String,
    sortOrder: TeacherBatchFragment.SortOrder,
    filteredBatchList: androidx.compose.runtime.MutableState<List<Batch>>
) {
    val filtered = if (query.isBlank()) {
        fullList
    } else {
        val lowerQuery = query.lowercase()
        fullList.filter {
            it.batchCode.lowercase().contains(lowerQuery) ||
            it.courseName.lowercase().contains(lowerQuery)
        }
    }

    val sorted = when (sortOrder) {
        TeacherBatchFragment.SortOrder.RECENTLY_ADDED -> {
            filtered.sortedByDescending { it.createdAt }
        }
        TeacherBatchFragment.SortOrder.SORTED_A_Z -> {
            filtered.sortedBy { it.batchCode }
        }
    }

    filteredBatchList.value = sorted
}