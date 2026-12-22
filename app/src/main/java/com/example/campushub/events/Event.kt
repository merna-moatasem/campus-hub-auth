
package com.example.campushub.events

data class Event(
    val id: Int,
    val title: String,
    val description: String?,
    @com.google.gson.annotations.SerializedName("event_date") val eventDate: String,
    val location: String?,
    val createdBy: Int
)
