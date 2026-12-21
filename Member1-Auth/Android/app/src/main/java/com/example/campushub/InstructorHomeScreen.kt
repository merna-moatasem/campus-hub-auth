package com.example.campushub

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun InstructorHomeScreen(
    instructorName: String = "Instructor",
    onProfileClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {},
    onAddCourseClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Campus Hub",
                style = MaterialTheme.typography.headlineMedium
            )

            TextButton(onClick = onProfileClick) {
                Text("Profile")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Welcome, $instructorName!",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Instructor Dashboard",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "My Courses",
                    style = MaterialTheme.typography.titleMedium
                )

                Text("Manage your university courses here.")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onAddCourseClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add New Course")
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onLogoutClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Logout")
        }
    }
}