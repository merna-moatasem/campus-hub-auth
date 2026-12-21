
package com.example.campushub.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.campushub.data.model.TimetableEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TimetableDao {

    @Query("SELECT * FROM timetable_slots ORDER BY dayOfWeek, startTime")
    fun getAllSlots(): Flow<List<TimetableEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSlots(slots: List<TimetableEntity>)

    @Query("DELETE FROM timetable_slots")
    suspend fun clearTimetable()
}
