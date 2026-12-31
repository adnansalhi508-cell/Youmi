package com.example.data

import android.content.Context
import android.content.res.Configuration
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Calendar
import java.util.Locale

enum class AppLanguage(
    val code: String,
    val nativeLabel: String,
    val flag: String,
    val isRtl: Boolean
) {
    ARABIC("ar", "العربية", "🇩🇿", true),
    FRENCH("fr", "Français", "🇫🇷", false),
    ENGLISH("en", "English", "🇬🇧", false),
    SPANISH("es", "Español", "🇪🇸", false);

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ARABIC
    }
}

enum class ActivityLevel(val storageValue: String) {
    BEGINNER("BEGINNER"),
    INTERMEDIATE("INTERMEDIATE"),
    ACTIVE("ACTIVE");

    companion object {
        fun fromStorage(value: String?): ActivityLevel =
            entries.firstOrNull { it.storageValue.equals(value, ignoreCase = true) } ?: INTERMEDIATE
    }
}

enum class ReminderType(
    val defaultHour: Int,
    val defaultMinute: Int
) {
    TASKS(9, 0),
    HABITS(20, 0),
    WORKOUTS(17, 30),
    WATER(11, 0),
    SLEEP(22, 30),
    STUDY(16, 0),
    DAILY_TIP(8, 0),
    DID_YOU_KNOW(13, 0);

    val requestCode: Int get() = 5000 + ordinal
    val notificationId: Int get() = 2000 + ordinal
}

enum class ReminderSoundPreset(val storageValue: String) {
    DEFAULT("DEFAULT"),
    SOFT("SOFT"),
    CHIME("CHIME"),
    NATURE("NATURE"),
    SILENT("SILENT");

    companion object {
        fun fromStorage(value: String?): ReminderSoundPreset =
            entries.firstOrNull { it.storageValue.equals(value, ignoreCase = true) } ?: DEFAULT
    }
}

data class ReminderConfig(
    val type: ReminderType,
    val enabled: Boolean = false,
    val hour: Int = type.defaultHour,
    val minute: Int = type.defaultMinute,
    val daysMask: Int = ALL_DAYS_MASK,
    val customMessage: String = "",
    val soundPreset: ReminderSoundPreset = ReminderSoundPreset.DEFAULT,
    val customSoundUri: String? = null
) {
    fun isDayEnabled(bitIndexMonToSun: Int): Boolean {
        if (bitIndexMonToSun !in 0..6) return false
        return (daysMask and (1 shl bitIndexMonToSun)) != 0
    }

    fun toggleDay(bitIndexMonToSun: Int): ReminderConfig {
        if (bitIndexMonToSun !in 0..6) return this
        val toggled = daysMask xor (1 shl bitIndexMonToSun)
        return copy(daysMask = toggled)
    }

    fun matchesCalendarDay(calendarDayOfWeek: Int): Boolean {
        val bit = when (calendarDayOfWeek) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            Calendar.SUNDAY -> 6
            else -> return false
        }
        return isDayEnabled(bit)
    }

    companion object {
        const val ALL_DAYS_MASK = 0b1111111

        fun defaults(): List<ReminderConfig> =
            ReminderType.entries.map { ReminderConfig(type = it) }
    }
}

private data class SerializedReminder(
    val type: String,
    val enabled: Boolean,
    val hour: Int,
    val minute: Int,
    val daysMask: Int,
    val customMessage: String,
    val soundPreset: String,
    val customSoundUri: String? = null
)

data class UserPreferences(
    val language: AppLanguage = AppLanguage.ARABIC,
    val adsEnabled: Boolean = true,
    val isSubscribed: Boolean = false,
    val subscriptionSinceMillis: Long = 0L,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 9,
    val reminderMinute: Int = 0,
    val reminders: List<ReminderConfig> = ReminderConfig.defaults(),
    val darkThemeOverride: Boolean? = null,
    val motivationalMessagesEnabled: Boolean = true,
    val autoStepSensorEnabled: Boolean = true,
    val defaultStepsGoal: Int = 8000,
    val stepLengthCm: Int = 76,
    val userAge: Int = 28,
    val activityLevel: ActivityLevel = ActivityLevel.INTERMEDIATE,
    val supportEmail: String = DEFAULT_SUPPORT_EMAIL
) {
    /** Ads only appear when the user leaves ads enabled AND does not have an active subscription. */
    val shouldShowAds: Boolean
        get() = shouldShowAdsFor(adsEnabled = adsEnabled, isSubscribed = isSubscribed)

    val enabledRemindersCount: Int
        get() = reminders.count { it.enabled }

    fun reminderFor(type: ReminderType): ReminderConfig =
        reminders.firstOrNull { it.type == type } ?: ReminderConfig(type = type)

    companion object {
        const val DEFAULT_SUPPORT_EMAIL = "salhytwfyq376@gmail.com"

        fun shouldShowAdsFor(adsEnabled: Boolean, isSubscribed: Boolean): Boolean =
            adsEnabled && !isSubscribed
    }
}

class AppPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(readCurrent())
    val state: StateFlow<UserPreferences> = _state.asStateFlow()

    private fun readCurrent(): UserPreferences {
        val lang = AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, AppLanguage.ARABIC.code))
        val adsEnabled = prefs.getBoolean(KEY_ADS_ENABLED, true)
        val isSubscribed = prefs.getBoolean(KEY_IS_SUBSCRIBED, false)
        val subscriptionSince = prefs.getLong(KEY_SUBSCRIPTION_SINCE, 0L)
        val reminderEnabled = prefs.getBoolean(KEY_REMINDER_ENABLED, false)
        val reminderHour = prefs.getInt(KEY_REMINDER_HOUR, 9).coerceIn(0, 23)
        val reminderMinute = prefs.getInt(KEY_REMINDER_MINUTE, 0).coerceIn(0, 59)
        val darkOverride = if (prefs.contains(KEY_DARK_OVERRIDE)) {
            prefs.getBoolean(KEY_DARK_OVERRIDE, false)
        } else {
            null
        }
        val motivational = prefs.getBoolean(KEY_MOTIVATIONAL_ENABLED, true)
        val autoSensor = prefs.getBoolean(KEY_AUTO_STEP_SENSOR, true)
        val stepsGoal = prefs.getInt(KEY_DEFAULT_STEPS_GOAL, 8000).coerceIn(500, 100_000)
        val stepLen = prefs.getInt(KEY_STEP_LENGTH_CM, 76).coerceIn(40, 120)
        val age = prefs.getInt(KEY_USER_AGE, 28).coerceIn(8, 110)
        val level = ActivityLevel.fromStorage(prefs.getString(KEY_ACTIVITY_LEVEL, ActivityLevel.INTERMEDIATE.storageValue))
        val remindersJson = prefs.getString(KEY_REMINDERS_JSON, null)
        val reminders = parseRemindersJson(remindersJson) ?: ReminderConfig.defaults().map { cfg ->
            if (cfg.type == ReminderType.TASKS) {
                cfg.copy(enabled = reminderEnabled, hour = reminderHour, minute = reminderMinute)
            } else cfg
        }

        return UserPreferences(
            language = lang,
            adsEnabled = adsEnabled,
            isSubscribed = isSubscribed,
            subscriptionSinceMillis = subscriptionSince,
            reminderEnabled = reminders.any { it.enabled },
            reminderHour = reminderHour,
            reminderMinute = reminderMinute,
            reminders = reminders,
            darkThemeOverride = darkOverride,
            motivationalMessagesEnabled = motivational,
            autoStepSensorEnabled = autoSensor,
            defaultStepsGoal = stepsGoal,
            stepLengthCm = stepLen,
            userAge = age,
            activityLevel = level
        )
    }

    fun setLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
        _state.value = _state.value.copy(language = language)
    }

    fun setAdsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ADS_ENABLED, enabled).apply()
        _state.value = _state.value.copy(adsEnabled = enabled)
    }

    fun setSubscribed(subscribed: Boolean) {
        val currentSince = _state.value.subscriptionSinceMillis
        val nextSince = when {
            subscribed && currentSince <= 0L -> System.currentTimeMillis()
            !subscribed -> 0L
            else -> currentSince
        }
        prefs.edit()
            .putBoolean(KEY_IS_SUBSCRIBED, subscribed)
            .putLong(KEY_SUBSCRIPTION_SINCE, nextSince)
            .apply()
        _state.value = _state.value.copy(
            isSubscribed = subscribed,
            subscriptionSinceMillis = nextSince
        )
    }

    fun setReminderEnabled(enabled: Boolean) {
        val currentTasks = _state.value.reminderFor(ReminderType.TASKS)
        saveReminder(currentTasks.copy(enabled = enabled))
        prefs.edit().putBoolean(KEY_REMINDER_ENABLED, enabled).apply()
    }

    fun setReminderTime(hour: Int, minute: Int) {
        val h = hour.coerceIn(0, 23)
        val m = minute.coerceIn(0, 59)
        prefs.edit()
            .putInt(KEY_REMINDER_HOUR, h)
            .putInt(KEY_REMINDER_MINUTE, m)
            .apply()
        val currentTasks = _state.value.reminderFor(ReminderType.TASKS)
        saveReminder(currentTasks.copy(hour = h, minute = m))
        _state.value = _state.value.copy(reminderHour = h, reminderMinute = m)
    }

    fun saveReminder(updated: ReminderConfig) {
        val normalized = updated.copy(
            hour = updated.hour.coerceIn(0, 23),
            minute = updated.minute.coerceIn(0, 59),
            daysMask = updated.daysMask and ReminderConfig.ALL_DAYS_MASK,
            customMessage = updated.customMessage.take(180)
        )
        val list = _state.value.reminders.map { if (it.type == normalized.type) normalized else it }
        val json = encodeRemindersJson(list)
        val editor = prefs.edit().putString(KEY_REMINDERS_JSON, json)
        if (normalized.type == ReminderType.TASKS) {
            editor
                .putBoolean(KEY_REMINDER_ENABLED, normalized.enabled)
                .putInt(KEY_REMINDER_HOUR, normalized.hour)
                .putInt(KEY_REMINDER_MINUTE, normalized.minute)
        }
        editor.apply()
        _state.value = _state.value.copy(
            reminders = list,
            reminderEnabled = list.any { it.enabled },
            reminderHour = if (normalized.type == ReminderType.TASKS) normalized.hour else _state.value.reminderHour,
            reminderMinute = if (normalized.type == ReminderType.TASKS) normalized.minute else _state.value.reminderMinute
        )
    }

    fun setDarkThemeOverride(isDark: Boolean?) {
        val editor = prefs.edit()
        if (isDark == null) {
            editor.remove(KEY_DARK_OVERRIDE)
        } else {
            editor.putBoolean(KEY_DARK_OVERRIDE, isDark)
        }
        editor.apply()
        _state.value = _state.value.copy(darkThemeOverride = isDark)
    }

    fun setMotivationalMessagesEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_MOTIVATIONAL_ENABLED, enabled).apply()
        _state.value = _state.value.copy(motivationalMessagesEnabled = enabled)
    }

    fun setAutoStepSensorEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_STEP_SENSOR, enabled).apply()
        _state.value = _state.value.copy(autoStepSensorEnabled = enabled)
    }

    fun setStepCounterConfig(defaultStepsGoal: Int, stepLengthCm: Int) {
        val goal = defaultStepsGoal.coerceIn(500, 100_000)
        val stride = stepLengthCm.coerceIn(40, 120)
        prefs.edit()
            .putInt(KEY_DEFAULT_STEPS_GOAL, goal)
            .putInt(KEY_STEP_LENGTH_CM, stride)
            .apply()
        _state.value = _state.value.copy(defaultStepsGoal = goal, stepLengthCm = stride)
    }

    fun setUserFitnessProfile(age: Int, level: ActivityLevel) {
        val safeAge = age.coerceIn(8, 110)
        prefs.edit()
            .putInt(KEY_USER_AGE, safeAge)
            .putString(KEY_ACTIVITY_LEVEL, level.storageValue)
            .apply()
        _state.value = _state.value.copy(userAge = safeAge, activityLevel = level)
    }

    fun applyRestoredPreferences(
        languageCode: String?,
        adsEnabled: Boolean?,
        motivationalEnabled: Boolean?,
        autoStepSensorEnabled: Boolean?,
        defaultStepsGoal: Int?,
        stepLengthCm: Int?,
        userAge: Int?,
        activityLevel: String?,
        remindersJson: String?
    ) {
        val editor = prefs.edit()
        var next = _state.value
        if (!languageCode.isNullOrBlank()) {
            val lang = AppLanguage.fromCode(languageCode)
            editor.putString(KEY_LANGUAGE, lang.code)
            next = next.copy(language = lang)
        }
        if (adsEnabled != null) {
            editor.putBoolean(KEY_ADS_ENABLED, adsEnabled)
            next = next.copy(adsEnabled = adsEnabled)
        }
        if (motivationalEnabled != null) {
            editor.putBoolean(KEY_MOTIVATIONAL_ENABLED, motivationalEnabled)
            next = next.copy(motivationalMessagesEnabled = motivationalEnabled)
        }
        if (autoStepSensorEnabled != null) {
            editor.putBoolean(KEY_AUTO_STEP_SENSOR, autoStepSensorEnabled)
            next = next.copy(autoStepSensorEnabled = autoStepSensorEnabled)
        }
        if (defaultStepsGoal != null) {
            val g = defaultStepsGoal.coerceIn(500, 100_000)
            editor.putInt(KEY_DEFAULT_STEPS_GOAL, g)
            next = next.copy(defaultStepsGoal = g)
        }
        if (stepLengthCm != null) {
            val s = stepLengthCm.coerceIn(40, 120)
            editor.putInt(KEY_STEP_LENGTH_CM, s)
            next = next.copy(stepLengthCm = s)
        }
        if (userAge != null) {
            val a = userAge.coerceIn(8, 110)
            editor.putInt(KEY_USER_AGE, a)
            next = next.copy(userAge = a)
        }
        if (!activityLevel.isNullOrBlank()) {
            val lvl = ActivityLevel.fromStorage(activityLevel)
            editor.putString(KEY_ACTIVITY_LEVEL, lvl.storageValue)
            next = next.copy(activityLevel = lvl)
        }
        if (!remindersJson.isNullOrBlank()) {
            parseRemindersJson(remindersJson)?.let { parsed ->
                editor.putString(KEY_REMINDERS_JSON, encodeRemindersJson(parsed))
                next = next.copy(
                    reminders = parsed,
                    reminderEnabled = parsed.any { it.enabled }
                )
            }
        }
        editor.apply()
        _state.value = next
    }

    fun exportRemindersJson(): String = encodeRemindersJson(_state.value.reminders)

    fun resetNonBillingPreferences() {
        val currentSub = _state.value.isSubscribed
        val currentSince = _state.value.subscriptionSinceMillis
        val currentLang = _state.value.language
        prefs.edit().clear()
            .putString(KEY_LANGUAGE, currentLang.code)
            .putBoolean(KEY_IS_SUBSCRIBED, currentSub)
            .putLong(KEY_SUBSCRIPTION_SINCE, currentSince)
            .apply()
        _state.value = UserPreferences(
            language = currentLang,
            isSubscribed = currentSub,
            subscriptionSinceMillis = currentSince
        )
    }

    companion object {
        private const val PREFS_NAME = "yawmi_preferences"
        private const val KEY_LANGUAGE = "language_code"
        private const val KEY_ADS_ENABLED = "ads_enabled"
        private const val KEY_IS_SUBSCRIBED = "is_subscribed"
        private const val KEY_SUBSCRIPTION_SINCE = "subscription_since_millis"
        private const val KEY_REMINDER_ENABLED = "reminder_enabled"
        private const val KEY_REMINDER_HOUR = "reminder_hour"
        private const val KEY_REMINDER_MINUTE = "reminder_minute"
        private const val KEY_REMINDERS_JSON = "reminders_json_v1"
        private const val KEY_DARK_OVERRIDE = "dark_theme_override"
        private const val KEY_MOTIVATIONAL_ENABLED = "motivational_messages_enabled"
        private const val KEY_AUTO_STEP_SENSOR = "auto_step_sensor_enabled"
        private const val KEY_DEFAULT_STEPS_GOAL = "default_steps_goal"
        private const val KEY_STEP_LENGTH_CM = "step_length_cm"
        private const val KEY_USER_AGE = "user_age"
        private const val KEY_ACTIVITY_LEVEL = "activity_level"

        private val moshi: Moshi by lazy {
            Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
        }
        private val remindersListType by lazy {
            Types.newParameterizedType(List::class.java, SerializedReminder::class.java)
        }
        private val remindersAdapter by lazy {
            moshi.adapter<List<SerializedReminder>>(remindersListType)
        }

        fun encodeRemindersJson(reminders: List<ReminderConfig>): String {
            val serialized = reminders.map {
                SerializedReminder(
                    type = it.type.name,
                    enabled = it.enabled,
                    hour = it.hour,
                    minute = it.minute,
                    daysMask = it.daysMask,
                    customMessage = it.customMessage,
                    soundPreset = it.soundPreset.storageValue,
                    customSoundUri = it.customSoundUri
                )
            }
            return remindersAdapter.toJson(serialized)
        }

        fun parseRemindersJson(json: String?): List<ReminderConfig>? {
            if (json.isNullOrBlank()) return null
            return runCatching {
                val parsed = remindersAdapter.fromJson(json) ?: return null
                val byType = parsed.mapNotNull { item ->
                    val type = ReminderType.entries.firstOrNull { it.name == item.type } ?: return@mapNotNull null
                    type to ReminderConfig(
                        type = type,
                        enabled = item.enabled,
                        hour = item.hour.coerceIn(0, 23),
                        minute = item.minute.coerceIn(0, 59),
                        daysMask = item.daysMask and ReminderConfig.ALL_DAYS_MASK,
                        customMessage = item.customMessage.take(180),
                        soundPreset = ReminderSoundPreset.fromStorage(item.soundPreset),
                        customSoundUri = item.customSoundUri
                    )
                }.toMap()
                ReminderType.entries.map { type -> byType[type] ?: ReminderConfig(type = type) }
            }.getOrNull()
        }

        fun createLocalizedContext(base: Context, language: AppLanguage): Context {
            val locale = Locale.forLanguageTag(language.code)
            val config = Configuration(base.resources.configuration)
            config.setLocale(locale)
            config.setLayoutDirection(locale)
            return base.createConfigurationContext(config)
        }
    }
}

