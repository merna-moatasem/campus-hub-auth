package com.example.campushub.data.repository

import com.example.campushub.data.model.Course
import com.example.campushub.data.remote.RetrofitClient

class CourseRepository {

    suspend fun getCourses(): List<Course> {
        return RetrofitClient.api.getCourses()
    }
}