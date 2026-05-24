package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GlowUpProgressDao {
    @Query("SELECT * FROM glow_up_progress ORDER BY timestamp ASC")
    fun getAllProgress(): Flow<List<GlowUpProgress>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(progress: GlowUpProgress): Long

    @Query("DELETE FROM glow_up_progress WHERE id = :id")
    suspend fun deleteProgressById(id: Int)

    @Query("DELETE FROM glow_up_progress")
    suspend fun clearAllProgress()
}

@Dao
interface DailyHabitDao {
    @Query("SELECT * FROM daily_habits WHERE dateKey = :dateKey")
    fun getHabitsForDate(dateKey: String): Flow<DailyHabitState?>

    @Query("SELECT * FROM daily_habits WHERE dateKey = :dateKey")
    suspend fun getHabitsForDateDirect(dateKey: String): DailyHabitState?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateHabits(habits: DailyHabitState)
}

@Dao
interface StreakDao {
    @Query("SELECT * FROM streak_tracker WHERE id = 1")
    fun getStreakFlow(): Flow<StreakTracker?>

    @Query("SELECT * FROM streak_tracker WHERE id = 1")
    suspend fun getStreak(): StreakTracker?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateStreak(streak: StreakTracker)
}
