package com.example.campushub.network

import com.google.gson.annotations.SerializedName

data class UserResponse(
    @SerializedName("user_id")
    val id: Int,
    @SerializedName("full_name")
    val fullName: String,
    @SerializedName("email")
    val email: String,
    @SerializedName("role_name")
    val role: String
)