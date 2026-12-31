package com.example.data

data class DayActivityPoint(
    val dateKey: String,
    val tasksCompleted: Int,
    val tasksTotal: Int,
    val steps: Int,
    val caloriesBurned: Int,
    val habitsDone: Int
)

data class WeeklySummary(
    val startDateKey: String,
    val endDateKey: String,
    val completedTasks: Int,
    val totalTasks: Int,
    val totalHabitCheckins: Int,
    val bestStreak: Int,
    val totalSteps: Int,
    val averageStepsPerDay: Int,
    val totalCaloriesBurned: Int,
    val completedWorkouts: Int,
    val totalWaterCups: Int,
    val journalEntriesCount: Int,
    val dominantMood: DailyMood?,
    val dailyPoints: List<DayActivityPoint>
) {
    val taskCompletionRatio: Float
        get() = if (totalTasks <= 0) 0f else (completedTasks.toFloat() / totalTasks.toFloat()).coerceIn(0f, 1f)

    companion object {
        fun compute(
            endDateKey: String,
            tasks: List<DailyTask>,
            habitLogs: List<HabitLog>,
            workouts: List<DailyWorkout>,
            snapshots: List<DailySnapshot>,
            journalEntries: List<JournalEntry>,
            bestStreak: Int
        ): WeeklySummary {
            val days = DateHelper.lastSevenDaysEnding(endDateKey)
            val daySet = days.toSet()

            val tasksByDay = tasks.filter { it.dateKey in daySet }.groupBy { it.dateKey }
            val workoutsByDay = workouts.filter { it.dateKey in daySet }.groupBy { it.dateKey }
            val snapshotsByDay = snapshots.filter { it.dateKey in daySet }.associateBy { it.dateKey }
            val habitLogsByDay = habitLogs.filter { it.dateKey in daySet }.groupBy { it.dateKey }

            val dailyPoints = days.map { key ->
                val dayTasks = tasksByDay[key].orEmpty()
                val dayWorkouts = workoutsByDay[key].orEmpty()
                val snap = snapshotsByDay[key]
                val steps = snap?.stepsCount ?: 0
                val workoutCalories = dayWorkouts.filter { it.isCompleted }.sumOf { it.caloriesBurned }
                val stepCalories = StepCounterManager.estimateCaloriesFromSteps(steps)
                DayActivityPoint(
                    dateKey = key,
                    tasksCompleted = dayTasks.count { it.isCompleted },
                    tasksTotal = dayTasks.size,
                    steps = steps,
                    caloriesBurned = stepCalories + workoutCalories,
                    habitsDone = habitLogsByDay[key]?.size ?: 0
                )
            }

            val weekSnapshots = days.mapNotNull { snapshotsByDay[it] }
            val totalSteps = dailyPoints.sumOf { it.steps }
            val totalCalories = dailyPoints.sumOf { it.caloriesBurned }
            val completedWorkouts = workouts.count { it.dateKey in daySet && it.isCompleted }
            val totalWater = weekSnapshots.sumOf { it.waterCups }
            val journalCount = journalEntries.count { it.dateKey in daySet }

            val moodCounts = weekSnapshots
                .mapNotNull { DailyMood.fromStorage(it.mood) }
                .groupingBy { it }
                .eachCount()
            val dominantMood = moodCounts.maxByOrNull { it.value }?.key

            return WeeklySummary(
                startDateKey = days.first(),
                endDateKey = days.last(),
                completedTasks = dailyPoints.sumOf { it.tasksCompleted },
                totalTasks = dailyPoints.sumOf { it.tasksTotal },
                totalHabitCheckins = dailyPoints.sumOf { it.habitsDone },
                bestStreak = bestStreak,
                totalSteps = totalSteps,
                averageStepsPerDay = totalSteps / 7,
                totalCaloriesBurned = totalCalories,
                completedWorkouts = completedWorkouts,
                totalWaterCups = totalWater,
                journalEntriesCount = journalCount,
                dominantMood = dominantMood,
                dailyPoints = dailyPoints
            )
        }
    }
}
