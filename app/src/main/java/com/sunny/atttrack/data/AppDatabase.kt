package com.sunny.Attrack.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        Subject::class,
        Lecture::class
    ],
    version = 1
)
abstract class AppDatabase: RoomDatabase() {
    abstract fun attendanceDao(): AttendanceDAO

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "attendance-db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}