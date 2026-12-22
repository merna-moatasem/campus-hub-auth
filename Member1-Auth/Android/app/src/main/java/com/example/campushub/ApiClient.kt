package com.example.campushub

import java.net.HttpURLConnection
import java.net.URL

object ApiClient {

    private const val BASE_URL = "http://172.20.10.5:3001"

    fun sendRequest(
        path: String,
        method: String,
        body: String? = null,
        token: String? = null
    ): String {

        val url = URL("$BASE_URL$path")
        val connection = url.openConnection() as HttpURLConnection

        try {
            connection.requestMethod = method
            connection.connectTimeout = 15000
            connection.readTimeout = 15000

            connection.setRequestProperty(
                "Content-Type",
                "application/json"
            )

            if (!token.isNullOrEmpty()) {
                connection.setRequestProperty(
                    "Authorization",
                    "Bearer $token"
                )
            }

            if (body != null) {
                connection.doOutput = true
                connection.outputStream.buffered().use {
                    it.write(body.toByteArray(Charsets.UTF_8))
                }
            }

            val responseCode = connection.responseCode

            val stream = if (responseCode in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            return stream?.bufferedReader()?.use {
                it.readText()
            } ?: ""

        } finally {
            connection.disconnect()
        }
    }
}