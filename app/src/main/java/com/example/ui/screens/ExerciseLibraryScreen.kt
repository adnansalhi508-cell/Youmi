package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ActivityLevel
import com.example.data.ExerciseCategory
import com.example.data.ExerciseLibraryData
import com.example.data.MotivationalMessages
import com.example.data.PersonalizedExercisePlan
import com.example.data.WorkoutCategory
import java.util.Locale
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseLibraryScreen(
    languageCode: String,
    userAge: Int,
    activityLevel: ActivityLevel,
    motivationalEnabled: Boolean,
    isSubscribed: Boolean,
    onUpdateProfile: (age: Int, level: ActivityLevel) -> Unit,
    onLogExercise: (title: String, category: WorkoutCategory, minutes: Int, calories: Int, setsLabel: String, completed: Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var selectedCategory by remember { mutableStateOf<ExerciseCategory?>(null) }
    var activeTimerPlan by remember { mutableStateOf<PersonalizedExercisePlan?>(null) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var loggedNotice by remember { mutableStateOf<String?>(null) }

    val plans = remember(languageCode, userAge, activityLevel, selectedCategory) {
        ExerciseLibraryData.personalizedList(languageCode, userAge, activityLevel, selectedCategory)
    }

    LaunchedEffect(loggedNotice) {
        if (loggedNotice != null) {
            delay(2200)
            loggedNotice = null
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("exercises_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                    Text(
                        text = stringResource(R.string.exercises_screen_title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Profile card: Age & Activity Level personalization
            item(key = "profile_card") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Column {
                                Text(
                                    text = stringResource(R.string.exercises_profile_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = stringResource(
                                        R.string.exercises_profile_summary,
                                        userAge,
                                        activityLevelLabel(activityLevel)
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = { showProfileDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("exercises_edit_profile_button")
                        ) {
                            Text(stringResource(R.string.action_edit))
                        }
                    }
                }
            }

            if (loggedNotice != null) {
                item(key = "logged_notice") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Text(
                                text = loggedNotice.orEmpty(),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            // Category filters
            item(key = "exercise_filters") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text(stringResource(R.string.filter_all)) },
                        modifier = Modifier.testTag("ex_filter_all")
                    )
                    ExerciseCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(exerciseCategoryLabel(cat)) },
                            modifier = Modifier.testTag("ex_filter_${cat.name.lowercase()}")
                        )
                    }
                }
            }

            items(plans, key = { "ex_${it.exercise.id}" }) { plan ->
                val savedMsg = stringResource(R.string.exercises_logged_toast, plan.exercise.name)
                ExercisePlanCard(
                    plan = plan,
                    onStart = { activeTimerPlan = plan },
                    onQuickLog = {
                        onLogExercise(
                            plan.exercise.name,
                            plan.exercise.workoutCategory,
                            plan.recommendedMinutes,
                            plan.recommendedCalories,
                            plan.recommendedSetsLabel,
                            false
                        )
                        loggedNotice = savedMsg
                    }
                )
            }
        }
    }

    if (showProfileDialog) {
        FitnessProfileDialog(
            initialAge = userAge,
            initialLevel = activityLevel,
            onDismiss = { showProfileDialog = false },
            onSave = { age, level ->
                onUpdateProfile(age, level)
                showProfileDialog = false
            }
        )
    }

    activeTimerPlan?.let { plan ->
        val completedMsg = stringResource(R.string.exercises_logged_toast, plan.exercise.name)
        WorkoutTimerDialog(
            plan = plan,
            languageCode = languageCode,
            motivationalEnabled = motivationalEnabled,
            isSubscribed = isSubscribed,
            onDismiss = { activeTimerPlan = null },
            onCompleteAndLog = {
                onLogExercise(
                    plan.exercise.name,
                    plan.exercise.workoutCategory,
                    plan.recommendedMinutes,
                    plan.recommendedCalories,
                    plan.recommendedSetsLabel,
                    true
                )
                loggedNotice = completedMsg
                activeTimerPlan = null
            }
        )
    }
}

