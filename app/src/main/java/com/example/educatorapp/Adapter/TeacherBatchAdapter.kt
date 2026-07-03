package com.example.educatorapp.Adapter

import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.recyclerview.widget.RecyclerView
import com.example.educatorapp.domain.Model.Batch
import com.example.educatorapp.ui.components.TeacherBatchItem
import com.example.educatorapp.ui.theme.EducatorAppTheme

class TeacherBatchAdapter(
    private var batchList: List<Batch>,
    private var studentCounts: Map<String, Int> = emptyMap(),
    private val onItemClick: (Batch) -> Unit
) : RecyclerView.Adapter<TeacherBatchAdapter.TeacherBatchViewHolder>() {

    inner class TeacherBatchViewHolder(private val composeView: ComposeView) :
        RecyclerView.ViewHolder(composeView) {
        fun bind(batch: Batch) {
            composeView.setContent {
                EducatorAppTheme {
                    TeacherBatchItem(
                        batch = batch,
                        studentCount = studentCounts[batch.batchCode] ?: batch.studentCount,
                        onItemClick = { onItemClick(batch) }
                    )
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TeacherBatchViewHolder {
        val composeView = ComposeView(parent.context)
        composeView.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        return TeacherBatchViewHolder(composeView)
    }

    override fun onBindViewHolder(holder: TeacherBatchViewHolder, position: Int) {
        holder.bind(batchList[position])
    }

    override fun getItemCount(): Int = batchList.size

    fun updateStudentCounts(newCounts: Map<String, Int>) {
        this.studentCounts = newCounts
        notifyDataSetChanged()
    }

    fun updateData(newBatchList: List<Batch>) {
        this.batchList = newBatchList
        notifyDataSetChanged()
    }

    fun getBatchList(): List<Batch> = batchList
    fun getStudentCounts(): Map<String, Int> = studentCounts
}
