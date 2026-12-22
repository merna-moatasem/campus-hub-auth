
package com.example.campushub.users

import com.example.campushub.network.ApiService
import com.example.campushub.network.RetrofitClient

class UsersRepository {

    private val api =
        RetrofitClient.retrofit.create(ApiService::class.java)

    suspend fun getUsers(token: String) =
        api.getUsers(token)
}
