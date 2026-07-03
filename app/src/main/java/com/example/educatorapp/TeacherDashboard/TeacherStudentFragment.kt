package com.example.educatorapp.TeacherDashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.educatorapp.ViewModel.TeacherViewModel
import kotlinx.coroutines.launch
import com.example.educatorapp.domain.Model.User
import androidx.fragment.app.viewModels
import com.example.educatorapp.domain.Model.Batch
import com.example.educatorapp.util.Resource
import com.example.educatorapp.ui.screens.TeacherStudentScreen
import com.example.educatorapp.ui.theme.EducatorAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TeacherStudentFragment : Fragment() {
    private val viewModel: TeacherViewModel by viewModels()

    companion object {
        fun newInstance(batchCode: String): TeacherStudentFragment {
            return TeacherStudentFragment().apply {
                arguments = Bundle().apply {
                    putString("BATCH_CODE", batchCode)
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        setContent {
            EducatorAppTheme {
                TeacherStudentContent(
                    viewModel = viewModel,
                    fragment = this@TeacherStudentFragment,
                    batchCode = arguments?.getString("BATCH_CODE") ?: ""
                )
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Data is fetched in Compose via LaunchedEffect
    }
}

@Composable
private fun TeacherStudentContent(
    viewModel: TeacherViewModel,
    fragment: TeacherStudentFragment,
    batchCode: String
) {
    // Observe LiveData using observeAsState
    val remoteUsersResource = viewModel.remoteUsers.observeAsState()
    val remoteBatchesResource = viewModel.remoteBatches.observeAsState()
    val addStudentStatusResource = viewModel.addStudentStatus.observeAsState()
    val deleteStatusResource = viewModel.deleteStatus.observeAsState()

    val searchQuery = remember { mutableStateOf("") }
    val currentTab = remember { mutableStateOf(0) }
    val dataLoaded = remember { mutableStateOf(false) }

    // Process side effects via LaunchedEffect
    LaunchedEffect(remoteUsersResource.value) {
        val resource = remoteUsersResource.value
        if (resource is Resource.Error) {
            Toast.makeText(fragment.requireContext(), "Server error: ${resource.message}", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(addStudentStatusResource.value) {
        val resource = addStudentStatusResource.value
        if (resource is Resource.Success) {
            Toast.makeText(fragment.requireContext(), "Student added successfully!", Toast.LENGTH_SHORT).show()
            viewModel.fetchRemoteStudents()
            viewModel.resetAddStudentStatus()
        } else if (resource is Resource.Error) {
            Toast.makeText(fragment.requireContext(), "Failed to add student: ${resource.message}", Toast.LENGTH_LONG).show()
            viewModel.resetAddStudentStatus()
        }
    }

    LaunchedEffect(deleteStatusResource.value) {
        val resource = deleteStatusResource.value
        if (resource is Resource.Success) {
            Toast.makeText(fragment.requireContext(), resource.data ?: "Deleted successfully", Toast.LENGTH_SHORT).show()
            viewModel.fetchRemoteStudents()
        } else if (resource is Resource.Error) {
            Toast.makeText(fragment.requireContext(), "Delete failed: ${resource.message}", Toast.LENGTH_SHORT).show()
        }
    }

    // Modern State Management using derivedStateOf
    val isLoadingState = remember { derivedStateOf { 
        remoteUsersResource.value is Resource.Loading || 
        addStudentStatusResource.value is Resource.Loading || 
        deleteStatusResource.value is Resource.Loading 
    } }

    val studentList = remember(remoteUsersResource.value) {
        val resource = remoteUsersResource.value
        if (resource is Resource.Success) {
            resource.data?.distinctBy { it.email }?.map {
                User(name = it.name, email = it.email, role = it.role, password = "", isLoggedIn = it.isLoggedIn)
            } ?: emptyList()
        } else {
            emptyList()
        }
    }

    val activeCountState = remember(studentList) { derivedStateOf { studentList.count { it.isLoggedIn } } }
    val inactiveCountState = remember(studentList) { derivedStateOf { studentList.count { !it.isLoggedIn } } }

    val displayedStudents = remember(studentList, searchQuery.value, currentTab.value) {
        derivedStateOf {
            studentList.filter {
                val matchesSearch = it.name.contains(searchQuery.value, ignoreCase = true) || 
                                 it.email.contains(searchQuery.value, ignoreCase = true)
                val matchesTab = if (currentTab.value == 0) it.isLoggedIn else !it.isLoggedIn
                matchesSearch && matchesTab
            }
        }
    }

    val allBatchesList = remember(remoteBatchesResource.value) {
        val resource = remoteBatchesResource.value
        if (resource is Resource.Success) {
            resource.data?.map { 
                Batch(batchCode = it.batchCode ?: "", courseName = it.course_Name ?: "", teacherName = it.trainer_Email ?: "", studentCount = 0)
            } ?: emptyList()
        } else {
            emptyList()
        }
    }


    // Fetch data on first composition only
    LaunchedEffect(Unit) {
        if (!dataLoaded.value) {
            viewModel.fetchRemoteStudents()
            viewModel.fetchAllBatchesRemote()
            dataLoaded.value = true
        }
    }

    // Display TeacherStudentScreen
    TeacherStudentScreen(
        students = displayedStudents.value,
        isLoading = isLoadingState.value,
        searchQuery = searchQuery.value,
        onSearchChange = { query -> searchQuery.value = query },
        activeCount = activeCountState.value,
        inactiveCount = inactiveCountState.value,
        currentTab = currentTab.value,
        onTabChange = { tab -> currentTab.value = tab },
        onUserClick = { /* Handle user click */ },
        onOptionsClick = { user ->
            showOptionsDialog(fragment, viewModel, user, allBatchesList, emptyMap())
        }
    )
}


private fun showOptionsDialog(
    fragment: Fragment,
    viewModel: TeacherViewModel,
    user: User,
    allBatches: List<Batch>,
    studentBatchMap: Map<String, String>
) {
    val options = arrayOf("Assign to Batch", "Delete Student")
    android.app.AlertDialog.Builder(fragment.requireContext())
        .setTitle("Manage ${user.name}")
        .setItems(options) { _, which ->
            when (which) {
                0 -> showAssignBatchDialog(fragment, viewModel, user, allBatches, studentBatchMap)
                1 -> showDeleteDialog(fragment, viewModel, user)
            }
        }
        .show()
}

private fun showDeleteDialog(fragment: Fragment, viewModel: TeacherViewModel, user: User) {
    android.app.AlertDialog.Builder(fragment.requireContext())
        .setTitle("Delete Student")
        .setMessage("Are you sure you want to delete ${user.name}?")
        .setPositiveButton("Delete") { _, _ ->
            viewModel.deleteUser(user.email)
        }
        .setNegativeButton("Cancel", null)
        .show()
}

private fun showAssignBatchDialog(
    fragment: Fragment,
    viewModel: TeacherViewModel,
    user: User,
    allBatches: List<Batch>,
    studentBatchMap: Map<String, String>
) {
    if (allBatches.isEmpty()) {
        Toast.makeText(fragment.requireContext(), "No batches available", Toast.LENGTH_SHORT).show()
        return
    }

    fragment.viewLifecycleOwner.lifecycleScope.launch {
        val enrolledCodes = viewModel.fetchEnrolledBatchCodes(user.email)

        val batchDisplayNames = allBatches.map { "${it.batchCode} - ${it.courseName} (${it.teacherName})" }.toTypedArray()
        val checkedItems = BooleanArray(allBatches.size) { index ->
            enrolledCodes.contains(allBatches[index].batchCode)
        }

        android.app.AlertDialog.Builder(fragment.requireContext())
            .setTitle("Assign Batches to ${user.name}")
            .setMultiChoiceItems(batchDisplayNames, checkedItems) { _, which, isChecked ->
                checkedItems[which] = isChecked
            }
            .setPositiveButton("Save") { _, _ ->
                allBatches.forEachIndexed { index, batch ->
                    val wasEnrolled = enrolledCodes.contains(batch.batchCode)
                    val isNowChecked = checkedItems[index]

                    if (isNowChecked && !wasEnrolled) {

                        viewModel.addStudentToBatchRemote(batch.batchCode, user.email)
                    } else if (!isNowChecked && wasEnrolled) {
                        viewModel.removeStudentFromBatchRemote(user.email)
                    }
                }
                Toast.makeText(fragment.requireContext(), "Batches updated", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
