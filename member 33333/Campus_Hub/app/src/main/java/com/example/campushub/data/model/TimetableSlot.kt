
package com.example.campushub.data.model

data class TimetableSlot(
    val id: Int,
    val courseName: String,
    val courseCode: String,
    val instructor: String,
    val dayOfWeek: String,
    val startTime: String,
    val endTime: String,
    val room: String?
)
