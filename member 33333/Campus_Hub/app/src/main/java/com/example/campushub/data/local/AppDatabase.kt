
package com.example.campushub.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.campushub.data.model.TimetableEntity

@Database(
    entities = [TimetableEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun timetableDao(): TimetableDao
}
