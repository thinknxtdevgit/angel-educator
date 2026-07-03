package com.example.educatorapp.TeacherDashboard.ProfileFragment

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.educatorapp.R

class TeacherProfileLiveFragment: Fragment(R.layout.activity_live) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Hide top bar when used in profile fragment
        view.findViewById<View>(R.id.btnDrawer)?.parent?.let {
            (it as? View)?.visibility = View.GONE
        }
        val tvEmptyMessage = view.findViewById<TextView>(R.id.tvEmptyMessage)

        val title = "Live Classes"

        tvEmptyMessage?.text = "No $title Published"
    }
}