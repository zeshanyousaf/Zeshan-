package com.example.data

import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GlowUpRepository(private val database: GlowUpDatabase) {
    private val progressDao = database.progressDao()
    private val habitsDao = database.habitsDao()
    private val streakDao = database.streakDao()

    val allProgress: Flow<List<GlowUpProgress>> = progressDao.getAllProgress()
    val streakFlow: Flow<StreakTracker?> = streakDao.getStreakFlow()

    suspend fun insertProgress(progress: GlowUpProgress): Long {
        return progressDao.insertProgress(progress)
    }

    suspend fun deleteProgress(id: Int) {
        progressDao.deleteProgressById(id)
    }

    suspend fun clearHistory() {
        progressDao.clearAllProgress()
    }

    fun getHabitsForDate(dateKey: String): Flow<DailyHabitState?> {
        return habitsDao.getHabitsForDate(dateKey)
    }

    suspend fun updateHabitState(dateKey: String, updateBlock: (DailyHabitState) -> DailyHabitState) {
        val current = habitsDao.getHabitsForDateDirect(dateKey) ?: DailyHabitState(dateKey)
        val updated = updateBlock(current)
        habitsDao.insertOrUpdateHabits(updated)
        
        // Gamified check: Check if all habits are complete today
        val allCompletedToday = updated.waterCompleted && 
                updated.sleepCompleted && 
                updated.gymCompleted && 
                updated.skincareCompleted && 
                updated.readingCompleted && 
                updated.meditationCompleted
        
        if (allCompletedToday) {
            updateStreakOnFullHabits(dateKey)
        }
    }

    private suspend fun updateStreakOnFullHabits(dateKey: String) {
        val currentStreakTracker = streakDao.getStreak() ?: StreakTracker()
        if (currentStreakTracker.lastCompletedDate == dateKey) {
            // Already completed streak for today, no changes
            return
        }

        // Simple calculation: is it the consecutive day?
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        var newStreak = 1
        
        val lastDateStr = currentStreakTracker.lastCompletedDate
        if (lastDateStr.isNotEmpty()) {
            try {
                val lastDate = sdf.parse(lastDateStr)
                val currDate = sdf.parse(dateKey)
                if (lastDate != null && currDate != null) {
                    val diffMs = currDate.time - lastDate.time
                    val diffDays = diffMs / (1000 * 60 * 60 * 24)
                    if (diffDays == 1L) {
                        newStreak = currentStreakTracker.currentStreak + 1
                    } else if (diffDays == 0L) {
                        newStreak = currentStreakTracker.currentStreak
                    }
                }
            } catch (e: Exception) {
                // Ignore parse errors, fallback to 1
            }
        }
        
        val newBest = if (newStreak > currentStreakTracker.bestStreak) newStreak else currentStreakTracker.bestStreak
        
        streakDao.insertOrUpdateStreak(
            StreakTracker(
                id = 1,
                currentStreak = newStreak,
                bestStreak = newBest,
                lastCompletedDate = dateKey
            )
        )
    }

    suspend fun updateManualStreak(change: Int) {
        val currentTracker = streakDao.getStreak() ?: StreakTracker()
        val current = currentTracker.currentStreak
        val newStreak = (current + change).coerceAtLeast(0)
        val newBest = if (newStreak > currentTracker.bestStreak) newStreak else currentTracker.bestTrackerBest(currentTracker.bestStreak)
        
        streakDao.insertOrUpdateStreak(
            StreakTracker(
                id = 1,
                currentStreak = newStreak,
                bestStreak = newBest,
                lastCompletedDate = currentTracker.lastCompletedDate
            )
        )
    }

    private fun StreakTracker.bestTrackerBest(oldBest: Int): Int {
        return if (this.currentStreak > oldBest) this.currentStreak else oldBest
    }
}
