package com.example.educatorapp.StudentDashboard.BatchFragment

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.educatorapp.domain.Model.Attendance
import com.example.educatorapp.domain.Model.AttendanceWithStudentName
import com.example.educatorapp.ViewModel.BatchDetailViewModel
import com.example.educatorapp.ViewModel.StudentEnrollViewModel
import com.example.educatorapp.ui.screens.StudentBatchAttendanceScreen
import com.example.educatorapp.ui.theme.EducatorAppTheme
import com.example.educatorapp.util.Resource
import com.example.educatorapp.util.SessionManager
import com.google.android.material.datepicker.MaterialDatePicker
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@AndroidEntryPoint
class BatchAttendanceFragment : Fragment() {

    private val viewModel: BatchDetailViewModel by viewModels()
    private val studentEnrollViewModel: StudentEnrollViewModel by viewModels()

    companion object {
        fun newInstance(batchCode: String): BatchAttendanceFragment {
            val fragment = BatchAttendanceFragment()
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
                BatchAttendanceContent(
                    viewModel = viewModel,
                    studentEnrollViewModel = studentEnrollViewModel,
                    fragment = this@BatchAttendanceFragment,
                    batchCode = arguments?.getString("BATCH_CODE") ?: ""
                )
            }
        }
    }
}

@Composable
private fun BatchAttendanceContent(
    viewModel: BatchDetailViewModel,
    studentEnrollViewModel: StudentEnrollViewModel,
    fragment: BatchAttendanceFragment,
    batchCode: String
) {
    val sessionManager = SessionManager(fragment.requireContext())
    val studentEmail = sessionManager.getUserEmail() ?: ""
    val calendar = remember { mutableStateOf(Calendar.getInstance()) }
    val monthFormat = remember { SimpleDateFormat("MMMM yyyy", Locale.getDefault()) }
    val keyFormat = remember { SimpleDateFormat("yyyy-MM", Locale.getDefault()) }
    val displayDateFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    val todayCalendar = remember { Calendar.getInstance() }

    val startDateLabel = remember { mutableStateOf("From") }
    val endDateLabel = remember { mutableStateOf("To") }
    val monthYear = remember { mutableStateOf(monthFormat.format(calendar.value.time)) }
    val dataLoaded = remember { mutableStateOf(false) }
    val selectedDateState = remember { mutableStateOf(displayDateFormat.format(Date())) }
    // Resource states
    val usersResource = studentEnrollViewModel.users.observeAsState()
    val attendanceHistoryResource = viewModel.attendanceHistory.observeAsState()

    // Derived states
    val isLoadingState = remember { derivedStateOf { attendanceHistoryResource.value is Resource.Loading } }
    
    val userNameMapState = remember(usersResource.value) {
        val resource = usersResource.value
        if (resource is Resource.Success) {
            resource.data?.associate { it.email to it.name } ?: emptyMap()
        } else {
            emptyMap()
        }
    }

    val fullAttendanceListState = remember(attendanceHistoryResource.value, userNameMapState) {
        val resource = attendanceHistoryResource.value
        if (resource is Resource.Success) {
            resource.data?.map { dto ->
                val email = dto.student_Mail
                val studentName = userNameMapState[email] 
                    ?: email.split("@")[0].replace(".", " ").replaceFirstChar { it.uppercase() }
                
                AttendanceWithStudentName(
                    studentName = studentName,
                    isPresent = dto.isPresent,
                    batchCode = dto.batch_Code,
                    studentEmail = email,
                    date = dto.attendance_date,
                    topicCovered = "",
                    remoteId = dto.id
                )
            } ?: emptyList()
        } else {
            emptyList()
        }
    }

    val filteredAttendanceState = remember(fullAttendanceListState, calendar.value, startDateLabel.value, endDateLabel.value) {
        derivedStateOf {
            val selectedMonth = keyFormat.format(calendar.value.time)
            
            // If date range is active (not the initial labels), use date range. Otherwise, use month.
            if (startDateLabel.value != "From" && endDateLabel.value != "To") {
                fullAttendanceListState.filter { it.date in startDateLabel.value..endDateLabel.value }
            } else {
                fullAttendanceListState.filter { it.date.startsWith(selectedMonth) }
            }
        }
    }

    // Process side effects
    LaunchedEffect(attendanceHistoryResource.value) {
        val resource = attendanceHistoryResource.value
        if (resource is Resource.Error) {
            Log.e("BatchAttendanceFragment", "Error: ${resource.message}")
            Toast.makeText(fragment.requireContext(), "Error: ${resource.message}", Toast.LENGTH_SHORT).show()
        }
    }

    // Fetch data only once
    LaunchedEffect(Unit) {
        if (!dataLoaded.value && studentEmail.isNotEmpty() && batchCode.isNotEmpty()) {
            viewModel.fetchAttendanceByStudentForBatch(studentEmail, batchCode)
            studentEnrollViewModel.fetchUsers()
            dataLoaded.value = true
        }
    }

    // Fetch data when date range changes
    LaunchedEffect(startDateLabel.value, endDateLabel.value) {
        if (startDateLabel.value != "From" && endDateLabel.value != "To" && batchCode.isNotEmpty()) {
            try {
                Log.d("BatchAttendanceFragment", "Fetching date range: $startDateLabel.value to $endDateLabel.value for batch $batchCode")
                viewModel.fetchPresentStudentsBetweenDates(startDateLabel.value, endDateLabel.value, batchCode)
            } catch (e: Exception) {
                Log.e("BatchAttendanceFragment", "Error fetching date range: ${e.message}")
                // Fall back to month-based filtering by clearing the date range
                startDateLabel.value = "From"
                endDateLabel.value = "To"
                Toast.makeText(fragment.requireContext(), "Using month-based view instead", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Fetch data when month changes
    LaunchedEffect(calendar.value.get(Calendar.MONTH), calendar.value.get(Calendar.YEAR)) {
        if (startDateLabel.value == "From" && endDateLabel.value == "To" && batchCode.isNotEmpty()) {
            try {
                val month = calendar.value.get(Calendar.MONTH) + 1 // Calendar.MONTH is 0-indexed
                val year = calendar.value.get(Calendar.YEAR)
                viewModel.fetchMonthlyAttendance(month, year, batchCode)
            } catch (e: Exception) {
                Log.e("BatchAttendanceFragment", "Error fetching monthly attendance: ${e.message}")
            }
        }
    }

    // Display UI
    StudentBatchAttendanceScreen(
        startDateLabel = startDateLabel.value,
        endDateLabel = endDateLabel.value,
        monthYear = monthYear.value,
        attendanceRecords = filteredAttendanceState.value,
        isLoading = isLoadingState.value,
        onPrevMonth = {
            calendar.value.add(Calendar.MONTH, -1)
            monthYear.value = monthFormat.format(calendar.value.time)
            startDateLabel.value = "From" // Clear range filter
            endDateLabel.value = "To"
        },
        onNextMonth = {
            val tempCalendar = calendar.value.clone() as Calendar
            tempCalendar.add(Calendar.MONTH, 1)
            if (tempCalendar.before(todayCalendar) ||
                (tempCalendar.get(Calendar.MONTH) == todayCalendar.get(Calendar.MONTH) &&
                 tempCalendar.get(Calendar.YEAR) == todayCalendar.get(Calendar.YEAR))
            ) {
                calendar.value.add(Calendar.MONTH, 1)
                monthYear.value = monthFormat.format(calendar.value.time)
                startDateLabel.value = "From" // Clear range filter
                endDateLabel.value = "To"
            }
        },
        onDateRangePickerClick = {
            showDateRangePicker(fragment, displayDateFormat, selectedDateState.value) { start, end ->
                startDateLabel.value = displayDateFormat.format(Date(start))
                endDateLabel.value = displayDateFormat.format(Date(end))
            }
        },
        onFilterApply = {
            // Logic is already handled by derived state when Labels change
        }
    )
}


private fun showDateRangePicker(
    fragment: Fragment,
    displayDateFormat: SimpleDateFormat,
    selectedDate: String,
    onDateSelected: (Long, Long) -> Unit
) {
    val builder = MaterialDatePicker.Builder.dateRangePicker()
    builder.setTitleText("Select Date Range")
    val picker = builder.build()

    picker.addOnPositiveButtonClickListener { selection ->
        onDateSelected(selection.first, selection.second)
    }
    picker.show(fragment.childFragmentManager, "DATE_RANGE")
}