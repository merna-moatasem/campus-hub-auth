
package com.example.campushub.data.repository

import com.example.campushub.data.remote.RetrofitClient
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthRepository {

    private val api = RetrofitClient.authApi

    suspend fun login(
        email: String,
        password: String
    ): Result<Pair<String, JsonObject>> {

        return withContext(Dispatchers.IO) {
            try {
                val credentials = JsonObject().apply {
                    addProperty("email", email)
                    addProperty("password", password)
                }

                val response = api.login(credentials)

                if (response.isSuccessful) {
                    val body = response.body()
                        ?: throw Exception("Empty server response")

                    val token = body.get("token")?.asString
                        ?: throw Exception("Token not found")

                    val user = body.getAsJsonObject("user")
                        ?: JsonObject()

                    Result.success(Pair(token, user))

                } else {
                    Result.failure(
                        Exception("Login failed: ${response.code()}")
                    )
                }

            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}
