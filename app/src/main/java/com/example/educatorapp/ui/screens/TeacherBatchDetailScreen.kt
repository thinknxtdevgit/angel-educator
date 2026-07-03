package com.example.educatorapp.ui.screens

import android.view.ViewGroup
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.material.tabs.TabLayout
import androidx.viewpager2.widget.ViewPager2

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherBatchDetailScreen(
    batchCode: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    tabLayout: TabLayout? = null,
    viewPager: ViewPager2? = null
) {
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // Top Bar
        TopAppBar(
            title = {
                Text(
                    text = batchCode,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = MaterialTheme.colorScheme.onPrimary,
                navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
            )
        )

        // Tabs and ViewPager will be embedded via AndroidView in Activity
        if (tabLayout != null && viewPager != null) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { tabLayout.parent as? ViewGroup ?: tabLayout }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TeacherBatchDetailScreenPreview() {
    TeacherBatchDetailScreen(
        batchCode = "BATCH001",
        onBackClick = {}
    )
}
