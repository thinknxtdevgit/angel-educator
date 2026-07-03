package com.example.educatorapp.StudentDashboard.DrawerLayout

import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.educatorapp.R
import com.example.educatorapp.StudentDashboard.ProfileFragment.StudentProfilePaymentsFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class StudentPayments : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile_payments)

        val btnBack = findViewById<ImageButton>(R.id.btnDrawer)
        val tvTitle = findViewById<TextView>(R.id.topbar_title)

        val title = "Payments"
        tvTitle.text = title
        btnBack.setOnClickListener {
            onBackPressed()
        }

        if (savedInstanceState == null) {
            loadFragment(StudentProfilePaymentsFragment())
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}
