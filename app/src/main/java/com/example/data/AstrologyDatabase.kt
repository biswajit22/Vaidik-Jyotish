package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [BirthProfile::class], version = 2, exportSchema = false)
abstract class AstrologyDatabase : RoomDatabase() {
    abstract fun birthProfileDao(): BirthProfileDao

    companion object {
        @Volatile
        private var INSTANCE: AstrologyDatabase? = null

        fun getDatabase(context: Context): AstrologyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AstrologyDatabase::class.java,
                    "vaidik_astrology_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
