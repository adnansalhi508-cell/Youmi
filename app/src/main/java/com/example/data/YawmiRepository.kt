package com.example.data

import kotlinx.coroutines.flow.Flow

class YawmiRepository(private val dao: YawmiDao) {

    fun observeTasksForDate(dateKey: String): Flow<List<DailyTask>> =
        dao.observeTasksForDate(dateKey)

    fun observeAllHabits(): Flow<List<DailyHabit>> =
        dao.observeAllHabits()

    fun observeAllHabitLogs(): Flow<List<HabitLog>> =
        dao.observeAllHabitLogs()

    fun observeSnapshot(dateKey: String): Flow<DailySnapshot?> =
        dao.observeSnapshot(dateKey)

    fun observeAllJournalEntries(): Flow<List<JournalEntry>> =
        dao.observeAllJournalEntries()

    fun observeJournalEntry(dateKey: String): Flow<JournalEntry?> =
        dao.observeJournalEntry(dateKey)

    suspend fun addTask(
        dateKey: String,
        title: String,
        note: String,
        timeBlock: TimeBlock,
        priority: TaskPriority
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        dao.insertTask(
            DailyTask(
                dateKey = dateKey,
                title = cleanTitle,
                note = note.trim(),
                timeBlock = timeBlock.storageValue,
                priority = priority.storageValue
            )
        )
    }

    suspend fun updateTask(
        existing: DailyTask,
        title: String,
        note: String,
        timeBlock: TimeBlock,
        priority: TaskPriority
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        dao.updateTask(
            existing.copy(
                title = cleanTitle,
                note = note.trim(),
                timeBlock = timeBlock.storageValue,
                priority = priority.storageValue
            )
        )
    }

    suspend fun toggleTask(task: DailyTask) {
        dao.setTaskCompleted(task.id, !task.isCompleted)
    }

    suspend fun deleteTask(task: DailyTask) {
        dao.deleteTask(task)
    }

    suspend fun clearCompletedTasks(dateKey: String) {
        dao.deleteCompletedTasksForDate(dateKey)
    }

    suspend fun addHabit(name: String, iconKey: String, targetLabel: String) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        dao.insertHabit(
            DailyHabit(
                name = cleanName,
                iconKey = iconKey,
                targetLabel = targetLabel.trim().ifEmpty { "أي وقت" }
            )
        )
    }

    suspend fun deleteHabit(habit: DailyHabit) {
        dao.deleteLogsForHabit(habit.id)
        dao.deleteHabit(habit)
    }

    suspend fun toggleHabitLog(habitId: Long, dateKey: String, isCurrentlyCompleted: Boolean) {
        if (isCurrentlyCompleted) {
            dao.deleteHabitLog(habitId, dateKey)
        } else {
            dao.insertHabitLog(HabitLog(habitId = habitId, dateKey = dateKey))
        }
    }

    suspend fun setMood(dateKey: String, mood: DailyMood) {
        val current = dao.getSnapshotOnce(dateKey) ?: DailySnapshot(dateKey = dateKey)
        val nextMood = if (current.mood == mood.storageValue) null else mood.storageValue
        dao.upsertSnapshot(current.copy(mood = nextMood, updatedAt = System.currentTimeMillis()))
    }

    suspend fun saveIntention(dateKey: String, intention: String) {
        val current = dao.getSnapshotOnce(dateKey) ?: DailySnapshot(dateKey = dateKey)
        dao.upsertSnapshot(current.copy(intention = intention.trim(), updatedAt = System.currentTimeMillis()))
    }

    suspend fun updateWaterCups(dateKey: String, delta: Int) {
        val current = dao.getSnapshotOnce(dateKey) ?: DailySnapshot(dateKey = dateKey)
        val updated = (current.waterCups + delta).coerceIn(0, 16)
        dao.upsertSnapshot(current.copy(waterCups = updated, updatedAt = System.currentTimeMillis()))
    }

    suspend fun setStepsCount(dateKey: String, steps: Int) {
        val current = dao.getSnapshotOnce(dateKey) ?: DailySnapshot(dateKey = dateKey)
        val clamped = steps.coerceIn(0, 200_000)
        dao.upsertSnapshot(current.copy(stepsCount = clamped, updatedAt = System.currentTimeMillis()))
    }

    suspend fun addStepsDelta(dateKey: String, delta: Int) {
        val current = dao.getSnapshotOnce(dateKey) ?: DailySnapshot(dateKey = dateKey)
        val clamped = (current.stepsCount + delta).coerceIn(0, 200_000)
        dao.upsertSnapshot(current.copy(stepsCount = clamped, updatedAt = System.currentTimeMillis()))
    }

    suspend fun updateDailyGoals(dateKey: String, stepsGoal: Int, caloriesGoal: Int) {
        val current = dao.getSnapshotOnce(dateKey) ?: DailySnapshot(dateKey = dateKey)
        dao.upsertSnapshot(
            current.copy(
                stepsGoal = stepsGoal.coerceIn(500, 100_000),
                caloriesGoal = caloriesGoal.coerceIn(50, 10_000),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun setCaloriesIntake(dateKey: String, intake: Int) {
        val current = dao.getSnapshotOnce(dateKey) ?: DailySnapshot(dateKey = dateKey)
        dao.upsertSnapshot(
            current.copy(
                caloriesIntake = intake.coerceIn(0, 20_000),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun addCaloriesIntakeDelta(dateKey: String, delta: Int) {
        val current = dao.getSnapshotOnce(dateKey) ?: DailySnapshot(dateKey = dateKey)
        dao.upsertSnapshot(
            current.copy(
                caloriesIntake = (current.caloriesIntake + delta).coerceIn(0, 20_000),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    fun observeWorkoutsForDate(dateKey: String): Flow<List<DailyWorkout>> =
        dao.observeWorkoutsForDate(dateKey)

    suspend fun addWorkout(
        dateKey: String,
        title: String,
        category: WorkoutCategory,
        durationMinutes: Int,
        caloriesBurned: Int,
        setsLabel: String,
        isCompleted: Boolean = false
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        dao.insertWorkout(
            DailyWorkout(
                dateKey = dateKey,
                title = cleanTitle,
                category = category.storageValue,
                durationMinutes = durationMinutes.coerceIn(1, 600),
                caloriesBurned = caloriesBurned.coerceIn(0, 10_000),
                setsLabel = setsLabel.trim(),
                isCompleted = isCompleted
            )
        )
    }

    suspend fun updateWorkout(
        existing: DailyWorkout,
        title: String,
        category: WorkoutCategory,
        durationMinutes: Int,
        caloriesBurned: Int,
        setsLabel: String
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        dao.updateWorkout(
            existing.copy(
                title = cleanTitle,
                category = category.storageValue,
                durationMinutes = durationMinutes.coerceIn(1, 600),
                caloriesBurned = caloriesBurned.coerceIn(0, 10_000),
                setsLabel = setsLabel.trim()
            )
        )
    }

    suspend fun toggleWorkout(workout: DailyWorkout) {
        dao.setWorkoutCompleted(workout.id, !workout.isCompleted)
    }

    suspend fun deleteWorkout(workout: DailyWorkout) {
        dao.deleteWorkout(workout)
    }

    suspend fun saveJournalEntry(entry: JournalEntry) {
        dao.upsertJournalEntry(entry.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteJournalEntry(dateKey: String) {
        dao.deleteJournalEntry(dateKey)
    }
}
