package com.example.educatorapp.AdminDashboard
//
//import android.os.Bundle
//import android.view.View
//import androidx.fragment.app.Fragment
//import androidx.recyclerview.widget.LinearLayoutManager
//import androidx.recyclerview.widget.RecyclerView
//import com.example.educatorapp.R
//import com.example.educatorapp.domain.Model.User
//
//class AdminTrainersFragment : Fragment(R.layout.fragment_admin_trainers) {
//
//    private lateinit var adapter: com.example.educatorapp.Adapter.UserAdapter
//    private var trainersList = mutableListOf<User>()
//
//    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        super.onViewCreated(view, savedInstanceState)
//        val rvTrainers = view.findViewById<RecyclerView>(R.id.rvTrainers)
//        rvTrainers.layoutManager = LinearLayoutManager(requireContext())
//        adapter = com.example.educatorapp.Adapter.UserAdapter(trainersList) { user ->
//            // Delete Dialog
//            android.app.AlertDialog.Builder(requireContext())
//                .setTitle("Delete Trainer")
//                .setMessage("Are you sure you want to delete ${user.name}?")
//                .setPositiveButton("Delete") { _, _ ->
//                     // Access viewModel via outer scope logic or just recreating to access functionality
//                     val app = requireActivity().application as com.example.educatorapp.EducatorApplication
//                     val factory = AdminViewModelFactory(app.repository)
//                     val viewModel = androidx.lifecycle.ViewModelProvider(this, factory)[AdminViewModel::class.java]
//                     viewModel.deleteUser(user.email)
//                }
//                .setNegativeButton("Cancel", null)
//                .show()
//        }
//        rvTrainers.adapter = adapter
//
//        // Use existing Repository via Application
//        val app = requireActivity().application as com.example.educatorapp.EducatorApplication
//        // We simply need repository access. Creating a simple VM or just observing LiveData directly if possible (better to use VM)
//        // Let's reuse EducatorRepository.allTeachers LiveData.
//        // Ideally we should have a ViewModel, but for quick wiring let's assume we can observe via a shared/admin VM.
//        // I'll create a quick AdminViewModel that exposes repository data.
//        val factory = AdminViewModelFactory(app.repository)
//        val viewModel = androidx.lifecycle.ViewModelProvider(this, factory)[AdminViewModel::class.java]
//
//        viewModel.allTrainers.observe(viewLifecycleOwner) { teachers ->
//            trainersList.clear()
//            trainersList.addAll(teachers)
//            adapter.notifyDataSetChanged()
//        }
//    }
//}
