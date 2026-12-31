package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.LocalYawmiActivity
import com.example.R
import com.example.data.ReminderConfig
import com.example.data.ReminderSoundPreset
import com.example.data.ReminderType
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RemindersScreen(
    reminders: List<ReminderConfig>,
    onSaveReminder: (ReminderConfig) -> Unit,
    onTestNotification: (ReminderConfig) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val hostActivity = LocalYawmiActivity.current ?: context
    var pendingEnableConfig by remember { mutableStateOf<ReminderConfig?>(null) }
    var permissionDenied by remember { mutableStateOf(false) }
    var ringtoneTargetType by remember { mutableStateOf<ReminderType?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val pending = pendingEnableConfig
        pendingEnableConfig = null
        if (granted) {
            permissionDenied = false
            if (pending != null) onSaveReminder(pending.copy(enabled = true))
        } else {
            permissionDenied = true
        }
    }

    val ringtonePickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val type = ringtoneTargetType
        ringtoneTargetType = null
        if (result.resultCode == Activity.RESULT_OK && type != null) {
            @Suppress("DEPRECATION")
            val pickedUri: Uri? = result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            val current = reminders.firstOrNull { it.type == type } ?: return@rememberLauncherForActivityResult
            onSaveReminder(current.copy(customSoundUri = pickedUri?.toString()))
        }
    }

    val dayLabels = listOf(
        stringResource(R.string.day_mon_short),
        stringResource(R.string.day_tue_short),
        stringResource(R.string.day_wed_short),
        stringResource(R.string.day_thu_short),
        stringResource(R.string.day_fri_short),
        stringResource(R.string.day_sat_short),
        stringResource(R.string.day_sun_short)
    )

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("reminders_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                    Text(
                        text = stringResource(R.string.reminders_screen_title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (permissionDenied) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(R.string.settings_reminder_permission_denied),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            items(reminders, key = { it.type.name }) { config ->
                ReminderEditorCard(
                    config = config,
                    dayLabels = dayLabels,
                    onToggle = { enabled ->
                        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                onSaveReminder(config.copy(enabled = true))
                            } else {
                                pendingEnableConfig = config
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        } else {
                            onSaveReminder(config.copy(enabled = enabled))
                        }
                    },
                    onPickTime = {
                        runCatching {
                            TimePickerDialog(
                                hostActivity,
                                { _, h, m -> onSaveReminder(config.copy(hour = h, minute = m)) },
                                config.hour,
                                config.minute,
                                true
                            ).show()
                        }
                    },
                    onToggleDay = { bit ->
                        onSaveReminder(config.toggleDay(bit))
                    },
                    onSaveMessage = { msg ->
                        onSaveReminder(config.copy(customMessage = msg))
                    },
                    onSelectSoundPreset = { preset ->
                        onSaveReminder(config.copy(soundPreset = preset, customSoundUri = null))
                    },
                    onPickSystemSound = {
                        ringtoneTargetType = config.type
                        val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                            putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_NOTIFICATION)
                            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
                            if (!config.customSoundUri.isNullOrBlank()) {
                                putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Uri.parse(config.customSoundUri))
                            }
                        }
                        runCatching { ringtonePickerLauncher.launch(intent) }
                    },
                    onTest = { onTestNotification(config) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReminderEditorCard(
    config: ReminderConfig,
    dayLabels: List<String>,
    onToggle: (Boolean) -> Unit,
    onPickTime: () -> Unit,
    onToggleDay: (Int) -> Unit,
    onSaveMessage: (String) -> Unit,
    onSelectSoundPreset: (ReminderSoundPreset) -> Unit,
    onPickSystemSound: () -> Unit,
    onTest: () -> Unit
) {
    var expanded by remember(config.type) { mutableStateOf(false) }
    var messageDraft by remember(config.type, config.customMessage) { mutableStateOf(config.customMessage) }
    val timeLabel = String.format(Locale.US, "%02d:%02d", config.hour, config.minute)

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            width = if (config.enabled) 1.5.dp else 1.dp,
            color = if (config.enabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = reminderTypeIcon(config.type),
                        contentDescription = null,
                        tint = if (config.enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = reminderTypeTitle(config.type),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$timeLabel • ${soundPresetLabel(config.soundPreset, config.customSoundUri != null)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = config.enabled,
                    onCheckedChange = onToggle,
                    modifier = Modifier.testTag("reminder_switch_${config.type.name.lowercase()}")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onPickTime) {
                    Icon(Icons.Outlined.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(timeLabel)
                }
                TextButton(onClick = { expanded = !expanded }) {
                    Text(
                        if (expanded) stringResource(R.string.reminders_hide_options)
                        else stringResource(R.string.reminders_customize)
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Weekdays picker
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        dayLabels.forEachIndexed { bit, label ->
                            FilterChip(
                                selected = config.isDayEnabled(bit),
                                onClick = { onToggleDay(bit) },
                                label = { Text(label) }
                            )
                        }
                    }

                    // Custom message
                    OutlinedTextField(
                        value = messageDraft,
                        onValueChange = { messageDraft = it },
                        label = { Text(stringResource(R.string.reminders_custom_message_label)) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (messageDraft != config.customMessage) {
                        OutlinedButton(onClick = { onSaveMessage(messageDraft.trim()) }) {
                            Text(stringResource(R.string.action_save))
                        }
                    }

                    // Sound presets
                    Text(
                        text = stringResource(R.string.reminders_sound_label),
                        style = MaterialTheme.typography.labelLarge
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ReminderSoundPreset.entries.forEach { preset ->
                            FilterChip(
                                selected = config.customSoundUri == null && config.soundPreset == preset,
                                onClick = { onSelectSoundPreset(preset) },
                                label = { Text(soundPresetLabel(preset, false)) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onPickSystemSound,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.MusicNote, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.reminders_pick_tone), maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onTest,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.reminders_test_button), maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun reminderTypeTitle(type: ReminderType): String = when (type) {
    ReminderType.TASKS -> stringResource(R.string.reminder_type_tasks)
    ReminderType.HABITS -> stringResource(R.string.reminder_type_habits)
    ReminderType.WORKOUTS -> stringResource(R.string.reminder_type_workouts)
    ReminderType.WATER -> stringResource(R.string.reminder_type_water)
    ReminderType.SLEEP -> stringResource(R.string.reminder_type_sleep)
    ReminderType.STUDY -> stringResource(R.string.reminder_type_study)
    ReminderType.DAILY_TIP -> stringResource(R.string.reminder_type_daily_tip)
    ReminderType.DID_YOU_KNOW -> stringResource(R.string.reminder_type_did_you_know)
}

private fun reminderTypeIcon(type: ReminderType): ImageVector = when (type) {
    ReminderType.TASKS -> Icons.Outlined.CheckCircle
    ReminderType.HABITS -> Icons.Outlined.AutoAwesome
    ReminderType.WORKOUTS -> Icons.Outlined.FitnessCenter
    ReminderType.WATER -> Icons.Outlined.WaterDrop
    ReminderType.SLEEP -> Icons.Outlined.Bedtime
    ReminderType.STUDY -> Icons.Outlined.School
    ReminderType.DAILY_TIP -> Icons.Outlined.WbSunny
    ReminderType.DID_YOU_KNOW -> Icons.Outlined.Lightbulb
}

@Composable
private fun soundPresetLabel(preset: ReminderSoundPreset, hasCustomUri: Boolean): String {
    if (hasCustomUri) return stringResource(R.string.notification_channel_custom)
    return when (preset) {
        ReminderSoundPreset.DEFAULT -> stringResource(R.string.sound_preset_default)
        ReminderSoundPreset.SOFT -> stringResource(R.string.sound_preset_soft)
        ReminderSoundPreset.CHIME -> stringResource(R.string.sound_preset_chime)
        ReminderSoundPreset.NATURE -> stringResource(R.string.sound_preset_nature)
        ReminderSoundPreset.SILENT -> stringResource(R.string.sound_preset_silent)
    }
}
