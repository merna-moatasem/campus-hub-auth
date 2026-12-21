package com.example.campushub

data class User(
    val id: Int,
    val full_name: String,
    val email: String,
    val role: String
)

data class AuthRequest(
    val full_name: String,
    val email: String,
    val password: String,
    val role: String
)


data class AuthResponse(
    val message: String?,
    val token: String?,
    val user: User?
)

data class UpdateProfileRequest(
    val full_name: String,
    val email: String
)