package com.example.campushub

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.campushub.ui.theme.CampusHubTheme
import kotlinx.coroutines.launch
import org.json.JSONObject

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sessionManager = SessionManager(this)

        setContent {
            CampusHubTheme {
                var screen by remember { mutableStateOf("login") }
                var name by remember { mutableStateOf("") }
                var email by remember { mutableStateOf("") }
                var role by remember { mutableStateOf("") }

                val scope = rememberCoroutineScope()

                fun logout() {
                    sessionManager.clearSession()
                    name = ""
                    email = ""
                    role = ""
                    screen = "login"
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    when (screen) {

                        "login" -> LoginScreen(
                            onLoginClick = { userEmail, password ->
                                scope.launch {
                                    try {
                                        val result = AuthService.login(
                                            userEmail,
                                            password
                                        )

                                        val json = JSONObject(result)
                                        val user = json.optJSONObject("user")
                                        val token = json.optString("token", "")

                                        if (token.isNotEmpty() && user != null) {
                                            name = user.optString("full_name")
                                            email = user.optString("email")
                                            role = user.optString("role")

                                            sessionManager.saveSession(
                                                token, name, email, role
                                            )

                                            screen = when (role) {
                                                "Student" -> "student"
                                                "Instructor" -> "instructor"
                                                "Admin" -> "admin"
                                                else -> "login"
                                            }

                                            if (screen == "login") {
                                                logout()
                                                Toast.makeText(
                                                    this@MainActivity,
                                                    "Unknown user role",
                                                    Toast.LENGTH_LONG
                                                ).show()
                                            }
                                        } else {
                                            Toast.makeText(
                                                this@MainActivity,
                                                json.optString(
                                                    "message",
                                                    "Login failed"
                                                ),
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }

                                    } catch (e: Exception) {
                                        Toast.makeText(
                                            this@MainActivity,
                                            "Login error: ${e.message}",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                            },
                            onRegisterClick = {
                                screen = "register"
                            }
                        )

                        "register" -> RegisterScreen(
                            onRegisterClick = { n, e, p, r ->
                                scope.launch {
                                    try {
                                        val result = AuthService.register(
                                            n, e, p, r
                                        )

                                        val json = JSONObject(result)

                                        Toast.makeText(
                                            this@MainActivity,
                                            json.optString("message"),
                                            Toast.LENGTH_LONG
                                        ).show()

                                        if (
                                            json.optString("message") ==
                                            "Account created successfully"
                                        ) {
                                            screen = "login"
                                        }

                                    } catch (e: Exception) {
                                        Toast.makeText(
                                            this@MainActivity,
                                            "Register error: ${e.message}",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                            },
                            onLoginClick = {
                                screen = "login"
                            }
                        )

                        "student" -> StudentHomeScreen(
                            studentName = name,
                            onProfileClick = { screen = "profile" },
                            onLogoutClick = { logout() }
                        )

                        "instructor" -> InstructorHomeScreen(
                            instructorName = name,
                            onProfileClick = { screen = "profile" },
                            onLogoutClick = { logout() }
                        )

                        "admin" -> AdminHomeScreen(
                            adminName = name,
                            onProfileClick = { screen = "profile" },
                            onLogoutClick = { logout() }
                        )

                        "profile" -> ProfileScreen(
                            name = name,
                            email = email,
                            role = role,
                            onEditProfile = { screen = "edit" },
                            onLogout = { logout() }
                        )

                        "edit" -> EditProfileScreen(
                            currentName = name,
                            currentEmail = email,

                            onSave = { newName, newEmail ->
                                scope.launch {
                                    try {
                                        val token = sessionManager.getToken()

                                        if (token.isNullOrEmpty()) {
                                            Toast.makeText(
                                                this@MainActivity,
                                                "Please login again",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        } else {
                                            val result =
                                                AuthService.updateProfile(
                                                    newName,
                                                    newEmail,
                                                    token
                                                )

                                            val json = JSONObject(result)

                                            Toast.makeText(
                                                this@MainActivity,
                                                json.optString(
                                                    "message",
                                                    "Update response received"
                                                ),
                                                Toast.LENGTH_LONG
                                            ).show()

                                            if (
                                                json.optString("message") ==
                                                "Profile updated"
                                            ) {
                                                name = newName
                                                email = newEmail

                                                sessionManager.saveSession(
                                                    token,
                                                    name,
                                                    email,
                                                    role
                                                )

                                                screen = "profile"
                                            }
                                        }

                                    } catch (e: Exception) {
                                        Toast.makeText(
                                            this@MainActivity,
                                            "Update error: ${e.message}",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                            },

                            onCancel = {
                                screen = "profile"
                            }
                        )
                    }
                }
            }
        }
    }
}