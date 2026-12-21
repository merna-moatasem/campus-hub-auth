
package com.example.campushub.data.repository

import com.example.campushub.data.model.Event
import com.example.campushub.data.remote.RetrofitClient
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class EventRepository {

    private val api = RetrofitClient.eventApi

    suspend fun getEvents(): Result<List<Event>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = api.getEvents()

                if (response.isSuccessful) {
                    val eventsArray = response.body()?.getAsJsonArray("events")

                    val events = eventsArray?.map { item ->
                        val obj = item.asJsonObject

                        Event(
                            id = obj.get("id").asInt,
                            title = obj.get("title").asString,
                            description = obj.get("description")
                                ?.takeUnless { it.isJsonNull }?.asString,
                            eventDate = obj.get("event_date").asString,
                            location = obj.get("location")
                                ?.takeUnless { it.isJsonNull }?.asString,
                            createdBy = 0
                        )
                    } ?: emptyList()

                    Result.success(events)
                } else {
                    Result.failure(
                        Exception("Failed to load events: ${response.code()}")
                    )
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun createEvent(
        token: String,
        title: String,
        description: String,
        eventDate: String,
        location: String
    ): Result<Boolean> {
        return withContext(Dispatchers.IO) {
            try {
                val event = JsonObject().apply {
                    addProperty("title", title)
                    addProperty("description", description)
                    addProperty("event_date", eventDate)
                    addProperty("location", location)
                }

                val response = api.createEvent(
                    token = "Bearer $token",
                    event = event
                )

                if (response.isSuccessful) {
                    Result.success(true)
                } else {
                    Result.failure(
                        Exception("Failed to create event: ${response.code()}")
                    )
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun rsvpEvent(
        token: String,
        eventId: Int,
        status: String
    ): Result<Boolean> {
        return withContext(Dispatchers.IO) {
            try {
                val body = JsonObject().apply {
                    addProperty("status", status)
                }

                val response = api.rsvpEvent(
                    token = "Bearer $token",
                    eventId = eventId,
                    body = body
                )

                if (response.isSuccessful) {
                    Result.success(true)
                } else {
                    Result.failure(
                        Exception("RSVP failed: ${response.code()}")
                    )
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}
