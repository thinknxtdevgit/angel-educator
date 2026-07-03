package com.example.educatorapp.StudentDashboard.ProfileFragment

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.educatorapp.R
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class StudentProfileAssignmentsFragment : Fragment(R.layout.fragment_profile_assignments) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Hide Top Bar
        val topBar = view.findViewById<View>(R.id.topbar)
        topBar.visibility = View.GONE

        val tvText=view.findViewById<TextView>(R.id.tvEmptyMessage)

        val title ="Assignments"
        tvText.text="No $title Available"

    }
}