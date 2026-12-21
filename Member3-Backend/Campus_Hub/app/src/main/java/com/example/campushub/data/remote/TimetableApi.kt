
package com.example.campushub.data.remote

import com.google.gson.JsonObject
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header

interface TimetableApi {

    @GET("timetable")
    suspend fun getTimetable(
        @Header("Authorization") token: String
    ): Response<JsonObject>
}
