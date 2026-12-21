
package com.example.campushub.data.remote

import com.google.gson.JsonObject
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Header

interface EventApi {

    @GET("events")
    suspend fun getEvents(): Response<JsonObject>

    @GET("events/{id}")
    suspend fun getEventDetails(
        @Path("id") eventId: Int
    ): Response<JsonObject>

    @POST("events")
    suspend fun createEvent(
        @Header("Authorization") token: String,
        @Body event: JsonObject
    ): Response<JsonObject>

    @PUT("events/{id}")
    suspend fun updateEvent(
        @Header("Authorization") token: String,
        @Path("id") eventId: Int,
        @Body event: JsonObject
    ): Response<JsonObject>

    @DELETE("events/{id}")
    suspend fun deleteEvent(
        @Header("Authorization") token: String,
        @Path("id") eventId: Int
    ): Response<JsonObject>

    @POST("events/{id}/rsvp")
    suspend fun rsvpEvent(
        @Header("Authorization") token: String,
        @Path("id") eventId: Int,
        @Body body: JsonObject
    ): Response<JsonObject>
}
