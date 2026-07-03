package com.example.educatorapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educatorapp.domain.Model.Batch
import com.example.educatorapp.ui.components.StudentBatchItem
import com.example.educatorapp.ui.components.TeacherBatchItem

@Composable
fun TeacherBatchScreen(
    batches: List<Batch>,
    isLoading: Boolean,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onFilterClick: () -> Unit,
    onBatchClick: (Batch) -> Unit,
    modifier: Modifier = Modifier
) {
    var sortOrder by remember { mutableStateOf(SortOrder.RECENTLY_ADDED) }
    var showFilterMenu by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(4.dp)
    ) {
        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            placeholder = { Text("Search batches") },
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

        // Batch Count and Filter Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${batches.size} BATCH",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            Box {
                IconButton(onClick = { showFilterMenu = !showFilterMenu }) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "Filter"
                    )
                }

                DropdownMenu(
                    expanded = showFilterMenu,
                    onDismissRequest = { showFilterMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Recently Added") },
                        onClick = {
                            sortOrder = SortOrder.RECENTLY_ADDED
                            showFilterMenu = false
                            onFilterClick()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Sorted A-Z") },
                        onClick = {
                            sortOrder = SortOrder.SORTED_A_Z
                            showFilterMenu = false
                            onFilterClick()
                        }
                    )
                }
            }
        }

        // Content
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (batches.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No batches found",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 16.dp),
                contentPadding = PaddingValues(8.dp)
            ) {
                items(batches) { batch ->
                    TeacherBatchItem(
                        batch = batch,
                        onItemClick = { onBatchClick(batch) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

enum class SortOrder {
    RECENTLY_ADDED,
    SORTED_A_Z
}

@Preview(showBackground = true)
@Composable
fun TeacherBatchScreenPreview() {
    TeacherBatchScreen(
        batches = emptyList(),
        isLoading = false,
        searchQuery = "",
        onSearchChange = {},
        onFilterClick = {},
        onBatchClick = {}
    )
}
