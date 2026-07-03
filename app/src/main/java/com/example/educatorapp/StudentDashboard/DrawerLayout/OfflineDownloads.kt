package com.example.educatorapp.StudentDashboard.DrawerLayout

import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.educatorapp.R
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OfflineDownloads : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_offline_downloads)

        val btnBack = findViewById<ImageButton>(R.id.btnDrawer)
        val tvTitle = findViewById<TextView>(R.id.topbar_title)
        val tvEmptyMessage = findViewById<TextView>(R.id.tvEmptyMessage)

        val title = "Offline Downloads"
        tvTitle.text = title
        tvEmptyMessage.text = "No Downloads Found"

        btnBack.setOnClickListener {
            onBackPressed()
        }
    }
}