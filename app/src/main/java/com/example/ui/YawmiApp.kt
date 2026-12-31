package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DailyMood
import com.example.data.DailyTask
import com.example.data.DailyWorkout
import com.example.data.JournalEntry
import com.example.data.TaskPriority
import com.example.ui.screens.ActivityScreen
import com.example.ui.screens.AddHabitDialog
import com.example.ui.screens.HabitsScreen
import com.example.ui.screens.JournalEditorDialog
import com.example.ui.screens.JournalScreen
import com.example.ui.screens.TaskEditorDialog
import com.example.ui.screens.TasksScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.WorkoutEditorDialog

enum class YawmiTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    TODAY(
        labelRes = R.string.nav_today,
        selectedIcon = Icons.Filled.WbSunny,
        unselectedIcon = Icons.Outlined.WbSunny,
        testTag = "nav_today"
    ),
    TASKS(
        labelRes = R.string.nav_tasks,
        selectedIcon = Icons.Filled.CheckCircle,
        unselectedIcon = Icons.Outlined.CheckCircle,
        testTag = "nav_tasks"
    ),
    ACTIVITY(
        labelRes = R.string.nav_activity,
        selectedIcon = Icons.Filled.FitnessCenter,
        unselectedIcon = Icons.Outlined.FitnessCenter,
        testTag = "nav_activity"
    ),
    HABITS(
        labelRes = R.string.nav_habits,
        selectedIcon = Icons.Filled.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        testTag = "nav_habits"
    ),
    JOURNAL(
        labelRes = R.string.nav_journal,
        selectedIcon = Icons.Filled.Book,
        unselectedIcon = Icons.Outlined.Book,
        testTag = "nav_journal"
    )
}

