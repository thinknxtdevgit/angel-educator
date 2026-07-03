package com.example.educatorapp.TeacherDashboard.BatchFragment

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
import com.example.educatorapp.ViewModel.BatchDetailViewModel
import com.example.educatorapp.domain.Model.Batch
import com.example.educatorapp.ui.screens.TeacherBatchOverviewScreen
import com.example.educatorapp.ui.theme.EducatorAppTheme
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@AndroidEntryPoint
class TeacherBatchOverviewFragment : Fragment() {

    private val viewModel: BatchDetailViewModel by viewModels()
    private var batchCode: String = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        setContent {
            EducatorAppTheme {
                TeacherBatchOverviewContent(
                    viewModel = viewModel,
                    fragment = this@TeacherBatchOverviewFragment,
                    batchCode = arguments?.getString("BATCH_CODE") ?: ""
                )
            }
        }
    }

    companion object {
        fun newInstance(batchCode: String): TeacherBatchOverviewFragment {
            val fragment = TeacherBatchOverviewFragment()
            val args = Bundle()
            args.putString("BATCH_CODE", batchCode)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        batchCode = arguments?.getString("BATCH_CODE") ?: return
    }
}

@Composable
private fun TeacherBatchOverviewContent(
    viewModel: BatchDetailViewModel,
    fragment: TeacherBatchOverviewFragment,
    batchCode: String
) {
    // Observe batch data from ViewModel
    val batchResource = viewModel.batch.observeAsState()

    val selectedBatch = remember { mutableStateOf<Batch?>(null) }
    val dataLoaded = remember { mutableStateOf(false) }

    // Process batch data
    batchResource.value?.let { batch ->
        selectedBatch.value = batch
    }

    // Fetch batch data on first composition only
    LaunchedEffect(Unit) {
        if (!dataLoaded.value && batchCode.isNotEmpty()) {
            viewModel.fetchBatch(batchCode)
            dataLoaded.value = true
        }
    }

    // Display screen
    selectedBatch.value?.let { batch ->
        TeacherBatchOverviewScreen(
            batch = batch,
            onMarkAttendanceClick = {
                val intent = Intent(fragment.requireContext(), MarkAttendanceActivity::class.java)
                intent.putExtra("BATCH_CODE", batch.batchCode)
                intent.putExtra("BATCH_ID", batch.id)
                fragment.startActivity(intent)
            }
        )
    }
}