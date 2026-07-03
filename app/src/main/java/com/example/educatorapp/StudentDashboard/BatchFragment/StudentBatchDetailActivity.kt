package com.example.educatorapp.StudentDashboard.BatchFragment

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.example.educatorapp.R
import com.example.educatorapp.ui.screens.StudentBatchDetailScreen
import com.example.educatorapp.ui.theme.EducatorAppTheme
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class StudentBatchDetailActivity : AppCompatActivity() {

    private lateinit var tabLayout: TabLayout
    private lateinit var viewPager: ViewPager2
    private var batchCode: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        batchCode = intent.getStringExtra("BATCH_CODE")

        // Inflate XML layout first to get TabLayout and ViewPager
        val xmlView = layoutInflater.inflate(R.layout.activity_student_batch_detail, null)
        tabLayout = xmlView.findViewById(R.id.batchDetailTabs)
        viewPager = xmlView.findViewById(R.id.batchDetailViewPager)

        // Setup ViewPager with fragments
        setupViewPager()

        // Now set the Compose content with the top bar
        setContentView(ComposeView(this).apply {
            setContent {
                EducatorAppTheme {
                    StudentBatchDetailScreen(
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
            "Overview", "Attendance", "Assignments", "Announcements",
            "Test", "Videos", "Live Classes", "Study Material"
        )

        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = tabTitles[position]
        }.attach()
    }

    private inner class BatchDetailPagerAdapter(activity: AppCompatActivity) : FragmentStateAdapter(activity) {
        override fun getItemCount(): Int = 8

        override fun createFragment(position: Int): Fragment {
            val code = batchCode ?: ""
            return when (position) {
                0 -> BatchOverviewFragment.newInstance(code)
                1 -> BatchAttendanceFragment.newInstance(code)
                2 -> PlaceholderFragment.newInstance("Assignments", batchCode)
                3 -> PlaceholderFragment.newInstance("Announcements", batchCode)
                4 -> PlaceholderFragment.newInstance("Test", batchCode)
                5 -> PlaceholderFragment.newInstance("Videos", batchCode)
                6 -> PlaceholderFragment.newInstance("Live Classes", batchCode)
                7 -> PlaceholderFragment.newInstance("Study Material", batchCode)
                else -> BatchOverviewFragment.newInstance(code)
            }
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
