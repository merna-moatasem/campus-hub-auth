package com.example.campushub.data.remote

import com.example.campushub.data.model.Course
import retrofit2.http.GET

interface CourseApi {

    @GET("api/courses")
    suspend fun getCourses(): List<Course>

}