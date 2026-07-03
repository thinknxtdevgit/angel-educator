package com.example.educatorapp.TeacherDashboard.BatchFragment

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.example.educatorapp.domain.Model.AttendanceWithStudentName
import com.example.educatorapp.domain.Model.User
import com.example.educatorapp.ViewModel.AttendanceViewModel
import com.example.educatorapp.ViewModel.TeacherViewModel
import com.example.educatorapp.remote.dto.BatchStudentsResponse
import com.example.educatorapp.ui.screens.MarkAttendanceScreen
import com.example.educatorapp.ui.theme.EducatorAppTheme
import com.example.educatorapp.util.Resource
import com.example.educatorapp.util.SessionManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@AndroidEntryPoint
class MarkAttendanceActivity : ComponentActivity() {

    private val attendanceViewModel: AttendanceViewModel by viewModels()
    private val teacherViewModel: TeacherViewModel by viewModels()
    private lateinit var sessionManager: SessionManager
    private var batchCode: String? = null
    private var batchId: Long = 0L
    private var studentList = mutableListOf<User>()
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val displayDateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    private var currentDate: String = dateFormat.format(Date())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        batchCode = intent.getStringExtra("BATCH_CODE")
        val dateExtra = intent.getStringExtra("DATE")
        if (dateExtra != null) {
            currentDate = dateExtra
        }
        batchId = intent.getLongExtra("BATCH_ID", 0L)

        sessionManager = SessionManager(this)

