package com.example.educatorapp.Adapter

import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.recyclerview.widget.RecyclerView
import com.example.educatorapp.domain.Model.User
import com.example.educatorapp.ui.components.AttendanceStudentItem
import com.example.educatorapp.ui.theme.EducatorAppTheme

class AttendanceAdapter(
    private var students: List<User>,
    private var attendanceMap: MutableMap<String, Boolean>,
    private var progressMap: Map<String, Int> = emptyMap(),
    private var totalDays: Int = 0,
    private val onAttendanceChanged: (User, Boolean) -> Unit
) : RecyclerView.Adapter<AttendanceAdapter.AttendanceViewHolder>() {

    inner class AttendanceViewHolder(private val composeView: ComposeView) :
        RecyclerView.ViewHolder(composeView) {
        fun bind(student: User) {
            composeView.setContent {
                EducatorAppTheme {
                    AttendanceStudentItem(
                        student = student,
                        isPresent = attendanceMap[student.email] ?: false,
                        onToggle = { isPresent ->
                            onAttendanceChanged(student, isPresent)
                        }
                    )
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AttendanceViewHolder {
        val composeView = ComposeView(parent.context)
        composeView.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        return AttendanceViewHolder(composeView)
    }

    override fun onBindViewHolder(holder: AttendanceViewHolder, position: Int) {
        holder.bind(students[position])
    }

    override fun getItemCount(): Int = students.size

    fun updateData(
        newStudents: List<User>,
        newMap: Map<String, Boolean>,
        newProgress: Map<String, Int> = progressMap,
        newTotal: Int = totalDays
    ) {
        this.students = newStudents
        this.progressMap = newProgress
        this.totalDays = newTotal
        if (this.attendanceMap !== newMap) {
            this.attendanceMap.clear()
            this.attendanceMap.putAll(newMap)
        }
        notifyDataSetChanged()
    }

    fun getStudents(): List<User> = students
    fun getAttendanceMap(): MutableMap<String, Boolean> = attendanceMap
}
