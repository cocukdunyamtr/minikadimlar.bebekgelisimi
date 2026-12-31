package com.example.ui.viewmodel

import android.app.Activity
import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ads.InterstitialAdCounterPolicy
import com.example.billing.PlayBillingEvent
import com.example.billing.PlayBillingManager
import com.example.data.local.*
import com.example.data.preferences.UserPreferences
import com.example.data.repository.MinikRepository
import com.example.domain.*
import com.example.firebase.reauthenticateWithGoogle
import com.example.notifications.LeapNotificationScheduler
import com.example.notifications.ReminderScheduler
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val appContext: Context,
    private val repository: MinikRepository,
    private val prefs: UserPreferences,
    val currentUserId: String,
    private val initialDisplayName: String,
    private val initialEmail: String,
    private val initialPhotoUrl: String?
) : ViewModel() {

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _isDeletingAccount = MutableStateFlow(false)
    val isDeletingAccount: StateFlow<Boolean> = _isDeletingAccount.asStateFlow()

    private val billingManager = PlayBillingManager(appContext)
    val billingBusy: StateFlow<Boolean> = billingManager.isBillingBusy
    val billingPrices: StateFlow<Map<String, String>> = billingManager.formattedPrices

    val userProfile: StateFlow<UserProfile?> = repository.observeUserProfile(currentUserId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val babies: StateFlow<List<BabyProfile>> = repository.observeLocalBabies(currentUserId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val selectedBaby: StateFlow<BabyProfile?> = combine(
        babies,
        prefs.selectedBabyId
    ) { list, savedId ->
        list.firstOrNull { it.id == savedId } ?: list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    private val selectedBabyIdFlow: Flow<String?> = selectedBaby.map { it?.id }.distinctUntilChanged()

    val feedings: StateFlow<List<FeedingEntity>> = selectedBabyIdFlow
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeFeedings(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val sleeps: StateFlow<List<SleepEntity>> = selectedBabyIdFlow
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeSleeps(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val diapers: StateFlow<List<DiaperEntity>> = selectedBabyIdFlow
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeDiapers(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val growths: StateFlow<List<GrowthEntity>> = selectedBabyIdFlow
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeGrowths(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val milestones: StateFlow<List<MilestoneEntity>> = selectedBabyIdFlow
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeMilestones(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val healths: StateFlow<List<HealthEntity>> = selectedBabyIdFlow
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeHealths(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val memories: StateFlow<List<MemoryEntity>> = selectedBabyIdFlow
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeMemories(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val reminders: StateFlow<List<ReminderEntity>> = selectedBabyIdFlow
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeReminders(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val movementRecords: StateFlow<List<MovementRecordEntity>> = selectedBabyIdFlow
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeMovementRecords(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val movementCompletions: StateFlow<List<MovementActivityCompletionEntity>> = selectedBabyIdFlow
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeMovementCompletions(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val isPhysioAdmin: Boolean = AdminConfig.isPhysioAdmin(initialEmail)

    private val userProfileWithStartupFallback: Flow<UserProfile?> = merge(
        userProfile,
        flow {
            kotlinx.coroutines.delay(1500L)
            emit(userProfile.value)
        }
    )

    val isPremiumResolved: StateFlow<Boolean?> = combine(
        userProfileWithStartupFallback,
        prefs.observePremiumActive(currentUserId)
    ) { profile, cached ->
        isPhysioAdmin || (profile?.hasActivePremium ?: cached)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        if (isPhysioAdmin) true else null
    )

    val isPremium: StateFlow<Boolean> = isPremiumResolved
        .map { it == true }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), isPhysioAdmin)

    private val _interstitialTrigger = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val interstitialTrigger: SharedFlow<Unit> = _interstitialTrigger.asSharedFlow()

    val activePremiumPlan: StateFlow<PremiumPlan?> = combine(
        userProfile,
        prefs.observePremiumPlan(currentUserId)
    ) { profile, cachedPlan ->
        val active = isPhysioAdmin || (profile?.hasActivePremium ?: (cachedPlan != null))
        val rawPlan = profile?.premiumPlan ?: cachedPlan
        when {
            !active -> null
            rawPlan == null && isPhysioAdmin -> PremiumPlan.YEARLY
            else -> PremiumPlan.fromRaw(rawPlan)
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        if (isPhysioAdmin) PremiumPlan.YEARLY else null
    )

    val physioQuestions: StateFlow<List<PhysioQuestionEntity>> = (
        if (isPhysioAdmin) repository.observeAllPhysioQuestionsForAdmin()
        else repository.observePhysioQuestions(currentUserId)
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val leapDayKeyFlow = MutableStateFlow(
        LeapCalendarCalculator.formatDateKey(System.currentTimeMillis())
    )

    val leapSettings: StateFlow<LeapSettings> = prefs.observeLeapSettings(currentUserId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), LeapSettings())

    val leapNotificationLogs: StateFlow<List<LeapNotificationLogEntity>> =
        repository.observeLeapNotificationLogs(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val leapCalendarSnapshot: StateFlow<LeapCalendarSnapshot?> = combine(
        selectedBaby,
        leapDayKeyFlow
    ) { baby, _ ->
        baby?.let { LeapCalendarCalculator.buildSnapshot(it) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    init {
        viewModelScope.launch {
            repository.ensureOrUpdateUserProfile(
                displayName = initialDisplayName,
                email = initialEmail,
                relationRole = RelationRole.ANNE,
                photoUrl = initialPhotoUrl,
                preserveExistingProfile = true
            )
            repository.syncPendingRecords(currentUserId)
        }
        viewModelScope.launch {
            repository.streamBabiesFromCloud(currentUserId).collect()
        }
        viewModelScope.launch {
            if (isPhysioAdmin) {
                repository.streamAllPhysioQuestionsForAdmin(currentUserId).collect()
            } else {
                repository.streamPhysioQuestionsFromCloud(currentUserId).collect()
            }
        }
        viewModelScope.launch {
            selectedBabyIdFlow.collectLatest { babyId ->
                if (!babyId.isNullOrBlank()) {
                    repository.streamBabySubcollectionsFromCloud(currentUserId, babyId).collect()
                }
            }
        }
        viewModelScope.launch {
            physioQuestions.collect { list ->
                handlePhysioNotifications(list)
            }
        }
        viewModelScope.launch {
            prefs.setLastActiveUid(currentUserId)
            combine(babies, leapSettings, leapDayKeyFlow) { babyList, settings, _ ->
                babyList to settings
            }.collectLatest { (babyList, settings) ->
                LeapNotificationScheduler.syncForUser(
                    context = appContext,
                    userId = currentUserId,
                    babies = babyList,
                    settings = settings
                )
            }
        }
        viewModelScope.launch {
            billingManager.events.collect { event ->
                when (event) {
                    is PlayBillingEvent.PurchaseSucceeded -> {
                        applyVerifiedPremiumPurchase(event.plan, restored = event.restored)
                    }
                    is PlayBillingEvent.PurchasePending -> {
                        _statusMessage.value =
                            "Ödemeniz Google Play onayı bekliyor. Onaylandığında Premium üyeliğiniz otomatik açılacaktır."
                    }
                    is PlayBillingEvent.PurchaseCancelled -> {
                        _statusMessage.value = "Satın alma işlemi iptal edildi."
                    }
                    is PlayBillingEvent.Info -> {
                        _statusMessage.value = event.message
                    }
                    is PlayBillingEvent.Error -> {
                        _statusMessage.value = event.message
                    }
                }
            }
        }
    }

    override fun onCleared() {
        billingManager.release()
        super.onCleared()
    }

    private suspend fun handlePhysioNotifications(questions: List<PhysioQuestionEntity>) {
        if (questions.isEmpty()) return
        if (isPhysioAdmin) {
            val notifiedIds = prefs.getNotifiedAdminQuestionIds(currentUserId)
            val newPending = questions.filter { q ->
                PhysioQuestionStatus.fromRaw(q.status) == PhysioQuestionStatus.PENDING &&
                    q.id !in notifiedIds
            }
            if (newPending.isNotEmpty()) {
                newPending.take(3).forEach { q ->
                    val sender = q.parentName?.takeIf { it.isNotBlank() } ?: "Ebeveyn"
                    val preview = q.questionText.trim().take(90)
                    ReminderScheduler.showPhysioQuestionNotification(
                        context = appContext,
                        questionId = q.id,
                        title = "Yeni Uzm. Fizyoterapist Sorusu",
                        message = "$sender (${q.babyName}): $preview"
                    )
                }
                prefs.markAdminQuestionsNotified(currentUserId, newPending.map { it.id })
                _statusMessage.value = if (newPending.size == 1) {
                    val q = newPending.first()
                    "Yeni soru geldi: ${q.parentName?.takeIf { it.isNotBlank() } ?: "Ebeveyn"} (${q.babyName})"
                } else {
                    "${newPending.size} yeni ebeveyn sorusu yanıt bekliyor."
                }
            }
        } else {
            val notifiedKeys = prefs.getNotifiedParentAnswerKeys(currentUserId)
            val newAnswered = questions.filter { q ->
                PhysioQuestionStatus.fromRaw(q.status) == PhysioQuestionStatus.ANSWERED &&
                    !q.answerText.isNullOrBlank() &&
                    answerNotificationKey(q) !in notifiedKeys
            }
            if (newAnswered.isNotEmpty()) {
                newAnswered.take(3).forEach { q ->
                    val responder = q.answeredBy?.takeIf { it.isNotBlank() } ?: AdminConfig.PHYSIO_ADMIN_DISPLAY_NAME
                    val preview = q.answerText.orEmpty().trim().take(90)
                    ReminderScheduler.showPhysioAnswerNotification(
                        context = appContext,
                        questionId = q.id,
                        title = "Uzm. Fizyoterapist Sorunuz Yanıtlandı",
                        message = "${q.babyName} için $responder yanıtladı: $preview"
                    )
                }
                prefs.markParentAnswersNotified(newAnswered.map(::answerNotificationKey), currentUserId)
                val first = newAnswered.first()
                _statusMessage.value = "${first.answeredBy?.takeIf { it.isNotBlank() } ?: AdminConfig.PHYSIO_ADMIN_DISPLAY_NAME} sorunuzu yanıtladı!"
            }
        }
    }

    private fun answerNotificationKey(q: PhysioQuestionEntity): String {
        val stamp = if (q.answeredAtMillis > 0L) q.answeredAtMillis.toString() else "legacy"
        return "${q.id}:$stamp"
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun postMessage(msg: String) {
        _statusMessage.value = msg
    }

    private fun recordSavedActionForAd() {
        if (isPremium.value) return
        viewModelScope.launch {
            val newCount = prefs.incrementSavedActionCount(currentUserId)
            if (InterstitialAdCounterPolicy.shouldShowInterstitialOnSave(newCount, isPremium.value)) {
                _interstitialTrigger.tryEmit(Unit)
            }
        }
    }

    fun selectBaby(babyId: String) {
        viewModelScope.launch { prefs.setSelectedBabyId(babyId) }
    }

    fun refreshLeapCalendarDay() {
        val todayKey = LeapCalendarCalculator.formatDateKey(System.currentTimeMillis())
        if (leapDayKeyFlow.value != todayKey) {
            leapDayKeyFlow.value = todayKey
        }
    }

    fun updateLeapSettings(newSettings: LeapSettings) {
        viewModelScope.launch {
            prefs.setLeapSettings(currentUserId, newSettings)
            val msg = if (newSettings.enabled) {
                "Atak Takvimi bildirimleri güncellendi (${newSettings.clampedLeadDays} gün önce, ${newSettings.formattedTime()})."
            } else {
                "Atak Takvimi bildirimleri kapatıldı."
            }
            _statusMessage.value = msg
        }
    }

    fun prepareSignOut() {
        viewModelScope.launch(NonCancellable) {
            LeapNotificationScheduler.cancelAllForUser(appContext, currentUserId, prefs)
            prefs.setLastActiveUid(null)
        }
    }

    fun syncNow() {
        viewModelScope.launch {
            _isSyncing.value = true
            try {
                val count = repository.syncPendingRecords(currentUserId)
                _statusMessage.value = if (count > 0) {
                    "$count bekleyen kayıt buluta senkronize edildi."
                } else {
                    "Tüm veriler bulutla güncel."
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _statusMessage.value = "Senkronizasyon sırasında hata: ${e.localizedMessage ?: "Bilinmeyen hata"}"
            } finally {
                _isSyncing.value = false
            }
        }
    }

    fun updateUserProfile(displayName: String, role: RelationRole) {
        viewModelScope.launch {
            val res = repository.ensureOrUpdateUserProfile(
                displayName = displayName,
                email = initialEmail,
                relationRole = role,
                photoUrl = initialPhotoUrl
            )
            _statusMessage.value = if (res.isSuccess) {
                recordSavedActionForAd()
                "Ebeveyn profili güncellendi."
            } else {
                "Profil güncellenemedi: ${res.exceptionOrNull()?.localizedMessage ?: "Hata"}"
            }
        }
    }

    fun createBaby(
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
        notes: String?
    ) {
        viewModelScope.launch {
            val ownerName = userProfile.value?.displayName ?: initialDisplayName.ifBlank { "Ebeveyn" }
            val res = repository.createBaby(
                firstName, lastName, gender, birthDateMillis, birthTimeText,
                birthWeightGrams, birthHeightCm, birthHeadCm, premature, gestationalWeeks,
                bloodType, photoUri, notes, ownerName
            )
            res.onSuccess { baby ->
                prefs.setSelectedBabyId(baby.id)
                recordSavedActionForAd()
                _statusMessage.value = "${baby.firstName} için profil, aşı takvimi ve gelişim hedefleri oluşturuldu."
            }.onFailure { err ->
                _statusMessage.value = "Bebek profili oluşturulamadı: ${err.localizedMessage ?: "Hata"}"
            }
        }
    }

    fun updateBaby(baby: BabyProfile) {
        viewModelScope.launch {
            val res = repository.updateBaby(baby)
            _statusMessage.value = if (res.isSuccess) {
                recordSavedActionForAd()
                "${baby.firstName} profili güncellendi."
            } else {
                "Güncelleme başarısız: ${res.exceptionOrNull()?.localizedMessage ?: "Hata"}"
            }
        }
    }

    fun createFamilyInvite(baby: BabyProfile, invitedEmail: String?) {
        viewModelScope.launch {
            val ownerName = userProfile.value?.displayName ?: initialDisplayName.ifBlank { "Ebeveyn" }
            val entity = BabyEntity(
                id = baby.id,
                ownerId = baby.ownerId,
                memberUidsCsv = baby.memberUids.joinToString(","),
                inviteCode = baby.inviteCode,
                firstName = baby.firstName,
                lastName = baby.lastName,
                gender = baby.gender,
                birthDateMillis = baby.birthDateMillis,
                birthTimeText = baby.birthTimeText,
                birthWeightGrams = baby.birthWeightGrams,
                birthHeightCm = baby.birthHeightCm,
                birthHeadCm = baby.birthHeadCm,
                premature = baby.premature,
                gestationalWeeks = baby.gestationalWeeks,
                bloodType = baby.bloodType,
                photoUri = baby.photoUri,
                notes = baby.notes,
                createdAtMillis = System.currentTimeMillis(),
                updatedAtMillis = System.currentTimeMillis(),
                synced = true
            )
            val res = repository.createOrRefreshInvite(entity, ownerName, invitedEmail)
            _statusMessage.value = if (res.isSuccess) {
                "Aile davet kodu aktif: ${baby.inviteCode}. Eşinizle veya aile üyenizle paylaşabilirsiniz."
            } else {
                "Davet kodu güncellenemedi (çevrimdışı olabilirsiniz)."
            }
        }
    }

    fun joinWithInviteCode(code: String) {
        viewModelScope.launch {
            val res = repository.joinBabyWithInviteCode(code)
            res.onSuccess { babyName ->
                _statusMessage.value = "$babyName aile profiline katıldınız! Veriler eşitleniyor."
                repository.streamBabiesFromCloud(currentUserId).take(1).collect()
            }.onFailure { err ->
                _statusMessage.value = err.localizedMessage ?: "Davet kodu ile katılım başarısız."
            }
        }
    }

    fun addFeeding(
        feedingType: FeedingType,
        side: BreastSide,
        leftMinutes: Long,
        rightMinutes: Long,
        amountMl: Long,
        formulaType: String,
        foodName: String,
        allergyReaction: String,
        reactionNotes: String?,
        notes: String?
    ) {
        val baby = selectedBaby.value ?: return
        viewModelScope.launch {
            val res = repository.addFeeding(
                baby, feedingType, side, leftMinutes, rightMinutes,
                amountMl, formulaType, foodName, allergyReaction, reactionNotes,
                System.currentTimeMillis(), notes
            )
            _statusMessage.value = if (res.isSuccess) {
                recordSavedActionForAd()
                "Beslenme kaydı eklendi."
            } else {
                "Kayıt eklenemedi."
            }
        }
    }

    fun repeatLastFeeding(): Boolean {
        val baby = selectedBaby.value ?: return false
        val last = feedings.value.maxByOrNull { it.timestampMillis } ?: return false
        val feedingType = FeedingType.fromRaw(last.feedingType)
        val side = BreastSide.fromRaw(last.side)
        viewModelScope.launch {
            val res = repository.addFeeding(
                baby = baby,
                feedingType = feedingType,
                side = side,
                leftMinutes = last.leftMinutes,
                rightMinutes = last.rightMinutes,
                amountMl = last.amountMl,
                formulaType = last.formulaType,
                foodName = last.foodName,
                allergyReaction = last.allergyReaction,
                reactionNotes = last.reactionNotes,
                timestampMillis = System.currentTimeMillis(),
                notes = last.notes
            )
            val detail = when (feedingType) {
                FeedingType.BREAST -> "${last.leftMinutes + last.rightMinutes} dk emzirme"
                FeedingType.BOTTLE -> "${last.amountMl} ml biberon"
                FeedingType.SOLID -> last.foodName.ifBlank { "Ek gıda" }
            }
            _statusMessage.value = if (res.isSuccess) {
                recordSavedActionForAd()
                "Son beslenme tekrarlandı ($detail)."
            } else {
                "Beslenme kaydı tekrarlanamadı."
            }
        }
        return true
    }

    fun deleteFeeding(id: String) {
        val baby = selectedBaby.value ?: return
        viewModelScope.launch { repository.deleteFeeding(baby.id, id) }
    }

    fun startSleep(sleepType: SleepType) {
        val baby = selectedBaby.value ?: return
        viewModelScope.launch {
            val res = repository.startOrLogSleep(
                baby = baby,
                sleepType = sleepType,
                startMillis = System.currentTimeMillis(),
                endMillis = System.currentTimeMillis(),
                quality = SleepQuality.PEACEFUL,
                active = true,
                notes = null
            )
            _statusMessage.value = if (res.isSuccess) {
                recordSavedActionForAd()
                "Uyku sayacı başlatıldı."
            } else {
                "Uyku başlatılamadı."
            }
        }
    }

    fun logCompletedSleep(sleepType: SleepType, durationMinutes: Long, quality: SleepQuality, notes: String?) {
        val baby = selectedBaby.value ?: return
        val end = System.currentTimeMillis()
        val start = end - durationMinutes.coerceIn(1L, 1440L) * 60_000L
        viewModelScope.launch {
            val res = repository.startOrLogSleep(baby, sleepType, start, end, quality, active = false, notes = notes)
            _statusMessage.value = if (res.isSuccess) {
                recordSavedActionForAd()
                "Uyku kaydı eklendi."
            } else {
                "Uyku kaydedilemedi."
            }
        }
    }

    fun finishActiveSleep(sleep: SleepEntity, quality: SleepQuality, notes: String?) {
        viewModelScope.launch {
            val res = repository.finishActiveSleep(sleep, quality, notes)
            _statusMessage.value = if (res.isSuccess) {
                recordSavedActionForAd()
                "Uyanma kaydedildi."
            } else {
                "Güncellenemedi."
            }
        }
    }

    fun deleteSleep(id: String) {
        val baby = selectedBaby.value ?: return
        viewModelScope.launch { repository.deleteSleep(baby.id, id) }
    }

    fun addDiaper(
        diaperType: DiaperType,
        stoolColor: String,
        stoolConsistency: String,
        rashObserved: Boolean,
        notes: String?
    ) {
        val baby = selectedBaby.value ?: return
        viewModelScope.launch {
            val res = repository.addDiaper(
                baby, diaperType, stoolColor, stoolConsistency, rashObserved,
                System.currentTimeMillis(), notes
            )
            _statusMessage.value = if (res.isSuccess) {
                recordSavedActionForAd()
                "Bez değişimi kaydedildi."
            } else {
                "Kayıt eklenemedi."
            }
        }
    }

    fun deleteDiaper(id: String) {
        val baby = selectedBaby.value ?: return
        viewModelScope.launch { repository.deleteDiaper(baby.id, id) }
    }

    fun addGrowth(weightKg: Double, heightCm: Double, headCm: Double, notes: String?) {
        val baby = selectedBaby.value ?: return
        viewModelScope.launch {
            val res = repository.addGrowth(baby, weightKg, heightCm, headCm, System.currentTimeMillis(), notes)
            _statusMessage.value = if (res.isSuccess) {
                recordSavedActionForAd()
                "Büyüme ölçümü kaydedildi."
            } else {
                "Ölçüm kaydedilemedi."
            }
        }
    }

    fun deleteGrowth(id: String) {
        val baby = selectedBaby.value ?: return
        viewModelScope.launch {
            val res = repository.deleteGrowth(baby.id, id)
            _statusMessage.value = if (res.isSuccess) "WHO ölçüm kaydı silindi." else "Ölçüm silinemedi."
        }
    }

    fun toggleMilestone(milestone: MilestoneEntity) {
        val baby = selectedBaby.value ?: return
        val willComplete = !milestone.completed
        viewModelScope.launch {
            val res = repository.toggleMilestone(baby, milestone)
            if (res.isSuccess && willComplete) {
                recordSavedActionForAd()
            }
        }
    }

    fun addHealthRecord(
        recordType: HealthRecordType,
        title: String,
        subtitle: String,
        doseOrDetail: String?,
        status: HealthStatus,
        scheduledMillis: Long,
        doctorName: String?,
        clinicName: String?,
        notes: String?
    ) {
        val baby = selectedBaby.value ?: return
        viewModelScope.launch {
            val res = repository.addHealthRecord(
                baby, recordType, title, subtitle, doseOrDetail, status,
                scheduledMillis, doctorName, clinicName, notes
            )
            _statusMessage.value = if (res.isSuccess) {
                recordSavedActionForAd()
                "Aşı kaydı eklendi."
            } else {
                "Aşı kaydı eklenemedi."
            }
        }
    }

    fun toggleHealthCompleted(health: HealthEntity) {
        val willComplete = health.status != HealthStatus.COMPLETED.name
        viewModelScope.launch {
            val res = repository.toggleHealthCompleted(health)
            if (res.isSuccess && willComplete) {
                recordSavedActionForAd()
            }
        }
    }

    fun deleteHealth(id: String) {
        val baby = selectedBaby.value ?: return
        viewModelScope.launch { repository.deleteHealth(baby.id, id) }
    }

    fun addMemory(title: String, tag: MemoryTag, mediaType: MemoryMediaType, mediaUri: String?, note: String) {
        val baby = selectedBaby.value ?: return
        viewModelScope.launch {
            val res = repository.addMemory(baby, title, tag, mediaType, mediaUri, note, System.currentTimeMillis())
            _statusMessage.value = if (res.isSuccess) {
                recordSavedActionForAd()
                "Anı defterine eklendi."
            } else {
                "Anı kaydedilemedi."
            }
        }
    }

    fun deleteMemory(id: String) {
        val baby = selectedBaby.value ?: return
        viewModelScope.launch { repository.deleteMemory(baby.id, id) }
    }

    fun saveReminder(
        context: Context,
        category: ReminderCategory,
        title: String,
        message: String,
        hourOfDay: Int,
        minuteOfHour: Int,
        repeatDaily: Boolean,
        enabled: Boolean
    ) {
        val baby = selectedBaby.value ?: return
        viewModelScope.launch {
            val res = repository.upsertReminder(
                baby = baby,
                category = category,
                title = title,
                message = message,
                hourOfDay = hourOfDay,
                minuteOfHour = minuteOfHour,
                repeatDaily = repeatDaily,
                enabled = enabled,
                scheduledMillis = System.currentTimeMillis()
            )
            res.onSuccess { rem ->
                ReminderScheduler.scheduleReminder(context, rem)
                recordSavedActionForAd()
                _statusMessage.value = "Hatırlatıcı kaydedildi (${"%02d:%02d".format(hourOfDay, minuteOfHour)})."
            }.onFailure {
                _statusMessage.value = "Hatırlatıcı kaydedilemedi."
            }
        }
    }

    fun toggleReminder(context: Context, reminder: ReminderEntity) {
        viewModelScope.launch {
            val res = repository.toggleReminder(reminder)
            res.onSuccess { updated ->
                ReminderScheduler.scheduleReminder(context, updated)
            }
        }
    }

    fun deleteReminder(context: Context, id: String) {
        val baby = selectedBaby.value ?: return
        viewModelScope.launch {
            ReminderScheduler.cancelReminder(context, id)
            repository.deleteReminder(baby.id, id)
        }
    }

    // --- İlk Hareketlerim (Emekleme & Yürüme Gelişimi) ---
    fun addMovementRecord(
        milestoneType: MovementMilestoneType,
        achievedDateMillis: Long,
        parentNote: String
    ) {
        val baby = selectedBaby.value ?: return
        viewModelScope.launch {
            val res = repository.addMovementRecord(baby, milestoneType, achievedDateMillis, parentNote)
            _statusMessage.value = if (res.isSuccess) {
                recordSavedActionForAd()
                "Gelişim kaydı eklendi: ${milestoneType.shortLabelTr}"
            } else {
                "Gelişim kaydı eklenemedi."
            }
        }
    }

    fun updateMovementRecord(
        record: MovementRecordEntity,
        milestoneType: MovementMilestoneType,
        achievedDateMillis: Long,
        parentNote: String
    ) {
        viewModelScope.launch {
            val res = repository.updateMovementRecord(record, milestoneType, achievedDateMillis, parentNote)
            _statusMessage.value = if (res.isSuccess) {
                recordSavedActionForAd()
                "Gelişim kaydı güncellendi."
            } else {
                "Gelişim kaydı güncellenemedi."
            }
        }
    }

    fun deleteMovementRecord(id: String) {
        val baby = selectedBaby.value ?: return
        viewModelScope.launch {
            val res = repository.deleteMovementRecord(baby.id, id)
            _statusMessage.value = if (res.isSuccess) "Gelişim kaydı silindi." else "Kayıt silinemedi."
        }
    }

    fun toggleMovementActivityCompleted(
        game: MovementGameGuide,
        dateKey: String,
        existingCompletion: MovementActivityCompletionEntity?
    ) {
        val baby = selectedBaby.value ?: return
        viewModelScope.launch {
            val res = repository.toggleMovementActivityCompleted(baby, game, dateKey, existingCompletion)
            res.onSuccess { nowCompleted ->
                if (nowCompleted) {
                    recordSavedActionForAd()
                }
                _statusMessage.value = if (nowCompleted) {
                    "\"${game.title}\" tamamlandı olarak işaretlendi!"
                } else {
                    "\"${game.title}\" tamamlama işareti kaldırıldı."
                }
            }.onFailure {
                _statusMessage.value = "Etkinlik durumu güncellenemedi."
            }
        }
    }

    // --- Premium Üyelik (Google Play Billing) ve Uzm. Fizyoterapiste Sor ---
    fun warmUpBilling() {
        billingManager.warmUpAndSync()
    }

    fun launchPremiumPurchase(activity: Activity?, plan: PremiumPlan) {
        billingManager.launchPurchase(
            activity = activity,
            plan = plan,
            firebaseUid = currentUserId
        )
    }

    fun restorePremiumPurchases() {
        billingManager.restorePurchases(userInitiated = true)
    }

    private suspend fun applyVerifiedPremiumPurchase(plan: PremiumPlan, restored: Boolean) {
        val res = repository.activatePremium(
            plan = plan,
            fallbackDisplayName = userProfile.value?.displayName ?: initialDisplayName,
            fallbackEmail = initialEmail
        )
        if (res.isSuccess) {
            prefs.setPremiumCache(currentUserId, active = true, planName = plan.name)
            _statusMessage.value = if (restored) {
                "Google Play Premium üyeliğiniz geri yüklendi! (${plan.labelTr})"
            } else {
                "${plan.labelTr} üyeliğiniz aktifleştirildi! Artık reklamsız deneyimle Uzm. Fizyoterapiste soru sorabilirsiniz."
            }
        } else {
            _statusMessage.value =
                "Satın alma doğrulandı ancak Firebase kaydı güncellenemedi: ${res.exceptionOrNull()?.localizedMessage ?: "Bağlantı hatası"}. Lütfen 'Satın Alımları Geri Yükle'ye dokunun."
        }
    }

    fun submitPhysioQuestion(topic: PhysioTopic, questionText: String) {
        val baby = selectedBaby.value
        if (baby == null) {
            _statusMessage.value = "Soru göndermek için önce bir bebek profili seçin."
            return
        }
        viewModelScope.launch {
            val parentName = userProfile.value?.displayName ?: initialDisplayName.ifBlank { "Ebeveyn" }
            val res = repository.submitPhysioQuestion(
                baby = baby,
                parentName = parentName,
                topic = topic,
                questionText = questionText,
                isPremiumActive = isPremium.value
            )
            res.onSuccess {
                _statusMessage.value = "Sorunuz Uzm. Fizyoterapist inceleme sırasına alındı."
            }.onFailure { err ->
                _statusMessage.value = err.localizedMessage ?: "Soru gönderilemedi."
            }
        }
    }

    fun answerPhysioQuestion(question: PhysioQuestionEntity, answerText: String) {
        if (!isPhysioAdmin) {
            _statusMessage.value = "Bu işlem için yönetici Uzm. Fizyoterapist hesabı gerekir."
            return
        }
        viewModelScope.launch {
            val adminName = userProfile.value?.displayName
                ?.takeIf { it.isNotBlank() }
                ?: AdminConfig.PHYSIO_ADMIN_DISPLAY_NAME
            val res = repository.answerPhysioQuestion(
                question = question,
                answerText = answerText,
                adminDisplayName = adminName
            )
            res.onSuccess {
                _statusMessage.value = "Yanıtınız kaydedildi ve soru soran hesabında görünüyor."
            }.onFailure { err ->
                _statusMessage.value = "Yanıt gönderilemedi: ${err.localizedMessage ?: "Bağlantı hatası"}"
            }
        }
    }

    fun deletePhysioQuestion(id: String) {
        viewModelScope.launch {
            val res = repository.deletePhysioQuestion(id)
            _statusMessage.value = if (res.isSuccess) "Soru silindi." else "Soru silinemedi."
        }
    }

    fun deleteAccount(activity: Activity?, credentialManager: CredentialManager) {
        if (_isDeletingAccount.value) return
        viewModelScope.launch {
            _isDeletingAccount.value = true
            try {
                val user = Firebase.auth.currentUser
                if (user == null) {
                    _statusMessage.value = "Aktif oturum bulunamadı."
                    return@launch
                }

                // Proactively re-authenticate before deleting cloud data if login is older than 4 minutes
                val lastSignIn = user.metadata?.lastSignInTimestamp ?: 0L
                val needsRecentLogin = (System.currentTimeMillis() - lastSignIn) > 4 * 60 * 1000L
                if (needsRecentLogin && activity != null) {
                    val reauth = reauthenticateWithGoogle(activity, credentialManager)
                    if (reauth.isFailure) {
                        _statusMessage.value = reauth.exceptionOrNull()?.localizedMessage
                            ?: "Güvenlik doğrulaması başarısız oldu."
                        return@launch
                    }
                }

                val cloudRes = repository.deleteAccountCloudData()
                if (cloudRes.isFailure) {
                    _statusMessage.value = "Bulut verileri silinemedi: ${cloudRes.exceptionOrNull()?.localizedMessage ?: "Bağlantı hatası"}"
                    return@launch
                }

                val reminderIds = repository.getAllLocalReminderIds()
                reminderIds.forEach { ReminderScheduler.cancelReminder(appContext, it) }
                LeapNotificationScheduler.cancelAllForUser(appContext, currentUserId, prefs)

                try {
                    user.delete().await()
                } catch (_: FirebaseAuthRecentLoginRequiredException) {
                    if (activity != null) {
                        val retryReauth = reauthenticateWithGoogle(activity, credentialManager)
                        if (retryReauth.isFailure) {
                            _statusMessage.value = retryReauth.exceptionOrNull()?.localizedMessage
                                ?: "Hesabı silmek için Google hesabınızı yeniden doğrulayın."
                            return@launch
                        }
                        user.delete().await()
                    } else {
                        _statusMessage.value = "Güvenlik için çıkış yapıp tekrar giriş yaptıktan sonra tekrar deneyin."
                        return@launch
                    }
                }

                withContext(NonCancellable) {
                    repository.clearLocalDatabase()
                    prefs.clearUserData(currentUserId)
                    try {
                        credentialManager.clearCredentialState(ClearCredentialStateRequest())
                    } catch (_: Exception) {
                    }
                    Firebase.auth.signOut()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _statusMessage.value = "Hesap silinirken hata oluştu: ${e.localizedMessage ?: "Bilinmeyen hata"}"
            } finally {
                _isDeletingAccount.value = false
            }
        }
    }
}
