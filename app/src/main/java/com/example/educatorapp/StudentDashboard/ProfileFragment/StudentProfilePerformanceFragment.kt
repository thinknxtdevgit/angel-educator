package com.example.educatorapp.StudentDashboard.ProfileFragment

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.educatorapp.R
import com.example.educatorapp.ViewModel.StudentEnrollViewModel
import com.example.educatorapp.util.Resource
import com.example.educatorapp.util.SessionManager
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class StudentProfilePerformanceFragment : Fragment(R.layout.fragment_profile_performance) {

    private lateinit var layoutContent: ScrollView
    private lateinit var layoutEmpty: View
    private lateinit var tvTotalClasses: TextView
    private lateinit var tvPresentCount: TextView
    private lateinit var pbAttendance: ProgressBar
    private lateinit var tvAttendancePer: TextView
    
    private val viewModel: StudentEnrollViewModel by viewModels()
    private lateinit var sessionManager: SessionManager

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionManager = SessionManager(requireContext())
        initViews(view)

        val tvText = layoutEmpty.findViewById<TextView>(R.id.tvEmptyMessage)
        tvText.text = "No Performance Available"

        observeStats()
//        fetchData()
    }

    private fun initViews(view: View) {
        layoutContent = view.findViewById(R.id.layoutContent)
        layoutEmpty = view.findViewById(R.id.layoutEmpty)
        tvTotalClasses = view.findViewById(R.id.tvTotalClasses)
        tvPresentCount = view.findViewById(R.id.tvPresentCount)
        pbAttendance = view.findViewById(R.id.pbAttendance)
        tvAttendancePer = view.findViewById(R.id.tvAttendancePer)
    }

    private fun fetchData() {
        val email = sessionManager.getUserEmail() ?: return
        viewModel.fetchAttendanceStats(email)
    }

    private fun observeStats() {
        viewModel.remoteAttendanceStats.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    // Could show a specific loading state
                }
                is Resource.Success -> {
                    val stats = resource.data
                    if (stats != null && stats.totalClasses > 0) {
                        updateStatsUI(stats.totalClasses, stats.presentCount, stats.attendancePercentage)
                        updateUI(true)
                    } else {
                        updateUI(false)
                    }
                }
                is Resource.Error -> {
                    updateUI(false)
                }
            }
        }
    }

    private fun updateStatsUI(total: Int, present: Int, percentage: Double) {
        tvTotalClasses.text = "Total Classes: $total"
        tvPresentCount.text = "Present: $present"
        pbAttendance.progress = percentage.toInt()
        tvAttendancePer.text = String.format("%.1f%%", percentage)
    }

    private fun updateUI(hasData: Boolean) {
        if (hasData) {
            layoutContent.visibility = View.VISIBLE
            layoutEmpty.visibility = View.GONE
        } else {
            layoutContent.visibility = View.GONE
            layoutEmpty.visibility = View.VISIBLE
        }
    }
}
