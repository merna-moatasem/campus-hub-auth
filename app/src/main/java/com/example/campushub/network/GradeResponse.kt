
package com.example.campushub.network

import com.google.gson.annotations.SerializedName

data class GradeResponse(
    @SerializedName("grade_id")
    val id: Int,

    @SerializedName("student_name")
    val studentName: String,

    @SerializedName("course_name")
    val courseName: String,

    @SerializedName("grade")
    val score: Double,

    @SerializedName("max_grade")
    val maxScore: Double
)
