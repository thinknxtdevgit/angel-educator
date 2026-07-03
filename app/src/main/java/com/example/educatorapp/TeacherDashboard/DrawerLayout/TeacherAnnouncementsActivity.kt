package com.example.educatorapp.TeacherDashboard.DrawerLayout

import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.educatorapp.R
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TeacherAnnouncementsActivity: AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_announcements)

        val btnBack = findViewById<ImageButton>(R.id.btnDrawer)
        val tvTitle = findViewById<TextView>(R.id.topbar_title)
        val tvEmptyMessage = findViewById<TextView>(R.id.tvEmptyMessage)

        val title = "Notice Board"
        tvTitle.text = title
        tvEmptyMessage?.text = "No Notice available for $title "

        btnBack.setOnClickListener {
            onBackPressed()
        }
    }
}
