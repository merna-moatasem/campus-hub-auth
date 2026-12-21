package com.example.campushub.data

data class Announcement(
    val id: Int,
    val title: String,
    val content: String,
    val course_id: Int?,
    val created_by: Int,
    val created_at: String
)