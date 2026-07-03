package com.example.educatorapp.AdminDashboard
//
//import android.content.Intent
//import android.os.Bundle
//import android.view.LayoutInflater
//import android.view.View
//import android.widget.ArrayAdapter
//import android.widget.EditText
//import android.widget.Spinner
//import android.widget.TextView
//import android.widget.Toast
//import androidx.fragment.app.Fragment
//import com.example.educatorapp.domain.Model.Batch
//import com.example.educatorapp.R
//import com.example.educatorapp.domain.Model.User
//import com.example.educatorapp.util.SessionManager
//import com.example.educatorapp.util.Resource
//import com.example.educatorapp.remote.dto.BatchRequest
//import com.google.android.material.card.MaterialCardView
//import com.google.android.material.dialog.MaterialAlertDialogBuilder
//
//class AdminHomeFragment : Fragment(R.layout.fragment_admin_home) {
//
//    private var trainersList = listOf<User>()
//    private var trainerCnt = 0
//    private var studentCnt = 0
//    private var courseCnt = 0
//    private lateinit var sessionManager: SessionManager
//    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        super.onViewCreated(view, savedInstanceState)
//
//        sessionManager = SessionManager(requireContext())
//        val greet = view.findViewById<TextView>(R.id.tvAdminGreet)
//        greet.text = "Welcome, ${sessionManager.getUserName()}"
//
//        val trainerCount = view.findViewById<TextView>(R.id.tvTrainer)
//        val studentCount = view.findViewById<TextView>(R.id.tvStudent)
//        val courseCount = view.findViewById<TextView>(R.id.tvCourse)
//
//        val app = requireActivity().application as com.example.educatorapp.EducatorApplication
//        val factory = AdminViewModelFactory(app.repository)
//        val viewModel = androidx.lifecycle.ViewModelProvider(this, factory)[AdminViewModel::class.java]
//
//
//        // update Stats
//        fun updateText() {
//            trainerCount.text = trainerCnt.toString()
//            studentCount.text = studentCnt.toString()
//            courseCount.text = courseCnt.toString()
//            }
//
//            viewModel.teacherCount.observe(viewLifecycleOwner) {
//                trainerCnt = it
//                updateText()
//            }
//            viewModel.studentCount.observe(viewLifecycleOwner) {
//                studentCnt= it
//                updateText()
//            }
//            viewModel.batchCount.observe(viewLifecycleOwner) {
//                courseCnt = it
//                updateText()
//            }
//
//        viewModel.allTrainers.observe(viewLifecycleOwner) {
//            trainersList = it
//        }
//
//        // Initialize cards
//        val cardManageUsers = view.findViewById<MaterialCardView>(R.id.cardManageUsers)
//        val cardAddCourse = view.findViewById<MaterialCardView>(R.id.cardAddCourse)
//
//        // Set up click listeners
//        cardManageUsers.setOnClickListener {
//            startActivity(Intent(requireContext(), UserActivity::class.java))
//        }
//
//        cardAddCourse.setOnClickListener {
//            showAddBatchDialog(viewModel)
//        }
//
//        // Initial remote sync
//        viewModel.fetchUsersRemote()
//        viewModel.fetchBatchesRemote()
//
//        viewModel.batchCreationStatus.observe(viewLifecycleOwner) { resource ->
//            when (resource) {
//                is Resource.Loading -> { /* Show loading if needed */ }
//                is Resource.Success -> {
//                    Toast.makeText(requireContext(), "Batch Created on Server", Toast.LENGTH_SHORT).show()
//                }
//                is Resource.Error -> {
//                    Toast.makeText(requireContext(), "Remote Error: ${resource.message}", Toast.LENGTH_LONG).show()
//                }
//            }
//        }
//    }
//
//    // Add batch dialog
//    private fun showAddBatchDialog(viewModel: AdminViewModel) {
//        if (trainersList.isEmpty()) {
//            MaterialAlertDialogBuilder(requireContext())
//                .setTitle("No Trainers Found")
//                .setMessage("You cannot create a batch because no trainers are registered.\n\nPlease register a Teacher account first.")
//                .setPositiveButton("OK", null)
//                .show()
//            return
//        }
//
//        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_admin_add_batch, null)
//        val etCode = dialogView.findViewById<EditText>(R.id.etBatchCode)
//        val etCourse = dialogView.findViewById<EditText>(R.id.etCourseName)
//        val spinner = dialogView.findViewById<Spinner>(R.id.spinnerTrainers)
//
//        val trainerNames = trainersList.map { it.name }
//        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, trainerNames)
//        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
//        spinner.adapter = adapter
//
//        MaterialAlertDialogBuilder(requireContext())
//            .setView(dialogView)
//            .setPositiveButton("Add") { _, _ ->
//                val code = etCode.text.toString()
//                val course = etCourse.text.toString()
//                val selectedTrainerIndex = spinner.selectedItemPosition
//
//                if (code.isNotEmpty() && course.isNotEmpty() && selectedTrainerIndex >= 0) {
//                    val trainerUser = trainersList[selectedTrainerIndex]
//                    val userId = sessionManager.getUserId()
//                    // Remote insert
//                    val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
//                    val createdAt = sdf.format(java.util.Date())
//                    // Trigger Remote Creation
//                    val request = BatchRequest(
//                        batchCode = code,
//                        course_Name = course,
//                        trainer_Email = trainerUser.email,
//                        created_At = createdAt,
//                        user_Id = userId
//
//                    )
//                    viewModel.createBatchRemote(request)
//
//                } else {
//                    Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
//                }
//            }
//            .setNegativeButton("Cancel", null)
//            .show()
//    }
//}
