package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.local.*
import com.example.domain.*
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.UUID

class MinikRepository(
    private val db: FirebaseFirestore,
    private val localDb: AppDatabase,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        db = run {
            val dbId = context.applicationContext.getString(R.string.firestore_database_id).trim()
            if (dbId.isNotEmpty()) {
                FirebaseFirestore.getInstance(dbId)
            } else {
                FirebaseFirestore.getInstance()
            }
        },
        localDb = AppDatabase.getInstance(context.applicationContext)
    )

    private val healthToggleMutex = Mutex()

    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Devam etmek için Google ile giriş yapmalısınız.")

    private fun newId(prefix: String): String =
        "${prefix}_${UUID.randomUUID().toString().replace("-", "").take(16)}"

    private fun generateInviteCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return "MA" + (1..6).map { chars.random() }.joinToString("")
    }

    // --- User Profile ---
    fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
        val docRef = db.collection("users").document(uid)
        emitAll(
            docRef.snapshots()
                .map { snap ->
                    if (snap.exists()) snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    else null
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, docRef.path)
                    }
                    emit(null)
                }
        )
    }

    suspend fun ensureOrUpdateUserProfile(
        displayName: String,
        email: String,
        relationRole: RelationRole,
        photoUrl: String?,
        preserveExistingProfile: Boolean = false
    ): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val existing = try { docRef.get().await() } catch (_: Exception) { null }
            val safeName = displayName.trim().ifBlank { "Ebeveyn" }.take(60)
            val safeEmail = email.trim().take(120)
            val isAdmin = AdminConfig.isPhysioAdmin(safeEmail)
            if (existing == null || !existing.exists()) {
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "relationRole" to relationRole.name,
                    "premiumActive" to isAdmin,
                    "isPremium" to isAdmin,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (isAdmin) {
                    payload["premiumPlan"] = PremiumPlan.YEARLY.name
                    payload["premiumActivatedAtMillis"] = System.currentTimeMillis()
                }
                if (!photoUrl.isNullOrBlank()) payload["photoUrl"] = photoUrl.take(500)
                docRef.set(payload).await()
            } else {
                val existingName = existing.getString("displayName")?.trim()?.take(60)
                val existingRole = existing.getString("relationRole")
                val resolvedName = if (preserveExistingProfile && !existingName.isNullOrBlank()) existingName else safeName
                val resolvedRole = if (preserveExistingProfile && existingRole in RelationRole.entries.map { it.name }) {
                    existingRole!!
                } else {
                    relationRole.name
                }
                val updateMap = mutableMapOf<String, Any>(
                    "displayName" to resolvedName,
                    "email" to safeEmail,
                    "relationRole" to resolvedRole,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (isAdmin && (existing.getBoolean("premiumActive") != true || existing.getBoolean("isPremium") != true)) {
                    updateMap["premiumActive"] = true
                    updateMap["isPremium"] = true
                    updateMap["premiumPlan"] = existing.getString("premiumPlan") ?: PremiumPlan.YEARLY.name
                    updateMap["premiumActivatedAtMillis"] =
                        existing.getLong("premiumActivatedAtMillis")?.takeIf { it > 0L } ?: System.currentTimeMillis()
                }
                if (!photoUrl.isNullOrBlank()) updateMap["photoUrl"] = photoUrl.take(500)
                docRef.update(updateMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun activatePremium(
        plan: PremiumPlan,
        fallbackDisplayName: String,
        fallbackEmail: String
    ): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val nowMillis = System.currentTimeMillis()
            val existing = try { docRef.get().await() } catch (_: Exception) { null }
            if (existing == null || !existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to fallbackDisplayName.trim().ifBlank { "Ebeveyn" }.take(60),
                    "email" to fallbackEmail.trim().take(120),
                    "relationRole" to RelationRole.ANNE.name,
                    "premiumActive" to true,
                    "isPremium" to true,
                    "premiumPlan" to plan.name,
                    "premiumActivatedAtMillis" to nowMillis,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "premiumActive" to true,
                        "isPremium" to true,
                        "premiumPlan" to plan.name,
                        "premiumActivatedAtMillis" to nowMillis,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun cancelPremium(): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "premiumActive" to false,
                    "isPremium" to false,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // --- Local Room Streams (Instant Offline-First UI) ---
    fun observeLocalBabies(uid: String): Flow<List<BabyProfile>> =
        localDb.babyDao().observeBabiesForUser(uid).map { list ->
            list.map { it.toDomain() }
        }

    fun observeFeedings(babyId: String): Flow<List<FeedingEntity>> = localDb.feedingDao().observeForBaby(babyId)
    fun observeSleeps(babyId: String): Flow<List<SleepEntity>> = localDb.sleepDao().observeForBaby(babyId)
    fun observeDiapers(babyId: String): Flow<List<DiaperEntity>> = localDb.diaperDao().observeForBaby(babyId)
    fun observeGrowths(babyId: String): Flow<List<GrowthEntity>> = localDb.growthDao().observeForBaby(babyId)
    fun observeMilestones(babyId: String): Flow<List<MilestoneEntity>> = localDb.milestoneDao().observeForBaby(babyId)
    fun observeHealths(babyId: String): Flow<List<HealthEntity>> = localDb.healthDao().observeForBaby(babyId)
    fun observeMemories(babyId: String): Flow<List<MemoryEntity>> = localDb.memoryDao().observeForBaby(babyId)
    fun observeReminders(babyId: String): Flow<List<ReminderEntity>> = localDb.reminderDao().observeForBaby(babyId)
    fun observeMovementRecords(babyId: String): Flow<List<MovementRecordEntity>> = localDb.movementRecordDao().observeForBaby(babyId)
    fun observeMovementCompletions(babyId: String): Flow<List<MovementActivityCompletionEntity>> = localDb.movementActivityCompletionDao().observeForBaby(babyId)
    fun observePhysioQuestions(uid: String): Flow<List<PhysioQuestionEntity>> = localDb.physioQuestionDao().observeForUser(uid)

    fun observeAllPhysioQuestionsForAdmin(): Flow<List<PhysioQuestionEntity>> = localDb.physioQuestionDao().observeAllForAdmin()

    fun observeLeapNotificationLogs(uid: String): Flow<List<LeapNotificationLogEntity>> =
        localDb.leapNotificationLogDao().observeForUser(uid)

    suspend fun getLocalBabiesOnce(uid: String): List<BabyProfile> = withContext(Dispatchers.IO) {
        localDb.babyDao().getBabiesForUserOnce(uid).map { it.toDomain() }
    }

    suspend fun getSentLeapDedupKeys(uid: String): Set<String> = withContext(Dispatchers.IO) {
        localDb.leapNotificationLogDao().getForUser(uid).map { it.id }.toSet()
    }

    suspend fun recordLeapNotificationSent(
        dedupKey: String,
        userId: String,
        babyId: String,
        stageId: String,
        alertKind: LeapAlertKind,
        targetDateKey: String,
        birthDateFingerprint: String,
        sentMillis: Long = System.currentTimeMillis()
    ) = withContext(Dispatchers.IO) {
        localDb.leapNotificationLogDao().upsert(
            LeapNotificationLogEntity(
                id = dedupKey,
                userId = userId,
                babyId = babyId,
                stageId = stageId,
                alertKind = alertKind.name,
                targetDateKey = targetDateKey,
                birthDateFingerprint = birthDateFingerprint,
                sentMillis = sentMillis
            )
        )
    }

    suspend fun isLeapNotificationAlreadySent(dedupKey: String): Boolean = withContext(Dispatchers.IO) {
        localDb.leapNotificationLogDao().existsById(dedupKey)
    }

    suspend fun cleanMismatchedLeapLogsForBaby(baby: BabyProfile) = withContext(Dispatchers.IO) {
        val fp = LeapCalendarCalculator.birthFingerprint(baby)
        localDb.leapNotificationLogDao().deleteMismatchedForBaby(baby.id, fp)
    }

    fun streamPhysioQuestionsFromCloud(uid: String): Flow<Unit> = flow {
        val query = db.collection("users").document(uid).collection("physio_questions")
        emitAll(
            query.snapshots().map { snapshot ->
                val entities = snapshot.documents.mapNotNull { doc -> doc.toPhysioQuestionEntity(uid) }
                localDb.physioQuestionDao().reconcileCloudForUser(uid, entities)
            }.catch { error ->
                val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == uid) {
                    handleFirestoreError(fsErr ?: error, OperationType.LIST, "users/$uid/physio_questions")
                }
                emit(Unit)
            }
        )
    }

    fun streamAllPhysioQuestionsForAdmin(adminUid: String): Flow<Unit> = flow {
        val query = db.collectionGroup("physio_questions")
        emitAll(
            query.snapshots().map { snapshot ->
                val entities = snapshot.documents.mapNotNull { doc ->
                    val ownerUid = doc.reference.parent.parent?.id.orEmpty()
                    doc.toPhysioQuestionEntity(ownerUid)
                }
                localDb.physioQuestionDao().reconcileAllFromCloud(entities)
            }.catch { error ->
                val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == adminUid) {
                    handleFirestoreError(fsErr ?: error, OperationType.LIST, "collectionGroup/physio_questions")
                }
                emit(Unit)
            }
        )
    }

    // --- Cloud Snapshot Listeners (Sync Cloud -> Room) ---
    fun streamBabiesFromCloud(uid: String): Flow<Unit> = flow {
        val query = db.collection("babies").whereArrayContains("memberUids", uid)
        emitAll(
            query.snapshots().map { snapshot ->
                val entities = snapshot.documents.mapNotNull { doc -> doc.toBabyEntity() }
                if (entities.isNotEmpty()) {
                    localDb.babyDao().upsertAll(entities)
                }
            }.catch { error ->
                val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == uid) {
                    handleFirestoreError(fsErr ?: error, OperationType.LIST, "babies")
                }
                emit(Unit)
            }
        )
    }

    fun streamBabySubcollectionsFromCloud(uid: String, babyId: String): Flow<Unit> = flow {
        val base = db.collection("babies").document(babyId)
        emitAll(
            kotlinx.coroutines.flow.merge(
                base.collection("feedings").whereArrayContains("memberUids", uid).snapshots().map { snap ->
                    localDb.feedingDao().upsertAll(snap.documents.mapNotNull { it.toFeedingEntity(babyId) })
                },
                base.collection("sleeps").whereArrayContains("memberUids", uid).snapshots().map { snap ->
                    localDb.sleepDao().upsertAll(snap.documents.mapNotNull { it.toSleepEntity(babyId) })
                },
                base.collection("diapers").whereArrayContains("memberUids", uid).snapshots().map { snap ->
                    localDb.diaperDao().upsertAll(snap.documents.mapNotNull { it.toDiaperEntity(babyId) })
                },
                base.collection("growths").whereArrayContains("memberUids", uid).snapshots().map { snap ->
                    localDb.growthDao().upsertAll(snap.documents.mapNotNull { it.toGrowthEntity(babyId) })
                },
                base.collection("milestones").whereArrayContains("memberUids", uid).snapshots().map { snap ->
                    localDb.milestoneDao().upsertAll(snap.documents.mapNotNull { it.toMilestoneEntity(babyId) })
                },
                base.collection("healths").whereArrayContains("memberUids", uid).snapshots().map { snap ->
                    val cloudItems = snap.documents.mapNotNull { it.toHealthEntity(babyId) }
                    val pendingIds = localDb.healthDao().getUnsyncedIdsForBaby(babyId).toSet()
                    val safeToUpsert = if (pendingIds.isEmpty()) cloudItems else cloudItems.filterNot { it.id in pendingIds }
                    if (safeToUpsert.isNotEmpty()) {
                        localDb.healthDao().upsertAll(safeToUpsert)
                    }
                },
                base.collection("memories").whereArrayContains("memberUids", uid).snapshots().map { snap ->
                    localDb.memoryDao().upsertAll(snap.documents.mapNotNull { it.toMemoryEntity(babyId) })
                },
                base.collection("reminders").whereArrayContains("memberUids", uid).snapshots().map { snap ->
                    localDb.reminderDao().upsertAll(snap.documents.mapNotNull { it.toReminderEntity(babyId) })
                },
                base.collection("movement_records").whereArrayContains("memberUids", uid).snapshots().map { snap ->
                    localDb.movementRecordDao().upsertAll(snap.documents.mapNotNull { it.toMovementRecordEntity(babyId) })
                },
                base.collection("movement_completions").whereArrayContains("memberUids", uid).snapshots().map { snap ->
                    localDb.movementActivityCompletionDao().upsertAll(snap.documents.mapNotNull { it.toMovementCompletionEntity(babyId) })
                }
            ).catch { error ->
                val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == uid) {
                    handleFirestoreError(fsErr ?: error, OperationType.LIST, "babies/$babyId/*")
                }
                emit(Unit)
            }
        )
    }

    // --- Create & Edit Baby + Auto-Seed National Vaccines & Milestones ---
    suspend fun createBaby(
        firstName: String,
        lastName: String,
        gender: BabyGender,
        birthDateMillis: Long,
        birthTimeText: String,
        birthWeightGrams: Long,
        birthHeightCm: Double,
        birthHeadCm: Double,
        premature: Boolean,
        gestationalWeeks: Long,
        bloodType: String?,
        photoUri: String?,
        notes: String?,
        ownerDisplayName: String
    ): Result<BabyProfile> {
        var docPath = "babies"
        return try {
            val uid = requireUserId()
            val babyId = newId("baby")
            val inviteCode = generateInviteCode()
            val nowMillis = System.currentTimeMillis()
            val entity = BabyEntity(
                id = babyId,
                ownerId = uid,
                memberUidsCsv = uid,
                inviteCode = inviteCode,
                firstName = firstName.trim().take(40).ifBlank { "Bebek" },
                lastName = lastName.trim().take(40),
                gender = gender.name,
                birthDateMillis = birthDateMillis,
                birthTimeText = birthTimeText.trim().take(10).ifBlank { "09:00" },
                birthWeightGrams = birthWeightGrams.coerceIn(200L, 8000L),
                birthHeightCm = birthHeightCm.coerceIn(25.0, 75.0),
                birthHeadCm = birthHeadCm.coerceIn(20.0, 55.0),
                premature = premature,
                gestationalWeeks = gestationalWeeks.coerceIn(20L, 44L),
                bloodType = bloodType?.trim()?.take(16)?.ifBlank { null },
                photoUri = photoUri?.take(500),
                notes = notes?.trim()?.take(500)?.ifBlank { null },
                createdAtMillis = nowMillis,
                updatedAtMillis = nowMillis,
                synced = false
            )
            localDb.babyDao().upsert(entity)

            // Seed birth growth measurement
            val birthGrowth = GrowthEntity(
                id = newId("g"),
                babyId = babyId,
                userId = uid,
                memberUidsCsv = uid,
                weightKg = entity.birthWeightGrams / 1000.0,
                heightCm = entity.birthHeightCm,
                headCm = entity.birthHeadCm,
                timestampMillis = birthDateMillis,
                notes = "Doğum ölçümü",
                createdAtMillis = nowMillis,
                updatedAtMillis = nowMillis,
                synced = false
            )
            localDb.growthDao().upsert(birthGrowth)

            // Seed Turkish National Vaccine Schedule
            val seededVaccines = NationalVaccineSchedule.templates.map { tpl ->
                val cal = Calendar.getInstance().apply {
                    timeInMillis = birthDateMillis
                    add(Calendar.MONTH, tpl.monthDue)
                }
                val isPast = cal.timeInMillis < nowMillis - 86400000L * 7
                HealthEntity(
                    id = newId("vac"),
                    babyId = babyId,
                    userId = uid,
                    memberUidsCsv = uid,
                    recordType = HealthRecordType.VACCINE.name,
                    title = tpl.title,
                    subtitle = tpl.subtitle,
                    doseOrDetail = null,
                    status = HealthStatus.PLANNED.name,
                    scheduledMillis = cal.timeInMillis,
                    completedMillis = 0L,
                    doctorName = null,
                    clinicName = if (isPast) "Kontrol Ediniz" else null,
                    sourceInfo = NationalVaccineSchedule.SOURCE_ATTRIBUTION,
                    notes = tpl.notes,
                    createdAtMillis = nowMillis,
                    updatedAtMillis = nowMillis,
                    synced = false
                )
            }
            localDb.healthDao().upsertAll(seededVaccines)

            // Seed Milestone Catalog
            val seededMilestones = MilestoneCatalog.templates.map { tpl ->
                MilestoneEntity(
                    id = "ms_${tpl.key}",
                    babyId = babyId,
                    userId = uid,
                    memberUidsCsv = uid,
                    milestoneKey = tpl.key,
                    category = tpl.category.name,
                    title = tpl.title,
                    targetMonth = tpl.targetMonth.toLong(),
                    completed = false,
                    completedMillis = 0L,
                    notes = null,
                    createdAtMillis = nowMillis,
                    updatedAtMillis = nowMillis,
                    synced = false
                )
            }
            localDb.milestoneDao().upsertAll(seededMilestones)

            // Seed default reminders
            val defaultReminders = listOf(
                ReminderEntity(
                    id = newId("rem"),
                    babyId = babyId,
                    userId = uid,
                    memberUidsCsv = uid,
                    category = ReminderCategory.FEEDING.name,
                    title = "${entity.firstName} Beslenme Hatırlatması",
                    message = "Beslenme zamanını kontrol edip kayıt eklemeyi unutmayın.",
                    hourOfDay = 10L,
                    minuteOfHour = 0L,
                    repeatDaily = true,
                    enabled = false,
                    scheduledMillis = nowMillis,
                    createdAtMillis = nowMillis,
                    updatedAtMillis = nowMillis,
                    synced = false
                ),
                ReminderEntity(
                    id = newId("rem"),
                    babyId = babyId,
                    userId = uid,
                    memberUidsCsv = uid,
                    category = ReminderCategory.DAILY_TIP.name,
                    title = "Günün Gelişim Önerisi",
                    message = "${entity.firstName} ile bugün yaşına uygun bir oyun zamanı ayırın.",
                    hourOfDay = 14L,
                    minuteOfHour = 30L,
                    repeatDaily = true,
                    enabled = false,
                    scheduledMillis = nowMillis,
                    createdAtMillis = nowMillis,
                    updatedAtMillis = nowMillis,
                    synced = false
                )
            )
            localDb.reminderDao().upsertAll(defaultReminders)

            // Push to Firestore (non-fatal if offline; stays queued in Room)
            docPath = "babies/$babyId"
            try {
                syncBabyToCloud(entity)
                createOrRefreshInvite(entity, ownerDisplayName)
                syncPendingRecords(uid)
            } catch (cloudErr: Exception) {
                if (cloudErr is CancellationException) throw cloudErr
                handleFirestoreError(cloudErr, OperationType.CREATE, docPath)
            }

            Result.success(entity.toDomain())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateBaby(baby: BabyProfile): Result<Unit> {
        var docPath = "babies/${baby.id}"
        return try {
            val uid = requireUserId()
            val nowMillis = System.currentTimeMillis()
            val members = (baby.memberUids + uid).distinct()
            val entity = BabyEntity(
                id = baby.id,
                ownerId = baby.ownerId.ifBlank { uid },
                memberUidsCsv = members.joinToString(","),
                inviteCode = baby.inviteCode,
                firstName = baby.firstName.trim().take(40),
                lastName = baby.lastName.trim().take(40),
                gender = baby.gender,
                birthDateMillis = baby.birthDateMillis,
                birthTimeText = baby.birthTimeText.trim().take(10),
                birthWeightGrams = baby.birthWeightGrams.coerceIn(200L, 8000L),
                birthHeightCm = baby.birthHeightCm.coerceIn(25.0, 75.0),
                birthHeadCm = baby.birthHeadCm.coerceIn(20.0, 55.0),
                premature = baby.premature,
                gestationalWeeks = baby.gestationalWeeks.coerceIn(20L, 44L),
                bloodType = baby.bloodType?.trim()?.take(16)?.ifBlank { null },
                photoUri = baby.photoUri?.take(500),
                notes = baby.notes?.trim()?.take(500)?.ifBlank { null },
                createdAtMillis = baby.createdAt?.toDate()?.time ?: nowMillis,
                updatedAtMillis = nowMillis,
                synced = false
            )
            localDb.babyDao().upsert(entity)
            localDb.leapNotificationLogDao().deleteMismatchedForBaby(
                babyId = entity.id,
                activeFingerprint = LeapCalendarCalculator.birthFingerprint(entity.toDomain())
            )
            try {
                val docRef = db.collection("babies").document(baby.id)
                docPath = docRef.path
                val payload = mapOf(
                    "firstName" to entity.firstName,
                    "lastName" to entity.lastName,
                    "gender" to entity.gender,
                    "birthDateMillis" to entity.birthDateMillis,
                    "birthTimeText" to entity.birthTimeText,
                    "birthWeightGrams" to entity.birthWeightGrams,
                    "birthHeightCm" to entity.birthHeightCm,
                    "birthHeadCm" to entity.birthHeadCm,
                    "premature" to entity.premature,
                    "gestationalWeeks" to entity.gestationalWeeks,
                    "bloodType" to entity.bloodType,
                    "photoUri" to entity.photoUri,
                    "notes" to entity.notes,
                    "memberUids" to members,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.update(payload).await()
                localDb.babyDao().upsert(entity.copy(synced = true))
            } catch (cloudErr: Exception) {
                if (cloudErr is CancellationException) throw cloudErr
                handleFirestoreError(cloudErr, OperationType.UPDATE, docPath)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createOrRefreshInvite(baby: BabyEntity, ownerName: String, invitedEmail: String? = null): Result<String> {
        var docPath = "invites/${baby.inviteCode}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("invites").document(baby.inviteCode)
            docPath = docRef.path
            val payload = mutableMapOf<String, Any>(
                "babyId" to baby.id,
                "babyName" to "${baby.firstName} ${baby.lastName}".trim().take(80),
                "ownerId" to uid,
                "ownerName" to ownerName.trim().ifBlank { "Ebeveyn" }.take(60),
                "active" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!invitedEmail.isNullOrBlank()) {
                payload["invitedEmail"] = invitedEmail.trim().take(120)
            }
            docRef.set(payload).await()
            Result.success(baby.inviteCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun joinBabyWithInviteCode(rawCode: String): Result<String> {
        val code = rawCode.trim().uppercase()
        if (code.length < 6) return Result.failure(IllegalArgumentException("Geçerli bir aile davet kodu girin."))
        var docPath = "invites/$code"
        return try {
            val uid = requireUserId()
            val inviteSnap = db.collection("invites").document(code).get().await()
            if (!inviteSnap.exists()) {
                return Result.failure(IllegalArgumentException("Bu davet kodu bulunamadı."))
            }
            val active = inviteSnap.getBoolean("active") ?: false
            val babyId = inviteSnap.getString("babyId") ?: ""
            val babyName = inviteSnap.getString("babyName") ?: "Bebek"
            if (!active || babyId.isBlank()) {
                return Result.failure(IllegalStateException("Davet kodu artık aktif değil."))
            }
            val babyRef = db.collection("babies").document(babyId)
            docPath = babyRef.path
            babyRef.update(
                mapOf(
                    "memberUids" to FieldValue.arrayUnion(uid),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(babyName)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- Record Writers (Room-first + Cloud Sync) ---
    suspend fun addFeeding(
        baby: BabyProfile,
        feedingType: FeedingType,
        side: BreastSide,
        leftMinutes: Long,
        rightMinutes: Long,
        amountMl: Long,
        formulaType: String,
        foodName: String,
        allergyReaction: String,
        reactionNotes: String?,
        timestampMillis: Long,
        notes: String?
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val id = newId("feed")
            val now = System.currentTimeMillis()
            val members = (baby.memberUids + uid).distinct()
            val entity = FeedingEntity(
                id = id,
                babyId = baby.id,
                userId = uid,
                memberUidsCsv = members.joinToString(","),
                feedingType = feedingType.name,
                side = side.name,
                leftMinutes = leftMinutes.coerceIn(0L, 240L),
                rightMinutes = rightMinutes.coerceIn(0L, 240L),
                amountMl = amountMl.coerceIn(0L, 2000L),
                formulaType = formulaType.trim().take(60),
                foodName = foodName.trim().take(80),
                allergyReaction = allergyReaction.trim().take(60).ifBlank { "YOK" },
                reactionNotes = reactionNotes?.trim()?.take(300)?.ifBlank { null },
                timestampMillis = timestampMillis,
                notes = notes?.trim()?.take(500)?.ifBlank { null },
                createdAtMillis = now,
                updatedAtMillis = now,
                synced = false
            )
            localDb.feedingDao().upsert(entity)
            pushFeeding(entity)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteFeeding(babyId: String, id: String): Result<Unit> =
        deleteSubDoc("feedings", babyId, id) { localDb.feedingDao().deleteById(id) }

    suspend fun startOrLogSleep(
        baby: BabyProfile,
        sleepType: SleepType,
        startMillis: Long,
        endMillis: Long,
        quality: SleepQuality,
        active: Boolean,
        notes: String?
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val id = newId("slp")
            val now = System.currentTimeMillis()
            val members = (baby.memberUids + uid).distinct()
            val durationMin = if (active) 0L else ((endMillis - startMillis).coerceAtLeast(0L) / 60000L).coerceIn(0L, 1440L)
            val entity = SleepEntity(
                id = id,
                babyId = baby.id,
                userId = uid,
                memberUidsCsv = members.joinToString(","),
                sleepType = sleepType.name,
                startMillis = startMillis,
                endMillis = endMillis,
                durationMinutes = durationMin,
                quality = quality.name,
                active = active,
                notes = notes?.trim()?.take(500)?.ifBlank { null },
                createdAtMillis = now,
                updatedAtMillis = now,
                synced = false
            )
            localDb.sleepDao().upsert(entity)
            pushSleep(entity)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun finishActiveSleep(sleep: SleepEntity, quality: SleepQuality, notes: String?): Result<Unit> {
        return try {
            val now = System.currentTimeMillis()
            val durationMin = ((now - sleep.startMillis).coerceAtLeast(60000L) / 60000L).coerceIn(1L, 1440L)
            val updated = sleep.copy(
                endMillis = now,
                durationMinutes = durationMin,
                quality = quality.name,
                active = false,
                notes = notes?.trim()?.take(500)?.ifBlank { null } ?: sleep.notes,
                updatedAtMillis = now,
                synced = false
            )
            localDb.sleepDao().upsert(updated)
            pushSleep(updated, isUpdate = true)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteSleep(babyId: String, id: String): Result<Unit> =
        deleteSubDoc("sleeps", babyId, id) { localDb.sleepDao().deleteById(id) }

    suspend fun addDiaper(
        baby: BabyProfile,
        diaperType: DiaperType,
        stoolColor: String,
        stoolConsistency: String,
        rashObserved: Boolean,
        timestampMillis: Long,
        notes: String?
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val id = newId("diah")
            val now = System.currentTimeMillis()
            val members = (baby.memberUids + uid).distinct()
            val entity = DiaperEntity(
                id = id,
                babyId = baby.id,
                userId = uid,
                memberUidsCsv = members.joinToString(","),
                diaperType = diaperType.name,
                stoolColor = stoolColor.trim().take(40),
                stoolConsistency = stoolConsistency.trim().take(40),
                rashObserved = rashObserved,
                timestampMillis = timestampMillis,
                notes = notes?.trim()?.take(500)?.ifBlank { null },
                createdAtMillis = now,
                updatedAtMillis = now,
                synced = false
            )
            localDb.diaperDao().upsert(entity)
            pushDiaper(entity)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteDiaper(babyId: String, id: String): Result<Unit> =
        deleteSubDoc("diapers", babyId, id) { localDb.diaperDao().deleteById(id) }

    suspend fun addGrowth(
        baby: BabyProfile,
        weightKg: Double,
        heightCm: Double,
        headCm: Double,
        timestampMillis: Long,
        notes: String?
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val id = newId("grw")
            val now = System.currentTimeMillis()
            val members = (baby.memberUids + uid).distinct()
            val entity = GrowthEntity(
                id = id,
                babyId = baby.id,
                userId = uid,
                memberUidsCsv = members.joinToString(","),
                weightKg = weightKg.coerceIn(0.3, 40.0),
                heightCm = heightCm.coerceIn(25.0, 150.0),
                headCm = headCm.coerceIn(20.0, 65.0),
                timestampMillis = timestampMillis,
                notes = notes?.trim()?.take(500)?.ifBlank { null },
                createdAtMillis = now,
                updatedAtMillis = now,
                synced = false
            )
            localDb.growthDao().upsert(entity)
            pushGrowth(entity)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteGrowth(babyId: String, id: String): Result<Unit> =
        deleteSubDoc("growths", babyId, id) { localDb.growthDao().deleteById(id) }

    suspend fun toggleMilestone(baby: BabyProfile, milestone: MilestoneEntity): Result<Unit> {
        return try {
            val uid = requireUserId()
            val now = System.currentTimeMillis()
            val newCompleted = !milestone.completed
            val members = (baby.memberUids + uid).distinct()
            val updated = milestone.copy(
                memberUidsCsv = members.joinToString(","),
                completed = newCompleted,
                completedMillis = if (newCompleted) now else 0L,
                updatedAtMillis = now,
                synced = false
            )
            localDb.milestoneDao().upsert(updated)
            pushMilestone(updated)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addHealthRecord(
        baby: BabyProfile,
        recordType: HealthRecordType,
        title: String,
        subtitle: String,
        doseOrDetail: String?,
        status: HealthStatus,
        scheduledMillis: Long,
        doctorName: String?,
        clinicName: String?,
        notes: String?
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val id = newId("hlt")
            val now = System.currentTimeMillis()
            val members = (baby.memberUids + uid).distinct()
            val source = "Ebeveyn Aşı Kaydı"
            val entity = HealthEntity(
                id = id,
                babyId = baby.id,
                userId = uid,
                memberUidsCsv = members.joinToString(","),
                recordType = recordType.name,
                title = title.trim().take(120).ifBlank { recordType.labelTr },
                subtitle = subtitle.trim().take(120),
                doseOrDetail = doseOrDetail?.trim()?.take(120)?.ifBlank { null },
                status = status.name,
                scheduledMillis = scheduledMillis,
                completedMillis = if (status == HealthStatus.COMPLETED) now else 0L,
                doctorName = doctorName?.trim()?.take(80)?.ifBlank { null },
                clinicName = clinicName?.trim()?.take(80)?.ifBlank { null },
                sourceInfo = source,
                notes = notes?.trim()?.take(600)?.ifBlank { null },
                createdAtMillis = now,
                updatedAtMillis = now,
                synced = false
            )
            localDb.healthDao().upsert(entity)
            pushHealth(entity)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleHealthCompleted(health: HealthEntity): Result<Unit> {
        return try {
            val updated = healthToggleMutex.withLock {
                val current = localDb.healthDao().getById(health.id) ?: health
                val now = System.currentTimeMillis()
                val nextStatus = if (current.status == HealthStatus.COMPLETED.name) HealthStatus.PLANNED else HealthStatus.COMPLETED
                val next = current.copy(
                    status = nextStatus.name,
                    completedMillis = if (nextStatus == HealthStatus.COMPLETED) now else 0L,
                    updatedAtMillis = now,
                    synced = false
                )
                localDb.healthDao().upsert(next)
                next
            }
            pushHealth(updated, isUpdate = true)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteHealth(babyId: String, id: String): Result<Unit> =
        deleteSubDoc("healths", babyId, id) { localDb.healthDao().deleteById(id) }

    suspend fun addMemory(
        baby: BabyProfile,
        title: String,
        tag: MemoryTag,
        mediaType: MemoryMediaType,
        mediaUri: String?,
        note: String,
        timestampMillis: Long
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val id = newId("mem")
            val now = System.currentTimeMillis()
            val members = (baby.memberUids + uid).distinct()
            val entity = MemoryEntity(
                id = id,
                babyId = baby.id,
                userId = uid,
                memberUidsCsv = members.joinToString(","),
                title = title.trim().take(100).ifBlank { tag.labelTr },
                milestoneTag = tag.name,
                mediaType = mediaType.name,
                mediaUri = mediaUri?.take(600),
                note = note.trim().take(1000),
                timestampMillis = timestampMillis,
                createdAtMillis = now,
                updatedAtMillis = now,
                synced = false
            )
            localDb.memoryDao().upsert(entity)
            pushMemory(entity)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteMemory(babyId: String, id: String): Result<Unit> =
        deleteSubDoc("memories", babyId, id) { localDb.memoryDao().deleteById(id) }

    suspend fun upsertReminder(
        baby: BabyProfile,
        existingId: String? = null,
        category: ReminderCategory,
        title: String,
        message: String,
        hourOfDay: Int,
        minuteOfHour: Int,
        repeatDaily: Boolean,
        enabled: Boolean,
        scheduledMillis: Long
    ): Result<ReminderEntity> {
        return try {
            val uid = requireUserId()
            val id = existingId ?: newId("rem")
            val now = System.currentTimeMillis()
            val members = (baby.memberUids + uid).distinct()
            val entity = ReminderEntity(
                id = id,
                babyId = baby.id,
                userId = uid,
                memberUidsCsv = members.joinToString(","),
                category = category.name,
                title = title.trim().take(100).ifBlank { category.labelTr },
                message = message.trim().take(300),
                hourOfDay = hourOfDay.coerceIn(0, 23).toLong(),
                minuteOfHour = minuteOfHour.coerceIn(0, 59).toLong(),
                repeatDaily = repeatDaily,
                enabled = enabled,
                scheduledMillis = scheduledMillis,
                createdAtMillis = now,
                updatedAtMillis = now,
                synced = false
            )
            localDb.reminderDao().upsert(entity)
            pushReminder(entity, isUpdate = existingId != null)
            Result.success(entity)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleReminder(reminder: ReminderEntity): Result<ReminderEntity> {
        return try {
            val now = System.currentTimeMillis()
            val updated = reminder.copy(enabled = !reminder.enabled, updatedAtMillis = now, synced = false)
            localDb.reminderDao().upsert(updated)
            pushReminder(updated, isUpdate = true)
            Result.success(updated)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteReminder(babyId: String, id: String): Result<Unit> =
        deleteSubDoc("reminders", babyId, id) { localDb.reminderDao().deleteById(id) }

    // --- İlk Hareketlerim (Emekleme ve Yürüme - Yalnızca Yazılı Kayıt, Fotoğraf/Video Yok) ---
    suspend fun addMovementRecord(
        baby: BabyProfile,
        milestoneType: MovementMilestoneType,
        achievedDateMillis: Long,
        parentNote: String
    ): Result<MovementRecordEntity> {
        return try {
            val uid = requireUserId()
            val id = newId("mov")
            val now = System.currentTimeMillis()
            val members = (baby.memberUids + uid).distinct()
            val entity = MovementRecordEntity(
                id = id,
                babyId = baby.id,
                userId = uid,
                memberUidsCsv = members.joinToString(","),
                milestoneType = milestoneType.name,
                achievedDateMillis = achievedDateMillis.coerceAtLeast(1L),
                parentNote = parentNote.trim().take(1000),
                createdAtMillis = now,
                updatedAtMillis = now,
                synced = false
            )
            localDb.movementRecordDao().upsert(entity)
            pushMovementRecord(entity, preferUpdate = false)
            Result.success(entity)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateMovementRecord(
        record: MovementRecordEntity,
        milestoneType: MovementMilestoneType,
        achievedDateMillis: Long,
        parentNote: String
    ): Result<MovementRecordEntity> {
        return try {
            val uid = requireUserId()
            val now = System.currentTimeMillis()
            val members = (record.memberUidsCsv.split(",").filter { it.isNotBlank() } + uid).distinct()
            val updated = record.copy(
                memberUidsCsv = members.joinToString(","),
                milestoneType = milestoneType.name,
                achievedDateMillis = achievedDateMillis.coerceAtLeast(1L),
                parentNote = parentNote.trim().take(1000),
                updatedAtMillis = now,
                synced = false
            )
            localDb.movementRecordDao().upsert(updated)
            pushMovementRecord(updated, preferUpdate = true)
            Result.success(updated)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteMovementRecord(babyId: String, id: String): Result<Unit> =
        deleteSubDoc("movement_records", babyId, id) { localDb.movementRecordDao().deleteById(id) }

    suspend fun toggleMovementActivityCompleted(
        baby: BabyProfile,
        game: MovementGameGuide,
        dateKey: String,
        existingCompletion: MovementActivityCompletionEntity?
    ): Result<Boolean> {
        return try {
            if (existingCompletion != null) {
                deleteSubDoc("movement_completions", baby.id, existingCompletion.id) {
                    localDb.movementActivityCompletionDao().deleteById(existingCompletion.id)
                }
                Result.success(false)
            } else {
                val uid = requireUserId()
                val now = System.currentTimeMillis()
                val members = (baby.memberUids + uid).distinct()
                val docId = "mc_${baby.id}_${dateKey}_${game.id}".take(128)
                val entity = MovementActivityCompletionEntity(
                    id = docId,
                    babyId = baby.id,
                    userId = uid,
                    memberUidsCsv = members.joinToString(","),
                    activityId = game.id.take(40),
                    activityTitle = game.title.take(120),
                    dateKey = dateKey,
                    completedMillis = now,
                    createdAtMillis = now,
                    updatedAtMillis = now,
                    synced = false
                )
                localDb.movementActivityCompletionDao().upsert(entity)
                pushMovementCompletion(entity)
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Uzm. Fizyoterapiste Sor (Yalnızca Premium Üyelere Özel + Admin Yanıtlama) ---
    suspend fun submitPhysioQuestion(
        baby: BabyProfile,
        parentName: String,
        topic: PhysioTopic,
        questionText: String,
        isPremiumActive: Boolean
    ): Result<PhysioQuestionEntity> {
        return try {
            val uid = requireUserId()
            if (!isPremiumActive && !AdminConfig.isPhysioAdmin(auth.currentUser?.email)) {
                return Result.failure(IllegalStateException("Uzm. Fizyoterapiste soru sorabilmek için Premium üyelik gereklidir."))
            }
            val cleanedQuestion = questionText.trim().take(1000)
            if (cleanedQuestion.length < 10) {
                return Result.failure(IllegalArgumentException("Lütfen sorunuzu en az 10 karakter ile detaylandırın."))
            }
            val id = newId("pq")
            val now = System.currentTimeMillis()
            val ageMonths = baby.correctedMonthsExact(now).toLong().coerceIn(0L, 60L)
            val entity = PhysioQuestionEntity(
                id = id,
                userId = uid,
                parentName = parentName.trim().ifBlank { "Ebeveyn" }.take(80),
                babyId = baby.id,
                babyName = baby.firstName.trim().ifBlank { "Bebek" }.take(80),
                babyAgeMonths = ageMonths,
                topic = topic.name,
                questionText = cleanedQuestion,
                status = PhysioQuestionStatus.PENDING.name,
                answerText = null,
                answeredBy = null,
                answeredAtMillis = 0L,
                createdAtMillis = now,
                updatedAtMillis = now,
                synced = false
            )
            localDb.physioQuestionDao().upsert(entity)
            pushPhysioQuestion(entity)
            Result.success(entity)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun answerPhysioQuestion(
        question: PhysioQuestionEntity,
        answerText: String,
        adminDisplayName: String
    ): Result<Unit> {
        var docPath = "users/${question.userId}/physio_questions/${question.id}"
        return try {
            requireUserId()
            if (!AdminConfig.isPhysioAdmin(auth.currentUser?.email)) {
                return Result.failure(SecurityException("Yalnızca yetkili Uzm. Fizyoterapist hesabı yanıt yazabilir."))
            }
            val cleanedAnswer = answerText.trim().take(2000)
            if (cleanedAnswer.length < 5) {
                return Result.failure(IllegalArgumentException("Yanıtınız en az 5 karakter olmalıdır."))
            }
            val now = System.currentTimeMillis()
            val safeResponder = adminDisplayName.trim().ifBlank { AdminConfig.PHYSIO_ADMIN_DISPLAY_NAME }.take(100)
            val updated = question.copy(
                status = PhysioQuestionStatus.ANSWERED.name,
                answerText = cleanedAnswer,
                answeredBy = safeResponder,
                answeredAtMillis = now,
                updatedAtMillis = now,
                synced = false
            )
            localDb.physioQuestionDao().upsert(updated)
            val ref = db.collection("users").document(question.userId)
                .collection("physio_questions").document(question.id)
            docPath = ref.path
            val payload = mapOf(
                "status" to PhysioQuestionStatus.ANSWERED.name,
                "answerText" to cleanedAnswer,
                "answeredBy" to safeResponder,
                "answeredAtMillis" to now,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.update(payload).await()
            localDb.physioQuestionDao().upsert(updated.copy(synced = true))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePhysioQuestion(id: String): Result<Unit> {
        var docPath = "users/unknown/physio_questions/$id"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("physio_questions").document(id)
            docPath = ref.path
            localDb.physioQuestionDao().deleteById(id)
            try {
                ref.delete().await()
            } catch (cloudErr: Exception) {
                if (cloudErr is CancellationException) throw cloudErr
                handleFirestoreError(cloudErr, OperationType.DELETE, docPath)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Offline Queue Flush ---
    suspend fun syncPendingRecords(uid: String): Int {
        var syncedCount = 0
        try {
            localDb.babyDao().getUnsyncedBabies().filter { it.ownerId == uid || uid in it.memberUidsCsv.split(",") }.forEach {
                if (syncBabyToCloud(it)) syncedCount++
            }
            localDb.feedingDao().getUnsynced().forEach { if (pushFeeding(it)) syncedCount++ }
            localDb.sleepDao().getUnsynced().forEach { if (pushSleep(it)) syncedCount++ }
            localDb.diaperDao().getUnsynced().forEach { if (pushDiaper(it)) syncedCount++ }
            localDb.growthDao().getUnsynced().forEach { if (pushGrowth(it)) syncedCount++ }
            localDb.milestoneDao().getUnsynced().forEach { if (pushMilestone(it)) syncedCount++ }
            localDb.healthDao().getUnsynced().forEach { if (pushHealth(it)) syncedCount++ }
            localDb.memoryDao().getUnsynced().forEach { if (pushMemory(it)) syncedCount++ }
            localDb.reminderDao().getUnsynced().forEach { if (pushReminder(it)) syncedCount++ }
            localDb.movementRecordDao().getUnsynced().forEach { if (pushMovementRecord(it, preferUpdate = true)) syncedCount++ }
            localDb.movementActivityCompletionDao().getUnsynced().forEach { if (pushMovementCompletion(it)) syncedCount++ }
            val isAdmin = AdminConfig.isPhysioAdmin(auth.currentUser?.email)
            localDb.physioQuestionDao().getUnsynced().forEach { q ->
                when {
                    isAdmin && q.status == PhysioQuestionStatus.ANSWERED.name -> {
                        if (pushPhysioAnswer(q)) syncedCount++
                    }
                    q.userId == uid && q.status == PhysioQuestionStatus.PENDING.name -> {
                        if (pushPhysioQuestion(q)) syncedCount++
                    }
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        }
        return syncedCount
    }

    // --- Cloud Push Helpers (No `id` field inside body, filter null values, serverTimestamp) ---
    private suspend fun syncBabyToCloud(b: BabyEntity): Boolean {
        val ref = db.collection("babies").document(b.id)
        return try {
            val members = b.memberUidsCsv.split(",").filter { it.isNotBlank() }
            val payload = mapOf(
                "ownerId" to b.ownerId,
                "memberUids" to members,
                "inviteCode" to b.inviteCode,
                "firstName" to b.firstName,
                "lastName" to b.lastName,
                "gender" to b.gender,
                "birthDateMillis" to b.birthDateMillis,
                "birthTimeText" to b.birthTimeText,
                "birthWeightGrams" to b.birthWeightGrams,
                "birthHeightCm" to b.birthHeightCm,
                "birthHeadCm" to b.birthHeadCm,
                "premature" to b.premature,
                "gestationalWeeks" to b.gestationalWeeks,
                "bloodType" to b.bloodType,
                "photoUri" to b.photoUri,
                "notes" to b.notes,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            ref.set(payload).await()
            localDb.babyDao().upsert(b.copy(synced = true))
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            false
        }
    }

    private suspend fun pushFeeding(f: FeedingEntity): Boolean {
        val ref = db.collection("babies").document(f.babyId).collection("feedings").document(f.id)
        return try {
            val members = f.memberUidsCsv.split(",").filter { it.isNotBlank() }
            val payload = mapOf(
                "babyId" to f.babyId,
                "userId" to f.userId,
                "memberUids" to members,
                "feedingType" to f.feedingType,
                "side" to f.side,
                "leftMinutes" to f.leftMinutes,
                "rightMinutes" to f.rightMinutes,
                "amountMl" to f.amountMl,
                "formulaType" to f.formulaType,
                "foodName" to f.foodName,
                "allergyReaction" to f.allergyReaction,
                "reactionNotes" to f.reactionNotes,
                "timestampMillis" to f.timestampMillis,
                "notes" to f.notes,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            ref.set(payload).await()
            localDb.feedingDao().upsert(f.copy(synced = true))
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, ref.path)
            false
        }
    }

    private suspend fun pushSleep(s: SleepEntity, isUpdate: Boolean = false): Boolean {
        val ref = db.collection("babies").document(s.babyId).collection("sleeps").document(s.id)
        return try {
            val members = s.memberUidsCsv.split(",").filter { it.isNotBlank() }
            if (isUpdate) {
                val payload = mapOf(
                    "sleepType" to s.sleepType,
                    "startMillis" to s.startMillis,
                    "endMillis" to s.endMillis,
                    "durationMinutes" to s.durationMinutes,
                    "quality" to s.quality,
                    "active" to s.active,
                    "notes" to s.notes,
                    "memberUids" to members,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.update(payload).await()
            } else {
                val payload = mapOf(
                    "babyId" to s.babyId,
                    "userId" to s.userId,
                    "memberUids" to members,
                    "sleepType" to s.sleepType,
                    "startMillis" to s.startMillis,
                    "endMillis" to s.endMillis,
                    "durationMinutes" to s.durationMinutes,
                    "quality" to s.quality,
                    "active" to s.active,
                    "notes" to s.notes,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(payload).await()
            }
            localDb.sleepDao().upsert(s.copy(synced = true))
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, ref.path)
            false
        }
    }

    private suspend fun pushDiaper(d: DiaperEntity): Boolean {
        val ref = db.collection("babies").document(d.babyId).collection("diapers").document(d.id)
        return try {
            val members = d.memberUidsCsv.split(",").filter { it.isNotBlank() }
            val payload = mapOf(
                "babyId" to d.babyId,
                "userId" to d.userId,
                "memberUids" to members,
                "diaperType" to d.diaperType,
                "stoolColor" to d.stoolColor,
                "stoolConsistency" to d.stoolConsistency,
                "rashObserved" to d.rashObserved,
                "timestampMillis" to d.timestampMillis,
                "notes" to d.notes,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            ref.set(payload).await()
            localDb.diaperDao().upsert(d.copy(synced = true))
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, ref.path)
            false
        }
    }

    private suspend fun pushGrowth(g: GrowthEntity): Boolean {
        val ref = db.collection("babies").document(g.babyId).collection("growths").document(g.id)
        return try {
            val members = g.memberUidsCsv.split(",").filter { it.isNotBlank() }
            val payload = mapOf(
                "babyId" to g.babyId,
                "userId" to g.userId,
                "memberUids" to members,
                "weightKg" to g.weightKg,
                "heightCm" to g.heightCm,
                "headCm" to g.headCm,
                "timestampMillis" to g.timestampMillis,
                "notes" to g.notes,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            ref.set(payload).await()
            localDb.growthDao().upsert(g.copy(synced = true))
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, ref.path)
            false
        }
    }

    private suspend fun pushMilestone(m: MilestoneEntity): Boolean {
        val ref = db.collection("babies").document(m.babyId).collection("milestones").document(m.id)
        return try {
            val members = m.memberUidsCsv.split(",").filter { it.isNotBlank() }
            val existing = try { ref.get().await() } catch (_: Exception) { null }
            if (existing != null && existing.exists()) {
                val payload = mapOf(
                    "completed" to m.completed,
                    "completedMillis" to m.completedMillis,
                    "notes" to m.notes,
                    "memberUids" to members,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.update(payload).await()
            } else {
                val payload = mapOf(
                    "babyId" to m.babyId,
                    "userId" to m.userId,
                    "memberUids" to members,
                    "milestoneKey" to m.milestoneKey,
                    "category" to m.category,
                    "title" to m.title,
                    "targetMonth" to m.targetMonth,
                    "completed" to m.completed,
                    "completedMillis" to m.completedMillis,
                    "notes" to m.notes,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(payload).await()
            }
            localDb.milestoneDao().upsert(m.copy(synced = true))
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, ref.path)
            false
        }
    }

    private suspend fun pushHealth(h: HealthEntity, isUpdate: Boolean = false): Boolean {
        val ref = db.collection("babies").document(h.babyId).collection("healths").document(h.id)
        return try {
            val members = h.memberUidsCsv.split(",").filter { it.isNotBlank() }
            if (isUpdate) {
                val payload = mapOf(
                    "status" to h.status,
                    "completedMillis" to h.completedMillis,
                    "notes" to h.notes,
                    "memberUids" to members,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                try {
                    ref.update(payload).await()
                } catch (updateErr: FirebaseFirestoreException) {
                    if (updateErr.code == FirebaseFirestoreException.Code.NOT_FOUND) {
                        val fullPayload = mapOf(
                            "babyId" to h.babyId,
                            "userId" to h.userId,
                            "memberUids" to members,
                            "recordType" to h.recordType,
                            "title" to h.title,
                            "subtitle" to h.subtitle,
                            "doseOrDetail" to h.doseOrDetail,
                            "status" to h.status,
                            "scheduledMillis" to h.scheduledMillis,
                            "completedMillis" to h.completedMillis,
                            "doctorName" to h.doctorName,
                            "clinicName" to h.clinicName,
                            "sourceInfo" to h.sourceInfo,
                            "notes" to h.notes,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        ).filterValues { it != null }
                        ref.set(fullPayload).await()
                    } else {
                        throw updateErr
                    }
                }
            } else {
                val payload = mapOf(
                    "babyId" to h.babyId,
                    "userId" to h.userId,
                    "memberUids" to members,
                    "recordType" to h.recordType,
                    "title" to h.title,
                    "subtitle" to h.subtitle,
                    "doseOrDetail" to h.doseOrDetail,
                    "status" to h.status,
                    "scheduledMillis" to h.scheduledMillis,
                    "completedMillis" to h.completedMillis,
                    "doctorName" to h.doctorName,
                    "clinicName" to h.clinicName,
                    "sourceInfo" to h.sourceInfo,
                    "notes" to h.notes,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(payload).await()
            }
            val latestLocal = localDb.healthDao().getById(h.id)
            if (latestLocal == null || latestLocal.updatedAtMillis == h.updatedAtMillis) {
                localDb.healthDao().upsert(h.copy(synced = true))
            }
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, ref.path)
            false
        }
    }

    private suspend fun pushMemory(m: MemoryEntity): Boolean {
        val ref = db.collection("babies").document(m.babyId).collection("memories").document(m.id)
        return try {
            val members = m.memberUidsCsv.split(",").filter { it.isNotBlank() }
            val payload = mapOf(
                "babyId" to m.babyId,
                "userId" to m.userId,
                "memberUids" to members,
                "title" to m.title,
                "milestoneTag" to m.milestoneTag,
                "mediaType" to m.mediaType,
                "mediaUri" to m.mediaUri,
                "note" to m.note,
                "timestampMillis" to m.timestampMillis,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            ref.set(payload).await()
            localDb.memoryDao().upsert(m.copy(synced = true))
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, ref.path)
            false
        }
    }

    private suspend fun pushReminder(r: ReminderEntity, isUpdate: Boolean = false): Boolean {
        val ref = db.collection("babies").document(r.babyId).collection("reminders").document(r.id)
        return try {
            val members = r.memberUidsCsv.split(",").filter { it.isNotBlank() }
            if (isUpdate) {
                val payload = mapOf(
                    "category" to r.category,
                    "title" to r.title,
                    "message" to r.message,
                    "hourOfDay" to r.hourOfDay,
                    "minuteOfHour" to r.minuteOfHour,
                    "repeatDaily" to r.repeatDaily,
                    "enabled" to r.enabled,
                    "scheduledMillis" to r.scheduledMillis,
                    "memberUids" to members,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.update(payload).await()
            } else {
                val payload = mapOf(
                    "babyId" to r.babyId,
                    "userId" to r.userId,
                    "memberUids" to members,
                    "category" to r.category,
                    "title" to r.title,
                    "message" to r.message,
                    "hourOfDay" to r.hourOfDay,
                    "minuteOfHour" to r.minuteOfHour,
                    "repeatDaily" to r.repeatDaily,
                    "enabled" to r.enabled,
                    "scheduledMillis" to r.scheduledMillis,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
            localDb.reminderDao().upsert(r.copy(synced = true))
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, ref.path)
            false
        }
    }

    private suspend fun pushMovementRecord(r: MovementRecordEntity, preferUpdate: Boolean): Boolean {
        val ref = db.collection("babies").document(r.babyId).collection("movement_records").document(r.id)
        return try {
            val members = r.memberUidsCsv.split(",").filter { it.isNotBlank() }
            val createPayload = mapOf(
                "babyId" to r.babyId,
                "userId" to r.userId,
                "memberUids" to members,
                "milestoneType" to r.milestoneType,
                "achievedDateMillis" to r.achievedDateMillis,
                "parentNote" to r.parentNote,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (preferUpdate) {
                try {
                    val updatePayload = mapOf(
                        "milestoneType" to r.milestoneType,
                        "achievedDateMillis" to r.achievedDateMillis,
                        "parentNote" to r.parentNote,
                        "memberUids" to members,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    ref.update(updatePayload).await()
                } catch (fsErr: FirebaseFirestoreException) {
                    if (fsErr.code == FirebaseFirestoreException.Code.NOT_FOUND) {
                        ref.set(createPayload).await()
                    } else {
                        throw fsErr
                    }
                }
            } else {
                ref.set(createPayload).await()
            }
            localDb.movementRecordDao().upsert(r.copy(synced = true))
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, ref.path)
            false
        }
    }

    private suspend fun pushMovementCompletion(c: MovementActivityCompletionEntity): Boolean {
        val ref = db.collection("babies").document(c.babyId).collection("movement_completions").document(c.id)
        return try {
            val members = c.memberUidsCsv.split(",").filter { it.isNotBlank() }
            val payload = mapOf(
                "babyId" to c.babyId,
                "userId" to c.userId,
                "memberUids" to members,
                "activityId" to c.activityId,
                "activityTitle" to c.activityTitle,
                "dateKey" to c.dateKey,
                "completedMillis" to c.completedMillis,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            try {
                val updatePayload = mapOf(
                    "activityId" to c.activityId,
                    "activityTitle" to c.activityTitle,
                    "dateKey" to c.dateKey,
                    "completedMillis" to c.completedMillis,
                    "memberUids" to members,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.update(updatePayload).await()
            } catch (fsErr: FirebaseFirestoreException) {
                if (fsErr.code == FirebaseFirestoreException.Code.NOT_FOUND) {
                    ref.set(payload).await()
                } else {
                    throw fsErr
                }
            }
            localDb.movementActivityCompletionDao().upsert(c.copy(synced = true))
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, ref.path)
            false
        }
    }

    private suspend fun pushPhysioQuestion(q: PhysioQuestionEntity): Boolean {
        val ref = db.collection("users").document(q.userId).collection("physio_questions").document(q.id)
        return try {
            val payload = mapOf(
                "userId" to q.userId,
                "parentName" to q.parentName,
                "babyId" to q.babyId,
                "babyName" to q.babyName,
                "babyAgeMonths" to q.babyAgeMonths,
                "topic" to q.topic,
                "questionText" to q.questionText,
                "status" to PhysioQuestionStatus.PENDING.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            ref.set(payload).await()
            localDb.physioQuestionDao().upsert(q.copy(synced = true))
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, ref.path)
            false
        }
    }

    private suspend fun pushPhysioAnswer(q: PhysioQuestionEntity): Boolean {
        val ref = db.collection("users").document(q.userId).collection("physio_questions").document(q.id)
        return try {
            val answerText = q.answerText?.trim().orEmpty()
            if (answerText.length < 5) return false
            val payload = mapOf(
                "status" to PhysioQuestionStatus.ANSWERED.name,
                "answerText" to answerText,
                "answeredBy" to (q.answeredBy?.takeIf { it.isNotBlank() } ?: AdminConfig.PHYSIO_ADMIN_DISPLAY_NAME),
                "answeredAtMillis" to q.answeredAtMillis.coerceAtLeast(0L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.update(payload).await()
            localDb.physioQuestionDao().upsert(q.copy(synced = true))
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, ref.path)
            false
        }
    }

    suspend fun getAllLocalReminderIds(): List<String> = withContext(Dispatchers.IO) {
        localDb.reminderDao().getAllIds()
    }

    suspend fun clearLocalDatabase() {
        withContext(Dispatchers.IO + NonCancellable) {
            localDb.clearAllTables()
        }
    }

    suspend fun deleteAccountCloudData(): Result<Unit> {
        var currentPath = "users"
        return try {
            val uid = requireUserId()

            // 1. Delete user's physiotherapist Q&A subcollection
            val physioPath = "users/$uid/physio_questions"
            currentPath = physioPath
            deleteQueryInBatches(
                query = db.collection("users").document(uid).collection("physio_questions"),
                pathForLog = physioPath
            )

            // 2. Delete owned babies (subcollections + invite + baby doc) or leave shared babies
            currentPath = "babies"
            val babiesSnap = db.collection("babies")
                .whereArrayContains("memberUids", uid)
                .get()
                .await()

            val subcollections = listOf(
                "feedings",
                "sleeps",
                "diapers",
                "growths",
                "milestones",
                "healths",
                "memories",
                "reminders",
                "movement_records",
                "movement_completions"
            )

            for (babyDoc in babiesSnap.documents) {
                val ownerId = babyDoc.getString("ownerId").orEmpty()
                if (ownerId == uid) {
                    for (sub in subcollections) {
                        val subPath = "babies/${babyDoc.id}/$sub"
                        currentPath = subPath
                        deleteQueryInBatches(
                            query = babyDoc.reference.collection(sub).whereArrayContains("memberUids", uid),
                            pathForLog = subPath
                        )
                    }
                    val inviteCode = babyDoc.getString("inviteCode").orEmpty()
                    if (inviteCode.isNotBlank()) {
                        currentPath = "invites/$inviteCode"
                        try {
                            db.collection("invites").document(inviteCode).delete().await()
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: FirebaseFirestoreException) {
                            if (e.code != FirebaseFirestoreException.Code.NOT_FOUND) {
                                handleFirestoreError(e, OperationType.DELETE, currentPath)
                            }
                        }
                    }
                    currentPath = "babies/${babyDoc.id}"
                    babyDoc.reference.delete().await()
                } else {
                    val members = (babyDoc.get("memberUids") as? List<*>)
                        ?.filterIsInstance<String>()
                        .orEmpty()
                    val remaining = members.filter { it != uid }
                    if (remaining.size != members.size && ownerId in remaining) {
                        currentPath = "babies/${babyDoc.id}"
                        babyDoc.reference.update(
                            mapOf(
                                "memberUids" to remaining,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                }
            }

            // 3. Delete user profile document
            currentPath = "users/$uid"
            try {
                db.collection("users").document(uid).delete().await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: FirebaseFirestoreException) {
                if (e.code != FirebaseFirestoreException.Code.NOT_FOUND) {
                    throw e
                }
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, currentPath)
            Result.failure(e)
        }
    }

    private suspend fun deleteQueryInBatches(query: Query, pathForLog: String) {
        val snapshot = query.get().await()
        if (snapshot.isEmpty) return
        val docs = snapshot.documents
        var index = 0
        while (index < docs.size) {
            val batch = db.batch()
            val end = minOf(index + 450, docs.size)
            for (i in index until end) {
                batch.delete(docs[i].reference)
            }
            try {
                batch.commit().await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.DELETE, pathForLog)
                throw e
            }
            index = end
        }
    }

    private suspend fun deleteSubDoc(
        subcollection: String,
        babyId: String,
        id: String,
        deleteLocal: suspend () -> Unit
    ): Result<Unit> {
        val ref = db.collection("babies").document(babyId).collection(subcollection).document(id)
        return try {
            deleteLocal()
            try {
                ref.delete().await()
            } catch (cloudErr: Exception) {
                if (cloudErr is CancellationException) throw cloudErr
                handleFirestoreError(cloudErr, OperationType.DELETE, ref.path)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

// --- Safe Snapshot Mappers ---
private fun BabyEntity.toDomain(): BabyProfile = BabyProfile(
    id = id,
    ownerId = ownerId,
    memberUids = memberUidsCsv.split(",").filter { it.isNotBlank() },
    inviteCode = inviteCode,
    firstName = firstName,
    lastName = lastName,
    gender = gender,
    birthDateMillis = birthDateMillis,
    birthTimeText = birthTimeText,
    birthWeightGrams = birthWeightGrams,
    birthHeightCm = birthHeightCm,
    birthHeadCm = birthHeadCm,
    premature = premature,
    gestationalWeeks = gestationalWeeks,
    bloodType = bloodType,
    photoUri = photoUri,
    notes = notes,
    createdAt = Timestamp(createdAtMillis / 1000, 0),
    updatedAt = Timestamp(updatedAtMillis / 1000, 0)
)

@Suppress("UNCHECKED_CAST")
private fun DocumentSnapshot.toBabyEntity(): BabyEntity? {
    val data = data ?: return null
    val ownerId = data["ownerId"] as? String ?: return null
    val members = (data["memberUids"] as? List<*>)?.filterIsInstance<String>().orEmpty()
    val createdMs = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: System.currentTimeMillis()
    val updatedMs = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: createdMs
    return BabyEntity(
        id = id,
        ownerId = ownerId,
        memberUidsCsv = members.joinToString(","),
        inviteCode = data["inviteCode"] as? String ?: "",
        firstName = data["firstName"] as? String ?: "Bebek",
        lastName = data["lastName"] as? String ?: "",
        gender = data["gender"] as? String ?: BabyGender.BELIRTILMEDI.name,
        birthDateMillis = (data["birthDateMillis"] as? Number)?.toLong() ?: System.currentTimeMillis(),
        birthTimeText = data["birthTimeText"] as? String ?: "09:00",
        birthWeightGrams = (data["birthWeightGrams"] as? Number)?.toLong() ?: 3200L,
        birthHeightCm = (data["birthHeightCm"] as? Number)?.toDouble() ?: 50.0,
        birthHeadCm = (data["birthHeadCm"] as? Number)?.toDouble() ?: 34.5,
        premature = data["premature"] as? Boolean ?: false,
        gestationalWeeks = (data["gestationalWeeks"] as? Number)?.toLong() ?: 39L,
        bloodType = data["bloodType"] as? String,
        photoUri = data["photoUri"] as? String,
        notes = data["notes"] as? String,
        createdAtMillis = createdMs,
        updatedAtMillis = updatedMs,
        synced = true
    )
}

private fun DocumentSnapshot.toFeedingEntity(babyId: String): FeedingEntity? {
    val data = data ?: return null
    val members = (data["memberUids"] as? List<*>)?.filterIsInstance<String>().orEmpty()
    val createdMs = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: System.currentTimeMillis()
    val updatedMs = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: createdMs
    return FeedingEntity(
        id = id,
        babyId = data["babyId"] as? String ?: babyId,
        userId = data["userId"] as? String ?: "",
        memberUidsCsv = members.joinToString(","),
        feedingType = data["feedingType"] as? String ?: FeedingType.BREAST.name,
        side = data["side"] as? String ?: BreastSide.NONE.name,
        leftMinutes = (data["leftMinutes"] as? Number)?.toLong() ?: 0L,
        rightMinutes = (data["rightMinutes"] as? Number)?.toLong() ?: 0L,
        amountMl = (data["amountMl"] as? Number)?.toLong() ?: 0L,
        formulaType = data["formulaType"] as? String ?: "",
        foodName = data["foodName"] as? String ?: "",
        allergyReaction = data["allergyReaction"] as? String ?: "YOK",
        reactionNotes = data["reactionNotes"] as? String,
        timestampMillis = (data["timestampMillis"] as? Number)?.toLong() ?: createdMs,
        notes = data["notes"] as? String,
        createdAtMillis = createdMs,
        updatedAtMillis = updatedMs,
        synced = true
    )
}

private fun DocumentSnapshot.toSleepEntity(babyId: String): SleepEntity? {
    val data = data ?: return null
    val members = (data["memberUids"] as? List<*>)?.filterIsInstance<String>().orEmpty()
    val createdMs = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: System.currentTimeMillis()
    val updatedMs = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: createdMs
    return SleepEntity(
        id = id,
        babyId = data["babyId"] as? String ?: babyId,
        userId = data["userId"] as? String ?: "",
        memberUidsCsv = members.joinToString(","),
        sleepType = data["sleepType"] as? String ?: SleepType.DAY_NAP.name,
        startMillis = (data["startMillis"] as? Number)?.toLong() ?: createdMs,
        endMillis = (data["endMillis"] as? Number)?.toLong() ?: createdMs,
        durationMinutes = (data["durationMinutes"] as? Number)?.toLong() ?: 0L,
        quality = data["quality"] as? String ?: SleepQuality.PEACEFUL.name,
        active = data["active"] as? Boolean ?: false,
        notes = data["notes"] as? String,
        createdAtMillis = createdMs,
        updatedAtMillis = updatedMs,
        synced = true
    )
}

private fun DocumentSnapshot.toDiaperEntity(babyId: String): DiaperEntity? {
    val data = data ?: return null
    val members = (data["memberUids"] as? List<*>)?.filterIsInstance<String>().orEmpty()
    val createdMs = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: System.currentTimeMillis()
    val updatedMs = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: createdMs
    return DiaperEntity(
        id = id,
        babyId = data["babyId"] as? String ?: babyId,
        userId = data["userId"] as? String ?: "",
        memberUidsCsv = members.joinToString(","),
        diaperType = data["diaperType"] as? String ?: DiaperType.WET.name,
        stoolColor = data["stoolColor"] as? String ?: "",
        stoolConsistency = data["stoolConsistency"] as? String ?: "",
        rashObserved = data["rashObserved"] as? Boolean ?: false,
        timestampMillis = (data["timestampMillis"] as? Number)?.toLong() ?: createdMs,
        notes = data["notes"] as? String,
        createdAtMillis = createdMs,
        updatedAtMillis = updatedMs,
        synced = true
    )
}

private fun DocumentSnapshot.toGrowthEntity(babyId: String): GrowthEntity? {
    val data = data ?: return null
    val members = (data["memberUids"] as? List<*>)?.filterIsInstance<String>().orEmpty()
    val createdMs = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: System.currentTimeMillis()
    val updatedMs = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: createdMs
    return GrowthEntity(
        id = id,
        babyId = data["babyId"] as? String ?: babyId,
        userId = data["userId"] as? String ?: "",
        memberUidsCsv = members.joinToString(","),
        weightKg = (data["weightKg"] as? Number)?.toDouble() ?: 3.5,
        heightCm = (data["heightCm"] as? Number)?.toDouble() ?: 50.0,
        headCm = (data["headCm"] as? Number)?.toDouble() ?: 35.0,
        timestampMillis = (data["timestampMillis"] as? Number)?.toLong() ?: createdMs,
        notes = data["notes"] as? String,
        createdAtMillis = createdMs,
        updatedAtMillis = updatedMs,
        synced = true
    )
}

private fun DocumentSnapshot.toMilestoneEntity(babyId: String): MilestoneEntity? {
    val data = data ?: return null
    val members = (data["memberUids"] as? List<*>)?.filterIsInstance<String>().orEmpty()
    val createdMs = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: System.currentTimeMillis()
    val updatedMs = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: createdMs
    return MilestoneEntity(
        id = id,
        babyId = data["babyId"] as? String ?: babyId,
        userId = data["userId"] as? String ?: "",
        memberUidsCsv = members.joinToString(","),
        milestoneKey = data["milestoneKey"] as? String ?: id,
        category = data["category"] as? String ?: MilestoneCategory.MOTOR.name,
        title = data["title"] as? String ?: "",
        targetMonth = (data["targetMonth"] as? Number)?.toLong() ?: 1L,
        completed = data["completed"] as? Boolean ?: false,
        completedMillis = (data["completedMillis"] as? Number)?.toLong() ?: 0L,
        notes = data["notes"] as? String,
        createdAtMillis = createdMs,
        updatedAtMillis = updatedMs,
        synced = true
    )
}

private fun DocumentSnapshot.toHealthEntity(babyId: String): HealthEntity? {
    val data = data ?: return null
    val members = (data["memberUids"] as? List<*>)?.filterIsInstance<String>().orEmpty()
    val createdMs = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: System.currentTimeMillis()
    val updatedMs = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: createdMs
    return HealthEntity(
        id = id,
        babyId = data["babyId"] as? String ?: babyId,
        userId = data["userId"] as? String ?: "",
        memberUidsCsv = members.joinToString(","),
        recordType = data["recordType"] as? String ?: HealthRecordType.VACCINE.name,
        title = data["title"] as? String ?: "",
        subtitle = data["subtitle"] as? String ?: "",
        doseOrDetail = data["doseOrDetail"] as? String,
        status = data["status"] as? String ?: HealthStatus.PLANNED.name,
        scheduledMillis = (data["scheduledMillis"] as? Number)?.toLong() ?: createdMs,
        completedMillis = (data["completedMillis"] as? Number)?.toLong() ?: 0L,
        doctorName = data["doctorName"] as? String,
        clinicName = data["clinicName"] as? String,
        sourceInfo = data["sourceInfo"] as? String,
        notes = data["notes"] as? String,
        createdAtMillis = createdMs,
        updatedAtMillis = updatedMs,
        synced = true
    )
}

private fun DocumentSnapshot.toMemoryEntity(babyId: String): MemoryEntity? {
    val data = data ?: return null
    val members = (data["memberUids"] as? List<*>)?.filterIsInstance<String>().orEmpty()
    val createdMs = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: System.currentTimeMillis()
    val updatedMs = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: createdMs
    return MemoryEntity(
        id = id,
        babyId = data["babyId"] as? String ?: babyId,
        userId = data["userId"] as? String ?: "",
        memberUidsCsv = members.joinToString(","),
        title = data["title"] as? String ?: "",
        milestoneTag = data["milestoneTag"] as? String ?: MemoryTag.ALBUM.name,
        mediaType = data["mediaType"] as? String ?: MemoryMediaType.NOTE.name,
        mediaUri = data["mediaUri"] as? String,
        note = data["note"] as? String ?: "",
        timestampMillis = (data["timestampMillis"] as? Number)?.toLong() ?: createdMs,
        createdAtMillis = createdMs,
        updatedAtMillis = updatedMs,
        synced = true
    )
}

private fun DocumentSnapshot.toReminderEntity(babyId: String): ReminderEntity? {
    val data = data ?: return null
    val members = (data["memberUids"] as? List<*>)?.filterIsInstance<String>().orEmpty()
    val createdMs = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: System.currentTimeMillis()
    val updatedMs = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: createdMs
    return ReminderEntity(
        id = id,
        babyId = data["babyId"] as? String ?: babyId,
        userId = data["userId"] as? String ?: "",
        memberUidsCsv = members.joinToString(","),
        category = data["category"] as? String ?: ReminderCategory.FEEDING.name,
        title = data["title"] as? String ?: "",
        message = data["message"] as? String ?: "",
        hourOfDay = (data["hourOfDay"] as? Number)?.toLong() ?: 9L,
        minuteOfHour = (data["minuteOfHour"] as? Number)?.toLong() ?: 0L,
        repeatDaily = data["repeatDaily"] as? Boolean ?: true,
        enabled = data["enabled"] as? Boolean ?: false,
        scheduledMillis = (data["scheduledMillis"] as? Number)?.toLong() ?: createdMs,
        createdAtMillis = createdMs,
        updatedAtMillis = updatedMs,
        synced = true
    )
}

private fun DocumentSnapshot.toMovementRecordEntity(babyId: String): MovementRecordEntity? {
    val data = data ?: return null
    val members = (data["memberUids"] as? List<*>)?.filterIsInstance<String>().orEmpty()
    val createdMs = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: System.currentTimeMillis()
    val updatedMs = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: createdMs
    return MovementRecordEntity(
        id = id,
        babyId = data["babyId"] as? String ?: babyId,
        userId = data["userId"] as? String ?: "",
        memberUidsCsv = members.joinToString(","),
        milestoneType = data["milestoneType"] as? String ?: MovementMilestoneType.FOUR_POINT_STANCE.name,
        achievedDateMillis = (data["achievedDateMillis"] as? Number)?.toLong() ?: createdMs,
        parentNote = data["parentNote"] as? String ?: "",
        createdAtMillis = createdMs,
        updatedAtMillis = updatedMs,
        synced = true
    )
}

private fun DocumentSnapshot.toMovementCompletionEntity(babyId: String): MovementActivityCompletionEntity? {
    val data = data ?: return null
    val members = (data["memberUids"] as? List<*>)?.filterIsInstance<String>().orEmpty()
    val createdMs = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: System.currentTimeMillis()
    val updatedMs = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: createdMs
    return MovementActivityCompletionEntity(
        id = id,
        babyId = data["babyId"] as? String ?: babyId,
        userId = data["userId"] as? String ?: "",
        memberUidsCsv = members.joinToString(","),
        activityId = data["activityId"] as? String ?: "",
        activityTitle = data["activityTitle"] as? String ?: "",
        dateKey = data["dateKey"] as? String ?: "",
        completedMillis = (data["completedMillis"] as? Number)?.toLong() ?: createdMs,
        createdAtMillis = createdMs,
        updatedAtMillis = updatedMs,
        synced = true
    )
}

private fun DocumentSnapshot.toPhysioQuestionEntity(uid: String): PhysioQuestionEntity? {
    val data = data ?: return null
    val createdMs = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: System.currentTimeMillis()
    val updatedMs = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: createdMs
    return PhysioQuestionEntity(
        id = id,
        userId = data["userId"] as? String ?: uid,
        parentName = data["parentName"] as? String,
        babyId = data["babyId"] as? String ?: "",
        babyName = data["babyName"] as? String ?: "Bebek",
        babyAgeMonths = (data["babyAgeMonths"] as? Number)?.toLong() ?: 0L,
        topic = data["topic"] as? String ?: PhysioTopic.GENERAL.name,
        questionText = data["questionText"] as? String ?: "",
        status = data["status"] as? String ?: PhysioQuestionStatus.PENDING.name,
        answerText = data["answerText"] as? String,
        answeredBy = data["answeredBy"] as? String,
        answeredAtMillis = (data["answeredAtMillis"] as? Number)?.toLong() ?: 0L,
        createdAtMillis = createdMs,
        updatedAtMillis = updatedMs,
        synced = true
    )
}

