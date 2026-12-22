package com.example.campushub.network

import com.google.gson.annotations.SerializedName

data class AdminStatisticsResponse(
    @SerializedName("total_users")
    val totalUsers: Int,

    @SerializedName("total_students")
    val totalStudents: Int,

    @SerializedName("total_instructors")
    val totalInstructors: Int,

    @SerializedName("total_courses")
    val totalCourses: Int,

    @SerializedName("total_materials")
    val totalMaterials: Int,

    @SerializedName("total_grades")
    val totalGrades: Int
)