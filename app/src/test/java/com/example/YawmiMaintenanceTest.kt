package com.example

import com.example.ads.AdMobConfig
import com.example.data.ActivityLevel
import com.example.data.AppLanguage
import com.example.data.AppPreferences
import com.example.data.DailyHabit
import com.example.data.DailyMood
import com.example.data.DailySnapshot
import com.example.data.DailyTask
import com.example.data.DailyTipsData
import com.example.data.DailyWorkout
import com.example.data.DateHelper
import com.example.data.DidYouKnowData
import com.example.data.ExerciseLibraryData
import com.example.data.FactCategory
import com.example.data.HabitLog
import com.example.data.JournalEntry
import com.example.data.QuickNote
import com.example.data.ReminderConfig
import com.example.data.ReminderSoundPreset
import com.example.data.ReminderType
import com.example.data.StepCounterManager
import com.example.data.TipCategory
import com.example.data.UserPreferences
import com.example.data.WeeklySummary
import com.example.data.WorkoutCategory
import com.example.data.YawmiBackupManager
import com.example.data.YawmiBackupPayload
import com.example.tools.CalculatorEvaluator
import com.example.ui.HabitWithStatus
import com.example.ui.YawmiUiState
import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class YawmiMaintenanceTest {

    @Test
    fun shiftDateKey_handlesDayAndMonthBoundaries() {
        assertEquals("2026-12-31", DateHelper.shiftDateKey("2026-12-30", 1))
        assertEquals("2027-01-01", DateHelper.shiftDateKey("2026-12-31", 1))
        assertEquals("2026-12-30", DateHelper.shiftDateKey("2026-12-31", -1))
    }

    @Test
    fun lastSevenDaysEnding_returnsSevenOrderedDays() {
        val days = DateHelper.lastSevenDaysEnding("2026-12-30")
        assertEquals(7, days.size)
        assertEquals("2026-12-24", days.first())
        assertEquals("2026-12-30", days.last())
    }

    @Test
    fun calculateStreak_countsConsecutiveDaysAndPreservesYesterdayStreak() {
        val dates = setOf("2026-12-27", "2026-12-28", "2026-12-29")
        assertEquals(3, DateHelper.calculateStreak(dates, "2026-12-30"))
        assertEquals(3, DateHelper.calculateStreak(dates, "2026-12-29"))
        assertEquals(0, DateHelper.calculateStreak(emptySet(), "2026-12-30"))
    }

    @Test
    fun stepEstimates_clampNegativeAndComputeAccurately() {
        assertEquals(0, StepCounterManager.estimateCaloriesFromSteps(-500))
        assertEquals(0.0, StepCounterManager.estimateDistanceKm(-500), 0.0001)
        assertEquals(400, StepCounterManager.estimateCaloriesFromSteps(10_000))
        assertEquals(7.6, StepCounterManager.estimateDistanceKm(10_000), 0.0001)
    }

    @Test
    fun uiState_computesTotalCaloriesAndOverallProgress() {
        val state = YawmiUiState(
            selectedDateKey = "2026-12-30",
            todayKey = "2026-12-30",
            tasks = listOf(
                DailyTask(id = 1, dateKey = "2026-12-30", title = "A", isCompleted = true),
                DailyTask(id = 2, dateKey = "2026-12-30", title = "B", isCompleted = false)
            ),
            habits = listOf(
                HabitWithStatus(
                    habit = DailyHabit(id = 1, name = "Read"),
                    isCompletedOnSelectedDate = true,
                    streak = 2,
                    lastSevenDaysCompleted = emptyList()
                )
            ),
            workouts = listOf(
                DailyWorkout(
                    id = 1,
                    dateKey = "2026-12-30",
                    title = "Walk",
                    category = WorkoutCategory.WALK.storageValue,
                    durationMinutes = 30,
                    caloriesBurned = 150,
                    isCompleted = true
                ),
                DailyWorkout(
                    id = 2,
                    dateKey = "2026-12-30",
                    title = "Run",
                    category = WorkoutCategory.RUN.storageValue,
                    durationMinutes = 20,
                    caloriesBurned = 200,
                    isCompleted = false
                )
            ),
            snapshot = DailySnapshot(dateKey = "2026-12-30", stepsCount = 5_000, stepsGoal = 10_000, caloriesGoal = 500)
        )

        assertEquals(200, state.caloriesFromSteps)
        assertEquals(150, state.caloriesFromWorkouts)
        assertEquals(350, state.totalCaloriesBurned)
        assertEquals(0.5f, state.stepsProgress, 0.001f)
        assertEquals(0.7f, state.caloriesProgress, 0.001f)
        assertEquals(0.6f, state.overallProgress, 0.001f) // 3 of 5 completed
        assertTrue(state.isViewingToday)
    }

    @Test
    fun adMobConfig_defaultsToOfficialGoogleTestIds() {
        assertTrue(AdMobConfig.isUsingTestAds)
        assertEquals(AdMobConfig.TEST_APP_ID, AdMobConfig.appId)
        assertEquals(AdMobConfig.TEST_BANNER_AD_UNIT_ID, AdMobConfig.bannerAdUnitId)
        assertEquals(AdMobConfig.TEST_INTERSTITIAL_AD_UNIT_ID, AdMobConfig.interstitialAdUnitId)
    }

    @Test
    fun adMobConfig_enforcesInterstitialCooldownAndMinimumActions() {
        val cooldown = 300_000L
        assertFalse(AdMobConfig.canShowInterstitial(0L, 1_000L, completedActionCount = 1, cooldownMs = cooldown))
        assertTrue(AdMobConfig.canShowInterstitial(0L, 1_000L, completedActionCount = 2, cooldownMs = cooldown))
        assertFalse(AdMobConfig.canShowInterstitial(1_000L, 250_000L, completedActionCount = 5, cooldownMs = cooldown))
        assertTrue(AdMobConfig.canShowInterstitial(1_000L, 301_000L, completedActionCount = 5, cooldownMs = cooldown))
    }

    @Test
    fun calculatorEvaluator_handlesPrecedenceParenthesesDecimalsPercentAndErrors() {
        val precedence = CalculatorEvaluator.evaluate("2+3×4") as CalculatorEvaluator.EvalResult.Success
        assertEquals("14", precedence.formatted)

        val parens = CalculatorEvaluator.evaluate("(2+3)×4") as CalculatorEvaluator.EvalResult.Success
        assertEquals("20", parens.formatted)

        val decimals = CalculatorEvaluator.evaluate("7.5÷2") as CalculatorEvaluator.EvalResult.Success
        assertEquals("3.75", decimals.formatted)

        val percent = CalculatorEvaluator.evaluate("200×15%") as CalculatorEvaluator.EvalResult.Success
        assertEquals("30", percent.formatted)

        assertTrue(CalculatorEvaluator.evaluate("10÷0") is CalculatorEvaluator.EvalResult.Error)
        assertTrue(CalculatorEvaluator.evaluate("") is CalculatorEvaluator.EvalResult.Error)
        assertTrue(CalculatorEvaluator.evaluate("(2+3") is CalculatorEvaluator.EvalResult.Error)
    }

    @Test
    fun userPreferences_hidesAdsWhenDisabledOrSubscribed() {
        assertTrue(UserPreferences.shouldShowAdsFor(adsEnabled = true, isSubscribed = false))
        assertFalse(UserPreferences.shouldShowAdsFor(adsEnabled = false, isSubscribed = false))
        assertFalse(UserPreferences.shouldShowAdsFor(adsEnabled = true, isSubscribed = true))
        assertFalse(UserPreferences.shouldShowAdsFor(adsEnabled = false, isSubscribed = true))
    }

    @Test
    fun dateHelper_localizesDatesWeekdaysAndQuotesAcrossFourLanguages() {
        val dateKey = "2026-12-30"
        val arDate = DateHelper.formatArabicFullDate(dateKey, AppLanguage.ARABIC.code)
        val frDate = DateHelper.formatArabicFullDate(dateKey, AppLanguage.FRENCH.code)
        val enDate = DateHelper.formatArabicFullDate(dateKey, AppLanguage.ENGLISH.code)
        val esDate = DateHelper.formatArabicFullDate(dateKey, AppLanguage.SPANISH.code)

        assertTrue(arDate.contains("ديسمبر"))
        assertTrue(frDate.contains("décembre"))
        assertTrue(enDate.contains("December"))
        assertTrue(esDate.contains("diciembre"))

        val quotes = AppLanguage.entries.map { DateHelper.quoteForDate(dateKey, it.code) }
        assertTrue(quotes.all { it.text.isNotBlank() && it.author.isNotBlank() })
        assertNotEquals(quotes[0].text, quotes[2].text)

        assertTrue(DateHelper.shortWeekdayLetter(dateKey, "fr").isNotBlank())
        assertTrue(DateHelper.shortWeekdayLetter(dateKey, "en").isNotBlank())
        assertTrue(DateHelper.shortWeekdayLetter(dateKey, "es").isNotBlank())
        assertTrue(AppLanguage.ARABIC.isRtl)
        assertFalse(AppLanguage.FRENCH.isRtl)
        assertFalse(AppLanguage.ENGLISH.isRtl)
        assertFalse(AppLanguage.SPANISH.isRtl)
    }

    @Test
    fun weeklySummary_aggregatesSevenDaysTotalsAndDominantMood() {
        val summary = WeeklySummary.compute(
            endDateKey = "2026-12-30",
            tasks = listOf(
                DailyTask(id = 1, dateKey = "2026-12-28", title = "T1", isCompleted = true),
                DailyTask(id = 2, dateKey = "2026-12-30", title = "T2", isCompleted = false),
                DailyTask(id = 3, dateKey = "2026-12-01", title = "Old", isCompleted = true)
            ),
            habitLogs = listOf(
                HabitLog(habitId = 1, dateKey = "2026-12-29"),
                HabitLog(habitId = 1, dateKey = "2026-12-30"),
                HabitLog(habitId = 1, dateKey = "2026-11-01")
            ),
            workouts = listOf(
                DailyWorkout(id = 1, dateKey = "2026-12-30", title = "Run", caloriesBurned = 250, isCompleted = true),
                DailyWorkout(id = 2, dateKey = "2026-12-29", title = "Walk", caloriesBurned = 100, isCompleted = false)
            ),
            snapshots = listOf(
                DailySnapshot(dateKey = "2026-12-28", stepsCount = 3_000, waterCups = 5, mood = DailyMood.CALM.storageValue),
                DailySnapshot(dateKey = "2026-12-29", stepsCount = 4_000, waterCups = 7, mood = DailyMood.HAPPY.storageValue),
                DailySnapshot(dateKey = "2026-12-30", stepsCount = 7_000, waterCups = 6, mood = DailyMood.HAPPY.storageValue)
            ),
            journalEntries = listOf(
                JournalEntry(dateKey = "2026-12-30", content = "Great day"),
                JournalEntry(dateKey = "2026-12-10", content = "Outside range")
            ),
            bestStreak = 4
        )

        assertEquals(7, summary.dailyPoints.size)
        assertEquals(1, summary.completedTasks)
        assertEquals(2, summary.totalTasks)
        assertEquals(2, summary.totalHabitCheckins)
        assertEquals(4, summary.bestStreak)
        assertEquals(14_000, summary.totalSteps)
        assertEquals(2_000, summary.averageStepsPerDay)
        // 14,000 steps -> 560 kcal + 250 completed workout kcal
        assertEquals(810, summary.totalCaloriesBurned)
        assertEquals(1, summary.completedWorkouts)
        assertEquals(18, summary.totalWaterCups)
        assertEquals(1, summary.journalEntriesCount)
        assertEquals(DailyMood.HAPPY, summary.dominantMood)
    }

    @Test
    fun dailyTipsData_returnsLocalizedTipsAcrossFourLanguagesAndCategories() {
        val dateKey = "2026-12-30"
        val arTip = DailyTipsData.tipOfTheDay(dateKey, "ar")
        val frTip = DailyTipsData.tipOfTheDay(dateKey, "fr")
        val enTip = DailyTipsData.tipOfTheDay(dateKey, "en")
        val esTip = DailyTipsData.tipOfTheDay(dateKey, "es")

        assertEquals(arTip.id, frTip.id)
        assertEquals(arTip.id, enTip.id)
        assertEquals(arTip.id, esTip.id)
        assertTrue(listOf(arTip, frTip, enTip, esTip).all { it.title.isNotBlank() && it.body.isNotBlank() })
        assertNotEquals(arTip.title, enTip.title)

        TipCategory.entries.forEach { category ->
            val filtered = DailyTipsData.tipsByCategory("en", category)
            assertTrue(filtered.isNotEmpty())
            assertTrue(filtered.all { it.category == category })
        }
    }

    @Test
    fun didYouKnowData_returnsLocalizedFactsAcrossFourLanguagesAndCategories() {
        val dateKey = "2026-12-30"
        val arFact = DidYouKnowData.factOfTheDay(dateKey, "ar")
        val frFact = DidYouKnowData.factOfTheDay(dateKey, "fr")
        val enFact = DidYouKnowData.factOfTheDay(dateKey, "en")
        val esFact = DidYouKnowData.factOfTheDay(dateKey, "es")

        assertEquals(arFact.id, frFact.id)
        assertEquals(arFact.id, enFact.id)
        assertEquals(arFact.id, esFact.id)
        assertTrue(listOf(arFact, frFact, enFact, esFact).all { it.title.isNotBlank() && it.body.isNotBlank() && it.emoji.isNotBlank() })

        FactCategory.entries.forEach { category ->
            val filtered = DidYouKnowData.factsByCategory("fr", category)
            assertTrue(filtered.isNotEmpty())
            assertTrue(filtered.all { it.category == category })
        }
    }

    @Test
    fun exerciseLibraryData_personalizesIntensityForAgeAndActivityLevel() {
        val squats = ExerciseLibraryData.allExercises("en").first { it.id == 3 }
        val seniorBeginner = ExerciseLibraryData.personalizeFor(squats, userAge = 65, activityLevel = ActivityLevel.BEGINNER, languageCode = "en")
        val adultActive = ExerciseLibraryData.personalizeFor(squats, userAge = 28, activityLevel = ActivityLevel.ACTIVE, languageCode = "en")

        assertTrue(seniorBeginner.recommendedMinutes < adultActive.recommendedMinutes)
        assertTrue(seniorBeginner.recommendedCalories < adultActive.recommendedCalories)
        assertTrue(seniorBeginner.ageSafetyNote.contains("60+"))
        assertEquals("Gentle pace", seniorBeginner.intensityTag)
        assertEquals("Active pace", adultActive.intensityTag)
    }

    @Test
    fun reminderConfig_togglesDaysAndRoundTripsJson() {
        var config = ReminderConfig(
            type = ReminderType.WATER,
            enabled = true,
            hour = 10,
            minute = 30,
            customMessage = "Drink fresh water!",
            soundPreset = ReminderSoundPreset.CHIME
        )
        assertTrue(config.matchesCalendarDay(Calendar.MONDAY))
        config = config.toggleDay(0) // disable Monday
        assertFalse(config.isDayEnabled(0))
        assertFalse(config.matchesCalendarDay(Calendar.MONDAY))
        assertTrue(config.matchesCalendarDay(Calendar.TUESDAY))

        val list = ReminderConfig.defaults().map { if (it.type == ReminderType.WATER) config else it }
        val json = AppPreferences.encodeRemindersJson(list)
        val decoded = AppPreferences.parseRemindersJson(json)
        assertNotNull(decoded)
        assertEquals(ReminderType.entries.size, decoded!!.size)

        val water = decoded.first { it.type == ReminderType.WATER }
        assertTrue(water.enabled)
        assertEquals(10, water.hour)
        assertEquals(30, water.minute)
        assertEquals("Drink fresh water!", water.customMessage)
        assertEquals(ReminderSoundPreset.CHIME, water.soundPreset)
        assertFalse(water.matchesCalendarDay(Calendar.MONDAY))
    }

    @Test
    fun yawmiBackupManager_roundTripsJsonRejectsInvalidAndBuildsReadableExport() {
        val payload = YawmiBackupPayload(
            languageCode = "ar",
            adsEnabled = false,
            motivationalMessagesEnabled = true,
            autoStepSensorEnabled = true,
            defaultStepsGoal = 10_000,
            stepLengthCm = 80,
            userAge = 32,
            activityLevel = ActivityLevel.ACTIVE.storageValue,
            tasks = listOf(DailyTask(id = 1, dateKey = "2026-12-30", title = "Read book", isCompleted = true)),
            habits = listOf(DailyHabit(id = 2, name = "Hydrate", targetLabel = "8 cups")),
            workouts = listOf(DailyWorkout(id = 3, dateKey = "2026-12-30", title = "Walk", durationMinutes = 25, caloriesBurned = 120, isCompleted = true)),
            quickNotes = listOf(QuickNote(id = 4, title = "Note", content = "Buy apples"))
        )

        val encoded = YawmiBackupManager.encodeBackupJson(payload)
        val decoded = YawmiBackupManager.decodeBackupJson(encoded)
        assertNotNull(decoded)
        assertEquals(4, decoded!!.totalRecords)
        assertEquals("Read book", decoded.tasks.first().title)
        assertEquals(10_000, decoded.defaultStepsGoal)
        assertEquals(80, decoded.stepLengthCm)

        assertNull(YawmiBackupManager.decodeBackupJson(""))
        assertNull(YawmiBackupManager.decodeBackupJson("{invalid json"))
        assertNull(YawmiBackupManager.decodeBackupJson("""{"version": 0}"""))

        val readable = YawmiBackupManager.buildHumanReadableExport(payload, appLabel = "Yawmi")
        assertTrue(readable.contains("Yawmi"))
        assertTrue(readable.contains("Read book"))
        assertTrue(readable.contains("Hydrate"))
        assertTrue(readable.contains("Buy apples"))
    }

    @Test
    fun stepCounterManager_usesCustomStrideAndEstimatesActiveMinutes() {
        assertEquals(8.0, StepCounterManager.estimateDistanceKm(10_000, stepLengthCm = 80), 0.0001)
        assertEquals(4.0, StepCounterManager.estimateDistanceKm(10_000, stepLengthCm = 30), 0.0001) // clamped to 40cm
        assertEquals(0, StepCounterManager.estimateActiveMinutes(-100))
        assertEquals(45, StepCounterManager.estimateActiveMinutes(4_500))
    }
}
