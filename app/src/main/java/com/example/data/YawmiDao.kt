package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface YawmiDao {

    // --- Tasks ---
    @Query("SELECT * FROM tasks WHERE dateKey = :dateKey ORDER BY isCompleted ASC, createdAt DESC")
    fun observeTasksForDate(dateKey: String): Flow<List<DailyTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: DailyTask): Long

    @Update
    suspend fun updateTask(task: DailyTask)

    @Delete
    suspend fun deleteTask(task: DailyTask)

    @Query("UPDATE tasks SET isCompleted = :completed WHERE id = :id")
    suspend fun setTaskCompleted(id: Long, completed: Boolean)

    @Query("DELETE FROM tasks WHERE dateKey = :dateKey AND isCompleted = 1")
    suspend fun deleteCompletedTasksForDate(dateKey: String)

    // --- Habits ---
    @Query("SELECT * FROM habits ORDER BY createdAt ASC")
    fun observeAllHabits(): Flow<List<DailyHabit>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: DailyHabit): Long

    @Update
    suspend fun updateHabit(habit: DailyHabit)

    @Delete
    suspend fun deleteHabit(habit: DailyHabit)

    @Query("SELECT * FROM habit_logs")
    fun observeAllHabitLogs(): Flow<List<HabitLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabitLog(log: HabitLog)

    @Query("DELETE FROM habit_logs WHERE habitId = :habitId AND dateKey = :dateKey")
    suspend fun deleteHabitLog(habitId: Long, dateKey: String)

    @Query("DELETE FROM habit_logs WHERE habitId = :habitId")
    suspend fun deleteLogsForHabit(habitId: Long)

    // --- Daily Snapshot (Mood, Intention, Water) ---
    @Query("SELECT * FROM daily_snapshots WHERE dateKey = :dateKey LIMIT 1")
    fun observeSnapshot(dateKey: String): Flow<DailySnapshot?>

    @Query("SELECT * FROM daily_snapshots WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getSnapshotOnce(dateKey: String): DailySnapshot?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSnapshot(snapshot: DailySnapshot)

    // --- Workouts ---
    @Query("SELECT * FROM workouts WHERE dateKey = :dateKey ORDER BY isCompleted ASC, createdAt DESC")
    fun observeWorkoutsForDate(dateKey: String): Flow<List<DailyWorkout>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkout(workout: DailyWorkout): Long

    @Update
    suspend fun updateWorkout(workout: DailyWorkout)

    @Delete
    suspend fun deleteWorkout(workout: DailyWorkout)

    @Query("UPDATE workouts SET isCompleted = :completed WHERE id = :id")
    suspend fun setWorkoutCompleted(id: Long, completed: Boolean)

    // --- Journal Entries ---
    @Query("SELECT * FROM journal_entries ORDER BY dateKey DESC")
    fun observeAllJournalEntries(): Flow<List<JournalEntry>>

    @Query("SELECT * FROM journal_entries WHERE dateKey = :dateKey LIMIT 1")
    fun observeJournalEntry(dateKey: String): Flow<JournalEntry?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertJournalEntry(entry: JournalEntry)

    @Query("DELETE FROM journal_entries WHERE dateKey = :dateKey")
    suspend fun deleteJournalEntry(dateKey: String)
}
