
package com.example.campushub.events

data class TimetableSlot(
    val id: Int,
    @com.google.gson.annotations.SerializedName("course_name") val courseName: String,
    @com.google.gson.annotations.SerializedName("course_code") val courseCode: String,
    val instructor: String,
    @com.google.gson.annotations.SerializedName("day_of_week") val dayOfWeek: String,
    @com.google.gson.annotations.SerializedName("start_time") val startTime: String,
    @com.google.gson.annotations.SerializedName("end_time") val endTime: String,
    val room: String?
)
