package com.example

import com.example.data.DailyHabit
import com.example.data.DailySnapshot
import com.example.data.DailyTask
import com.example.data.DailyWorkout
import com.example.data.DateHelper
import com.example.data.StepCounterManager
import com.example.data.WorkoutCategory
import com.example.ui.HabitWithStatus
import com.example.ui.YawmiUiState
import org.junit.Assert.assertEquals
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
}
