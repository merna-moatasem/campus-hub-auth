package com.example.campushub.network

import com.google.gson.annotations.SerializedName

data class CourseResponse(
    @SerializedName("id")
    val id: Int,
    @SerializedName("course_name")
    val courseName: String,
    @SerializedName("course_code")
    val courseCode: String,
    @SerializedName("instructor")
    val instructor: String?
)