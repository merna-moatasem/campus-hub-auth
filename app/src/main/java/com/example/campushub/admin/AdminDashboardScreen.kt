
package com.example.campushub.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController

@Composable
fun AdminDashboardScreen(
    navController: NavController,
    token: String,
    viewModel: AdminViewModel = viewModel()
) {
    val students by viewModel.students.collectAsState()
    val doctors by viewModel.doctors.collectAsState()
    val courses by viewModel.courses.collectAsState()
    val grades by viewModel.grades.collectAsState()

    LaunchedEffect(token) {
        viewModel.loadStatistics("Bearer $token")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = "Admin Dashboard",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        DashboardCard("Students", students)
        DashboardCard("Doctors", doctors)
        DashboardCard("Courses", courses)
        DashboardCard("Grades", grades)

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = { navController.navigate("grades") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Grades Management")
        }

        Button(
            onClick = { navController.navigate("users") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("User Management")
        }

        Button(
            onClick = { navController.navigate("courses") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Course Management")
        }
    }
}

@Composable
fun DashboardCard(title: String, count: Int) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineLarge
            )
        }
    }
}
