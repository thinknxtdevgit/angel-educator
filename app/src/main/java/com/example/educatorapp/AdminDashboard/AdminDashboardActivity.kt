package com.example.educatorapp.AdminDashboard

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.educatorapp.Reuseable.NotificationActivity
import com.example.educatorapp.R
import com.example.educatorapp.util.Constants.USER_ADMIN
import com.example.educatorapp.util.Constants.USER_STUDENT
import com.example.educatorapp.util.SessionManager
import com.google.android.material.bottomnavigation.BottomNavigationView

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager
    private lateinit var btnNotify: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)

        sessionManager = SessionManager(this)
        if (!sessionManager.isLoggedIn()) {
            startActivity(Intent(this, com.example.educatorapp.auth.LoginActivity::class.java))
            finish()
            return
        }

        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.admin_container) as NavHostFragment
        val navController = navHostFragment.navController
        
        val bottomNav = findViewById<BottomNavigationView>(R.id.admin_bar)
        bottomNav.setupWithNavController(navController)

        initViews()
        setUpListeners()
    }
    private fun initViews(){
          btnNotify=findViewById(R.id.btnNotification)
    }
    private fun setUpListeners(){
        btnNotify.setOnClickListener({
            val intent = Intent(this, NotificationActivity::class.java)
            intent.putExtra("USER_TYPE", USER_ADMIN)
            startActivity(intent)
            finish()
        })
    }
}
