
package com.example.campushub.grades

import com.example.campushub.network.ApiService
import com.example.campushub.network.RetrofitClient

class GradesRepository {

    private val api = RetrofitClient.retrofit.create(ApiService::class.java)

    suspend fun getGrades(token: String): List<Grade> {
        return api.getGrades(token).map { response ->
            Grade(
                id = response.id,
                studentName = response.studentName,
                courseName = response.courseName,
                score = response.score,
                maxScore = response.maxScore
            )
        }
    }
}
