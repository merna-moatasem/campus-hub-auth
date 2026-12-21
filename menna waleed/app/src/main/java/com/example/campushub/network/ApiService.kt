
package com.example.campushub.network

import retrofit2.http.GET
import retrofit2.http.Header

interface ApiService {

    @GET("grades")
    suspend fun getGrades(
        @Header("Authorization") token: String
    ): List<GradeResponse>

    @GET("admin/users")
    suspend fun getUsers(
        @Header("Authorization") token: String
    ): List<UserResponse>

    @GET("admin/courses")
    suspend fun getCourses(
        @Header("Authorization") token: String
    ): List<CourseResponse>

    @GET("admin/statistics")
    suspend fun getStatistics(
        @Header("Authorization") token: String
    ): AdminStatisticsResponse
}
