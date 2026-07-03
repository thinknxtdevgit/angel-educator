package com.example.educatorapp.AdminDashboard
//
//import android.os.Bundle
//import android.view.View
//import android.widget.Toast
//import androidx.fragment.app.Fragment
//import androidx.recyclerview.widget.LinearLayoutManager
//import androidx.recyclerview.widget.RecyclerView
//import com.example.educatorapp.Adapter.TeacherBatchAdapter
//import com.example.educatorapp.domain.Model.Batch
//import com.example.educatorapp.R
//import com.example.educatorapp.domain.Model.User
//import com.example.educatorapp.remote.dto.BatchRequest
//import com.example.educatorapp.util.Resource
//import com.example.educatorapp.util.SessionManager
//import com.google.android.material.floatingactionbutton.FloatingActionButton
//import java.text.SimpleDateFormat
//import java.util.Date
//import java.util.Locale
//
//class AdminCoursesFragment : Fragment(R.layout.fragment_admin_courses) {
//
//    private lateinit var rvCourses: RecyclerView
//    private lateinit var fabAdd: FloatingActionButton
//    private lateinit var viewModel: AdminViewModel
//    private lateinit var sessionManager: SessionManager
//    private var trainersList = listOf<User>()
//    private lateinit var adapter: TeacherBatchAdapter
//    private val studentCounts = mutableMapOf<String, Int>()
//
//    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        super.onViewCreated(view, savedInstanceState)
//
//        rvCourses = view.findViewById(R.id.rvCourses)
//        fabAdd = view.findViewById(R.id.fabAddCourse)
//
//        sessionManager = SessionManager(requireContext())
//
//        val app = requireActivity().application as com.example.educatorapp.EducatorApplication
//        val factory = AdminViewModelFactory(app.repository)
//        viewModel = androidx.lifecycle.ViewModelProvider(this, factory)[AdminViewModel::class.java]
//
//        setupRecyclerView()
//        observeBatches()
//        observeRemoteStats()
//        observeBatchCreationStatus()
//
//        // Observe Trainers for Spinner
//        viewModel.allTrainers.observe(viewLifecycleOwner) {
//            trainersList = it
//        }
//
//        fabAdd.setOnClickListener {
//             showAddBatchDialog()
//        }
//    }
//
//    private fun observeBatches() {
//        viewModel.allBatches.observe(viewLifecycleOwner) { batches ->
//            adapter = TeacherBatchAdapter(batches) { batch ->
//                // Delete logic
//                android.app.AlertDialog.Builder(requireContext())
//                    .setTitle("Delete Batch")
//                    .setMessage("Delete ${batch.batchCode}?")
//                    .setPositiveButton("Delete") { _, _ ->
//                        viewModel.deleteBatch(batch.batchCode)
//                    }
//                    .setNegativeButton("Cancel", null)
//                    .show()
//            }
//            rvCourses.adapter = adapter
//
//            // Initial counts update
//            adapter.updateStudentCounts(studentCounts)
//
//            // Fetch remote counts
//            batches.forEach { batch ->
//                viewModel.fetchBatchStudentCountRemote(batch.batchCode)
//            }
//        }
//    }
//
//    private fun observeRemoteStats() {
//        viewModel.batchStudentCount.observe(viewLifecycleOwner) { resource ->
//            if (resource is Resource.Success) {
//                val remoteStat = resource.data!!
//                studentCounts[remoteStat.batchCode] = remoteStat.totalStudents
//                if (::adapter.isInitialized) {
//                    adapter.updateStudentCounts(studentCounts)
//                }
//            }
//        }
//    }
//
//    private fun setupRecyclerView() {
//        rvCourses.layoutManager = LinearLayoutManager(context)
//    }
//
//    private fun observeBatchCreationStatus() {
//        viewModel.batchCreationStatus.observe(viewLifecycleOwner) { resource ->
//            when (resource) {
//                is Resource.Loading -> {
//                    // Show loading
//                }
//                is Resource.Success -> {
//                    Toast.makeText(requireContext(), "Batch Created Remotely", Toast.LENGTH_SHORT).show()
//                }
//                is Resource.Error -> {
//                    Toast.makeText(requireContext(), "Remote Error: ${resource.message}", Toast.LENGTH_SHORT).show()
//                }
//            }
//        }
//    }
//
//    private fun showAddBatchDialog() {
//        if (trainersList.isEmpty()) {
//            com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
//                .setTitle("No Trainers Found")
//                .setMessage("You cannot create a batch because no trainers are registered.\n\nPlease register a Teacher account first.")
//                .setPositiveButton("OK", null)
//                .show()
//            return
//        }
//
//        val dialogView = layoutInflater.inflate(R.layout.dialog_admin_add_batch, null)
//        val etCode = dialogView.findViewById<android.widget.EditText>(R.id.etBatchCode)
//        val etCourse = dialogView.findViewById<android.widget.EditText>(R.id.etCourseName)
//        val spinner = dialogView.findViewById<android.widget.Spinner>(R.id.spinnerTrainers)
//
//        // Setup Spinner Adapter
//        val trainerNames = trainersList.map { it.name }
//        val adapter = android.widget.ArrayAdapter(
//            requireContext(),
//            android.R.layout.simple_spinner_item,
//            trainerNames
//        )
//        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
//        spinner.adapter = adapter
//
//        com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
//            .setView(dialogView)
//            .setPositiveButton("Add") { _, _ ->
//                val code = etCode.text.toString()
//                val course = etCourse.text.toString()
//                val selectedTrainerIndex = spinner.selectedItemPosition
//
//                if (code.isNotEmpty() && course.isNotEmpty() && selectedTrainerIndex >= 0) {
//                    val trainer = trainersList[selectedTrainerIndex]
//                    val newBatch = Batch(
//                        batchCode = code,
//                        courseName = course,
//                        teacherName = trainer.name
//                    )
//                    viewModel.insertBatch(newBatch)
//
//                    // Remote Sync
//                    val userId = sessionManager.getUserId()
//                    val trainerEmail = trainer.email
//                    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
//                    val createdAt = sdf.format(Date())
//
//                    val remoteRequest = BatchRequest(
//                        user_Id = userId,
//                        batchCode = code,
//                        course_Name = course,
//                        trainer_Email = trainerEmail,
//                        created_At = createdAt
//                    )
//                    viewModel.createBatchRemote(remoteRequest)
//
//                    Toast.makeText(requireContext(), "Batch Added", Toast.LENGTH_SHORT).show()
//                } else {
//                    Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT)
//                        .show()
//                }
//            }
//            .setNegativeButton("Cancel", null)
//            .show()
//    }
//}
