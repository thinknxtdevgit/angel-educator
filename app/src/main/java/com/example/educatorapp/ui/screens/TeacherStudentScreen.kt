package com.example.educatorapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educatorapp.domain.Model.User
import com.example.educatorapp.ui.components.UserListItem
import com.example.educatorapp.ui.theme.EducatorAppTheme

@Composable
fun TeacherStudentScreen(
    students: List<User>,
    isLoading: Boolean,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    activeCount: Int,
    inactiveCount: Int,
    currentTab: Int,
    onTabChange: (Int) -> Unit,
    onUserClick: (User) -> Unit,
    onOptionsClick: (User) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            placeholder = { Text("Search students") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search"
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Clear"
                        )
                    }
                }
            },
            singleLine = true
        )

        // Tab Layout
        TabRow(
            selectedTabIndex = currentTab,
            modifier = Modifier.fillMaxWidth()
        ) {
            Tab(
                selected = currentTab == 0,
                onClick = { onTabChange(0) },
                text = { Text("Active ($activeCount)") }
            )
            Tab(
                selected = currentTab == 1,
                onClick = { onTabChange(1) },
                text = { Text("Inactive ($inactiveCount)") }
            )
        }

        // Student List
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (students.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No students found",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(8.dp)
            ) {
                items(students) { student ->
                    UserListItem(
                        user = student,
                        onClick = { onUserClick(student) },
                        onOptionsClick = { onOptionsClick(student) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}
@Preview(showBackground = true)
@Composable
fun TeacherStudentScreenPreview() {
    EducatorAppTheme() {
        TeacherStudentScreen(
            students = emptyList(),
            isLoading = false,
            searchQuery = "",
            onSearchChange = {},
            activeCount = 0,
            inactiveCount = 0,
            currentTab = 0,
            onTabChange = {},
            onUserClick = {},
            onOptionsClick = {}
        )
    }
}
