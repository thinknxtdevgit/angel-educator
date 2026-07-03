package com.example.educatorapp.StudentDashboard.BatchFragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.educatorapp.domain.Model.Batch
import com.example.educatorapp.ViewModel.BatchDetailViewModel
import com.example.educatorapp.ViewModel.TeacherViewModel
import com.example.educatorapp.ui.screens.StudentBatchOverviewScreen
import com.example.educatorapp.ui.theme.EducatorAppTheme
import com.example.educatorapp.util.Resource
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class BatchOverviewFragment : Fragment() {

    private val viewModel: BatchDetailViewModel by viewModels()
    private val teacherViewModel: TeacherViewModel by viewModels()

    companion object {
        fun newInstance(batchCode: String): BatchOverviewFragment {
            val fragment = BatchOverviewFragment()
            val args = Bundle()
            args.putString("BATCH_CODE", batchCode)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        setContent {
            EducatorAppTheme {
                BatchOverviewContent(
                    viewModel = viewModel,
                    teacherViewModel = teacherViewModel,
                    fragment = this@BatchOverviewFragment,
                    batchCode = arguments?.getString("BATCH_CODE") ?: ""
                )
            }
        }
    }
}

@Composable
private fun BatchOverviewContent(
    viewModel: BatchDetailViewModel,
    teacherViewModel: TeacherViewModel,
    fragment: BatchOverviewFragment,
    batchCode: String
) {
    // Observe data from ViewModels
    val batchResource = viewModel.batch.observeAsState()
    val batchCountResource = viewModel.batchStudentCount.observeAsState()
    val remoteUsersResource = teacherViewModel.remoteUsers.observeAsState()

    val dataLoaded = remember { mutableStateOf(false) }

    // Map of email to name
    val userNameMap = remember(remoteUsersResource.value) {
        if (remoteUsersResource.value is Resource.Success) {
            remoteUsersResource.value?.data?.associate { it.email to it.name } ?: emptyMap()
        } else {
            emptyMap()
        }
    }

    // Process batch data with mapped trainer name and student count
    val displayBatch = remember(batchResource.value, userNameMap, batchCountResource.value) {
        batchResource.value?.let { batch ->

            
            batch.copy(
                teacherName = userNameMap[batch.teacherName] ?: batch.teacherName,

            )
        }
    }

    // Fetch data on first composition only
    LaunchedEffect(Unit) {
        if (!dataLoaded.value && batchCode.isNotEmpty()) {
            viewModel.fetchBatch(batchCode)
            viewModel.fetchBatchStudentCountRemote(batchCode)
            teacherViewModel.fetchRemoteUsers()
            dataLoaded.value = true
        }
    }

    // Display screen or loading/error
    if (batchResource.value == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        displayBatch?.let { batch ->
            StudentBatchOverviewScreen(batch = batch)
        }
    }
}