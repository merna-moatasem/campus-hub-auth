package com.example.campushub.data

import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.DELETE
import retrofit2.http.Header
import retrofit2.http.Body
import retrofit2.http.Path

interface AnnouncementApi {

    @GET("announcements")
    suspend fun getAnnouncements(
        @Query("courseId") courseId: Int? = null
    ): List<Announcement>

    @POST("announcements")
    suspend fun createAnnouncement(
        @Header("Authorization") token: String,
        @Body announcement: CreateAnnouncementRequest
    ): CreateAnnouncementResponse

    @PUT("announcements/{id}")
    suspend fun updateAnnouncement(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body announcement: UpdateAnnouncementRequest
    ): CreateAnnouncementResponse

    @DELETE("announcements/{id}")
    suspend fun deleteAnnouncement(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): CreateAnnouncementResponse

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): LoginResponse

    @POST("announcements/{id}/read")
    suspend fun markAnnouncementAsRead(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): ReadStatusResponse

    @GET("announcements/{id}/read")
    suspend fun getAnnouncementReadStatus(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): ReadStatusResponse
}

data class CreateAnnouncementRequest(
    val title: String,
    val content: String,
    val course_id: Int?,
    val created_by: Int
)

data class UpdateAnnouncementRequest(
    val title: String,
    val content: String,
    val course_id: Int?
)

data class CreateAnnouncementResponse(
    val message: String?,
    val announcementId: Int?
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val message: String,
    val token: String,
    val user: LoginUser
)

data class LoginUser(
    val id: Int,
    @com.google.gson.annotations.SerializedName("full_name") val name: String,
    val email: String,
    val role: String
)

data class ReadStatusResponse(
    val message: String?,
    val is_read: Int?
)