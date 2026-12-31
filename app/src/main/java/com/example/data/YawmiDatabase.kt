package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        DailyTask::class,
        DailyHabit::class,
        HabitLog::class,
        DailySnapshot::class,
        DailyWorkout::class,
        JournalEntry::class,
        QuickNote::class
    ],
    version = 3,
    exportSchema = false
)
abstract class YawmiDatabase : RoomDatabase() {
    abstract fun yawmiDao(): YawmiDao

    companion object {
        @Volatile
        private var INSTANCE: YawmiDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE daily_snapshots ADD COLUMN stepsCount INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE daily_snapshots ADD COLUMN stepsGoal INTEGER NOT NULL DEFAULT 8000")
                db.execSQL("ALTER TABLE daily_snapshots ADD COLUMN caloriesGoal INTEGER NOT NULL DEFAULT 500")
                db.execSQL("ALTER TABLE daily_snapshots ADD COLUMN caloriesIntake INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS workouts (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        dateKey TEXT NOT NULL,
                        title TEXT NOT NULL,
                        category TEXT NOT NULL,
                        durationMinutes INTEGER NOT NULL,
                        caloriesBurned INTEGER NOT NULL,
                        setsLabel TEXT NOT NULL,
                        isCompleted INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS quick_notes (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        content TEXT NOT NULL,
                        colorKey TEXT NOT NULL,
                        isPinned INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): YawmiDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    YawmiDatabase::class.java,
                    "yawmi_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
