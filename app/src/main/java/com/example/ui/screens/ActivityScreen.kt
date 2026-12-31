package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsBike
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.data.DailyWorkout
import com.example.data.DateHelper
import com.example.data.WorkoutCategory
import com.example.ui.YawmiUiState
import com.example.ui.components.AnimatedProgressRing
import com.example.ui.components.currentLanguageCode
import java.util.Locale

private data class WorkoutPreset(
    val title: String,
    val category: WorkoutCategory,
    val durationMinutes: Int,
    val calories: Int,
    val setsLabel: String
)

@Composable
private fun localizedWorkoutPresets(): List<WorkoutPreset> = listOf(
    WorkoutPreset(
        title = stringResource(R.string.preset_workout_walk),
        category = WorkoutCategory.WALK,
        durationMinutes = 30,
        calories = 135,
        setsLabel = stringResource(R.string.activity_workout_duration_label, 30)
    ),
    WorkoutPreset(
        title = stringResource(R.string.preset_workout_stretch),
        category = WorkoutCategory.STRETCH,
        durationMinutes = 15,
        calories = 55,
        setsLabel = stringResource(R.string.activity_workout_duration_label, 15)
    ),
    WorkoutPreset(
        title = stringResource(R.string.preset_workout_strength),
        category = WorkoutCategory.STRENGTH,
        durationMinutes = 20,
        calories = 150,
        setsLabel = "3 × 12"
    ),
    WorkoutPreset(
        title = stringResource(R.string.preset_workout_run),
        category = WorkoutCategory.RUN,
        durationMinutes = 25,
        calories = 250,
        setsLabel = stringResource(R.string.activity_workout_duration_label, 25)
    ),
    WorkoutPreset(
        title = stringResource(R.string.preset_workout_cycling),
        category = WorkoutCategory.CYCLING,
        durationMinutes = 30,
        calories = 240,
        setsLabel = stringResource(R.string.activity_workout_duration_label, 30)
    ),
    WorkoutPreset(
        title = stringResource(R.string.preset_workout_yoga),
        category = WorkoutCategory.STRETCH,
        durationMinutes = 20,
        calories = 70,
        setsLabel = stringResource(R.string.activity_workout_duration_label, 20)
    )
)

@Composable
fun workoutCategoryLabel(category: WorkoutCategory): String = when (category) {
    WorkoutCategory.WALK -> stringResource(R.string.workout_cat_walk)
    WorkoutCategory.RUN -> stringResource(R.string.workout_cat_run)
    WorkoutCategory.STRENGTH -> stringResource(R.string.workout_cat_strength)
    WorkoutCategory.STRETCH -> stringResource(R.string.workout_cat_stretch)
    WorkoutCategory.CYCLING -> stringResource(R.string.workout_cat_cycling)
    WorkoutCategory.OTHER -> stringResource(R.string.workout_cat_other)
}

