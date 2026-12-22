
package com.example.campushub

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.rememberCoroutineScope
import com.example.campushub.navigation.AppNavigation
import kotlinx.coroutines.launch
import org.json.JSONObject

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sessionManager = SessionManager(this)

        setContent {
            MaterialTheme {

                var token by remember {
                    mutableStateOf(sessionManager.getToken())
                }

                val context = LocalContext.current
                val scope = rememberCoroutineScope()

                if (token.isNullOrEmpty()) {

                    LoginScreen(
                        onLoginClick = { email, password ->

                            val validation =
                                AuthManager.validateLogin(email, password)

                            if (validation != null) {
                                Toast.makeText(
                                    context,
                                    validation,
                                    Toast.LENGTH_LONG
                                ).show()
                            } else {
                                scope.launch {
                                    try {
                                        val result =
                                            AuthService.login(email, password)

                                        val json = JSONObject(result)
                                        val user = json.optJSONObject("user")
                                        val receivedToken =
                                            json.optString("token", "")

                                        val role =
                                            user?.optString("role", "") ?: ""

                                        if (receivedToken.isNotEmpty() &&
                                            user != null &&
                                            role.equals("Admin", ignoreCase = true)
                                        ) {
                                            sessionManager.saveSession(
                                                receivedToken,
                                                user.optString("full_name"),
                                                user.optString("email"),
                                                role
                                            )

                                            token = receivedToken
                                        } else {
                                            Toast.makeText(
                                                context,
                                                json.optString(
                                                    "message",
                                                    "Admin login required"
                                                ),
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }

                                    } catch (e: Exception) {
                                        Toast.makeText(
                                            context,
                                            "Login error: ${e.message}",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                            }
                        },
                        onRegisterClick = {
                            Toast.makeText(
                                context,
                                "Please use the registration page",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    )

                } else {
                    AppNavigation(token = token!!)
                }
            }
        }
    }
}
