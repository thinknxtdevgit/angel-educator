package com.example.educatorapp.Adapter

import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.recyclerview.widget.RecyclerView
import com.example.educatorapp.domain.Model.BatchWithStats
import com.example.educatorapp.ui.components.StudentBatchItem
import com.example.educatorapp.ui.theme.EducatorAppTheme

class StudentBatchAdapter(
    private var batchList: List<BatchWithStats>,
    private val onItemClick: (BatchWithStats) -> Unit = {}
) : RecyclerView.Adapter<StudentBatchAdapter.StudentBatchViewHolder>() {

    inner class StudentBatchViewHolder(private val composeView: ComposeView) :
        RecyclerView.ViewHolder(composeView) {
        fun bind(batch: BatchWithStats) {
            composeView.setContent {
                EducatorAppTheme {
                    StudentBatchItem(
                        batch = batch,
                        onItemClick = { onItemClick(batch) }
                    )
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StudentBatchViewHolder {
        val composeView = ComposeView(parent.context)
        composeView.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        return StudentBatchViewHolder(composeView)
    }

    override fun onBindViewHolder(holder: StudentBatchViewHolder, position: Int) {
        holder.bind(batchList[position])
    }

    override fun getItemCount(): Int = batchList.size

    fun updateData(newBatchList: List<BatchWithStats>) {
        this.batchList = newBatchList
        notifyDataSetChanged()
    }

    fun getBatchList(): List<BatchWithStats> = batchList
}
