package com.example.educatorapp.AdminDashboard
//
//import android.os.Bundle
//import android.view.View
//import androidx.fragment.app.Fragment
//import androidx.recyclerview.widget.LinearLayoutManager
//import androidx.recyclerview.widget.RecyclerView
//import com.example.educatorapp.R
//import android.app.AlertDialog
//import android.widget.Toast
//import androidx.lifecycle.lifecycleScope
//import com.example.educatorapp.domain.Model.Batch
//import com.example.educatorapp.domain.Model.User
//import kotlinx.coroutines.launch
//
//
//class AdminStudentsFragment : Fragment(R.layout.fragment_teacher_students) {
//
//    private lateinit var adapter: com.example.educatorapp.Adapter.UserAdapter
//    private var studentsList = mutableListOf<User>()
//    private lateinit var viewModel: AdminViewModel
//    private var batchesList = listOf<Batch>()
//
//    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        super.onViewCreated(view, savedInstanceState)
//        val rvStudents = view.findViewById<RecyclerView>(R.id.rvStudents)
//        rvStudents.layoutManager = LinearLayoutManager(requireContext())
//        adapter = com.example.educatorapp.Adapter.UserAdapter(studentsList) { user ->
//             // Options Dialog
//             val options = arrayOf("Assign to Batch", "Delete Student")
//             AlertDialog.Builder(requireContext())
//                .setTitle("Manage ${user.name}")
//                .setItems(options) { _, which ->
//                    when (which) {
//                        0 -> showAssignBatchDialog(user)
//                        1 -> showDeleteDialog(user)
//                    }
//                }
//                .show()
//        }
//        rvStudents.adapter = adapter
//
//        val app = requireActivity().application as com.example.educatorapp.EducatorApplication
//        val factory = AdminViewModelFactory(app.repository)
//        viewModel = androidx.lifecycle.ViewModelProvider(this, factory)[AdminViewModel::class.java]
//
//        viewModel.allStudents.observe(viewLifecycleOwner) { students ->
//            studentsList.clear()
//            studentsList.addAll(students)
//            adapter.notifyDataSetChanged()
//        }
//
//        // Observe batches for assignment dialog
//        viewModel.allBatches.observe(viewLifecycleOwner) {
//            batchesList = it
//        }
//
//        viewModel.deleteStatus.observe(viewLifecycleOwner) { resource ->
//            when (resource) {
//                is com.example.educatorapp.util.Resource.Success -> {
//                    Toast.makeText(requireContext(), resource.data ?: "Deleted Successfully", Toast.LENGTH_SHORT).show()
//                }
//                is com.example.educatorapp.util.Resource.Error -> {
//                    Toast.makeText(requireContext(), resource.message ?: "Failed to delete student", Toast.LENGTH_SHORT).show()
//                }
//                is com.example.educatorapp.util.Resource.Loading -> {
//                    // Could show progress bar if available
//                }
//            }
//        }
//    }
//    // Delete dialog
//    private fun showDeleteDialog(user: User) {
//        AlertDialog.Builder(requireContext())
//            .setTitle("Delete Student")
//            .setMessage("Are you sure you want to delete ${user.name}?")
//            .setPositiveButton("Delete") { _, _ ->
//                 viewModel.deleteUser(user.email)
//            }
//            .setNegativeButton("Cancel", null)
//            .show()
//    }
//    // Assignment dialog
//    private fun showAssignBatchDialog(user: User) {
//        if (batchesList.isEmpty()) {
//            Toast.makeText(requireContext(), "No batches available", Toast.LENGTH_SHORT).show()
//            return
//        }
//
//        viewLifecycleOwner.lifecycleScope.launch {
//
//            val enrolledCodes = viewModel.getEnrolledBatchCodes(user.email)
//
//            val batchNames = batchesList.map {
//                val isEnrolled = enrolledCodes.contains(it.batchCode)
//                if (isEnrolled) "${it.batchCode} - ${it.courseName} [Enrolled]"
//                else "${it.batchCode} - ${it.courseName}"
//            }.toTypedArray()
//
//            AlertDialog.Builder(requireContext())
//                .setTitle("Assign Batch to ${user.name}")
//                .setItems(batchNames) { _, which ->
//                    val selectedBatch = batchesList[which]
//                    if (enrolledCodes.contains(selectedBatch.batchCode)) {
//                        Toast.makeText(requireContext(), "Already enrolled in ${selectedBatch.batchCode}", Toast.LENGTH_SHORT).show()
//                    } else {
//                        viewModel.insertEnrollment(selectedBatch.batchCode, user.email)
//                        Toast.makeText(requireContext(), "Assigned to ${selectedBatch.batchCode}", Toast.LENGTH_SHORT).show()
//                    }
//                }
//                .setNegativeButton("Cancel", null)
//                .show()
//        }
//    }
//}
