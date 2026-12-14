package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface BabyDao {
    @Query("SELECT * FROM babies WHERE memberUidsCsv LIKE '%' || :uid || '%' ORDER BY birthDateMillis DESC")
    fun observeBabiesForUser(uid: String): Flow<List<BabyEntity>>

    @Query("SELECT * FROM babies WHERE memberUidsCsv LIKE '%' || :uid || '%' ORDER BY birthDateMillis DESC")
    suspend fun getBabiesForUserOnce(uid: String): List<BabyEntity>

    @Query("SELECT * FROM babies WHERE synced = 0")
    suspend fun getUnsyncedBabies(): List<BabyEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(baby: BabyEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(babies: List<BabyEntity>)

    @Query("DELETE FROM babies WHERE id = :babyId")
    suspend fun deleteById(babyId: String)
}

@Dao
interface FeedingDao {
    @Query("SELECT * FROM feedings WHERE babyId = :babyId ORDER BY timestampMillis DESC")
    fun observeForBaby(babyId: String): Flow<List<FeedingEntity>>

    @Query("SELECT * FROM feedings WHERE synced = 0")
    suspend fun getUnsynced(): List<FeedingEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: FeedingEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<FeedingEntity>)

    @Query("DELETE FROM feedings WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface SleepDao {
    @Query("SELECT * FROM sleeps WHERE babyId = :babyId ORDER BY startMillis DESC")
    fun observeForBaby(babyId: String): Flow<List<SleepEntity>>

    @Query("SELECT * FROM sleeps WHERE synced = 0")
    suspend fun getUnsynced(): List<SleepEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: SleepEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<SleepEntity>)

    @Query("DELETE FROM sleeps WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface DiaperDao {
    @Query("SELECT * FROM diapers WHERE babyId = :babyId ORDER BY timestampMillis DESC")
    fun observeForBaby(babyId: String): Flow<List<DiaperEntity>>

    @Query("SELECT * FROM diapers WHERE synced = 0")
    suspend fun getUnsynced(): List<DiaperEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: DiaperEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<DiaperEntity>)

    @Query("DELETE FROM diapers WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface GrowthDao {
    @Query("SELECT * FROM growths WHERE babyId = :babyId ORDER BY timestampMillis ASC")
    fun observeForBaby(babyId: String): Flow<List<GrowthEntity>>

    @Query("SELECT * FROM growths WHERE synced = 0")
    suspend fun getUnsynced(): List<GrowthEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: GrowthEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<GrowthEntity>)

    @Query("DELETE FROM growths WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface MilestoneDao {
    @Query("SELECT * FROM milestones WHERE babyId = :babyId ORDER BY targetMonth ASC, title ASC, id ASC")
    fun observeForBaby(babyId: String): Flow<List<MilestoneEntity>>

    @Query("SELECT * FROM milestones WHERE synced = 0")
    suspend fun getUnsynced(): List<MilestoneEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: MilestoneEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<MilestoneEntity>)
}

@Dao
interface HealthDao {
    @Query("SELECT * FROM healths WHERE babyId = :babyId ORDER BY scheduledMillis ASC, title ASC, id ASC")
    fun observeForBaby(babyId: String): Flow<List<HealthEntity>>

    @Query("SELECT * FROM healths WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): HealthEntity?

    @Query("SELECT id FROM healths WHERE babyId = :babyId AND synced = 0")
    suspend fun getUnsyncedIdsForBaby(babyId: String): List<String>

    @Query("SELECT * FROM healths WHERE synced = 0")
    suspend fun getUnsynced(): List<HealthEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: HealthEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<HealthEntity>)

    @Query("DELETE FROM healths WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface MemoryDao {
    @Query("SELECT * FROM memories WHERE babyId = :babyId ORDER BY timestampMillis DESC")
    fun observeForBaby(babyId: String): Flow<List<MemoryEntity>>

    @Query("SELECT * FROM memories WHERE synced = 0")
    suspend fun getUnsynced(): List<MemoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: MemoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<MemoryEntity>)

    @Query("DELETE FROM memories WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders WHERE babyId = :babyId ORDER BY hourOfDay ASC, minuteOfHour ASC")
    fun observeForBaby(babyId: String): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE synced = 0")
    suspend fun getUnsynced(): List<ReminderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ReminderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<ReminderEntity>)

    @Query("SELECT id FROM reminders")
    suspend fun getAllIds(): List<String>

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface AiMessageDao {
    @Query("SELECT * FROM ai_messages WHERE userId = :userId AND babyId = :babyId ORDER BY timestampMillis ASC")
    fun observeForBaby(userId: String, babyId: String): Flow<List<AiMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: AiMessageEntity)

    @Query("DELETE FROM ai_messages WHERE userId = :userId AND babyId = :babyId")
    suspend fun clearForBaby(userId: String, babyId: String)
}

