package com.example.educatorapp.AdminDashboard

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.educatorapp.Adapter.UserAdapter
import com.example.educatorapp.EducatorApplication
import com.example.educatorapp.R
import com.example.educatorapp.auth.LoginActivity
import com.example.educatorapp.util.SessionManager
//
//class UserActivity: AppCompatActivity() {
//    private lateinit var btnBack: ImageButton
//
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_user)
//
//        val sessionManager = SessionManager(this)
//        if (!sessionManager.isLoggedIn()) {
//            startActivity(Intent(this, LoginActivity::class.java))
//            finish()
//            return
//        }
//
//        val app = application as EducatorApplication
//        val repository = app.repository
//
//
//
//        btnBack = findViewById(R.id.back)
//
//        val rvUsers = findViewById<RecyclerView>(R.id.rvUsers)
//        rvUsers.layoutManager = LinearLayoutManager(this)
//
//        repository.allUsers.observe(this) { users ->
//            val adapter = UserAdapter(users) { user ->
//                // Handle user click if needed
//            }
//            rvUsers.adapter = adapter
//        }
//        setUpListeners()
//
//    }
//
//    private fun setUpListeners() {
//        btnBack.setOnClickListener({
//          startActivity(Intent(this, AdminDashboardActivity::class.java))
//        })
//    }
//
//
//    }
