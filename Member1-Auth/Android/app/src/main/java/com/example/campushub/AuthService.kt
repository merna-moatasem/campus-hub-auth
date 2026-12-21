package com.example.campushub

import org.json.JSONObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object AuthService {

    suspend fun register(
        name: String,
        email: String,
        password: String,
        role: String
    ): String = withContext(Dispatchers.IO) {

        val body = JSONObject().apply {
            put("full_name", name)
            put("email", email)
            put("password", password)
            put("role", role)
        }

        ApiClient.sendRequest(
            "/auth/register",
            "POST",
            body.toString()
        )
    }

    suspend fun login(
        email: String,
        password: String
    ): String = withContext(Dispatchers.IO) {

        val body = JSONObject().apply {
            put("email", email)
            put("password", password)
        }

        ApiClient.sendRequest(
            "/auth/login",
            "POST",
            body.toString()
        )
    }

    suspend fun updateProfile(
        name: String,
        email: String,
        token: String
    ): String = withContext(Dispatchers.IO) {

        val body = JSONObject().apply {
            put("full_name", name)
            put("email", email)
        }

        ApiClient.sendRequest(
            "/users/me",
            "PUT",
            body.toString(),
            token
        )
    }
}