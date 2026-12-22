
package com.example.campushub
import com.example.campushub.network.RetrofitClient

import com.google.gson.Gson
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginUser(
    val full_name: String,
    val email: String,
    val role: String
)

data class LoginResponse(
    val message: String?,
    val token: String?,
    val user: LoginUser?
)

private interface AuthApi {
    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>
}

object AuthService {
    private val api =
        RetrofitClient.retrofit.create(AuthApi::class.java)

    suspend fun login(email: String, password: String): String {
        val response = api.login(LoginRequest(email, password))

        return if (response.isSuccessful) {
            Gson().toJson(response.body())
        } else {
            response.errorBody()?.string() ?: "Login failed"
        }
    }
}