@Dao
interface MovementRecordDao {
    @Query("SELECT * FROM movement_records WHERE babyId = :babyId ORDER BY achievedDateMillis DESC, createdAtMillis DESC")
    fun observeForBaby(babyId: String): Flow<List<MovementRecordEntity>>

    @Query("SELECT * FROM movement_records WHERE synced = 0")
    suspend fun getUnsynced(): List<MovementRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: MovementRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<MovementRecordEntity>)

    @Query("DELETE FROM movement_records WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface MovementActivityCompletionDao {
    @Query("SELECT * FROM movement_activity_completions WHERE babyId = :babyId ORDER BY completedMillis DESC")
    fun observeForBaby(babyId: String): Flow<List<MovementActivityCompletionEntity>>

    @Query("SELECT * FROM movement_activity_completions WHERE synced = 0")
    suspend fun getUnsynced(): List<MovementActivityCompletionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: MovementActivityCompletionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<MovementActivityCompletionEntity>)

    @Query("DELETE FROM movement_activity_completions WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface PhysioQuestionDao {
    @Query("SELECT * FROM physio_questions WHERE userId = :userId ORDER BY createdAtMillis DESC")
    fun observeForUser(userId: String): Flow<List<PhysioQuestionEntity>>

    @Query("SELECT * FROM physio_questions ORDER BY CASE WHEN status = 'PENDING' THEN 0 ELSE 1 END, createdAtMillis DESC")
    fun observeAllForAdmin(): Flow<List<PhysioQuestionEntity>>

    @Query("SELECT * FROM physio_questions WHERE synced = 0")
    suspend fun getUnsynced(): List<PhysioQuestionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: PhysioQuestionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<PhysioQuestionEntity>)

    @Query("DELETE FROM physio_questions WHERE userId = :userId AND synced = 1")
    suspend fun deleteAllSyncedForUser(userId: String)

    @Query("DELETE FROM physio_questions WHERE userId = :userId AND synced = 1 AND id NOT IN (:cloudIds)")
    suspend fun deleteMissingSyncedForUser(userId: String, cloudIds: List<String>)

    @Query("DELETE FROM physio_questions WHERE synced = 1")
    suspend fun deleteAllSynced()

    @Query("DELETE FROM physio_questions WHERE synced = 1 AND id NOT IN (:cloudIds)")
    suspend fun deleteMissingSynced(cloudIds: List<String>)

    @Transaction
    suspend fun reconcileCloudForUser(userId: String, items: List<PhysioQuestionEntity>) {
        if (items.isEmpty()) {
            deleteAllSyncedForUser(userId)
        } else {
            deleteMissingSyncedForUser(userId, items.map { it.id })
            upsertAll(items)
        }
    }

    @Transaction
    suspend fun reconcileAllFromCloud(items: List<PhysioQuestionEntity>) {
        if (items.isEmpty()) {
            deleteAllSynced()
        } else {
            deleteMissingSynced(items.map { it.id })
            upsertAll(items)
        }
    }

    @Query("DELETE FROM physio_questions WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface LeapNotificationLogDao {
    @Query("SELECT * FROM leap_notification_logs WHERE userId = :userId ORDER BY sentMillis DESC")
    fun observeForUser(userId: String): Flow<List<LeapNotificationLogEntity>>

    @Query("SELECT * FROM leap_notification_logs WHERE userId = :userId")
    suspend fun getForUser(userId: String): List<LeapNotificationLogEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM leap_notification_logs WHERE id = :id)")
    suspend fun existsById(id: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: LeapNotificationLogEntity)

    @Query("DELETE FROM leap_notification_logs WHERE babyId = :babyId AND birthDateFingerprint != :activeFingerprint")
    suspend fun deleteMismatchedForBaby(babyId: String, activeFingerprint: String)

    @Query("DELETE FROM leap_notification_logs WHERE babyId = :babyId")
    suspend fun deleteForBaby(babyId: String)

    @Query("DELETE FROM leap_notification_logs WHERE userId = :userId")
    suspend fun deleteForUser(userId: String)
}


