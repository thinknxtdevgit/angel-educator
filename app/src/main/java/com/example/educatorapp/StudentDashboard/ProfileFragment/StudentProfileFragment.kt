package com.example.educatorapp.StudentDashboard.ProfileFragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.viewinterop.AndroidView
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.example.educatorapp.R
import com.example.educatorapp.StudentDashboard.ProfileFragment.StudentProfileInfoFragment
import com.example.educatorapp.StudentDashboard.ProfileFragment.StudentProfilePaymentsFragment
import com.example.educatorapp.StudentDashboard.ProfileFragment.StudentProfilePerformanceFragment
import com.example.educatorapp.ui.screens.StudentProfileScreen
import com.example.educatorapp.ui.theme.EducatorAppTheme
import com.example.educatorapp.util.SessionManager
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class StudentProfileFragment : Fragment() {

    private lateinit var sessionManager: SessionManager
    private var studentName: String = ""
    internal var profileTabs: TabLayout? = null
    internal var profileViewPager: ViewPager2? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        setContent {
            EducatorAppTheme {
                sessionManager = SessionManager(requireContext())
                studentName = sessionManager.getUserName() ?: "Student"

                StudentProfileContent(
                    studentName = studentName,
                    fragment = this@StudentProfileFragment
                )
            }
        }
    }

    internal fun setupViewPager() {
        profileViewPager?.let { viewPager ->
            profileTabs?.let { tabs ->
                val adapter = ProfilePagerAdapter(this)
                viewPager.adapter = adapter

                val tabTitles = arrayOf("Info", "Batches", "Courses", "Performance", "Payments", "Assignments")

                TabLayoutMediator(tabs, viewPager) { tab, position ->
                    tab.text = tabTitles[position]
                }.attach()
            }
        }
    }

    private inner class ProfilePagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {
        override fun getItemCount(): Int = 6

        override fun createFragment(position: Int): Fragment {
            return when (position) {
                0 -> StudentProfileInfoFragment()
                1 -> StudentProfileBatchesFragment()
                2 -> StudentProfileCoursesFragment()
                3 -> StudentProfilePerformanceFragment()
                4 -> StudentProfilePaymentsFragment()
                5 -> StudentProfileAssignmentsFragment()
                else -> StudentProfileInfoFragment()
            }
        }
    }
}

@Composable
private fun StudentProfileContent(
    studentName: String,
    fragment: StudentProfileFragment
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Embed the XML layout with tabs and ViewPager
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                LayoutInflater.from(context)
                    .inflate(R.layout.fragment_student_profile, null, false).apply {
                        fragment.profileTabs = findViewById(R.id.profileTabs)
                        fragment.profileViewPager = findViewById(R.id.profileViewPager)
                        fragment.setupViewPager()
                    }
            }
        )
    }
}