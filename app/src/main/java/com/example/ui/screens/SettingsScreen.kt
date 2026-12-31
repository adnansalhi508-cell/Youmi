package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.outlined.AdsClick
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.SentimentSatisfied
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.LocalYawmiActivity
import com.example.R
import com.example.ads.AdMobConfig
import com.example.billing.BillingUiState
import com.example.data.AppLanguage
import com.example.data.UserPreferences
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    billingState: BillingUiState,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSetDarkThemeOverride: (Boolean?) -> Unit,
    onToggleAds: (Boolean) -> Unit,
    onOpenReminders: () -> Unit,
    onToggleMotivational: (Boolean) -> Unit,
    onToggleAutoStepSensor: (Boolean) -> Unit,
    onSaveStepConfig: (defaultStepsGoal: Int, stepLengthCm: Int) -> Unit,
    onOpenSubscriptionPage: () -> Unit,
    onManageSubscription: () -> Unit,
    onBuildBackupJson: suspend () -> String,
    onRestoreBackupJson: suspend (String) -> Int?,
    onBuildReadableExport: suspend () -> String,
    onDeleteAllData: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val hostActivity = LocalYawmiActivity.current ?: context
    val scope = rememberCoroutineScope()

    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showStepConfigDialog by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val backupSuccessMsg = stringResource(R.string.settings_backup_success)
    val backupErrorMsg = stringResource(R.string.settings_backup_error)
    val restoreErrorMsg = stringResource(R.string.settings_restore_error)
    val deletedMsg = stringResource(R.string.settings_delete_done)
    val supportFallbackMsg = stringResource(R.string.settings_support_email_copied, prefs.supportEmail)
    val appName = stringResource(R.string.app_name)

    val backupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                val json = onBuildBackupJson()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                } ?: error("Unable to open output stream")
            }.onSuccess {
                statusMessage = backupSuccessMsg
            }.onFailure {
                statusMessage = backupErrorMsg
            }
        }
    }

    val restoreLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                val raw = context.contentResolver.openInputStream(uri)?.use { input ->
                    input.bufferedReader(Charsets.UTF_8).readText()
                } ?: error("Unable to open input stream")
                onRestoreBackupJson(raw)
            }.onSuccess { count ->
                statusMessage = if (count != null) {
                    context.getString(R.string.settings_restore_success, count)
                } else {
                    restoreErrorMsg
                }
            }.onFailure {
                statusMessage = restoreErrorMsg
            }
        }
    }

    val exportFileLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                val text = onBuildReadableExport()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(text.toByteArray(Charsets.UTF_8))
                } ?: error("Unable to open output stream")
            }.onSuccess {
                statusMessage = backupSuccessMsg
            }.onFailure {
                statusMessage = backupErrorMsg
            }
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
                    IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (statusMessage != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = statusMessage.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { statusMessage = null }) {
                                Text(stringResource(R.string.action_close))
                            }
                        }
                    }
                }
            }

            // 1. Language Selection (AR / FR / EN / ES)
            item {
                SettingsCard(
                    icon = Icons.Outlined.Language,
                    title = stringResource(R.string.settings_language_title)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = prefs.language == lang,
                                onClick = { onSelectLanguage(lang) },
                                label = { Text("${lang.flag} ${lang.nativeLabel}") },
                                modifier = Modifier.testTag("lang_chip_${lang.code}")
                            )
                        }
                    }
                }
            }

            // 2. Theme Selection (System / Light / Dark)
            item {
                SettingsCard(
                    icon = Icons.Outlined.Palette,
                    title = stringResource(R.string.settings_theme_title)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = prefs.darkThemeOverride == null,
                            onClick = { onSetDarkThemeOverride(null) },
                            label = { Text(stringResource(R.string.theme_system)) }
                        )
                        FilterChip(
                            selected = prefs.darkThemeOverride == false,
                            onClick = { onSetDarkThemeOverride(false) },
                            label = { Text(stringResource(R.string.theme_light)) }
                        )
                        FilterChip(
                            selected = prefs.darkThemeOverride == true,
                            onClick = { onSetDarkThemeOverride(true) },
                            label = { Text(stringResource(R.string.theme_dark)) }
                        )
                    }
                }
            }

            // 3. Customizable Notifications & Sounds
            item {
                SettingsCard(
                    icon = Icons.Outlined.Notifications,
                    title = stringResource(R.string.settings_reminder_title)
                ) {
                    Text(
                        text = stringResource(R.string.settings_reminders_summary, prefs.enabledRemindersCount),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onOpenReminders,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("settings_open_reminders_button")
                    ) {
                        Text(stringResource(R.string.reminders_customize))
                    }
                }
            }

            // 4. Motivational Messages Toggle
            item {
                SettingsCard(
                    icon = Icons.Outlined.SentimentSatisfied,
                    title = stringResource(R.string.settings_motivational_title)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.settings_motivational_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f).padding(end = 12.dp)
                        )
                        Switch(
                            checked = prefs.motivationalMessagesEnabled,
                            onCheckedChange = onToggleMotivational,
                            modifier = Modifier.testTag("settings_motivational_switch")
                        )
                    }
                }
            }

            // 5. Step Counter Customization
            item {
                SettingsCard(
                    icon = Icons.AutoMirrored.Filled.DirectionsWalk,
                    title = stringResource(R.string.settings_steps_title)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.settings_steps_sensor_toggle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f).padding(end = 12.dp)
                        )
                        Switch(
                            checked = prefs.autoStepSensorEnabled,
                            onCheckedChange = onToggleAutoStepSensor,
                            modifier = Modifier.testTag("settings_step_sensor_switch")
                        )
                    }
                    Text(
                        text = stringResource(
                            R.string.settings_steps_config_summary,
                            prefs.defaultStepsGoal,
                            prefs.stepLengthCm
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedButton(
                        onClick = { showStepConfigDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("settings_edit_steps_config_button")
                    ) {
                        Text(stringResource(R.string.action_edit))
                    }
                }
            }

            // 6. Google AdMob Controls
            item {
                SettingsCard(
                    icon = Icons.Outlined.AdsClick,
                    title = stringResource(R.string.settings_ads_title)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (prefs.isSubscribed) {
                                stringResource(R.string.settings_ads_removed_for_pro)
                            } else {
                                stringResource(R.string.settings_ads_subtitle)
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f).padding(end = 12.dp)
                        )
                        Switch(
                            checked = prefs.adsEnabled && !prefs.isSubscribed,
                            enabled = !prefs.isSubscribed,
                            onCheckedChange = onToggleAds,
                            modifier = Modifier.testTag("settings_ads_switch")
                        )
                    }
                    if (AdMobConfig.isUsingTestAds) {
                        Text(
                            text = stringResource(R.string.app_info_test_ads_active),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }

            // 7. Yawmi AI Subscription Status & Management
            item {
                SettingsCard(
                    icon = Icons.Outlined.AutoAwesome,
                    title = stringResource(R.string.sub_section_title)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (prefs.isSubscribed) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (prefs.isSubscribed) stringResource(R.string.sub_status_active)
                                else stringResource(R.string.sub_status_free),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            if (prefs.isSubscribed && prefs.subscriptionSinceMillis > 0L) {
                                val dateStr = DateFormat.getDateInstance(DateFormat.MEDIUM)
                                    .format(Date(prefs.subscriptionSinceMillis))
                                Text(
                                    text = stringResource(R.string.sub_active_since, dateStr),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Text(
                                text = stringResource(R.string.sub_renewal_note),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onOpenSubscriptionPage,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).testTag("settings_open_sub_page_button")
                        ) {
                            Text(stringResource(R.string.sub_manage_plan_button, billingState.formattedPrice), maxLines = 1)
                        }
                        if (prefs.isSubscribed) {
                            OutlinedButton(
                                onClick = onManageSubscription,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(stringResource(R.string.sub_cancel_manage_button), maxLines = 1)
                            }
                        }
                    }
                }
            }

            // 8. Backup, Restore, Export & Delete Data
            item {
                SettingsCard(
                    icon = Icons.Outlined.Backup,
                    title = stringResource(R.string.settings_data_title)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { backupLauncher.launch("yawmi_backup.json") },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).testTag("settings_backup_button")
                        ) {
                            Icon(Icons.Outlined.Backup, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.settings_backup_action), maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { restoreLauncher.launch(arrayOf("application/json", "text/*")) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).testTag("settings_restore_button")
                        ) {
                            Icon(Icons.Outlined.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.settings_restore_action), maxLines = 1)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { exportFileLauncher.launch("yawmi_export.txt") },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).testTag("settings_export_file_button")
                        ) {
                            Icon(Icons.Outlined.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.settings_export_action), maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    val report = onBuildReadableExport()
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, appName)
                                        putExtra(Intent.EXTRA_TEXT, report)
                                    }
                                    runCatching {
                                        val chooser = Intent.createChooser(sendIntent, appName).apply {
                                            if (hostActivity !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                        hostActivity.startActivity(chooser)
                                    }
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).testTag("settings_share_export_button")
                        ) {
                            Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.settings_share_action), maxLines = 1)
                        }
                    }

                    OutlinedButton(
                        onClick = { showDeleteConfirm = true },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth().testTag("settings_delete_all_button")
                    ) {
                        Icon(Icons.Outlined.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.settings_delete_all_action))
                    }
                }
            }

            // 9. Privacy Policy, App Info & Contact Support
            item {
                SettingsCard(
                    icon = Icons.Outlined.Info,
                    title = stringResource(R.string.settings_about_title)
                ) {
                    Text(
                        text = stringResource(R.string.app_info_version, BuildConfig.VERSION_NAME),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showPrivacyDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).testTag("settings_privacy_button")
                        ) {
                            Icon(Icons.Outlined.PrivacyTip, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.app_info_privacy_title), maxLines = 1)
                        }
                        Button(
                            onClick = {
                                val mailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse("mailto:${prefs.supportEmail}")
                                    putExtra(Intent.EXTRA_SUBJECT, "$appName Support (v${BuildConfig.VERSION_NAME})")
                                }
                                runCatching {
                                    val chooser = Intent.createChooser(
                                        mailIntent,
                                        context.getString(R.string.settings_contact_support)
                                    ).apply {
                                        if (hostActivity !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                    hostActivity.startActivity(chooser)
                                }.onFailure {
                                    Toast.makeText(hostActivity, supportFallbackMsg, Toast.LENGTH_LONG).show()
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).testTag("settings_contact_support_button")
                        ) {
                            Icon(Icons.Outlined.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.settings_contact_support), maxLines = 1)
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(stringResource(R.string.settings_delete_confirm_title)) },
            text = { Text(stringResource(R.string.settings_delete_confirm_body)) },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteAllData()
                        showDeleteConfirm = false
                        statusMessage = deletedMsg
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("settings_delete_confirm_button")
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text(stringResource(R.string.app_info_privacy_title)) },
            text = { Text(stringResource(R.string.app_info_privacy_body)) },
            confirmButton = {
                Button(onClick = { showPrivacyDialog = false }) {
                    Text(stringResource(R.string.action_close))
                }
            }
        )
    }

    if (showStepConfigDialog) {
        StepConfigDialog(
            initialGoal = prefs.defaultStepsGoal,
            initialStrideCm = prefs.stepLengthCm,
            onDismiss = { showStepConfigDialog = false },
            onSave = { goal, stride ->
                onSaveStepConfig(goal, stride)
                showStepConfigDialog = false
            }
        )
    }
}

@Composable
private fun StepConfigDialog(
    initialGoal: Int,
    initialStrideCm: Int,
    onDismiss: () -> Unit,
    onSave: (Int, Int) -> Unit
) {
    var goalFloat by remember(initialGoal) {
        mutableFloatStateOf(initialGoal.toFloat().coerceIn(2000f, 25000f))
    }
    var strideFloat by remember(initialStrideCm) {
        mutableFloatStateOf(initialStrideCm.toFloat().coerceIn(50f, 100f))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_steps_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = stringResource(R.string.activity_steps_goal, (goalFloat.toInt() / 500) * 500),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Slider(
                    value = goalFloat,
                    onValueChange = { goalFloat = it },
                    valueRange = 2000f..25000f
                )
                Text(
                    text = stringResource(R.string.settings_stride_label, strideFloat.toInt()),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Slider(
                    value = strideFloat,
                    onValueChange = { strideFloat = it },
                    valueRange = 50f..100f
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val roundedGoal = ((goalFloat.toInt() / 500) * 500).coerceIn(500, 100_000)
                onSave(roundedGoal, strideFloat.toInt())
            }) {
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
private fun SettingsCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            content()
        }
    }
}

