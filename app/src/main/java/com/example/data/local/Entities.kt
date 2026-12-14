package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "babies")
data class BabyEntity(
    @PrimaryKey val id: String,
    val ownerId: String,
    val memberUidsCsv: String,
    val inviteCode: String,
    val firstName: String,
    val lastName: String,
    val gender: String,
    val birthDateMillis: Long,
    val birthTimeText: String,
    val birthWeightGrams: Long,
    val birthHeightCm: Double,
    val birthHeadCm: Double,
    val premature: Boolean,
    val gestationalWeeks: Long,
    val bloodType: String?,
    val photoUri: String?,
    val notes: String?,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val synced: Boolean = false
)

@Entity(tableName = "feedings")
data class FeedingEntity(
    @PrimaryKey val id: String,
    val babyId: String,
    val userId: String,
    val memberUidsCsv: String,
    val feedingType: String,
    val side: String,
    val leftMinutes: Long,
    val rightMinutes: Long,
    val amountMl: Long,
    val formulaType: String,
    val foodName: String,
    val allergyReaction: String,
    val reactionNotes: String?,
    val timestampMillis: Long,
    val notes: String?,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val synced: Boolean = false
)

@Entity(tableName = "sleeps")
data class SleepEntity(
    @PrimaryKey val id: String,
    val babyId: String,
    val userId: String,
    val memberUidsCsv: String,
    val sleepType: String,
    val startMillis: Long,
    val endMillis: Long,
    val durationMinutes: Long,
    val quality: String,
    val active: Boolean,
    val notes: String?,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val synced: Boolean = false
)

@Entity(tableName = "diapers")
data class DiaperEntity(
    @PrimaryKey val id: String,
    val babyId: String,
    val userId: String,
    val memberUidsCsv: String,
    val diaperType: String,
    val stoolColor: String,
    val stoolConsistency: String,
    val rashObserved: Boolean,
    val timestampMillis: Long,
    val notes: String?,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val synced: Boolean = false
)

@Entity(tableName = "growths")
data class GrowthEntity(
    @PrimaryKey val id: String,
    val babyId: String,
    val userId: String,
    val memberUidsCsv: String,
    val weightKg: Double,
    val heightCm: Double,
    val headCm: Double,
    val timestampMillis: Long,
    val notes: String?,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val synced: Boolean = false
)

@Entity(tableName = "milestones")
data class MilestoneEntity(
    @PrimaryKey val id: String,
    val babyId: String,
    val userId: String,
    val memberUidsCsv: String,
    val milestoneKey: String,
    val category: String,
    val title: String,
    val targetMonth: Long,
    val completed: Boolean,
    val completedMillis: Long,
    val notes: String?,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val synced: Boolean = false
)

@Entity(tableName = "healths")
data class HealthEntity(
    @PrimaryKey val id: String,
    val babyId: String,
    val userId: String,
    val memberUidsCsv: String,
    val recordType: String,
    val title: String,
    val subtitle: String,
    val doseOrDetail: String?,
    val status: String,
    val scheduledMillis: Long,
    val completedMillis: Long,
    val doctorName: String?,
    val clinicName: String?,
    val sourceInfo: String?,
    val notes: String?,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val synced: Boolean = false
)

@Entity(tableName = "memories")
data class MemoryEntity(
    @PrimaryKey val id: String,
    val babyId: String,
    val userId: String,
    val memberUidsCsv: String,
    val title: String,
    val milestoneTag: String,
    val mediaType: String,
    val mediaUri: String?,
    val note: String,
    val timestampMillis: Long,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val synced: Boolean = false
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey val id: String,
    val babyId: String,
    val userId: String,
    val memberUidsCsv: String,
    val category: String,
    val title: String,
    val message: String,
    val hourOfDay: Long,
    val minuteOfHour: Long,
    val repeatDaily: Boolean,
    val enabled: Boolean,
    val scheduledMillis: Long,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val synced: Boolean = false
)

@Entity(tableName = "ai_messages")
data class AiMessageEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val babyId: String,
    val isFromUser: Boolean,
    val messageText: String,
    val timestampMillis: Long
)

@Entity(tableName = "movement_records")
data class MovementRecordEntity(
    @PrimaryKey val id: String,
    val babyId: String,
    val userId: String,
    val memberUidsCsv: String,
    val milestoneType: String,
    val achievedDateMillis: Long,
    val parentNote: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val synced: Boolean = false
)

@Entity(tableName = "movement_activity_completions")
data class MovementActivityCompletionEntity(
    @PrimaryKey val id: String,
    val babyId: String,
    val userId: String,
    val memberUidsCsv: String,
    val activityId: String,
    val activityTitle: String,
    val dateKey: String,
    val completedMillis: Long,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val synced: Boolean = false
)

@Entity(tableName = "physio_questions")
data class PhysioQuestionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val parentName: String? = null,
    val babyId: String,
    val babyName: String,
    val babyAgeMonths: Long,
    val topic: String,
    val questionText: String,
    val status: String,
    val answerText: String?,
    val answeredBy: String?,
    val answeredAtMillis: Long = 0L,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val synced: Boolean = false
)

@Entity(tableName = "leap_notification_logs")
data class LeapNotificationLogEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val babyId: String,
    val stageId: String,
    val alertKind: String,
    val targetDateKey: String,
    val birthDateFingerprint: String,
    val sentMillis: Long
)


