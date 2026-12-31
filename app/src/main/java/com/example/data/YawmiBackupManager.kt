package com.example.data

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

data class YawmiBackupPayload(
    val version: Int = YawmiBackupManager.BACKUP_VERSION,
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val languageCode: String? = null,
    val adsEnabled: Boolean? = null,
    val motivationalMessagesEnabled: Boolean? = null,
    val autoStepSensorEnabled: Boolean? = null,
    val defaultStepsGoal: Int? = null,
    val stepLengthCm: Int? = null,
    val userAge: Int? = null,
    val activityLevel: String? = null,
    val remindersJson: String? = null,
    val tasks: List<DailyTask> = emptyList(),
    val habits: List<DailyHabit> = emptyList(),
    val habitLogs: List<HabitLog> = emptyList(),
    val snapshots: List<DailySnapshot> = emptyList(),
    val workouts: List<DailyWorkout> = emptyList(),
    val journalEntries: List<JournalEntry> = emptyList(),
    val quickNotes: List<QuickNote> = emptyList()
) {
    val totalRecords: Int
        get() = tasks.size + habits.size + habitLogs.size + snapshots.size +
            workouts.size + journalEntries.size + quickNotes.size
}

/**
 * Pure JVM-safe JSON backup, restore, and human-readable export builder using Moshi.
 * Used with Android's zero-permission Storage Access Framework (CreateDocument / OpenDocument).
 */
object YawmiBackupManager {
    const val BACKUP_VERSION = 1

    private val moshi: Moshi by lazy {
        Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    }

    private val payloadAdapter by lazy {
        moshi.adapter(YawmiBackupPayload::class.java).indent("  ")
    }

    fun encodeBackupJson(payload: YawmiBackupPayload): String =
        payloadAdapter.toJson(payload)

    fun decodeBackupJson(rawJson: String): YawmiBackupPayload? {
        if (rawJson.isBlank()) return null
        return runCatching {
            val parsed = payloadAdapter.fromJson(rawJson) ?: return null
            if (parsed.version <= 0) return null
            parsed
        }.getOrNull()
    }

    fun buildHumanReadableExport(payload: YawmiBackupPayload, appLabel: String = "Yawmi"): String = buildString {
        appendLine("=== $appLabel Data Export ===")
        appendLine("Tasks: ${payload.tasks.size}")
        appendLine("Habits: ${payload.habits.size} (Logs: ${payload.habitLogs.size})")
        appendLine("Workouts: ${payload.workouts.size}")
        appendLine("Daily Snapshots: ${payload.snapshots.size}")
        appendLine("Journal Entries: ${payload.journalEntries.size}")
        appendLine("Quick Notes: ${payload.quickNotes.size}")
        appendLine()

        if (payload.tasks.isNotEmpty()) {
            appendLine("--- Tasks ---")
            payload.tasks.sortedByDescending { it.dateKey }.forEach { task ->
                val mark = if (task.isCompleted) "[x]" else "[ ]"
                appendLine("$mark ${task.dateKey} | ${task.title}")
            }
            appendLine()
        }

        if (payload.habits.isNotEmpty()) {
            appendLine("--- Habits ---")
            payload.habits.forEach { habit ->
                appendLine("- ${habit.name} (${habit.targetLabel})")
            }
            appendLine()
        }

        if (payload.workouts.isNotEmpty()) {
            appendLine("--- Workouts ---")
            payload.workouts.sortedByDescending { it.dateKey }.forEach { w ->
                val mark = if (w.isCompleted) "[x]" else "[ ]"
                appendLine("$mark ${w.dateKey} | ${w.title} | ${w.durationMinutes} min | ${w.caloriesBurned} kcal")
            }
            appendLine()
        }

        if (payload.quickNotes.isNotEmpty()) {
            appendLine("--- Quick Notes ---")
            payload.quickNotes.forEach { note ->
                appendLine("- ${note.title.ifBlank { "(note)" }}: ${note.content}")
            }
            appendLine()
        }

        if (payload.journalEntries.isNotEmpty()) {
            appendLine("--- Journal ---")
            payload.journalEntries.sortedByDescending { it.dateKey }.forEach { entry ->
                appendLine("${entry.dateKey} | ${entry.headline}: ${entry.content}")
            }
        }
    }
}
