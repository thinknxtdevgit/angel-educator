package com.example.educatorapp.AdminDashboard

import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.fragment.app.Fragment
import com.example.educatorapp.R
import com.example.educatorapp.util.SessionManager
import com.example.educatorapp.auth.LoginActivity
import android.content.Intent
import android.widget.TextView
import android.widget.Toast

class AdminProfileFragment : Fragment(R.layout.fragment_admin_profile) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        
        super.onViewCreated(view, savedInstanceState)

        val sessionManager = SessionManager(requireContext())

        // Views
        val tvAdminName = view.findViewById<TextView>(R.id.tvAdminName)
        val tvAdminEmail = view.findViewById<TextView>(R.id.tvAdminEmail)
        val btnLogout = view.findViewById<Button>(R.id.btnLogout)

        val cardUsers = view.findViewById<View>(R.id.cardUsers)
        val cardReports = view.findViewById<View>(R.id.cardReports)


        // Set admin details
        tvAdminName.text = sessionManager.getUserName()?: "Admin"
        tvAdminEmail.text = sessionManager.getUserEmail() ?: "admin@email.com"

        // Quick Access actions
        cardUsers.setOnClickListener {
            //  Navigate to Manage Users screen
//            startActivity(Intent(requireContext(), UserActivity::class.java))

        }

        cardReports.setOnClickListener {
            //  Navigate to Reports screen
            Toast.makeText(requireContext(), "Not added yet", Toast.LENGTH_SHORT).show()
        }
        btnLogout.setOnClickListener {
             sessionManager.logout()
             startActivity(Intent(requireContext(), LoginActivity::class.java))
             requireActivity().finish()
        }
    }
}
