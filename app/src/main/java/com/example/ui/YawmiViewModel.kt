package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DailyHabit
import com.example.data.DailyMood
import com.example.data.DailyQuote
import com.example.data.DailySnapshot
import com.example.data.DailyTask
import com.example.data.DailyWorkout
import com.example.data.DateHelper
import com.example.data.HabitLog
import com.example.data.JournalEntry
import com.example.data.StepCounterManager
import com.example.data.TaskPriority
import com.example.data.TimeBlock
import com.example.data.WorkoutCategory
import com.example.data.YawmiDatabase
import com.example.data.YawmiRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class TaskFilter {
    ALL,
    ACTIVE,
    COMPLETED
}

data class HabitWithStatus(
    val habit: DailyHabit,
    val isCompletedOnSelectedDate: Boolean,
    val streak: Int,
    val lastSevenDaysCompleted: List<Pair<String, Boolean>>
)

data class YawmiUiState(
    val selectedDateKey: String = DateHelper.todayKey(),
    val todayKey: String = DateHelper.todayKey(),
    val tasks: List<DailyTask> = emptyList(),
    val taskFilter: TaskFilter = TaskFilter.ALL,
    val habits: List<HabitWithStatus> = emptyList(),
    val workouts: List<DailyWorkout> = emptyList(),
    val snapshot: DailySnapshot = DailySnapshot(dateKey = DateHelper.todayKey()),
    val todayJournal: JournalEntry? = null,
    val allJournalEntries: List<JournalEntry> = emptyList(),
    val dailyQuote: DailyQuote = DateHelper.quoteForDate(DateHelper.todayKey()),
    val darkThemeOverride: Boolean? = null,
    val isStepSensorAvailable: Boolean = false,
    val isStepSensorActive: Boolean = false
) {
    val isViewingToday: Boolean get() = selectedDateKey == todayKey
    val completedTasksCount: Int get() = tasks.count { it.isCompleted }
    val totalTasksCount: Int get() = tasks.size
    val completedHabitsCount: Int get() = habits.count { it.isCompletedOnSelectedDate }
    val totalHabitsCount: Int get() = habits.size
    val completedWorkoutsCount: Int get() = workouts.count { it.isCompleted }
    val totalWorkoutsCount: Int get() = workouts.size

    val caloriesFromSteps: Int
        get() = StepCounterManager.estimateCaloriesFromSteps(snapshot.stepsCount)

    val caloriesFromWorkouts: Int
        get() = workouts.filter { it.isCompleted }.sumOf { it.caloriesBurned }

    val totalCaloriesBurned: Int
        get() = caloriesFromSteps + caloriesFromWorkouts

    val stepsDistanceKm: Double
        get() = StepCounterManager.estimateDistanceKm(snapshot.stepsCount)

    val stepsProgress: Float
        get() = if (snapshot.stepsGoal <= 0) 0f
        else (snapshot.stepsCount.toFloat() / snapshot.stepsGoal.toFloat()).coerceIn(0f, 1f)

    val caloriesProgress: Float
        get() = if (snapshot.caloriesGoal <= 0) 0f
        else (totalCaloriesBurned.toFloat() / snapshot.caloriesGoal.toFloat()).coerceIn(0f, 1f)

    val overallProgress: Float
        get() {
            val total = totalTasksCount + totalHabitsCount + totalWorkoutsCount
            if (total == 0) return 0f
            return (completedTasksCount + completedHabitsCount + completedWorkoutsCount).toFloat() / total.toFloat()
        }

    val filteredTasks: List<DailyTask>
        get() {
            val base = when (taskFilter) {
                TaskFilter.ALL -> tasks
                TaskFilter.ACTIVE -> tasks.filter { !it.isCompleted }
                TaskFilter.COMPLETED -> tasks.filter { it.isCompleted }
            }
            return base.sortedWith(
                compareBy<DailyTask> { it.isCompleted }
                    .thenBy { TaskPriority.fromStorage(it.priority).sortOrder }
                    .thenByDescending { it.createdAt }
            )
        }
}

