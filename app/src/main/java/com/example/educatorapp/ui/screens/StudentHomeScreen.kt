package com.example.educatorapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educatorapp.R
import com.example.educatorapp.domain.Model.Course
import com.example.educatorapp.ui.components.ActionCard
import com.example.educatorapp.ui.components.SectionHeader
import com.example.educatorapp.ui.components.SummaryCard
import com.example.educatorapp.ui.components.UpcomingCourseItem

@Composable
fun StudentHomeScreen(
    userName: String,
    enrolledCount: Int,
    courses: List<Course>,
    isLoading: Boolean,
    onFeedbackClick: () -> Unit,
    onConnectClick: () -> Unit,
    onCourseClick: (Course) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        // Greeting Section
        Text(
            text = "Welcome back,",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        
        Text(
            text = userName,
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onSurface,
            letterSpacing = (-1).sp,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Summary Statistics Card
        SummaryCard(
            title = "$enrolledCount Active Enrollments",
            icon = {
                Icon(
                    painter = painterResource(id = R.drawable.course),
                    contentDescription = null,
                    modifier = Modifier.size(32.dp),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Upcoming Courses Section
        SectionHeader(title = "Immediate Learning")

        when {
            isLoading -> Box(
                modifier = Modifier.fillMaxWidth().height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(strokeWidth = 3.dp)
            }
            courses.isEmpty() -> com.example.educatorapp.ui.components.EmptyStateView(
                title = "No Active Batches",
                description = "You are not currently enrolled in any active courses. Check your portal for new batches."
            )
            else -> {
                courses.forEach { course ->
                    UpcomingCourseItem(
                        course = course,
                        onClick = { onCourseClick(course) }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Quick Actions Section
        SectionHeader(title = "Community & Support")

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ActionCard(
                title = "Feedback",
                icon = {
                    Icon(
                        painter = painterResource(id = R.drawable.feedback),
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                onClick = onFeedbackClick,
                modifier = Modifier.weight(1f)
            )

            ActionCard(
                title = "Live Support",
                icon = {
                    Icon(
                        painter = painterResource(id = R.drawable.chat),
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                onClick = onConnectClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