        setContent {
            EducatorAppTheme {
                val dateLabel = remember { mutableStateOf(formatDateLabel(currentDate)) }
                val students = remember { mutableStateOf<List<BatchStudentsResponse>>(emptyList()) }
                val isLoading = remember { mutableStateOf(false) }
                val submitButtonEnabled = remember { mutableStateOf(true) }
                val attendanceState = remember { mutableStateOf<Map<String, Boolean>>(emptyMap()) }
                val dataLoaded = remember { mutableStateOf(false) }
                val observersRegistered = remember { mutableStateOf(false) }
                val userNameMap = remember { mutableStateOf<Map<String, String>>(emptyMap()) }
                val remoteIds = remember { mutableStateOf<Map<String, Int>>(emptyMap()) }

                // Register observers only once
                if (!observersRegistered.value) {
                    // Observe all users to build name map
                    teacherViewModel.remoteUsers.observe(this@MarkAttendanceActivity) { resource ->
                        when (resource) {
                            is Resource.Success -> {
                                val users = resource.data ?: emptyList()
                                userNameMap.value = users.associate { it.email to it.name }
                            }
                            else -> {}
                        }
                    }

                    // Observe remote students
                    attendanceViewModel.remoteBatchStudents.observe(this@MarkAttendanceActivity) { resource ->
                        when (resource) {
                            is Resource.Loading -> isLoading.value = true
                            is Resource.Success -> {
                                isLoading.value = false
                                val remoteStudents = resource.data ?: emptyList()
                                students.value = remoteStudents

                                MainScope().launch {
                                    val fullStudents = mutableListOf<User>()
                                    remoteStudents.forEach { remote ->
                                        val email = remote.student_Email ?: ""
                                        // Try to get name from user map, fallback to email prefix
                                        val name = userNameMap.value[email] 
                                            ?: email.split("@")[0].replace(".", " ").replaceFirstChar { it.uppercase() }
                                        fullStudents.add(User(email = email, name = name, password = ""))
                                    }

                                    studentList.clear()
                                    studentList.addAll(fullStudents)

                                    val newAttendanceMap = mutableMapOf<String, Boolean>()
                                    fullStudents.forEach {
                                        newAttendanceMap[it.email] = false
                                    }
                                    attendanceState.value = newAttendanceMap

                                    // Load previous attendance status from remote data
                                    val attendanceResource = attendanceViewModel.remoteAttendance.value
                                    if (attendanceResource is Resource.Success) {
                                        val allAttendance = attendanceResource.data ?: emptyList()
                                        val filtered = allAttendance.filter { it.attendance_date.startsWith(currentDate) }
                                        
                                        val currentMap = attendanceState.value.toMutableMap()
                                        val currentIds = mutableMapOf<String, Int>()
                                        
                                        filtered.forEach { record ->
                                            if (currentMap.containsKey(record.student_Mail)) {
                                                currentMap[record.student_Mail] = record.isPresent
                                                currentIds[record.student_Mail] = record.id
                                            }
                                        }
                                        attendanceState.value = currentMap
                                        remoteIds.value = currentIds
                                    }
                                }
                            }
                            is Resource.Error -> {
                                isLoading.value = false
                                Toast.makeText(
                                    this@MarkAttendanceActivity,
                                    "Failed to fetch students: ${resource.message}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }

                    // Observe remote attendance to load previous states
                    attendanceViewModel.remoteAttendance.observe(this@MarkAttendanceActivity) { resource ->
                        if (resource is Resource.Success) {
                            val allAttendance = resource.data ?: emptyList()
                            val filtered = allAttendance.filter { it.attendance_date.startsWith(currentDate) }
                            
                            val newMap = attendanceState.value.toMutableMap()
                            val newIds = remoteIds.value.toMutableMap()
                            
                            filtered.forEach { record ->
                                newMap[record.student_Mail] = record.isPresent
                                newIds[record.student_Mail] = record.id
                            }
                            
                            attendanceState.value = newMap
                            remoteIds.value = newIds
                        }
                    }

                    // Observe attendance status
                    attendanceViewModel.attendanceStatus.observe(this@MarkAttendanceActivity) { resource ->
                        when (resource) {
                            is Resource.Loading -> submitButtonEnabled.value = false
                            is Resource.Success -> {
                                submitButtonEnabled.value = true
                                Toast.makeText(this@MarkAttendanceActivity, "Attendance Marked", Toast.LENGTH_SHORT).show()
                                finish()
                            }
                            is Resource.Error -> {
                                submitButtonEnabled.value = true
                                Toast.makeText(
                                    this@MarkAttendanceActivity,
                                    "Failed: ${resource.message}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }

                    observersRegistered.value = true
                }

                // Initial fetch - rate limited to once per activity lifecycle
                if (!dataLoaded.value && batchCode != null) {
                    attendanceViewModel.fetchBatchStudentsRemote(batchCode ?: "")
                    attendanceViewModel.fetchAttendanceHistoryRemote(batchCode ?: "")
                    teacherViewModel.fetchRemoteUsers()
                    dataLoaded.value = true
                }

                // Display UI
                MarkAttendanceScreen(
                    dateLabel = dateLabel.value,
                    students = students.value,
                    attendanceMap = attendanceState.value.toMutableMap(),
                    onToggleStudent = { email ->
                        val newMap = attendanceState.value.toMutableMap()
                        newMap[email] = !(newMap[email] ?: false)
                        attendanceState.value = newMap
                    },
                    onSelectAll = { selectAll ->
                        val newMap = mutableMapOf<String, Boolean>()
                        studentList.forEach { newMap[it.email] = selectAll }
                        attendanceState.value = newMap
                    },
                    onDatePickerClick = {
                        showDatePicker { newDate ->
                            currentDate = newDate
                            dateLabel.value = formatDateLabel(newDate)
                            
                            // Re-filter remote data for the new date
                            val resource = attendanceViewModel.remoteAttendance.value
                            if (resource is Resource.Success) {
                                val allAttendance = resource.data ?: emptyList()
                                val filtered = allAttendance.filter { it.attendance_date.startsWith(newDate) }
                                
                                val newMap = attendanceState.value.toMutableMap()
                                // Reset to false for students not present in this date's records
                                studentList.forEach { newMap[it.email] = false }
                                
                                val newIds = mutableMapOf<String, Int>()
                                filtered.forEach { record ->
                                    newMap[record.student_Mail] = record.isPresent
                                    newIds[record.student_Mail] = record.id
                                }
                                attendanceState.value = newMap
                                remoteIds.value = newIds
                            }
                        }
                    },
                    onSubmit = {
                        submitAttendance(attendanceState.value, remoteIds.value)
                    }
                )
            }
        }
    }

    private fun formatDateLabel(date: String): String {
        return try {
            val dateObj = dateFormat.parse(date)
            "Date: ${dateObj?.let { displayDateFormat.format(it) } ?: date}"
        } catch (e: Exception) {
            "Date: $date"
        }
    }

    private fun showDatePicker(onDateSelected: (String) -> Unit) {
        val calendar = Calendar.getInstance()
        val dateObj = dateFormat.parse(currentDate)
        if (dateObj != null) calendar.time = dateObj

        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val selectedCalendar = Calendar.getInstance()
                selectedCalendar.set(year, month, dayOfMonth)
                onDateSelected(dateFormat.format(selectedCalendar.time))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).apply {
            datePicker.maxDate = System.currentTimeMillis()
        }.show()
    }


    private fun submitAttendance(attendanceMap: Map<String, Boolean>, remoteIds: Map<String, Int>) {
        batchCode?.let { code ->
            val attendanceList = mutableListOf<AttendanceWithStudentName>()

            studentList.forEach { student ->
                val isPresent = attendanceMap[student.email] ?: false
                val remoteId = remoteIds[student.email] ?: 0
                attendanceList.add(
                    AttendanceWithStudentName(
                        batchCode = code,
                        studentEmail = student.email,
                        studentName = student.name,
                        date = currentDate,
                        isPresent = isPresent,
                        remoteId = remoteId
                    )
                )
            }

            val trainerEmail = sessionManager.getUserEmail() ?: ""
            attendanceViewModel.saveOrUpdateAttendance(attendanceList, trainerEmail)
        }
    }
}