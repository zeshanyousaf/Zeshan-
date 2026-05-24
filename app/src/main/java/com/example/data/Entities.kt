package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "glow_up_progress")
data class GlowUpProgress(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dateLabel: String,         // e.g., "Day 1", "Day 15"
    val overallScore: Int,         // e.g., 72
    val skinClarityScore: Int,      // e.g., 75
    val symmetryScore: Int,         // e.g., 68
    val postureScore: Int,          // e.g., 70
    val groomingScore: Int,         // e.g., 74
    val confidenceScore: Int,       // e.g., 73
    val analysisText: String,       // Detailed AI breakdown
    val recommendations: String,    // Bullet suggestions
    val hairIdea: String = "",      // Recommended style
    val skincareRoutine: String = "",// Skincare routine
    val outfitColor: String = "",   // Best color matching season
    val presetType: String,         // Which preset we used for this selfie
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_habits")
data class DailyHabitState(
    @PrimaryKey val dateKey: String, // format "YYYY-MM-DD"
    val waterCompleted: Boolean = false,
    val sleepCompleted: Boolean = false,
    val gymCompleted: Boolean = false,
    val skincareCompleted: Boolean = false,
    val readingCompleted: Boolean = false,
    val meditationCompleted: Boolean = false
)

@Entity(tableName = "streak_tracker")
data class StreakTracker(
    @PrimaryKey val id: Int = 1,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val lastCompletedDate: String = "" // "YYYY-MM-DD"
)
