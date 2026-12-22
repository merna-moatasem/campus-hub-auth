
package com.example.campushub.courses

import com.example.campushub.network.ApiService
import com.example.campushub.network.RetrofitClient

class CoursesRepository {

    private val api =
        RetrofitClient.retrofit.create(ApiService::class.java)

    suspend fun getCourses(token: String) =
        api.getCourses(token)
}
