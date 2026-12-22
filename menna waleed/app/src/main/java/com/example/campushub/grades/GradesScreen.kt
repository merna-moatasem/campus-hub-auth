
package com.example.campushub.grades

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
fun GradesScreen(
    navController: NavController,
    token: String,
    viewModel: GradesViewModel = viewModel()
) {
    val grades by viewModel.grades.collectAsState()
    val error by viewModel.error.collectAsState()

    LaunchedEffect(token) {
        viewModel.loadGrades("Bearer $token")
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
            text = "Grades Management",
            style = MaterialTheme.typography.headlineMedium
        )

        if (error != null) {
            Text(
                text = "Error: $error",
                color = MaterialTheme.colorScheme.error
            )
        } else if (grades.isEmpty()) {
            Text("No grades available")
        }

        LazyColumn {
            items(grades) { grade ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text("Student: ${grade.studentName}")
                        Text("Course: ${grade.courseName}")
                        Text("Grade: ${grade.score} / ${grade.maxScore}")
                    }
                }
            }
        }
    }
}
