
package com.example.campushub.data.repository

import com.example.campushub.data.local.TimetableDao
import com.example.campushub.data.model.TimetableEntity
import com.example.campushub.data.remote.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class TimetableRepository(
    private val timetableDao: TimetableDao
) {

    private val api = RetrofitClient.timetableApi

    fun getLocalTimetable(): Flow<List<TimetableEntity>> {
        return timetableDao.getAllSlots()
    }

    suspend fun refreshTimetable(token: String): Result<List<TimetableEntity>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = api.getTimetable("Bearer $token")

                if (response.isSuccessful) {

                    val timetableArray =
                        response.body()?.getAsJsonArray("timetable")

                    val slots = timetableArray?.map { item ->
                        val obj = item.asJsonObject

                        TimetableEntity(
                            id = obj.get("id").asInt,
                            courseName = obj.get("course_name").asString,
                            courseCode = obj.get("course_code").asString,
                            instructor = obj.get("instructor").asString,
                            dayOfWeek = obj.get("day_of_week").asString,
                            startTime = obj.get("start_time").asString,
                            endTime = obj.get("end_time").asString,
                            room = obj.get("room")
                                ?.takeUnless { it.isJsonNull }?.asString
                        )
                    } ?: emptyList()

                    timetableDao.clearTimetable()
                    timetableDao.insertSlots(slots)

                    Result.success(slots)

                } else {
                    Result.failure(
                        Exception("Failed to load timetable: ${response.code()}")
                    )
                }

            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun clearTimetable() {
        timetableDao.clearTimetable()
    }
}
