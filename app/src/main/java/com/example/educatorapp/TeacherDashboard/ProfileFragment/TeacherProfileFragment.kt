package com.example.educatorapp.TeacherDashboard.ProfileFragment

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
import com.example.educatorapp.StudentDashboard.ProfileFragment.StudentProfileAssignmentsFragment
import com.example.educatorapp.StudentDashboard.ProfileFragment.StudentProfileInfoFragment
import com.example.educatorapp.ui.screens.TeacherProfileScreen
import com.example.educatorapp.ui.theme.EducatorAppTheme
import com.example.educatorapp.util.SessionManager
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TeacherProfileFragment : Fragment() {

    private lateinit var sessionManager: SessionManager
    private var trainerName: String = ""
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
                trainerName = sessionManager.getUserName() ?: "Trainer"

                TeacherProfileContent(
                    trainerName = trainerName,
                    fragment = this@TeacherProfileFragment
                )
            }
        }
    }

    internal fun setupViewPager() {
        profileViewPager?.let { viewPager ->
            profileTabs?.let { tabs ->
                val adapter = ProfilePagerAdapter(this)
                viewPager.adapter = adapter

                val tabTitles = arrayOf("Info", "Batches", "Assignments", "Test", "Videos", "Live Classes")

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
                0 -> TeacherProfileInfoFragment()
                1 -> TeacherProfileBatchFragment()
                2 -> TeacherProfileAssignmentsFragment()
                3 -> TeacherProfileTestFragment()
                4 -> TeacherProfileVideosFragment()
                5 -> TeacherProfileLiveFragment()
                else -> TeacherProfileInfoFragment()
            }
        }
    }
}

@Composable
private fun TeacherProfileContent(
    trainerName: String,
    fragment: TeacherProfileFragment
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Embed the XML layout with tabs and ViewPager
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                LayoutInflater.from(context)
                    .inflate(R.layout.fragment_teacher_profile, null, false).apply {
                        fragment.profileTabs = findViewById(R.id.profileTabs)
                        fragment.profileViewPager = findViewById(R.id.profileViewPager)
                        fragment.setupViewPager()
                    }
            }
        )
    }
}