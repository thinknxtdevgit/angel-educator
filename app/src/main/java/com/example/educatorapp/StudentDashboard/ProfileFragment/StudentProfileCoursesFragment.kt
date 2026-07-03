package com.example.educatorapp.StudentDashboard.ProfileFragment


import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

import com.example.educatorapp.R
import com.example.educatorapp.StudentDashboard.StudentStoreFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class StudentProfileCoursesFragment : Fragment(R.layout.fragment_profile_courses) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        val tvText=view.findViewById<TextView>(R.id.tvEmptyMessage)
        val tvDesc=view.findViewById<TextView>(R.id.tvEmptyDesc)
        val link=view.findViewById<TextView>(R.id.link)


        val title ="Courses Purchased"
        tvText.text="No $title"

        tvDesc.text="It's bit lonely here,\n buy courses to get started."
        link.text="Go to Store"

        link.setOnClickListener {
            // Navigate to the store destination in the nav graph



            android.widget.Toast.makeText(requireContext(), "This section is no longer available", android.widget.Toast.LENGTH_SHORT).show()
        }


    }

}