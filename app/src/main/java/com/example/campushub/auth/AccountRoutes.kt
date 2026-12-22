package com.example.campushub.auth

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.campushub.data.RetrofitClient
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException
import retrofit2.http.*

private interface AccountApi {
    @POST("auth/register")
    suspend fun register(@Body body: JsonObject): JsonObject

    @GET("users/me")
    suspend fun getProfile(@Header("Authorization") token: String): JsonObject

    @PUT("users/me")
    suspend fun updateProfile(@Header("Authorization") token: String, @Body body: JsonObject): JsonObject
}

private fun createApi() = RetrofitClient.retrofit.create(AccountApi::class.java)

private fun errorText(e: Exception): String {
    if (e is HttpException) {
        try {
            val body = e.response()?.errorBody()?.string().orEmpty()
            return JsonParser.parseString(body).asJsonObject.get("message").asString
        } catch (_: Exception) {
        }
    }
    return "Error: ${e.message}"
}

@Composable
fun RegisterRoute(onDone: () -> Unit, modifier: Modifier = Modifier) {
    val api = remember { createApi() }
    val scope = rememberCoroutineScope()
    var message by remember { mutableStateOf<String?>(null) }

    BackHandler { onDone() }

    Column(modifier = modifier) {
        message?.let { Text(it) }
        RegisterScreen(
            onRegisterClick = { name, email, password, role ->
                scope.launch {
                    try {
                        val response = api.register(JsonObject().apply {
                            addProperty("name", name.trim())
                            addProperty("email", email.trim())
                            addProperty("password", password)
                            addProperty("role", role)
                        })
                        message = response.get("message").asString + ". Go back to Login."
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        message = errorText(e)
                    }
                }
            },
            onLoginClick = onDone
        )
    }
}

@Composable
fun ProfileRoute(
    token: String,
    onBack: () -> Unit,
    onLogout: () -> Unit,
    onNameChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val api = remember { createApi() }
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(token) {
        try {
            val user = api.getProfile("Bearer $token")
            name = user.get("full_name").asString
            email = user.get("email").asString
            role = user.get("role_name").asString
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            message = errorText(e)
        }
    }

    BackHandler { if (editing) editing = false else onBack() }

    Column(modifier = modifier) {
        TextButton(onClick = { if (editing) editing = false else onBack() }) { Text("Back") }
        message?.let { Text(it) }

        if (editing) {
            EditProfileScreen(
                currentName = name,
                currentEmail = email,
                onSave = { newName, newEmail ->
                    scope.launch {
                        try {
                            val response = api.updateProfile("Bearer $token", JsonObject().apply {
                                addProperty("full_name", newName.trim())
                                addProperty("email", newEmail.trim())
                            })
                            name = newName.trim()
                            email = newEmail.trim()
                            onNameChanged(name)
                            message = response.get("message").asString
                            editing = false
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            message = errorText(e)
                        }
                    }
                },
                onCancel = { editing = false }
            )
        } else {
            ProfileScreen(
                name = name,
                email = email,
                role = role,
                onEditProfile = { message = null; editing = true },
                onLogout = onLogout
            )
        }
    }
}