fun workoutCategoryIcon(category: WorkoutCategory): ImageVector = when (category) {
    WorkoutCategory.WALK -> Icons.AutoMirrored.Filled.DirectionsWalk
    WorkoutCategory.RUN -> Icons.AutoMirrored.Filled.DirectionsRun
    WorkoutCategory.STRENGTH -> Icons.Filled.FitnessCenter
    WorkoutCategory.STRETCH -> Icons.Filled.SelfImprovement
    WorkoutCategory.CYCLING -> Icons.AutoMirrored.Filled.DirectionsBike
    WorkoutCategory.OTHER -> Icons.Filled.LocalFireDepartment
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ActivityScreen(
    uiState: YawmiUiState,
    onPrevDay: () -> Unit,
    onNextDay: () -> Unit,
    onStartStepSensor: () -> Unit,
    onAddStepsDelta: (Int) -> Unit,
    onSetStepsCount: (Int) -> Unit,
    onUpdateDailyGoals: (stepsGoal: Int, caloriesGoal: Int) -> Unit,
    onAddCaloriesIntakeDelta: (Int) -> Unit,
    onSetCaloriesIntake: (Int) -> Unit,
    onToggleWorkout: (DailyWorkout) -> Unit,
    onEditWorkout: (DailyWorkout) -> Unit,
    onDeleteWorkout: (DailyWorkout) -> Unit,
    onQuickAddWorkout: (String, WorkoutCategory, Int, Int, String) -> Unit,
    onOpenExerciseLibrary: () -> Unit = {},
    onOpenSubscription: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val languageCode = currentLanguageCode()
    val workoutPresets = localizedWorkoutPresets()
    var permissionDenied by remember { mutableStateOf(false) }
    var showStepsDialog by remember { mutableStateOf(false) }
    var showGoalsDialog by remember { mutableStateOf(false) }
    var showIntakeDialog by remember { mutableStateOf(false) }

    val activityPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDenied = false
            onStartStepSensor()
        } else {
            permissionDenied = true
        }
    }

    // Automatically attach the real step counter if enabled in settings and permission was granted
    LaunchedEffect(uiState.isStepSensorAvailable, uiState.isStepSensorActive, uiState.prefs.autoStepSensorEnabled) {
        if (uiState.prefs.autoStepSensorEnabled && uiState.isStepSensorAvailable && !uiState.isStepSensorActive) {
            val hasPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACTIVITY_RECOGNITION
                ) == PackageManager.PERMISSION_GRANTED
            if (hasPermission) {
                onStartStepSensor()
            }
        }
    }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_fitness_banner)
    } else {
        null
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Editorial Fitness Hero Banner
            item(key = "fitness_hero") {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 7.5f)
                    ) {
                        AsyncImage(
                            model = R.drawable.img_fitness_banner,
                            contentDescription = stringResource(R.string.desc_fitness_banner),
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        val scrimBase = MaterialTheme.colorScheme.surface
                        val bannerTitleColor = MaterialTheme.colorScheme.onSurface
                        val bannerSubColor = MaterialTheme.colorScheme.onSurfaceVariant
                        val bannerPillBg = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.85f)

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colorStops = arrayOf(
                                            0f to scrimBase.copy(alpha = 0.08f),
                                            0.5f to scrimBase.copy(alpha = 0.65f),
                                            1f to scrimBase.copy(alpha = 0.92f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.activity_title),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = bannerTitleColor,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(
                                    onClick = { showGoalsDialog = true },
                                    modifier = Modifier.testTag("activity_edit_goals_button")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(bannerPillBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Tune,
                                            contentDescription = stringResource(R.string.activity_goals_edit),
                                            tint = bannerTitleColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = DateHelper.formatArabicFullDate(uiState.selectedDateKey, languageCode),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = bannerSubColor,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = onPrevDay) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = stringResource(R.string.desc_prev_day),
                                            tint = bannerTitleColor
                                        )
                                    }
                                    IconButton(onClick = onNextDay) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                            contentDescription = stringResource(R.string.desc_next_day),
                                            tint = bannerTitleColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Dual Progress Cards: Steps & Burned Calories
            item(key = "activity_metrics") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Steps Card
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(24.dp))
                            .clickable { showStepsDialog = true }
                            .testTag("steps_metric_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.DirectionsWalk,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = stringResource(R.string.activity_steps_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            AnimatedProgressRing(
                                progress = uiState.stepsProgress,
                                size = 86.dp,
                                strokeWidth = 9.dp,
                                progressColor = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = String.format(Locale.US, "%,d", uiState.snapshot.stepsCount),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.activity_steps_goal, uiState.snapshot.stepsGoal),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = stringResource(R.string.activity_steps_distance, uiState.stepsDistanceKm),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    // Burned Calories Card
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(24.dp))
                            .clickable { showGoalsDialog = true }
                            .testTag("calories_metric_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = stringResource(R.string.activity_calories_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            AnimatedProgressRing(
                                progress = uiState.caloriesProgress,
                                size = 86.dp,
                                strokeWidth = 9.dp,
                                progressColor = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${uiState.totalCaloriesBurned} ${stringResource(R.string.activity_calories_unit)}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Text(
                                text = stringResource(R.string.activity_calories_goal, uiState.snapshot.caloriesGoal),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${uiState.caloriesFromSteps} + ${uiState.caloriesFromWorkouts}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // 3. Step Counter Controls + Hardware Sensor Banner
            item(key = "steps_controls") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Sensors,
                                    contentDescription = null,
                                    tint = if (uiState.isStepSensorActive) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = when {
                                        !uiState.isStepSensorAvailable -> stringResource(R.string.activity_sensor_unavailable)
                                        permissionDenied -> stringResource(R.string.activity_sensor_permission_denied)
                                        uiState.isStepSensorActive -> stringResource(R.string.activity_sensor_active)
                                        else -> stringResource(R.string.activity_sensor_enable)
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (uiState.isStepSensorAvailable && !uiState.isStepSensorActive) {
                                TextButton(
                                    onClick = {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                            activityPermissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                                        } else {
                                            onStartStepSensor()
                                        }
                                    },
                                    modifier = Modifier.testTag("enable_step_sensor_button")
                                ) {
                                    Text(stringResource(R.string.action_add))
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showStepsDialog = true },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("edit_steps_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.activity_steps_edit), maxLines = 1)
                            }

                            Button(
                                onClick = { onAddStepsDelta(500) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("add_500_steps_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.activity_steps_add), maxLines = 1)
                            }
                        }
                    }
                }
            }

            // 4. Calories Breakdown & Optional Intake Card
            item(key = "calories_breakdown") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            CalorieBreakdownItem(
                                label = stringResource(R.string.activity_calories_from_steps),
                                value = "${uiState.caloriesFromSteps}",
                                color = MaterialTheme.colorScheme.secondary
                            )
                            CalorieBreakdownItem(
                                label = stringResource(R.string.activity_calories_from_workouts),
                                value = "${uiState.caloriesFromWorkouts}",
                                color = MaterialTheme.colorScheme.primary
                            )
                            CalorieBreakdownItem(
                                label = stringResource(R.string.activity_calories_net),
                                value = "${uiState.snapshot.caloriesIntake - uiState.totalCaloriesBurned}",
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f))
                                .clickable { showIntakeDialog = true }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Restaurant,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = stringResource(R.string.activity_calories_intake_title),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                    Text(
                                        text = "${uiState.snapshot.caloriesIntake} ${stringResource(R.string.activity_calories_unit)}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onAddCaloriesIntakeDelta(-100) },
                                    enabled = uiState.snapshot.caloriesIntake > 0,
                                    modifier = Modifier.testTag("intake_minus_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Remove,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                                IconButton(
                                    onClick = { onAddCaloriesIntakeDelta(100) },
                                    modifier = Modifier.testTag("intake_plus_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Add,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4b. Home Exercise Library Card
            item(key = "open_exercise_library") {
                Button(
                    onClick = onOpenExerciseLibrary,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().testTag("activity_open_library_button")
                ) {
                    Icon(Icons.Filled.FitnessCenter, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.activity_open_library))
                }
            }

            // 4c. Extra Activity Statistics (Pro feature with transparent unlock CTA)
            item(key = "extra_activity_stats") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = if (uiState.prefs.isSubscribed) {
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { if (!uiState.prefs.isSubscribed) onOpenSubscription() }
                        .testTag("activity_extra_stats_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.activity_extra_stats_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        if (uiState.prefs.isSubscribed) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(R.string.activity_active_minutes, uiState.activeWalkingMinutes),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = stringResource(R.string.activity_weekly_pace, uiState.weeklySummary.averageStepsPerDay),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        } else {
                            Text(
                                text = stringResource(R.string.activity_extra_stats_locked),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // 5. Workouts Header
            item(key = "workouts_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.activity_workouts_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (uiState.totalWorkoutsCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.activity_workouts_count,
                                    uiState.completedWorkoutsCount,
                                    uiState.totalWorkoutsCount
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            if (uiState.workouts.isEmpty()) {
                item(key = "workouts_empty") {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.FitnessCenter,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Text(
                                text = stringResource(R.string.activity_workouts_empty_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.activity_workouts_empty_body),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                workoutPresets.forEach { preset ->
                                    SuggestionChip(
                                        onClick = {
                                            onQuickAddWorkout(
                                                preset.title,
                                                preset.category,
                                                preset.durationMinutes,
                                                preset.calories,
                                                preset.setsLabel
                                            )
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = workoutCategoryIcon(preset.category),
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        label = { Text("${preset.title} (${preset.calories})") },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                items(uiState.workouts, key = { "workout_${it.id}" }) { workout ->
                    WorkoutCard(
                        workout = workout,
                        onToggle = { onToggleWorkout(workout) },
                        onEdit = { onEditWorkout(workout) },
                        onDelete = { onDeleteWorkout(workout) }
                    )
                }

                // Quick presets row even when workouts exist for effortless adding
                item(key = "workouts_quick_row") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        workoutPresets.take(3).forEach { preset ->
                            SuggestionChip(
                                onClick = {
                                    onQuickAddWorkout(
                                        preset.title,
                                        preset.category,
                                        preset.durationMinutes,
                                        preset.calories,
                                        preset.setsLabel
                                    )
                                },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Filled.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                },
                                label = { Text(preset.title) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            )
                        }
                    }
                }
            }
        }
    }

    if (showStepsDialog) {
        NumberInputDialog(
            title = stringResource(R.string.activity_steps_dialog_title),
            label = stringResource(R.string.activity_steps_dialog_label),
            initialValue = uiState.snapshot.stepsCount,
            onDismiss = { showStepsDialog = false },
            onConfirm = { newSteps ->
                onSetStepsCount(newSteps)
                showStepsDialog = false
            }
        )
    }

    if (showIntakeDialog) {
        NumberInputDialog(
            title = stringResource(R.string.activity_intake_dialog_title),
            label = stringResource(R.string.activity_intake_dialog_label),
            initialValue = uiState.snapshot.caloriesIntake,
            onDismiss = { showIntakeDialog = false },
            onConfirm = { newIntake ->
                onSetCaloriesIntake(newIntake)
                showIntakeDialog = false
            }
        )
    }

    if (showGoalsDialog) {
        GoalsEditorDialog(
            initialStepsGoal = uiState.snapshot.stepsGoal,
            initialCaloriesGoal = uiState.snapshot.caloriesGoal,
            onDismiss = { showGoalsDialog = false },
            onSave = { stepsGoal, caloriesGoal ->
                onUpdateDailyGoals(stepsGoal, caloriesGoal)
                showGoalsDialog = false
            }
        )
    }
}

@Composable
private fun CalorieBreakdownItem(
    label: String,
    value: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun WorkoutCard(
    workout: DailyWorkout,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val category = WorkoutCategory.fromStorage(workout.category)
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (workout.isCompleted) {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        border = BorderStroke(
            width = if (workout.isCompleted) 1.5.dp else 1.dp,
            color = if (workout.isCompleted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 6.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggle,
                modifier = Modifier.testTag("workout_toggle_${workout.id}")
            ) {
                Icon(
                    imageVector = if (workout.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                    contentDescription = stringResource(R.string.desc_toggle_workout),
                    tint = if (workout.isCompleted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(26.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = workoutCategoryIcon(category),
                    contentDescription = workoutCategoryLabel(category),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onEdit)
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = workout.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (workout.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    textDecoration = if (workout.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.activity_workout_duration_label, workout.durationMinutes),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(R.string.activity_workout_cal_label, workout.caloriesBurned),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    if (workout.setsLabel.isNotBlank()) {
                        Text(
                            text = workout.setsLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            IconButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = stringResource(R.string.desc_edit_item),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(19.dp)
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = stringResource(R.string.desc_delete_item),
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.85f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkoutEditorDialog(
    initialWorkout: DailyWorkout?,
    onDismiss: () -> Unit,
    onSave: (title: String, category: WorkoutCategory, durationMinutes: Int, caloriesBurned: Int, setsLabel: String) -> Unit
) {
    var title by remember(initialWorkout) { mutableStateOf(initialWorkout?.title.orEmpty()) }
    var category by remember(initialWorkout) {
        mutableStateOf(initialWorkout?.let { WorkoutCategory.fromStorage(it.category) } ?: WorkoutCategory.WALK)
    }
    var durationText by remember(initialWorkout) {
        mutableStateOf((initialWorkout?.durationMinutes ?: 20).toString())
    }
    var caloriesText by remember(initialWorkout) {
        mutableStateOf((initialWorkout?.caloriesBurned ?: (20 * WorkoutCategory.WALK.kcalPerMinute).toInt()).toString())
    }
    var setsLabel by remember(initialWorkout) { mutableStateOf(initialWorkout?.setsLabel.orEmpty()) }
    var caloriesEditedManually by remember(initialWorkout) { mutableStateOf(initialWorkout != null) }

    fun recomputeCaloriesIfAuto(cat: WorkoutCategory, durationStr: String) {
        if (!caloriesEditedManually) {
            val mins = durationStr.toIntOrNull() ?: return
            caloriesText = (mins * cat.kcalPerMinute).toInt().toString()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        title = {
            Text(
                text = if (initialWorkout == null) {
                    stringResource(R.string.activity_workout_add_title)
                } else {
                    stringResource(R.string.activity_workout_edit_title)
                },
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.activity_workout_field_title)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("workout_title_input")
                )
                Text(
                    text = stringResource(R.string.activity_workout_field_category),
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WorkoutCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = {
                                category = cat
                                recomputeCaloriesIfAuto(cat, durationText)
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = workoutCategoryIcon(cat),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(workoutCategoryLabel(cat)) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = durationText,
                        onValueChange = { raw ->
                            val digits = raw.filter { it.isDigit() }
                            durationText = digits
                            recomputeCaloriesIfAuto(category, digits)
                        },
                        label = { Text(stringResource(R.string.activity_workout_field_duration)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = caloriesText,
                        onValueChange = { raw ->
                            caloriesEditedManually = true
                            caloriesText = raw.filter { it.isDigit() }
                        },
                        label = { Text(stringResource(R.string.activity_workout_field_calories)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = setsLabel,
                    onValueChange = { setsLabel = it },
                    label = { Text(stringResource(R.string.activity_workout_field_sets)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            val mins = durationText.toIntOrNull() ?: 0
            val cals = caloriesText.toIntOrNull() ?: 0
            Button(
                onClick = { onSave(title, category, mins.coerceAtLeast(1), cals.coerceAtLeast(0), setsLabel) },
                enabled = title.trim().isNotEmpty() && mins > 0,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("workout_dialog_save_button")
            ) {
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
private fun NumberInputDialog(
    title: String,
    label: String,
    initialValue: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var valueText by remember(initialValue) { mutableStateOf(initialValue.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text(title, style = MaterialTheme.typography.headlineSmall) },
        text = {
            OutlinedTextField(
                value = valueText,
                onValueChange = { valueText = it.filter { ch -> ch.isDigit() } },
                label = { Text(label) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(valueText.toIntOrNull() ?: 0) },
                shape = RoundedCornerShape(14.dp)
            ) {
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
private fun GoalsEditorDialog(
    initialStepsGoal: Int,
    initialCaloriesGoal: Int,
    onDismiss: () -> Unit,
    onSave: (stepsGoal: Int, caloriesGoal: Int) -> Unit
) {
    var stepsGoalText by remember(initialStepsGoal) { mutableStateOf(initialStepsGoal.toString()) }
    var caloriesGoalText by remember(initialCaloriesGoal) { mutableStateOf(initialCaloriesGoal.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text(stringResource(R.string.activity_goals_edit), style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = stepsGoalText,
                    onValueChange = { stepsGoalText = it.filter { ch -> ch.isDigit() } },
                    label = { Text(stringResource(R.string.activity_goals_steps_field)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = caloriesGoalText,
                    onValueChange = { caloriesGoalText = it.filter { ch -> ch.isDigit() } },
                    label = { Text(stringResource(R.string.activity_goals_calories_field)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            val sGoal = stepsGoalText.toIntOrNull() ?: 8000
            val cGoal = caloriesGoalText.toIntOrNull() ?: 500
            Button(
                onClick = { onSave(sGoal, cGoal) },
                enabled = sGoal >= 500 && cGoal >= 50,
                shape = RoundedCornerShape(14.dp)
            ) {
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
