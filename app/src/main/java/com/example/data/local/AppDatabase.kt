package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        BabyEntity::class,
        FeedingEntity::class,
        SleepEntity::class,
        DiaperEntity::class,
        GrowthEntity::class,
        MilestoneEntity::class,
        HealthEntity::class,
        MemoryEntity::class,
        ReminderEntity::class,
        AiMessageEntity::class,
        MovementRecordEntity::class,
        MovementActivityCompletionEntity::class,
        PhysioQuestionEntity::class,
        LeapNotificationLogEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun babyDao(): BabyDao
    abstract fun feedingDao(): FeedingDao
    abstract fun sleepDao(): SleepDao
    abstract fun diaperDao(): DiaperDao
    abstract fun growthDao(): GrowthDao
    abstract fun milestoneDao(): MilestoneDao
    abstract fun healthDao(): HealthDao
    abstract fun memoryDao(): MemoryDao
    abstract fun reminderDao(): ReminderDao
    abstract fun aiMessageDao(): AiMessageDao
    abstract fun movementRecordDao(): MovementRecordDao
    abstract fun movementActivityCompletionDao(): MovementActivityCompletionDao
    abstract fun physioQuestionDao(): PhysioQuestionDao
    abstract fun leapNotificationLogDao(): LeapNotificationLogDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS movement_records (
                        id TEXT NOT NULL PRIMARY KEY,
                        babyId TEXT NOT NULL,
                        userId TEXT NOT NULL,
                        memberUidsCsv TEXT NOT NULL,
                        milestoneType TEXT NOT NULL,
                        achievedDateMillis INTEGER NOT NULL,
                        parentNote TEXT NOT NULL,
                        createdAtMillis INTEGER NOT NULL,
                        updatedAtMillis INTEGER NOT NULL,
                        synced INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS movement_activity_completions (
                        id TEXT NOT NULL PRIMARY KEY,
                        babyId TEXT NOT NULL,
                        userId TEXT NOT NULL,
                        memberUidsCsv TEXT NOT NULL,
                        activityId TEXT NOT NULL,
                        activityTitle TEXT NOT NULL,
                        dateKey TEXT NOT NULL,
                        completedMillis INTEGER NOT NULL,
                        createdAtMillis INTEGER NOT NULL,
                        updatedAtMillis INTEGER NOT NULL,
                        synced INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS physio_questions (
                        id TEXT NOT NULL PRIMARY KEY,
                        userId TEXT NOT NULL,
                        babyId TEXT NOT NULL,
                        babyName TEXT NOT NULL,
                        babyAgeMonths INTEGER NOT NULL,
                        topic TEXT NOT NULL,
                        questionText TEXT NOT NULL,
                        status TEXT NOT NULL,
                        answerText TEXT,
                        answeredBy TEXT,
                        createdAtMillis INTEGER NOT NULL,
                        updatedAtMillis INTEGER NOT NULL,
                        synced INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE physio_questions ADD COLUMN parentName TEXT")
                db.execSQL("ALTER TABLE physio_questions ADD COLUMN answeredAtMillis INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS leap_notification_logs (
                        id TEXT NOT NULL PRIMARY KEY,
                        userId TEXT NOT NULL,
                        babyId TEXT NOT NULL,
                        stageId TEXT NOT NULL,
                        alertKind TEXT NOT NULL,
                        targetDateKey TEXT NOT NULL,
                        birthDateFingerprint TEXT NOT NULL,
                        sentMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "minik_adimlar_db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}


