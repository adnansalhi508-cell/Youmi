package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TimeBlock(val storageValue: String) {
    MORNING("MORNING"),
    AFTERNOON("AFTERNOON"),
    EVENING("EVENING"),
    ANYTIME("ANYTIME");

    companion object {
        fun fromStorage(value: String): TimeBlock =
            entries.firstOrNull { it.storageValue == value } ?: ANYTIME
    }
}

enum class TaskPriority(val storageValue: String, val sortOrder: Int) {
    HIGH("HIGH", 0),
    MEDIUM("MEDIUM", 1),
    LOW("LOW", 2);

    companion object {
        fun fromStorage(value: String): TaskPriority =
            entries.firstOrNull { it.storageValue == value } ?: MEDIUM
    }
}

enum class DailyMood(val storageValue: String) {
    HAPPY("HAPPY"),
    CALM("CALM"),
    ENERGETIC("ENERGETIC"),
    REFLECTIVE("REFLECTIVE"),
    TIRED("TIRED");

    companion object {
        fun fromStorage(value: String?): DailyMood? =
            if (value.isNullOrBlank()) null else entries.firstOrNull { it.storageValue == value }
    }
}

@Entity(tableName = "tasks")
data class DailyTask(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val dateKey: String,
    val title: String,
    val note: String = "",
    val timeBlock: String = TimeBlock.ANYTIME.storageValue,
    val priority: String = TaskPriority.MEDIUM.storageValue,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "habits")
data class DailyHabit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val iconKey: String = "sparkle",
    val targetLabel: String = "أي وقت",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "habit_logs",
    primaryKeys = ["habitId", "dateKey"]
)
data class HabitLog(
    val habitId: Long,
    val dateKey: String,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_snapshots")
data class DailySnapshot(
    @PrimaryKey val dateKey: String,
    val mood: String? = null,
    val intention: String = "",
    val waterCups: Int = 0,
    val waterGoal: Int = 8,
    val stepsCount: Int = 0,
    val stepsGoal: Int = 8000,
    val caloriesGoal: Int = 500,
    val caloriesIntake: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

enum class WorkoutCategory(val storageValue: String, val kcalPerMinute: Double) {
    WALK("WALK", 4.5),
    RUN("RUN", 10.0),
    STRENGTH("STRENGTH", 7.5),
    STRETCH("STRETCH", 3.5),
    CYCLING("CYCLING", 8.0),
    OTHER("OTHER", 5.5);

    companion object {
        fun fromStorage(value: String): WorkoutCategory =
            entries.firstOrNull { it.storageValue == value } ?: OTHER
    }
}

@Entity(tableName = "workouts")
data class DailyWorkout(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val dateKey: String,
    val title: String,
    val category: String = WorkoutCategory.WALK.storageValue,
    val durationMinutes: Int = 20,
    val caloriesBurned: Int = 100,
    val setsLabel: String = "",
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "journal_entries")
data class JournalEntry(
    @PrimaryKey val dateKey: String,
    val headline: String = "",
    val content: String = "",
    val gratitude1: String = "",
    val gratitude2: String = "",
    val gratitude3: String = "",
    val mood: String? = null,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quick_notes")
data class QuickNote(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String = "",
    val content: String,
    val colorKey: String = "sand",
    val isPinned: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)
