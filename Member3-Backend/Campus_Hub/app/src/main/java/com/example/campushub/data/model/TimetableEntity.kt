
package com.example.campushub.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "timetable_slots")
data class TimetableEntity(

    @PrimaryKey
    val id: Int,

    val courseName: String,
    val courseCode: String,
    val instructor: String,
    val dayOfWeek: String,
    val startTime: String,
    val endTime: String,
    val room: String?
)
