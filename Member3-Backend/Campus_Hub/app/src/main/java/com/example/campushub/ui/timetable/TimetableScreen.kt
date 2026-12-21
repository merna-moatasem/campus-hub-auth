
package com.example.campushub.ui.timetable

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.campushub.data.model.TimetableEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimetableScreen(
    timetable: List<TimetableEntity>,
    onRefresh: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Timetable") },
                actions = {
                    TextButton(onClick = onRefresh) {
                        Text("Refresh")
                    }
                }
            )
        }
    ) { padding ->

        if (timetable.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("No timetable available")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(timetable) { slot ->
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = slot.courseName,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text("Code: ${slot.courseCode}")
                            Text("Instructor: ${slot.instructor}")
                            Text("Day: ${slot.dayOfWeek}")
                            Text("${slot.startTime} - ${slot.endTime}")
                            Text("Room: ${slot.room ?: "Not specified"}")
                        }
                    }
                }
            }
        }
    }
}
