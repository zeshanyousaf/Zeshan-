package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [GlowUpProgress::class, DailyHabitState::class, StreakTracker::class],
    version = 1,
    exportSchema = false
)
abstract class GlowUpDatabase : RoomDatabase() {
    abstract fun progressDao(): GlowUpProgressDao
    abstract fun habitsDao(): DailyHabitDao
    abstract fun streakDao(): StreakDao

    companion object {
        @Volatile
        private var INSTANCE: GlowUpDatabase? = null

        fun getDatabase(context: Context): GlowUpDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GlowUpDatabase::class.java,
                    "glowup_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
