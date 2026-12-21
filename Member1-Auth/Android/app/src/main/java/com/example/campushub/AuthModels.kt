package com.example.campushub

data class RegisterRequest(
    val full_name: String,
    val email: String,
    val password: String,
    val role: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class AuthResponse(
    val message: String?,
    val token: String?,
    val user: UserData?
)

data class UserData(
    val id: Int?,
    val full_name: String?,
    val email: String?,
    val role: String?
)