package com.example.educatorapp.StudentDashboard.ProfileFragment

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.educatorapp.R
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class StudentProfilePaymentsFragment : Fragment(R.layout.fragment_payments_standalone) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
//        val rv = view.findViewById<RecyclerView>(R.id.rvProfilePayments)
//        rv.layoutManager = LinearLayoutManager(requireContext())
    }
}