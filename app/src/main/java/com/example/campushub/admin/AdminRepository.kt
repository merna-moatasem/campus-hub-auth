package com.example.campushub.admin

import com.example.campushub.network.ApiService
import com.example.campushub.network.RetrofitClient

class AdminRepository {

    private val api =
        RetrofitClient.retrofit.create(ApiService::class.java)

    suspend fun getStatistics(token: String) =
        api.getStatistics(token)

    suspend fun getUsers(token: String) =
        api.getUsers(token)

    suspend fun getCourses(token: String) =
        api.getCourses(token)
}