@Composable
fun YawmiApp(
    uiState: YawmiUiState,
    isDark: Boolean,
    viewModel: YawmiViewModel,
    modifier: Modifier = Modifier
) {
    var currentTab by rememberSaveable { mutableStateOf(YawmiTab.TODAY) }
    var showTaskDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<DailyTask?>(null) }
    var showWorkoutDialog by remember { mutableStateOf(false) }
    var editingWorkout by remember { mutableStateOf<DailyWorkout?>(null) }
    var showHabitDialog by remember { mutableStateOf(false) }
    var journalDialogState by remember { mutableStateOf<Pair<JournalEntry?, String>?>(null) }

    BackHandler(enabled = currentTab != YawmiTab.TODAY) {
        currentTab = YawmiTab.TODAY
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 2.dp
                    ) {
                        YawmiTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        when (currentTab) {
                            YawmiTab.TODAY, YawmiTab.TASKS -> {
                                editingTask = null
                                showTaskDialog = true
                            }
                            YawmiTab.ACTIVITY -> {
                                editingWorkout = null
                                showWorkoutDialog = true
                            }
                            YawmiTab.HABITS -> {
                                showHabitDialog = true
                            }
                            YawmiTab.JOURNAL -> {
                                journalDialogState = uiState.todayJournal to uiState.selectedDateKey
                            }
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("main_fab")
                ) {
                    Icon(
                        imageVector = if (currentTab == YawmiTab.JOURNAL) Icons.Filled.Edit else Icons.Filled.Add,
                        contentDescription = when (currentTab) {
                            YawmiTab.TODAY, YawmiTab.TASKS -> stringResource(R.string.tasks_dialog_add_title)
                            YawmiTab.ACTIVITY -> stringResource(R.string.activity_workout_add_title)
                            YawmiTab.HABITS -> stringResource(R.string.habits_add_title)
                            YawmiTab.JOURNAL -> stringResource(R.string.journal_write_today)
                        }
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets(0, 0, 0, 0))
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        YawmiTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag("${tab.testTag}_rail")
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    Crossfade(
                        targetState = currentTab,
                        label = "yawmi_tab_crossfade"
                    ) { tab ->
                        when (tab) {
                            YawmiTab.TODAY -> TodayScreen(
                                uiState = uiState,
                                isDark = isDark,
                                onPrevDay = { viewModel.shiftSelectedDay(-1) },
                                onNextDay = { viewModel.shiftSelectedDay(1) },
                                onJumpToday = { viewModel.jumpToToday() },
                                onToggleTheme = { viewModel.toggleDarkTheme(isDark) },
                                onSelectMood = { viewModel.setMood(it) },
                                onSaveIntention = { viewModel.saveIntention(it) },
                                onChangeWater = { viewModel.changeWater(it) },
                                onToggleTask = { viewModel.toggleTask(it) },
                                onAddTaskClick = {
                                    editingTask = null
                                    showTaskDialog = true
                                },
                                onToggleHabit = { habitStatus ->
                                    viewModel.toggleHabitForDate(
                                        habitStatus.habit.id,
                                        uiState.selectedDateKey,
                                        habitStatus.isCompletedOnSelectedDate
                                    )
                                },
                                onNavigateToTasks = { currentTab = YawmiTab.TASKS },
                                onNavigateToActivity = { currentTab = YawmiTab.ACTIVITY },
                                onNavigateToHabits = { currentTab = YawmiTab.HABITS },
                                onNavigateToJournal = { currentTab = YawmiTab.JOURNAL }
                            )

                            YawmiTab.TASKS -> TasksScreen(
                                uiState = uiState,
                                onPrevDay = { viewModel.shiftSelectedDay(-1) },
                                onNextDay = { viewModel.shiftSelectedDay(1) },
                                onFilterChange = { viewModel.setTaskFilter(it) },
                                onToggleTask = { viewModel.toggleTask(it) },
                                onEditTask = { task ->
                                    editingTask = task
                                    showTaskDialog = true
                                },
                                onDeleteTask = { viewModel.deleteTask(it) },
                                onClearCompleted = { viewModel.clearCompletedTasks() },
                                onQuickAddSuggestion = { title, block ->
                                    viewModel.addTask(title, "", block, TaskPriority.MEDIUM)
                                }
                            )

                            YawmiTab.ACTIVITY -> ActivityScreen(
                                uiState = uiState,
                                onPrevDay = { viewModel.shiftSelectedDay(-1) },
                                onNextDay = { viewModel.shiftSelectedDay(1) },
                                onStartStepSensor = { viewModel.startStepSensor() },
                                onAddStepsDelta = { viewModel.addStepsDelta(it) },
                                onSetStepsCount = { viewModel.setStepsCount(it) },
                                onUpdateDailyGoals = { stepsGoal, caloriesGoal ->
                                    viewModel.updateDailyGoals(stepsGoal, caloriesGoal)
                                },
                                onAddCaloriesIntakeDelta = { viewModel.addCaloriesIntakeDelta(it) },
                                onSetCaloriesIntake = { viewModel.setCaloriesIntake(it) },
                                onToggleWorkout = { viewModel.toggleWorkout(it) },
                                onEditWorkout = { workout ->
                                    editingWorkout = workout
                                    showWorkoutDialog = true
                                },
                                onDeleteWorkout = { viewModel.deleteWorkout(it) },
                                onQuickAddWorkout = { title, category, mins, cals, sets ->
                                    viewModel.addWorkout(title, category, mins, cals, sets, isCompleted = false)
                                }
                            )

                            YawmiTab.HABITS -> HabitsScreen(
                                uiState = uiState,
                                onToggleHabitForDate = { habitId, dateKey, done ->
                                    viewModel.toggleHabitForDate(habitId, dateKey, done)
                                },
                                onDeleteHabit = { viewModel.deleteHabit(it) },
                                onQuickAddHabit = { name, iconKey, target ->
                                    viewModel.addHabit(name, iconKey, target)
                                }
                            )

                            YawmiTab.JOURNAL -> JournalScreen(
                                uiState = uiState,
                                onOpenEditor = { entry, dateKey ->
                                    journalDialogState = entry to dateKey
                                },
                                onDeleteEntry = { dateKey ->
                                    viewModel.deleteJournalEntry(dateKey)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showTaskDialog) {
        val currentEditing = editingTask
        TaskEditorDialog(
            initialTask = currentEditing,
            onDismiss = {
                showTaskDialog = false
                editingTask = null
            },
            onSave = { title, note, block, priority ->
                if (currentEditing == null) {
                    viewModel.addTask(title, note, block, priority)
                } else {
                    viewModel.updateTask(currentEditing, title, note, block, priority)
                }
                showTaskDialog = false
                editingTask = null
            }
        )
    }

    if (showWorkoutDialog) {
        val currentWorkout = editingWorkout
        WorkoutEditorDialog(
            initialWorkout = currentWorkout,
            onDismiss = {
                showWorkoutDialog = false
                editingWorkout = null
            },
            onSave = { title, category, mins, cals, sets ->
                if (currentWorkout == null) {
                    viewModel.addWorkout(title, category, mins, cals, sets)
                } else {
                    viewModel.updateWorkout(currentWorkout, title, category, mins, cals, sets)
                }
                showWorkoutDialog = false
                editingWorkout = null
            }
        )
    }

    if (showHabitDialog) {
        AddHabitDialog(
            onDismiss = { showHabitDialog = false },
            onAdd = { name, iconKey, target ->
                viewModel.addHabit(name, iconKey, target)
                showHabitDialog = false
            }
        )
    }

    journalDialogState?.let { (entry, dateKey) ->
        JournalEditorDialog(
            dateKey = dateKey,
            initialEntry = entry,
            defaultMood = DailyMood.fromStorage(uiState.snapshot.mood),
            onDismiss = { journalDialogState = null },
            onSave = { headline, content, g1, g2, g3, mood ->
                viewModel.saveJournalEntry(dateKey, headline, content, g1, g2, g3, mood)
                journalDialogState = null
            }
        )
    }
}
