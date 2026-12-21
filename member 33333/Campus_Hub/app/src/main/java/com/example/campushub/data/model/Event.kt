
package com.example.campushub.data.model

data class Event(
    val id: Int,
    val title: String,
    val description: String?,
    val eventDate: String,
    val location: String?,
    val createdBy: Int
)