@OptIn(ExperimentalCoroutinesApi::class)
class YawmiViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: YawmiRepository = YawmiRepository(
        YawmiDatabase.getInstance(application).yawmiDao()
    )

    private val stepCounterManager = StepCounterManager(application)

    private val selectedDateFlow = MutableStateFlow(DateHelper.todayKey())
    private val taskFilterFlow = MutableStateFlow(TaskFilter.ALL)
    private val darkThemeOverrideFlow = MutableStateFlow<Boolean?>(null)
    private val isSensorActiveFlow = MutableStateFlow(false)

    private val tasksForSelectedDate = selectedDateFlow.flatMapLatest { dateKey ->
        repository.observeTasksForDate(dateKey)
    }

    private val workoutsForSelectedDate = selectedDateFlow.flatMapLatest { dateKey ->
        repository.observeWorkoutsForDate(dateKey)
    }

    private val snapshotForSelectedDate = selectedDateFlow.flatMapLatest { dateKey ->
        repository.observeSnapshot(dateKey)
    }

    private val journalForSelectedDate = selectedDateFlow.flatMapLatest { dateKey ->
        repository.observeJournalEntry(dateKey)
    }

    private val habitsWithLogsFlow = combine(
        selectedDateFlow,
        repository.observeAllHabits(),
        repository.observeAllHabitLogs()
    ) { dateKey, habits, logs ->
        buildHabitsWithStatus(dateKey, habits, logs)
    }

    private val coreDataFlow = combine(
        selectedDateFlow,
        tasksForSelectedDate,
        habitsWithLogsFlow,
        workoutsForSelectedDate,
        snapshotForSelectedDate
    ) { dateKey, tasks, habits, workouts, snapshot ->
        CoreBundle(
            dateKey = dateKey,
            tasks = tasks,
            habits = habits,
            workouts = workouts,
            snapshot = snapshot ?: DailySnapshot(dateKey = dateKey)
        )
    }

    private val metaDataFlow = combine(
        journalForSelectedDate,
        repository.observeAllJournalEntries(),
        taskFilterFlow,
        darkThemeOverrideFlow,
        isSensorActiveFlow
    ) { journal, allJournals, filter, darkOverride, sensorActive ->
        MetaBundle(
            journal = journal,
            allJournals = allJournals,
            filter = filter,
            darkOverride = darkOverride,
            sensorActive = sensorActive
        )
    }

    val uiState: StateFlow<YawmiUiState> = combine(
        coreDataFlow,
        metaDataFlow
    ) { core, meta ->
        YawmiUiState(
            selectedDateKey = core.dateKey,
            todayKey = DateHelper.todayKey(),
            tasks = core.tasks,
            taskFilter = meta.filter,
            habits = core.habits,
            workouts = core.workouts,
            snapshot = core.snapshot,
            todayJournal = meta.journal,
            allJournalEntries = meta.allJournals,
            dailyQuote = DateHelper.quoteForDate(core.dateKey),
            darkThemeOverride = meta.darkOverride,
            isStepSensorAvailable = stepCounterManager.isSensorAvailable,
            isStepSensorActive = meta.sensorActive
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = YawmiUiState(isStepSensorAvailable = stepCounterManager.isSensorAvailable)
    )

    private data class CoreBundle(
        val dateKey: String,
        val tasks: List<DailyTask>,
        val habits: List<HabitWithStatus>,
        val workouts: List<DailyWorkout>,
        val snapshot: DailySnapshot
    )

    private data class MetaBundle(
        val journal: JournalEntry?,
        val allJournals: List<JournalEntry>,
        val filter: TaskFilter,
        val darkOverride: Boolean?,
        val sensorActive: Boolean
    )

    private fun buildHabitsWithStatus(
        dateKey: String,
        habits: List<DailyHabit>,
        logs: List<HabitLog>
    ): List<HabitWithStatus> {
        val datesByHabit = logs.groupBy({ it.habitId }, { it.dateKey })
            .mapValues { (_, dates) -> dates.toSet() }
        val lastSeven = DateHelper.lastSevenDaysEnding(dateKey)

        return habits.map { habit ->
            val completedDates = datesByHabit[habit.id].orEmpty()
            HabitWithStatus(
                habit = habit,
                isCompletedOnSelectedDate = dateKey in completedDates,
                streak = DateHelper.calculateStreak(completedDates, dateKey),
                lastSevenDaysCompleted = lastSeven.map { d -> d to (d in completedDates) }
            )
        }
    }

    fun startStepSensor() {
        if (!stepCounterManager.isSensorAvailable) return
        stepCounterManager.startListening { dateKey, deltaSteps ->
            if (deltaSteps > 0) {
                viewModelScope.launch {
                    repository.addStepsDelta(dateKey, deltaSteps)
                }
            }
        }
        isSensorActiveFlow.value = true
    }

    fun stopStepSensor() {
        stepCounterManager.stopListening()
        isSensorActiveFlow.value = false
    }

    override fun onCleared() {
        super.onCleared()
        stepCounterManager.stopListening()
    }

    fun shiftSelectedDay(deltaDays: Int) {
        selectedDateFlow.value = DateHelper.shiftDateKey(selectedDateFlow.value, deltaDays)
    }

    fun jumpToToday() {
        selectedDateFlow.value = DateHelper.todayKey()
    }

    fun setTaskFilter(filter: TaskFilter) {
        taskFilterFlow.value = filter
    }

    fun toggleDarkTheme(currentlyDark: Boolean) {
        darkThemeOverrideFlow.value = !currentlyDark
    }

    // --- Tasks ---
    fun addTask(title: String, note: String, timeBlock: TimeBlock, priority: TaskPriority) {
        val dateKey = selectedDateFlow.value
        viewModelScope.launch {
            repository.addTask(dateKey, title, note, timeBlock, priority)
        }
    }

    fun updateTask(
        existing: DailyTask,
        title: String,
        note: String,
        timeBlock: TimeBlock,
        priority: TaskPriority
    ) {
        viewModelScope.launch {
            repository.updateTask(existing, title, note, timeBlock, priority)
        }
    }

    fun toggleTask(task: DailyTask) {
        viewModelScope.launch {
            repository.toggleTask(task)
        }
    }

    fun deleteTask(task: DailyTask) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    fun clearCompletedTasks() {
        val dateKey = selectedDateFlow.value
        viewModelScope.launch {
            repository.clearCompletedTasks(dateKey)
        }
    }

    // --- Steps, Calories & Goals ---
    fun setStepsCount(steps: Int) {
        val dateKey = selectedDateFlow.value
        viewModelScope.launch {
            repository.setStepsCount(dateKey, steps)
        }
    }

    fun addStepsDelta(delta: Int) {
        val dateKey = selectedDateFlow.value
        viewModelScope.launch {
            repository.addStepsDelta(dateKey, delta)
        }
    }

    fun updateDailyGoals(stepsGoal: Int, caloriesGoal: Int) {
        val dateKey = selectedDateFlow.value
        viewModelScope.launch {
            repository.updateDailyGoals(dateKey, stepsGoal, caloriesGoal)
        }
    }

    fun setCaloriesIntake(intake: Int) {
        val dateKey = selectedDateFlow.value
        viewModelScope.launch {
            repository.setCaloriesIntake(dateKey, intake)
        }
    }

    fun addCaloriesIntakeDelta(delta: Int) {
        val dateKey = selectedDateFlow.value
        viewModelScope.launch {
            repository.addCaloriesIntakeDelta(dateKey, delta)
        }
    }

    // --- Workouts ---
    fun addWorkout(
        title: String,
        category: WorkoutCategory,
        durationMinutes: Int,
        caloriesBurned: Int,
        setsLabel: String,
        isCompleted: Boolean = false
    ) {
        val dateKey = selectedDateFlow.value
        viewModelScope.launch {
            repository.addWorkout(
                dateKey = dateKey,
                title = title,
                category = category,
                durationMinutes = durationMinutes,
                caloriesBurned = caloriesBurned,
                setsLabel = setsLabel,
                isCompleted = isCompleted
            )
        }
    }

    fun updateWorkout(
        existing: DailyWorkout,
        title: String,
        category: WorkoutCategory,
        durationMinutes: Int,
        caloriesBurned: Int,
        setsLabel: String
    ) {
        viewModelScope.launch {
            repository.updateWorkout(existing, title, category, durationMinutes, caloriesBurned, setsLabel)
        }
    }

    fun toggleWorkout(workout: DailyWorkout) {
        viewModelScope.launch {
            repository.toggleWorkout(workout)
        }
    }

    fun deleteWorkout(workout: DailyWorkout) {
        viewModelScope.launch {
            repository.deleteWorkout(workout)
        }
    }

    // --- Habits ---
    fun addHabit(name: String, iconKey: String, targetLabel: String) {
        viewModelScope.launch {
            repository.addHabit(name, iconKey, targetLabel)
        }
    }

    fun deleteHabit(habit: DailyHabit) {
        viewModelScope.launch {
            repository.deleteHabit(habit)
        }
    }

    fun toggleHabitForDate(habitId: Long, dateKey: String, isCurrentlyCompleted: Boolean) {
        viewModelScope.launch {
            repository.toggleHabitLog(habitId, dateKey, isCurrentlyCompleted)
        }
    }

    // --- Mood & Intention & Water ---
    fun setMood(mood: DailyMood) {
        val dateKey = selectedDateFlow.value
        viewModelScope.launch {
            repository.setMood(dateKey, mood)
        }
    }

    fun saveIntention(intention: String) {
        val dateKey = selectedDateFlow.value
        viewModelScope.launch {
            repository.saveIntention(dateKey, intention)
        }
    }

    fun changeWater(delta: Int) {
        val dateKey = selectedDateFlow.value
        viewModelScope.launch {
            repository.updateWaterCups(dateKey, delta)
        }
    }

    // --- Journal ---
    fun saveJournalEntry(
        dateKey: String,
        headline: String,
        content: String,
        gratitude1: String,
        gratitude2: String,
        gratitude3: String,
        mood: DailyMood?
    ) {
        val entry = JournalEntry(
            dateKey = dateKey,
            headline = headline.trim(),
            content = content.trim(),
            gratitude1 = gratitude1.trim(),
            gratitude2 = gratitude2.trim(),
            gratitude3 = gratitude3.trim(),
            mood = mood?.storageValue
        )
        viewModelScope.launch {
            repository.saveJournalEntry(entry)
        }
    }

    fun deleteJournalEntry(dateKey: String) {
        viewModelScope.launch {
            repository.deleteJournalEntry(dateKey)
        }
    }
}
