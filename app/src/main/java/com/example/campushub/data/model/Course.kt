package com.example.campushub.data.model

import com.google.gson.annotations.SerializedName

data class Course(
    @SerializedName("course_name")
    val name: String,

    @SerializedName("course_code")
    val code: String,

    @SerializedName("instructor")
    val instructor: String,

    @SerializedName("id")
    val id: Int = 0
)