package com.example.ui

import android.app.Activity
import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiChatMessage
import com.example.ai.PlaceholderYawmiAiRepository
import com.example.ai.YawmiAiRepository
import com.example.billing.BillingManager
import com.example.billing.BillingUiState
import com.example.data.ActivityLevel
import com.example.data.AppLanguage
import com.example.data.AppPreferences
import com.example.data.DailyHabit
import com.example.data.DailyMood
import com.example.data.DailyQuote
import com.example.data.DailySnapshot
import com.example.data.DailyTask
import com.example.data.DailyWorkout
import com.example.data.DateHelper
import com.example.data.HabitLog
import com.example.data.JournalEntry
import com.example.data.QuickNote
import com.example.data.ReminderConfig
import com.example.data.StepCounterManager
import com.example.data.TaskPriority
import com.example.data.TimeBlock
import com.example.data.UserPreferences
import com.example.data.WeeklySummary
import com.example.data.WorkoutCategory
import com.example.data.YawmiBackupManager
import com.example.data.YawmiDatabase
import com.example.data.YawmiRepository
import com.example.notifications.ReminderScheduler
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
    val quickNotes: List<QuickNote> = emptyList(),
    val weeklySummary: WeeklySummary = WeeklySummary.compute(
        endDateKey = DateHelper.todayKey(),
        tasks = emptyList(),
        habitLogs = emptyList(),
        workouts = emptyList(),
        snapshots = emptyList(),
        journalEntries = emptyList(),
        bestStreak = 0
    ),
    val snapshot: DailySnapshot = DailySnapshot(dateKey = DateHelper.todayKey()),
    val todayJournal: JournalEntry? = null,
    val allJournalEntries: List<JournalEntry> = emptyList(),
    val dailyQuote: DailyQuote = DateHelper.quoteForDate(DateHelper.todayKey()),
    val prefs: UserPreferences = UserPreferences(),
    val billingState: BillingUiState = BillingUiState(),
    val aiMessages: List<AiChatMessage> = emptyList(),
    val isAiLoading: Boolean = false,
    val isAiLiveConnected: Boolean = false,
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
        get() = StepCounterManager.estimateDistanceKm(snapshot.stepsCount, prefs.stepLengthCm)

    val activeWalkingMinutes: Int
        get() = StepCounterManager.estimateActiveMinutes(snapshot.stepsCount)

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

    private val appPreferences = AppPreferences(application)
    private val repository: YawmiRepository = YawmiRepository(
        YawmiDatabase.getInstance(application).yawmiDao()
    )
    private val stepCounterManager = StepCounterManager(application)
    private val aiRepository: YawmiAiRepository = PlaceholderYawmiAiRepository()
    private val billingManager = BillingManager(application) { active ->
        appPreferences.setSubscribed(active)
    }

    init {
        billingManager.startConnection()
    }

    private val selectedDateFlow = MutableStateFlow(DateHelper.todayKey())
    private val taskFilterFlow = MutableStateFlow(TaskFilter.ALL)
    private val isSensorActiveFlow = MutableStateFlow(false)
    private val aiMessagesFlow = MutableStateFlow<List<AiChatMessage>>(emptyList())
    private val isAiLoadingFlow = MutableStateFlow(false)
    private var nextAiMessageId = 1L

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

    private val weekRangeFlow = selectedDateFlow.flatMapLatest { endKey ->
        val startKey = DateHelper.shiftDateKey(endKey, -6)
        combine(
            repository.observeTasksInRange(startKey, endKey),
            repository.observeWorkoutsInRange(startKey, endKey),
            repository.observeSnapshotsInRange(startKey, endKey),
            repository.observeAllHabitLogs(),
            repository.observeAllJournalEntries()
        ) { tasks, workouts, snaps, habitLogs, journals ->
            WeekBundle(endKey, tasks, workouts, snaps, habitLogs, journals)
        }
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

    private val extraDataFlow = combine(
        repository.observeAllQuickNotes(),
        weekRangeFlow,
        appPreferences.state,
        billingManager.uiState,
        combine(aiMessagesFlow, isAiLoadingFlow) { msgs, loading -> msgs to loading }
    ) { notes, week, prefs, billing, aiPair ->
        ExtraBundle(notes, week, prefs, billing, aiPair.first, aiPair.second)
    }

    private val metaDataFlow = combine(
        journalForSelectedDate,
        repository.observeAllJournalEntries(),
        taskFilterFlow,
        isSensorActiveFlow
    ) { journal, allJournals, filter, sensorActive ->
        MetaBundle(
            journal = journal,
            allJournals = allJournals,
            filter = filter,
            sensorActive = sensorActive
        )
    }

    val uiState: StateFlow<YawmiUiState> = combine(
        coreDataFlow,
        metaDataFlow,
        extraDataFlow
    ) { core, meta, extra ->
        val bestStreak = core.habits.maxOfOrNull { it.streak } ?: 0
        val summary = WeeklySummary.compute(
            endDateKey = extra.week.endKey,
            tasks = extra.week.tasks,
            habitLogs = extra.week.habitLogs,
            workouts = extra.week.workouts,
            snapshots = extra.week.snapshots,
            journalEntries = extra.week.journals,
            bestStreak = bestStreak
        )
        val mergedPrefs = extra.prefs.copy(
            isSubscribed = extra.prefs.isSubscribed || extra.billing.isSubscribed
        )
        YawmiUiState(
            selectedDateKey = core.dateKey,
            todayKey = DateHelper.todayKey(),
            tasks = core.tasks,
            taskFilter = meta.filter,
            habits = core.habits,
            workouts = core.workouts,
            quickNotes = extra.notes,
            weeklySummary = summary,
            snapshot = core.snapshot,
            todayJournal = meta.journal,
            allJournalEntries = meta.allJournals,
            dailyQuote = DateHelper.quoteForDate(core.dateKey, mergedPrefs.language.code),
            prefs = mergedPrefs,
            billingState = extra.billing,
            aiMessages = extra.aiMessages,
            isAiLoading = extra.isAiLoading,
            isAiLiveConnected = aiRepository.isLiveModelConnected,
            darkThemeOverride = mergedPrefs.darkThemeOverride,
            isStepSensorAvailable = stepCounterManager.isSensorAvailable,
            isStepSensorActive = meta.sensorActive
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = YawmiUiState(
            prefs = appPreferences.state.value,
            darkThemeOverride = appPreferences.state.value.darkThemeOverride,
            dailyQuote = DateHelper.quoteForDate(DateHelper.todayKey(), appPreferences.state.value.language.code),
            isStepSensorAvailable = stepCounterManager.isSensorAvailable,
            isAiLiveConnected = aiRepository.isLiveModelConnected
        )
    )

    private data class CoreBundle(
        val dateKey: String,
        val tasks: List<DailyTask>,
        val habits: List<HabitWithStatus>,
        val workouts: List<DailyWorkout>,
        val snapshot: DailySnapshot
    )

    private data class WeekBundle(
        val endKey: String,
        val tasks: List<DailyTask>,
        val workouts: List<DailyWorkout>,
        val snapshots: List<DailySnapshot>,
        val habitLogs: List<HabitLog>,
        val journals: List<JournalEntry>
    )

    private data class ExtraBundle(
        val notes: List<QuickNote>,
        val week: WeekBundle,
        val prefs: UserPreferences,
        val billing: BillingUiState,
        val aiMessages: List<AiChatMessage>,
        val isAiLoading: Boolean
    )

    private data class MetaBundle(
        val journal: JournalEntry?,
        val allJournals: List<JournalEntry>,
        val filter: TaskFilter,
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

    // --- Preferences, Language, Ads, Reminders & Billing ---
    fun setLanguage(language: AppLanguage) {
        appPreferences.setLanguage(language)
    }

    fun setAdsEnabled(enabled: Boolean) {
        appPreferences.setAdsEnabled(enabled)
    }

    fun setReminderEnabled(enabled: Boolean) {
        appPreferences.setReminderEnabled(enabled)
        val p = appPreferences.state.value
        if (enabled) {
            ReminderScheduler.scheduleDailyReminder(getApplication(), p.reminderHour, p.reminderMinute)
        } else {
            ReminderScheduler.cancelDailyReminder(getApplication())
        }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        appPreferences.setReminderTime(hour, minute)
        val tasksCfg = appPreferences.state.value.reminderFor(com.example.data.ReminderType.TASKS)
        if (tasksCfg.enabled) {
            ReminderScheduler.scheduleReminder(getApplication(), tasksCfg)
        }
    }

    fun saveReminder(config: ReminderConfig) {
        appPreferences.saveReminder(config)
        ReminderScheduler.scheduleReminder(getApplication(), config)
    }

    fun sendTestNotification(config: ReminderConfig) {
        ReminderScheduler.showReminderNotification(getApplication(), type = config.type, isTest = true)
    }

    fun setMotivationalMessagesEnabled(enabled: Boolean) {
        appPreferences.setMotivationalMessagesEnabled(enabled)
    }

    fun setAutoStepSensorEnabled(enabled: Boolean) {
        appPreferences.setAutoStepSensorEnabled(enabled)
        if (!enabled) {
            stepCounterManager.stopListening()
            isSensorActiveFlow.value = false
        }
    }

    fun setStepCounterConfig(defaultStepsGoal: Int, stepLengthCm: Int) {
        appPreferences.setStepCounterConfig(defaultStepsGoal, stepLengthCm)
        val dateKey = selectedDateFlow.value
        val currentCaloriesGoal = uiState.value.snapshot.caloriesGoal
        viewModelScope.launch {
            repository.updateDailyGoals(dateKey, defaultStepsGoal, currentCaloriesGoal)
        }
    }

    fun setUserFitnessProfile(age: Int, level: ActivityLevel) {
        appPreferences.setUserFitnessProfile(age, level)
    }

    suspend fun buildBackupJson(): String {
        val payload = repository.exportBackupData(
            prefs = appPreferences.state.value,
            remindersJson = appPreferences.exportRemindersJson()
        )
        return YawmiBackupManager.encodeBackupJson(payload)
    }

    suspend fun buildReadableExport(): String {
        val payload = repository.exportBackupData(
            prefs = appPreferences.state.value,
            remindersJson = appPreferences.exportRemindersJson()
        )
        return YawmiBackupManager.buildHumanReadableExport(payload, appLabel = "Yawmi")
    }

    suspend fun restoreBackupJson(rawJson: String): Int? {
        val payload = YawmiBackupManager.decodeBackupJson(rawJson) ?: return null
        repository.restoreBackupData(payload)
        appPreferences.applyRestoredPreferences(
            languageCode = payload.languageCode,
            adsEnabled = payload.adsEnabled,
            motivationalEnabled = payload.motivationalMessagesEnabled,
            autoStepSensorEnabled = payload.autoStepSensorEnabled,
            defaultStepsGoal = payload.defaultStepsGoal,
            stepLengthCm = payload.stepLengthCm,
            userAge = payload.userAge,
            activityLevel = payload.activityLevel,
            remindersJson = payload.remindersJson
        )
        ReminderScheduler.rescheduleAll(getApplication(), appPreferences.state.value.reminders)
        return payload.totalRecords
    }

    fun deleteAllData() {
        viewModelScope.launch {
            repository.deleteAllData()
            ReminderScheduler.cancelAll(getApplication())
            appPreferences.resetNonBillingPreferences()
            aiMessagesFlow.value = emptyList()
        }
    }

    fun setDarkThemeOverride(isDark: Boolean?) {
        appPreferences.setDarkThemeOverride(isDark)
    }

    fun toggleDarkTheme(currentlyDark: Boolean) {
        appPreferences.setDarkThemeOverride(!currentlyDark)
    }

    fun launchSubscriptionFlow(activity: Activity?): Boolean {
        if (activity == null) return false
        return billingManager.launchSubscriptionFlow(activity)
    }

    fun restorePurchases() {
        billingManager.queryActivePurchases()
    }

    fun openManageSubscriptions(context: Context) {
        billingManager.openManageSubscriptions(context)
    }

    // --- Yawmi AI ---
    fun askYawmiAi(question: String) {
        val clean = question.trim()
        if (clean.isEmpty() || isAiLoadingFlow.value) return
        val userMsg = AiChatMessage(id = nextAiMessageId++, isUser = true, text = clean)
        aiMessagesFlow.value = aiMessagesFlow.value + userMsg
        isAiLoadingFlow.value = true

        val state = uiState.value
        val contextSummary = "${state.completedTasksCount}/${state.totalTasksCount} tasks, ${state.completedHabitsCount}/${state.totalHabitsCount} habits, ${state.snapshot.stepsCount} steps"

        viewModelScope.launch {
            try {
                val reply = aiRepository.ask(clean, state.prefs.language.code, contextSummary)
                val aiMsg = AiChatMessage(
                    id = nextAiMessageId++,
                    isUser = false,
                    text = reply.text,
                    isPlaceholder = reply.isPlaceholder
                )
                aiMessagesFlow.value = aiMessagesFlow.value + aiMsg
            } finally {
                isAiLoadingFlow.value = false
            }
        }
    }

    // --- Step Sensor ---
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

    override fun onCleared() {
        super.onCleared()
        stepCounterManager.stopListening()
        billingManager.endConnection()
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

    // --- Tasks ---
    fun addTask(title: String, note: String, timeBlock: TimeBlock, priority: TaskPriority) {
        val dateKey = selectedDateFlow.value
        viewModelScope.launch { repository.addTask(dateKey, title, note, timeBlock, priority) }
    }

    fun updateTask(existing: DailyTask, title: String, note: String, timeBlock: TimeBlock, priority: TaskPriority) {
        viewModelScope.launch { repository.updateTask(existing, title, note, timeBlock, priority) }
    }

    fun toggleTask(task: DailyTask) {
        viewModelScope.launch { repository.toggleTask(task) }
    }

    fun deleteTask(task: DailyTask) {
        viewModelScope.launch { repository.deleteTask(task) }
    }

    fun clearCompletedTasks() {
        val dateKey = selectedDateFlow.value
        viewModelScope.launch { repository.clearCompletedTasks(dateKey) }
    }

    // --- Quick Notes ---
    fun addQuickNote(title: String, content: String, colorKey: String, isPinned: Boolean) {
        viewModelScope.launch { repository.addQuickNote(title, content, colorKey, isPinned) }
    }

    fun updateQuickNote(existing: QuickNote, title: String, content: String, colorKey: String, isPinned: Boolean) {
        viewModelScope.launch { repository.updateQuickNote(existing, title, content, colorKey, isPinned) }
    }

    fun toggleNotePinned(note: QuickNote) {
        viewModelScope.launch { repository.toggleNotePinned(note) }
    }

    fun deleteQuickNote(note: QuickNote) {
        viewModelScope.launch { repository.deleteQuickNote(note) }
    }

    // --- Steps, Calories & Goals ---
    fun setStepsCount(steps: Int) {
        val dateKey = selectedDateFlow.value
        viewModelScope.launch { repository.setStepsCount(dateKey, steps) }
    }

    fun addStepsDelta(delta: Int) {
        val dateKey = selectedDateFlow.value
        viewModelScope.launch { repository.addStepsDelta(dateKey, delta) }
    }

    fun updateDailyGoals(stepsGoal: Int, caloriesGoal: Int) {
        val dateKey = selectedDateFlow.value
        viewModelScope.launch { repository.updateDailyGoals(dateKey, stepsGoal, caloriesGoal) }
    }

    fun setCaloriesIntake(intake: Int) {
        val dateKey = selectedDateFlow.value
        viewModelScope.launch { repository.setCaloriesIntake(dateKey, intake) }
    }

    fun addCaloriesIntakeDelta(delta: Int) {
        val dateKey = selectedDateFlow.value
        viewModelScope.launch { repository.addCaloriesIntakeDelta(dateKey, delta) }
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
            repository.addWorkout(dateKey, title, category, durationMinutes, caloriesBurned, setsLabel, isCompleted)
        }
    }

    fun updateWorkout(existing: DailyWorkout, title: String, category: WorkoutCategory, durationMinutes: Int, caloriesBurned: Int, setsLabel: String) {
        viewModelScope.launch { repository.updateWorkout(existing, title, category, durationMinutes, caloriesBurned, setsLabel) }
    }

    fun toggleWorkout(workout: DailyWorkout) {
        viewModelScope.launch { repository.toggleWorkout(workout) }
    }

    fun deleteWorkout(workout: DailyWorkout) {
        viewModelScope.launch { repository.deleteWorkout(workout) }
    }

    // --- Habits ---
    fun addHabit(name: String, iconKey: String, targetLabel: String) {
        viewModelScope.launch { repository.addHabit(name, iconKey, targetLabel) }
    }

    fun deleteHabit(habit: DailyHabit) {
        viewModelScope.launch { repository.deleteHabit(habit) }
    }

    fun toggleHabitForDate(habitId: Long, dateKey: String, isCurrentlyCompleted: Boolean) {
        viewModelScope.launch { repository.toggleHabitLog(habitId, dateKey, isCurrentlyCompleted) }
    }

    // --- Mood & Intention & Water ---
    fun setMood(mood: DailyMood) {
        val dateKey = selectedDateFlow.value
        viewModelScope.launch { repository.setMood(dateKey, mood) }
    }

    fun saveIntention(intention: String) {
        val dateKey = selectedDateFlow.value
        viewModelScope.launch { repository.saveIntention(dateKey, intention) }
    }

    fun changeWater(delta: Int) {
        val dateKey = selectedDateFlow.value
        viewModelScope.launch { repository.updateWaterCups(dateKey, delta) }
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
        viewModelScope.launch { repository.saveJournalEntry(entry) }
    }

    fun deleteJournalEntry(dateKey: String) {
        viewModelScope.launch { repository.deleteJournalEntry(dateKey) }
    }
}
