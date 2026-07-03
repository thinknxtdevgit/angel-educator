package com.example.educatorapp.TeacherDashboard

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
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
import com.example.educatorapp.remote.dto.BatchRequest
import com.example.educatorapp.ui.screens.TeacherHomeScreen
import com.example.educatorapp.ui.theme.EducatorAppTheme
import com.example.educatorapp.util.Resource
import com.example.educatorapp.util.SessionManager
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@AndroidEntryPoint
class TeacherHomeFragment : Fragment() {

    private val viewModel: TeacherViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ) = ComposeView(requireContext()).apply {
        setContent {
            EducatorAppTheme {
                TeacherHomeContent(
                    viewModel = viewModel,
                    fragment = this@TeacherHomeFragment
                )
            }
        }
    }

    internal fun createBatch(code: String, course: String, teacherName: String, teacherEmail: String) {
        if (code.isNotEmpty() && course.isNotEmpty()) {
            val sessionManager = SessionManager(requireContext())
            val userId = sessionManager.getUserId()

//            val newLocalBatch = Batch(
//                batchCode = code,
//                courseName = course,
//                teacherName = teacherName
//            )
//            viewModel.insertBatch(newLocalBatch)

            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val createdAt = sdf.format(Date())

            val remoteRequest = BatchRequest(
                user_Id = userId,
                batchCode = code,
                course_Name = course,
                trainer_Email = teacherEmail,
                created_At = createdAt
            )
            viewModel.createBatchRemote(remoteRequest)
        } else {
            Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
        }
    }
}

@Composable
private fun TeacherHomeContent(
    viewModel: TeacherViewModel,
    fragment: TeacherHomeFragment
) {
    val sessionManager = SessionManager(fragment.requireContext())
    val teacherName = sessionManager.getUserName() ?: "Teacher"
    val teacherEmail = sessionManager.getUserEmail() ?: ""

    // Observe LiveData using observeAsState
    val remoteBatchesResource = viewModel.remoteBatches.observeAsState()
    val batchCreationStatusResource = viewModel.batchCreationStatus.observeAsState()
    val batchStudentCountResource = viewModel.batchStudentCount.observeAsState()

    val batchList = remember { mutableStateOf<List<BatchRequest>>(emptyList()) }
    val batchCount = remember { mutableStateOf(0) }
    val isLoading = remember { mutableStateOf(false) }
    val showAddDialog = remember { mutableStateOf(false) }
    val studentCounts = remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    val dataLoaded = remember { mutableStateOf(false) }
    val fetchedBatchCodes = remember { mutableStateOf(setOf<String>()) }
    val isCreatingBatch = remember { mutableStateOf(false) }
    val batchCreationProcessed = remember { mutableStateOf(false) }

    // Process remote batches
    remoteBatchesResource.value?.let { resource ->
        when (resource) {
            is Resource.Loading -> isLoading.value = true
            is Resource.Success -> {
                isLoading.value = false
                resource.data?.let { remoteList ->
                    batchList.value = remoteList
                    batchCount.value = remoteList.size
                    // Only fetch student counts for batches we haven't fetched yet
                    remoteList.forEach { batch ->
                        if (!fetchedBatchCodes.value.contains(batch.batchCode)) {
                            viewModel.fetchBatchStudentCountRemote(batch.batchCode)
                            fetchedBatchCodes.value = fetchedBatchCodes.value + batch.batchCode
                        }
                    }
                }
            }
            is Resource.Error -> {
                isLoading.value = false
                Toast.makeText(
                    fragment.requireContext(),
                    "Failed to load: ${resource.message}",
                    Toast.LENGTH_SHORT
                ).show()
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

    // Process batch creation status with rate limiting
    batchCreationStatusResource.value?.let { resource ->
        when (resource) {
            is Resource.Success -> {
                if (!batchCreationProcessed.value) {
                    showAddDialog.value = false
                    isCreatingBatch.value = false
                    Toast.makeText(
                        fragment.requireContext(),
                        "Batch Created Successfully",
                        Toast.LENGTH_SHORT
                    ).show()
                    // Refresh batches list after successful creation
                    viewModel.fetchBatchesRemote(teacherEmail)
                    batchCreationProcessed.value = true
                }
            }
            is Resource.Error -> {
                isCreatingBatch.value = false
                Toast.makeText(
                    fragment.requireContext(),
                    "Failed to create batch: ${resource.message}",
                    Toast.LENGTH_SHORT
                ).show()
                batchCreationProcessed.value = true
            }
            is Resource.Loading -> {
                isCreatingBatch.value = true
                batchCreationProcessed.value = false
            }
        }
    }

    // Fetch initial data only once
    LaunchedEffect(Unit) {
        if (!dataLoaded.value && teacherEmail.isNotEmpty()) {
            viewModel.fetchBatchesRemote(teacherEmail)
            dataLoaded.value = true
        }
    }

    // Display TeacherHomeScreen with student counts
    TeacherHomeScreen(
        teacherName = teacherName,
        batchCount = batchCount.value,
        batches = batchList.value.map { batch ->
            batch.copy(
                course_Name = "${batch.course_Name} \n (${studentCounts.value[batch.batchCode] ?: 0} students)"
            )
        },
        isLoading = isLoading.value,
        showAddDialog = showAddDialog.value,
        onAddBatchClick = { showAddDialog.value = true },
        onDismissDialog = { showAddDialog.value = false },
        onBatchCreate = { code, course ->
            // Rate limiting: only allow batch creation if not already creating
            if (!isCreatingBatch.value) {
                fragment.createBatch(code, course, teacherName, teacherEmail)
            } else {
                Toast.makeText(
                    fragment.requireContext(),
                    "Batch creation in progress...",
                    Toast.LENGTH_SHORT
                ).show()
            }
        },
        onBatchClick = { batch ->
            val intent = Intent(fragment.requireContext(), TeacherBatchDetailActivity::class.java)
            intent.putExtra("BATCH_CODE", batch.batchCode)
            intent.putExtra("BATCH_ID", batch.batch_Id)
            fragment.startActivity(intent)
        }
    )
}
