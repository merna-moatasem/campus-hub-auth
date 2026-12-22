
package com.example.campushub.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor

object RetrofitClient {

    private const val BASE_URL = "http://127.0.0.1:3002/"
    private const val AUTH_BASE_URL = "http://127.0.0.1:3001/"

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(logging)
        .build()

    private fun createRetrofit(url: String): Retrofit {
        return Retrofit.Builder()
            .baseUrl(url)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    private val retrofit = createRetrofit(BASE_URL)
    private val authRetrofit = createRetrofit(AUTH_BASE_URL)

    val timetableApi: TimetableApi =
        retrofit.create(TimetableApi::class.java)

    val eventApi: EventApi =
        retrofit.create(EventApi::class.java)

    val authApi: AuthApi =
        authRetrofit.create(AuthApi::class.java)
}
