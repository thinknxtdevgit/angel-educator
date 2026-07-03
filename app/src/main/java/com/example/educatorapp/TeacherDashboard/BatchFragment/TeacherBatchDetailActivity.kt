package com.example.educatorapp.TeacherDashboard.BatchFragment

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.example.educatorapp.R
import com.example.educatorapp.TeacherDashboard.BatchFragment.TeacherAttendanceFragment
import com.example.educatorapp.TeacherDashboard.BatchFragment.TeacherBatchOverviewFragment
import com.example.educatorapp.TeacherDashboard.TeacherStudentFragment
import com.example.educatorapp.ui.screens.TeacherBatchDetailScreen
import com.example.educatorapp.ui.theme.EducatorAppTheme
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TeacherBatchDetailActivity: AppCompatActivity() {

    private lateinit var tabLayout: TabLayout
    private lateinit var viewPager: ViewPager2
    private var batchCode: String? = null
    private var batchId: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        batchCode = intent.getStringExtra("BATCH_CODE")
        batchId = intent.getLongExtra("BATCH_ID", 0L)

        // Inflate XML layout first to get TabLayout and ViewPager
        val xmlView = layoutInflater.inflate(R.layout.activity_teacher_batch_detail, null)
        tabLayout = xmlView.findViewById(R.id.batchDetailTabs)
        viewPager = xmlView.findViewById(R.id.batchDetailViewPager)

        // Setup ViewPager with fragments
        setupViewPager()

        // Now set the Compose content with the top bar
        // The xmlView (parent of tabLayout/viewPager) will be added via AndroidView in the Compose screen
        setContentView(ComposeView(this).apply {
            setContent {
                EducatorAppTheme {
                    TeacherBatchDetailScreen(
                        batchCode = batchCode ?: "Batch Details",
                        onBackClick = { finish() },
                        tabLayout = tabLayout,
                        viewPager = viewPager
                    )
                }
            }
        })
    }

    private fun setupViewPager() {
        val adapter = BatchDetailPagerAdapter(this)
        viewPager.adapter = adapter

        val tabTitles = arrayOf(
            "Overview", "Attendance", "Students", "Assignments", "Notice Board",
            "Tests", "Videos", "Live Classes", "Study Material"
        )

        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = tabTitles[position]
        }.attach()
    }

    private inner class BatchDetailPagerAdapter(activity: AppCompatActivity) : FragmentStateAdapter(activity) {
        override fun getItemCount(): Int = 9

        override fun createFragment(position: Int): Fragment {
            val code = batchCode ?: ""
            return when (position) {
                0 -> TeacherBatchOverviewFragment.newInstance(code)
                1 -> TeacherAttendanceFragment.newInstance(code, batchId)
                2 -> TeacherStudentFragment.newInstance(code)
                3 -> PlaceholderFragment.newInstance("Assignments", batchCode)
                4 -> PlaceholderFragment.newInstance("Notice Board", batchCode)
                5 -> PlaceholderFragment.newInstance("Tests", batchCode)
                6 -> PlaceholderFragment.newInstance("Videos", batchCode)
                7 -> PlaceholderFragment.newInstance("Live Classes", batchCode)
                8 -> PlaceholderFragment.newInstance("Study Material", batchCode)
                else -> TeacherBatchOverviewFragment.newInstance(code)
            }
        }
    }

    class PlaceholderFragment : Fragment(R.layout.empty_state) {
        companion object {
            fun newInstance(title: String, batchCode: String?): PlaceholderFragment {
                val fragment = PlaceholderFragment()
                val args = Bundle()
                args.putString("title", title)
                args.putString("batchCode", batchCode)
                fragment.arguments = args
                return fragment
            }
        }

        override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
            super.onViewCreated(view, savedInstanceState)
            val title = arguments?.getString("title") ?: "Section"
            val batchCode = arguments?.getString("batchCode") ?: ""

            view.findViewById<android.widget.TextView>(R.id.empty_title)?.text = "$title for $batchCode"
            view.findViewById<android.widget.TextView>(R.id.empty_desc)?.text = "Implementation for $title coming soon."
        }
    }
}