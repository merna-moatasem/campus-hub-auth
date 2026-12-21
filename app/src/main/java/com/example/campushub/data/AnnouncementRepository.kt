package com.example.campushub.data

class AnnouncementRepository {

    private val api = RetrofitClient.announcementApi

    suspend fun getAnnouncements(courseId: Int? = null): List<Announcement> {
        return api.getAnnouncements(courseId)
    }

    suspend fun createAnnouncement(
        token: String,
        title: String,
        content: String,
        courseId: Int?,
        createdBy: Int
    ): CreateAnnouncementResponse {
        val request = CreateAnnouncementRequest(
            title = title,
            content = content,
            course_id = courseId,
            created_by = createdBy
        )

        return api.createAnnouncement(
            token = "Bearer $token",
            announcement = request
        )
    }

    suspend fun updateAnnouncement(
        token: String,
        id: Int,
        title: String,
        content: String,
        courseId: Int?
    ): CreateAnnouncementResponse {
        val request = UpdateAnnouncementRequest(
            title = title,
            content = content,
            course_id = courseId
        )

        return api.updateAnnouncement(
            token = "Bearer $token",
            id = id,
            announcement = request
        )
    }

    suspend fun deleteAnnouncement(
        token: String,
        id: Int
    ): CreateAnnouncementResponse {
        return api.deleteAnnouncement(
            token = "Bearer $token",
            id = id
        )
    }

    suspend fun login(email: String, password: String): LoginResponse {
        return api.login(LoginRequest(email, password))
    }

    suspend fun markAnnouncementAsRead(
        token: String,
        id: Int
    ): ReadStatusResponse {
        return api.markAnnouncementAsRead(
            token = "Bearer $token",
            id = id
        )
    }

    suspend fun getAnnouncementReadStatus(
        token: String,
        id: Int
    ): ReadStatusResponse {
        return api.getAnnouncementReadStatus(
            token = "Bearer $token",
            id = id
        )
    }
}