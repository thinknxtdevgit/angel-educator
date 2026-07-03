package com.example.educatorapp.TeacherDashboard.ProfileFragment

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
import com.example.educatorapp.TeacherDashboard.BatchFragment.TeacherBatchDetailActivity
import com.example.educatorapp.ViewModel.TeacherViewModel
import com.example.educatorapp.util.Resource
import com.example.educatorapp.util.SessionManager
import com.example.educatorapp.ui.screens.TeacherProfileBatchesScreen
import com.example.educatorapp.ui.theme.EducatorAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TeacherProfileBatchFragment: Fragment() {
    private val viewModel: TeacherViewModel by viewModels()
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        setContent {
            EducatorAppTheme {
                TeacherProfileBatchContent(
                    viewModel = viewModel,
                    fragment = this@TeacherProfileBatchFragment
                )
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())
    }
}

@Composable
private fun TeacherProfileBatchContent(
    viewModel: TeacherViewModel,
    fragment: TeacherProfileBatchFragment
) {
    val sessionManager = SessionManager(fragment.requireContext())
    
    // Observe LiveData using observeAsState
    val remoteBatchesResource = viewModel.remoteBatches.observeAsState()
    val batchStudentCountResource = viewModel.batchStudentCount.observeAsState()

    val filteredBatchList = remember { mutableStateOf<List<Batch>>(emptyList()) }
    val studentCounts = remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    val isLoading = remember { mutableStateOf(false) }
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
                    filteredBatchList.value = batches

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
                Toast.makeText(fragment.requireContext(), "Failed to load: ${resource.message}", Toast.LENGTH_SHORT).show()
            }
        }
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

    // Fetch data on first composition only
    LaunchedEffect(Unit) {
        if (!dataLoaded.value) {
            val name = sessionManager.getUserName() ?: ""
            sessionManager.getUserEmail()?.let {
                viewModel.fetchBatchesRemote(it)
                dataLoaded.value = true
            }
        }
    }

    // Display TeacherProfileBatchesScreen
    TeacherProfileBatchesScreen(
        batches = filteredBatchList.value,
        isLoading = isLoading.value,
        studentCounts = studentCounts.value,
        onBatchClick = { batch ->
            val intent = Intent(fragment.requireContext(), TeacherBatchDetailActivity::class.java)
            intent.putExtra("BATCH_CODE", batch.batchCode)
            intent.putExtra("BATCH_ID", batch.id)
            fragment.startActivity(intent)
        }
    )
}