package com.example.educatorapp.TeacherDashboard.BatchFragment

import android.app.DatePickerDialog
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
import com.example.educatorapp.domain.Model.AttendanceWithStudentName
import com.example.educatorapp.util.SessionManager
import com.example.educatorapp.util.Resource
import com.example.educatorapp.ViewModel.AttendanceViewModel
import com.example.educatorapp.ViewModel.TeacherViewModel
import com.example.educatorapp.ui.screens.TeacherAttendanceScreen
import com.example.educatorapp.ui.theme.EducatorAppTheme
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale


@AndroidEntryPoint
class TeacherAttendanceFragment : Fragment() {
    private val viewModel: AttendanceViewModel by viewModels()
    private val teacherViewModel: TeacherViewModel by viewModels()
    private lateinit var sessionManager: SessionManager

    companion object {
        fun newInstance(batchCode: String, batchId: Long): TeacherAttendanceFragment {
            return TeacherAttendanceFragment().apply {
                arguments = Bundle().apply {
                    putString("BATCH_CODE", batchCode)
                    putLong("BATCH_ID", batchId)
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ) = ComposeView(requireContext()).apply {
        setContent {
            EducatorAppTheme {
                TeacherAttendanceContent(
                    viewModel = viewModel,
                    teacherViewModel = teacherViewModel,
                    fragment = this@TeacherAttendanceFragment,
                    batchCode = arguments?.getString("BATCH_CODE") ?: "",
                    batchId = arguments?.getLong("BATCH_ID", 0L) ?: 0L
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
private fun TeacherAttendanceContent(
    viewModel: AttendanceViewModel,
    teacherViewModel: TeacherViewModel,
    fragment: TeacherAttendanceFragment,
    batchCode: String,
    batchId: Long
) {
    val sessionManager = SessionManager(fragment.requireContext())
    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    
    val selectedDateState = remember { mutableStateOf(dateFormat.format(Date())) }
    val searchQuery = remember { mutableStateOf("") }

    val dates = remember { mutableStateOf(generateDateList()) }
    val isLoading = remember { mutableStateOf(false) }
    val dataLoaded = remember { mutableStateOf(false) }

    // Observe attendance for selected date (Remote)
    val remoteAttendanceResource = viewModel.remoteAttendance.observeAsState()
    val remoteUsersResource = teacherViewModel.remoteUsers.observeAsState()
    
    // Map of email to name
    val userNameMap = remember(remoteUsersResource.value) {
        if (remoteUsersResource.value is Resource.Success) {
            remoteUsersResource.value?.data?.associate { it.email to it.name } ?: emptyMap()
        } else {
            emptyMap()
        }
    }

    // Process attendance data from remote
    val attendanceList = remember(remoteAttendanceResource.value, selectedDateState.value, searchQuery.value, userNameMap) {
        if (remoteAttendanceResource.value is Resource.Success) {
            val all = remoteAttendanceResource.value?.data ?: emptyList()
            val filteredByDate = all.filter { it.attendance_date.startsWith(selectedDateState.value) }
            val mapped = filteredByDate.map { 
                AttendanceWithStudentName(
                    studentName = userNameMap[it.student_Mail] ?: it.student_Mail.split("@")[0].replaceFirstChar { char -> char.uppercase() },
                    isPresent = it.isPresent,
                    batchCode = it.batch_Code,
                    studentEmail = it.student_Mail,
                    date = it.attendance_date,
                    remoteId = it.id
                )
            }
            filterAttendanceList(mapped, searchQuery.value)
        } else {
            emptyList()
        }
    }
    
    // Observe attendance status for updates
    val attendanceStatusResource = viewModel.attendanceStatus.observeAsState()

    // Process attendance status updates - refresh list after update
    LaunchedEffect(attendanceStatusResource.value) {
        val resource = attendanceStatusResource.value
        if (resource is Resource.Success && dataLoaded.value) {
            isLoading.value = false
            viewModel.fetchAttendanceHistoryRemote(batchCode)
        } else if (resource is Resource.Error) {
            isLoading.value = false
            Toast.makeText(fragment.requireContext(), resource.message, Toast.LENGTH_SHORT).show()
        } else if (resource is Resource.Loading) {
            isLoading.value = true
        }
    }

    // Fetch data on first composition only
    LaunchedEffect(Unit) {
        if (!dataLoaded.value && batchCode.isNotEmpty()) {
            viewModel.fetchAttendanceHistoryRemote(batchCode)
            teacherViewModel.fetchRemoteUsers()
            dataLoaded.value = true
        }
    }

    // Display UI
    TeacherAttendanceScreen(
        selectedDate = selectedDateState.value,
        searchQuery = searchQuery.value,
        onSearchChange = { query ->
            searchQuery.value = query
        },
        dates = dates.value,
        attendanceList = attendanceList,
        onDateClick = { date ->
            val newDate = dateFormat.format(date)
            if (selectedDateState.value != newDate) {
                selectedDateState.value = newDate
            }
        },
        onDateSelectorClick = {
            showDatePicker(fragment, dateFormat, selectedDateState.value) { newDate ->
                selectedDateState.value = newDate
            }
        },
        onMarkAttendanceClick = {
            val intent = Intent(fragment.requireContext(), MarkAttendanceActivity::class.java)
            intent.putExtra("BATCH_CODE", batchCode)
            intent.putExtra("BATCH_ID", batchId)
            intent.putExtra("DATE", selectedDateState.value)
            fragment.startActivity(intent)
        },
        onToggleAttendance = { record ->
            toggleAttendance(viewModel, fragment, sessionManager, record)
        }
    )
}

private fun generateDateList(): List<Date> {
    val dates = mutableListOf<Date>()
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, -8)

    val today = Calendar.getInstance()
    while (cal.timeInMillis <= today.timeInMillis) {
        dates.add(cal.time)
        cal.add(Calendar.DAY_OF_YEAR, 1)
    }
    return dates
}

private fun filterAttendanceList(list: List<AttendanceWithStudentName>, query: String): List<AttendanceWithStudentName> {
    return if (query.isBlank()) {
        list
    } else {
        val lowerQuery = query.lowercase()
        list.filter {
            it.studentName.lowercase().contains(lowerQuery) ||
            it.studentEmail.lowercase().contains(lowerQuery)
        }
    }
}

private fun showDatePicker(
    fragment: Fragment,
    dateFormat: SimpleDateFormat,
    selectedDate: String,
    onDateSelected: (String) -> Unit
) {
    val cal = Calendar.getInstance()
    runCatching { dateFormat.parse(selectedDate) }?.getOrNull()?.let {
        cal.time = it
    }

    DatePickerDialog(
        fragment.requireContext(),
        { _, year, month, day ->
            val selectedCal = Calendar.getInstance()
            selectedCal.set(year, month, day)
            onDateSelected(dateFormat.format(selectedCal.time))
        },
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH),
        cal.get(Calendar.DAY_OF_MONTH)
    ).apply {
        datePicker.maxDate = System.currentTimeMillis()
    }.show()
}

private fun toggleAttendance(
    viewModel: AttendanceViewModel,
    fragment: Fragment,
    sessionManager: SessionManager,
    record: AttendanceWithStudentName
) {
    val trainerEmail = sessionManager.getUserEmail() ?: ""
    
    // Update existing attendance record with toggled status
    // Use the existing remoteId to update the record
    val toggledRecord = AttendanceWithStudentName(
        studentName = record.studentName,
        isPresent = !record.isPresent,
        batchCode = record.batchCode,
        studentEmail = record.studentEmail,
        date = record.date,
        topicCovered = record.topicCovered,
        remoteId = record.remoteId // Use existing ID to update
    )

    // Use unified method that handles both save and update
    viewModel.saveOrUpdateAttendance(listOf(toggledRecord), trainerEmail)
}