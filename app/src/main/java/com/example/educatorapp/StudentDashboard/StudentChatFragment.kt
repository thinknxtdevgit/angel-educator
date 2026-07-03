package com.example.educatorapp.StudentDashboard

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.educatorapp.R
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class StudentChatFragment: Fragment(R.layout.fragment_student_chat) {
    private lateinit var rvMessages: androidx.recyclerview.widget.RecyclerView
    private lateinit var fabAddChat: com.google.android.material.floatingactionbutton.FloatingActionButton

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        rvMessages = view.findViewById(R.id.rvMessages)
        fabAddChat = view.findViewById(R.id.fabAddChat)

        fabAddChat.setOnClickListener {
            android.widget.Toast.makeText(requireContext(), "Connecting to registered people...", android.widget.Toast.LENGTH_SHORT).show()
        }
    }
}