@Composable
private fun ExercisePlanCard(
    plan: PersonalizedExercisePlan,
    onStart: () -> Unit,
    onQuickLog: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable { expanded = !expanded }
            .testTag("exercise_card_${plan.exercise.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = plan.exercise.emoji, fontSize = 24.sp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = plan.exercise.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${exerciseCategoryLabel(plan.exercise.category)} • ${plan.intensityTag}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Text(
                text = plan.exercise.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                MetricChip(icon = Icons.Outlined.Timer, label = stringResource(R.string.activity_workout_duration_label, plan.recommendedMinutes))
                MetricChip(icon = Icons.Outlined.LocalFireDepartment, label = "${plan.recommendedCalories} ${stringResource(R.string.activity_calories_unit)}")
                MetricChip(icon = Icons.Outlined.FitnessCenter, label = plan.recommendedSetsLabel)
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .padding(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.exercises_steps_header),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    plan.exercise.steps.forEachIndexed { idx, step ->
                        Text(
                            text = "${idx + 1}. $step",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = plan.ageSafetyNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onQuickLog,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).testTag("exercise_log_${plan.exercise.id}")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.exercises_add_to_today), maxLines = 1)
                }
                Button(
                    onClick = onStart,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).testTag("exercise_start_${plan.exercise.id}")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.exercises_start_timer), maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun MetricChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun FitnessProfileDialog(
    initialAge: Int,
    initialLevel: ActivityLevel,
    onDismiss: () -> Unit,
    onSave: (Int, ActivityLevel) -> Unit
) {
    var ageFloat by remember(initialAge) { mutableStateOf(initialAge.toFloat().coerceIn(12f, 85f)) }
    var level by remember(initialLevel) { mutableStateOf(initialLevel) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.exercises_profile_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = stringResource(R.string.exercises_age_label, ageFloat.toInt()),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Slider(
                    value = ageFloat,
                    onValueChange = { ageFloat = it },
                    valueRange = 12f..85f
                )
                Text(
                    text = stringResource(R.string.exercises_level_label),
                    style = MaterialTheme.typography.labelLarge
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ActivityLevel.entries.forEach { option ->
                        FilterChip(
                            selected = level == option,
                            onClick = { level = option },
                            label = { Text(activityLevelLabel(option), maxLines = 1) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(ageFloat.toInt(), level) }) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

@Composable
private fun WorkoutTimerDialog(
    plan: PersonalizedExercisePlan,
    languageCode: String,
    motivationalEnabled: Boolean,
    isSubscribed: Boolean,
    onDismiss: () -> Unit,
    onCompleteAndLog: () -> Unit
) {
    val totalSeconds = (plan.recommendedMinutes * 60).coerceAtLeast(30)
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(true) }

    LaunchedEffect(running) {
        while (running && elapsedSeconds < totalSeconds) {
            delay(1000)
            elapsedSeconds++
        }
        if (elapsedSeconds >= totalSeconds) running = false
    }

    val remaining = (totalSeconds - elapsedSeconds).coerceAtLeast(0)
    val timeText = String.format(Locale.US, "%02d:%02d", remaining / 60, remaining % 60)
    val progress = (elapsedSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
    val coachText = MotivationalMessages.workoutCoachingMessage(
        elapsedSeconds = elapsedSeconds,
        totalSeconds = totalSeconds,
        languageCode = languageCode,
        isPro = isSubscribed
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(plan.exercise.emoji, fontSize = 22.sp)
                Text(plan.exercise.name, maxLines = 1)
            }
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp))
                )
                if (motivationalEnabled) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.SelfImprovement, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Text(text = coachText, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                Text(
                    text = plan.exercise.steps.firstOrNull().orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(onClick = onCompleteAndLog, modifier = Modifier.testTag("workout_timer_finish_button")) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.exercises_finish_log))
            }
        },
        dismissButton = {
            TextButton(onClick = {
                if (running) running = false else onDismiss()
            }) {
                Icon(Icons.Filled.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (running) stringResource(R.string.exercises_pause) else stringResource(R.string.action_close))
            }
        }
    )
}

@Composable
fun exerciseCategoryLabel(category: ExerciseCategory): String = when (category) {
    ExerciseCategory.WARMUP -> stringResource(R.string.ex_cat_warmup)
    ExerciseCategory.STRENGTH -> stringResource(R.string.ex_cat_strength)
    ExerciseCategory.FLEXIBILITY -> stringResource(R.string.ex_cat_flexibility)
    ExerciseCategory.CARDIO -> stringResource(R.string.ex_cat_cardio)
    ExerciseCategory.RELAXATION -> stringResource(R.string.ex_cat_relaxation)
}

@Composable
fun activityLevelLabel(level: ActivityLevel): String = when (level) {
    ActivityLevel.BEGINNER -> stringResource(R.string.level_beginner)
    ActivityLevel.INTERMEDIATE -> stringResource(R.string.level_intermediate)
    ActivityLevel.ACTIVE -> stringResource(R.string.level_active)
}
