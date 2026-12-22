
package com.example.campushub.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.campushub.admin.AdminDashboardScreen
import com.example.campushub.grades.GradesScreen
import com.example.campushub.users.UsersScreen
import com.example.campushub.courses.CoursesScreen

@Composable
fun AppNavigation(token: String) {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "admin"
    ) {
        composable("admin") {
            AdminDashboardScreen(
                navController = navController,
                token = token
            )
        }

        composable("grades") {
            GradesScreen(
                onBack = { navController.popBackStack() },
                token = token
            )
        }

        composable("users") {
            UsersScreen(
                navController = navController,
                token = token
            )
        }
        composable("courses") {
            CoursesScreen(
                navController = navController,
                token = token
            )
        }
    }
}
