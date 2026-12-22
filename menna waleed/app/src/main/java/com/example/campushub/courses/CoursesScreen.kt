
package com.example.campushub.courses

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController

@Composable
fun CoursesScreen(
    navController: NavController,
    token: String,
    viewModel: CoursesViewModel = viewModel()
) {
    val courses by viewModel.courses.collectAsState()
    val error by viewModel.error.collectAsState()

    LaunchedEffect(token) {
        viewModel.loadCourses("Bearer $token")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Button(
            onClick = {
                navController.navigate("admin") {
                    popUpTo("admin") {
                        inclusive = false
                    }
                    launchSingleTop = true
                }
            }
        ) {
            Text("Back to Dashboard")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Course Management",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (error != null) {
            Text(
                text = "Error: $error",
                color = MaterialTheme.colorScheme.error
            )
        } else if (courses.isEmpty()) {
            Text("No courses found")
        }

        LazyColumn {
            items(courses) { course ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text("Course: ${course.name}")
                        Text("Code: ${course.code}")
                        Text("Doctor: ${course.doctorName}")
                    }
                }
            }
        }
    }
}
