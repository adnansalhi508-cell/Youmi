package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AppPreferences
import com.example.data.DailyTipsData
import com.example.data.DateHelper
import com.example.data.DidYouKnowData
import com.example.data.ReminderConfig
import com.example.data.ReminderSoundPreset
import com.example.data.ReminderType
import java.util.Calendar

object ReminderScheduler {
    const val EXTRA_REMINDER_TYPE = "extra_reminder_type"
    const val EXTRA_IS_TEST = "extra_is_test"

    fun scheduleDailyReminder(context: Context, hour: Int, minute: Int) {
        val cfg = ReminderConfig(
            type = ReminderType.TASKS,
            enabled = true,
            hour = hour.coerceIn(0, 23),
            minute = minute.coerceIn(0, 59)
        )
        scheduleReminder(context, cfg)
    }

    fun cancelDailyReminder(context: Context) {
        cancelReminder(context, ReminderType.TASKS)
    }

    fun scheduleReminder(context: Context, config: ReminderConfig) {
        if (!config.enabled) {
            cancelReminder(context, config.type)
            return
        }
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_REMINDER_TYPE, config.type.name)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            config.type.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val trigger = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, config.hour.coerceIn(0, 23))
            set(Calendar.MINUTE, config.minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            trigger.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    fun cancelReminder(context: Context, type: ReminderType) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_REMINDER_TYPE, type.name)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            type.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    fun rescheduleAll(context: Context, reminders: List<ReminderConfig>) {
        reminders.forEach { cfg ->
            if (cfg.enabled) scheduleReminder(context, cfg)
            else cancelReminder(context, cfg.type)
        }
    }

    fun cancelAll(context: Context) {
        ReminderType.entries.forEach { cancelReminder(context, it) }
    }

    private fun resolveSoundUri(preset: ReminderSoundPreset, customSoundUri: String?): Uri? {
        if (!customSoundUri.isNullOrBlank()) {
            return runCatching { Uri.parse(customSoundUri) }.getOrNull()
        }
        return when (preset) {
            ReminderSoundPreset.DEFAULT -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            ReminderSoundPreset.SOFT -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            ReminderSoundPreset.CHIME -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            ReminderSoundPreset.NATURE -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            ReminderSoundPreset.SILENT -> null
        }
    }

    private fun channelIdFor(preset: ReminderSoundPreset, customSoundUri: String?): String =
        if (!customSoundUri.isNullOrBlank()) {
            "yawmi_rem_custom_${(customSoundUri.hashCode() and 0x7fffffff)}"
        } else {
            "yawmi_rem_${preset.storageValue.lowercase()}"
        }

    fun ensureChannel(
        context: Context,
        localizedContext: Context,
        preset: ReminderSoundPreset,
        customSoundUri: String?
    ): String {
        val channelId = channelIdFor(preset, customSoundUri)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return channelId
            if (manager.getNotificationChannel(channelId) != null) return channelId

            val importance = if (preset == ReminderSoundPreset.SILENT && customSoundUri.isNullOrBlank()) {
                NotificationManager.IMPORTANCE_LOW
            } else {
                NotificationManager.IMPORTANCE_DEFAULT
            }

            val channelName = when {
                !customSoundUri.isNullOrBlank() -> localizedContext.getString(R.string.notification_channel_custom)
                preset == ReminderSoundPreset.SILENT -> localizedContext.getString(R.string.sound_preset_silent)
                preset == ReminderSoundPreset.CHIME -> localizedContext.getString(R.string.sound_preset_chime)
                preset == ReminderSoundPreset.NATURE -> localizedContext.getString(R.string.sound_preset_nature)
                preset == ReminderSoundPreset.SOFT -> localizedContext.getString(R.string.sound_preset_soft)
                else -> localizedContext.getString(R.string.notification_channel_name)
            }

            val channel = NotificationChannel(channelId, channelName, importance).apply {
                description = localizedContext.getString(R.string.notification_channel_desc)
                val uri = resolveSoundUri(preset, customSoundUri)
                if (uri == null) {
                    setSound(null, null)
                    enableVibration(false)
                } else {
                    val attrs = AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                    setSound(uri, attrs)
                    enableVibration(preset != ReminderSoundPreset.SOFT)
                }
            }
            manager.createNotificationChannel(channel)
        }
        return channelId
    }

    fun showReminderNotification(
        context: Context,
        type: ReminderType = ReminderType.TASKS,
        isTest: Boolean = false
    ) {
        val prefs = AppPreferences(context).state.value
        val config = prefs.reminderFor(type)
        if (!isTest) {
            if (!config.enabled) return
            val today = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
            if (!config.matchesCalendarDay(today)) return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val localized = AppPreferences.createLocalizedContext(context, prefs.language)
        val channelId = ensureChannel(context, localized, config.soundPreset, config.customSoundUri)
        val title = localized.getString(titleResFor(type))
        val body = buildNotificationBody(localized, prefs.language.code, config)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            type.requestCode,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val soundUri = resolveSoundUri(config.soundPreset, config.customSoundUri)
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(
                if (config.soundPreset == ReminderSoundPreset.SILENT && config.customSoundUri.isNullOrBlank()) {
                    NotificationCompat.PRIORITY_LOW
                } else {
                    NotificationCompat.PRIORITY_DEFAULT
                }
            )
            .setContentIntent(contentIntent)
            .setAutoCancel(true)

        if (soundUri != null) {
            builder.setSound(soundUri)
        } else {
            builder.setSilent(true)
        }

        runCatching {
            NotificationManagerCompat.from(context).notify(type.notificationId, builder.build())
        }
    }

    private fun buildNotificationBody(
        localized: Context,
        languageCode: String,
        config: ReminderConfig
    ): String {
        val custom = config.customMessage.trim()
        if (custom.isNotEmpty()) return custom
        val todayKey = DateHelper.todayKey()
        return when (config.type) {
            ReminderType.TASKS -> localized.getString(R.string.notification_daily_body)
            ReminderType.HABITS -> localized.getString(R.string.notification_habits_body)
            ReminderType.WORKOUTS -> localized.getString(R.string.notification_workouts_body)
            ReminderType.WATER -> localized.getString(R.string.notification_water_body)
            ReminderType.SLEEP -> localized.getString(R.string.notification_sleep_body)
            ReminderType.STUDY -> localized.getString(R.string.notification_study_body)
            ReminderType.DAILY_TIP -> DailyTipsData.tipOfTheDay(todayKey, languageCode).title
            ReminderType.DID_YOU_KNOW -> DidYouKnowData.factOfTheDay(todayKey, languageCode).title
        }
    }

    private fun titleResFor(type: ReminderType): Int = when (type) {
        ReminderType.TASKS -> R.string.reminder_type_tasks
        ReminderType.HABITS -> R.string.reminder_type_habits
        ReminderType.WORKOUTS -> R.string.reminder_type_workouts
        ReminderType.WATER -> R.string.reminder_type_water
        ReminderType.SLEEP -> R.string.reminder_type_sleep
        ReminderType.STUDY -> R.string.reminder_type_study
        ReminderType.DAILY_TIP -> R.string.reminder_type_daily_tip
        ReminderType.DID_YOU_KNOW -> R.string.reminder_type_did_you_know
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val typeName = intent?.getStringExtra(ReminderScheduler.EXTRA_REMINDER_TYPE)
        val type = ReminderType.entries.firstOrNull { it.name == typeName } ?: ReminderType.TASKS
        val isTest = intent?.getBooleanExtra(ReminderScheduler.EXTRA_IS_TEST, false) ?: false
        ReminderScheduler.showReminderNotification(context, type = type, isTest = isTest)
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return
        val prefs = AppPreferences(context).state.value
        ReminderScheduler.rescheduleAll(context, prefs.reminders)
    }
}

