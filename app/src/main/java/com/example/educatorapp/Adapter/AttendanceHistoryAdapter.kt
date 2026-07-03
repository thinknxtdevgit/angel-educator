package com.example.educatorapp.Adapter

import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.recyclerview.widget.RecyclerView
import com.example.educatorapp.domain.Model.AttendanceWithStudentName
import com.example.educatorapp.ui.components.AttendanceHistoryItem
import com.example.educatorapp.ui.theme.EducatorAppTheme

class AttendanceHistoryAdapter(
    private var history: List<AttendanceWithStudentName>,
    private val onToggle: (AttendanceWithStudentName) -> Unit
) : RecyclerView.Adapter<AttendanceHistoryAdapter.AttendanceHistoryViewHolder>() {

    inner class AttendanceHistoryViewHolder(private val composeView: ComposeView) :
        RecyclerView.ViewHolder(composeView) {
        fun bind(record: AttendanceWithStudentName) {
            composeView.setContent {
                EducatorAppTheme {
                    AttendanceHistoryItem(
                        record = record,
                        onToggle = { onToggle(record) }
                    )
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AttendanceHistoryViewHolder {
        val composeView = ComposeView(parent.context)
        composeView.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        return AttendanceHistoryViewHolder(composeView)
    }

    override fun onBindViewHolder(holder: AttendanceHistoryViewHolder, position: Int) {
        holder.bind(history[position])
    }

    override fun getItemCount(): Int = history.size

    fun updateData(newHistory: List<AttendanceWithStudentName>) {
        this.history = newHistory
        notifyDataSetChanged()
    }

    fun getHistory(): List<AttendanceWithStudentName> = history
}
