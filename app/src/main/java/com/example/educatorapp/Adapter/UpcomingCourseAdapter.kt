package com.example.educatorapp.Adapter

import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.recyclerview.widget.RecyclerView
import com.example.educatorapp.domain.Model.Course
import com.example.educatorapp.ui.components.UpcomingCourseItem
import com.example.educatorapp.ui.theme.EducatorAppTheme

class UpcomingCourseAdapter(
    private var courses: List<Course>
) : RecyclerView.Adapter<UpcomingCourseAdapter.CourseViewHolder>() {

    inner class CourseViewHolder(private val composeView: ComposeView) :
        RecyclerView.ViewHolder(composeView) {
        fun bind(course: Course) {
            composeView.setContent {
                EducatorAppTheme {
                    UpcomingCourseItem(course = course)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CourseViewHolder {
        val composeView = ComposeView(parent.context)
        composeView.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        return CourseViewHolder(composeView)
    }

    override fun onBindViewHolder(holder: CourseViewHolder, position: Int) {
        holder.bind(courses[position])
    }

    override fun getItemCount(): Int = courses.size

    fun updateData(newCourses: List<Course>) {
        this.courses = newCourses
        notifyDataSetChanged()
    }

    fun getCourses(): List<Course> = courses
}
