package com.example.domain

import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

enum class LeapAlertKind(val labelTr: String) {
    APPROACHING("Yaklaşan Dönem"),
    START("Dönem Başlangıcı")
}

enum class LeapPeriodStatus(val labelTr: String) {
    COMPLETED("Tamamlandı"),
    CURRENT("Şu Anki Dönem"),
    UPCOMING_NEXT("Yaklaşan Dönem"),
    FUTURE("İlerideki Dönem")
}

enum class LeapIconType {
    SENSORY,
    PATTERNS,
    TRANSITIONS,
    EVENTS,
    RELATIONSHIPS,
    CATEGORIES,
    SEQUENCES,
    PROGRAMS,
    PRINCIPLES,
    SYSTEMS,
    SPEECH_PLAY,
    AUTONOMY
}

data class LeapSettings(
    val enabled: Boolean = true,
    val approachingEnabled: Boolean = true,
    val startEnabled: Boolean = true,
    val leadDays: Int = 7,
    val hourOfDay: Int = 10,
    val minuteOfHour: Int = 0
) {
    val clampedLeadDays: Int get() = leadDays.coerceIn(1, 21)
    val clampedHour: Int get() = hourOfDay.coerceIn(0, 23)
    val clampedMinute: Int get() = minuteOfHour.coerceIn(0, 59)

    fun formattedTime(): String = String.format(Locale.US, "%02d:%02d", clampedHour, clampedMinute)
}

data class DevelopmentalLeapStage(
    val id: String,
    val orderIndex: Int,
    val titleTr: String,
    val approxAgeLabelTr: String,
    val startDayInclusive: Int,
    val endDayInclusive: Int,
    val iconType: LeapIconType,
    val developmentalExplanationTr: String,
    val newSkillsTr: List<String>,
    val behaviorChangesTr: List<String>,
    val sleepChangesTr: String,
    val feedingChangesTr: String,
    val cryingAndFussinessTr: String,
    val parentActionsTr: List<String>,
    val soothingMethodsTr: List<String>,
    val activitiesTr: List<String>,
    val whenToConsultDoctorTr: List<String>,
    val sourceReferenceTr: String
) {
    val durationDays: Int
        get() = (endDayInclusive - startDayInclusive + 1).coerceAtLeast(1)
}

data class BabyAgeBreakdown(
    val chronologicalDays: Int,
    val chronologicalWeeks: Int,
    val chronologicalMonths: Int,
    val remainingDaysAfterMonths: Int,
    val effectiveDays: Int,
    val effectiveWeeks: Int,
    val effectiveMonths: Int,
    val effectiveRemainingDaysAfterMonths: Int,
    val isCorrectedAgeApplied: Boolean,
    val gestationalWeeks: Int
) {
    fun chronologicalDetailTr(): String =
        formatDetailedAgeTr(chronologicalDays, chronologicalWeeks, chronologicalMonths, remainingDaysAfterMonths)

    fun effectiveDetailTr(): String =
        formatDetailedAgeTr(effectiveDays, effectiveWeeks, effectiveMonths, effectiveRemainingDaysAfterMonths)

    companion object {
        private fun formatDetailedAgeTr(days: Int, weeks: Int, months: Int, remDays: Int): String {
            val monthPart = if (months == 0) {
                "$days gün"
            } else if (remDays > 0) {
                "$months ay $remDays gün"
            } else {
                "$months ay"
            }
            return "$days gün • $weeks hafta • $monthPart"
        }
    }
}

data class LeapStageOccurrence(
    val stage: DevelopmentalLeapStage,
    val status: LeapPeriodStatus,
    val estimatedStartMillis: Long,
    val estimatedEndMillis: Long,
    val daysUntilStart: Int,
    val daysRemainingInPeriod: Int
)

data class LeapCalendarSnapshot(
    val baby: BabyProfile,
    val age: BabyAgeBreakdown,
    val currentStage: LeapStageOccurrence?,
    val upcomingStage: LeapStageOccurrence?,
    val occurrences: List<LeapStageOccurrence>,
    val computedAtDayKey: String
)

data class ScheduledLeapAlert(
    val userId: String,
    val babyId: String,
    val babyName: String,
    val stageId: String,
    val stageTitle: String,
    val alertKind: LeapAlertKind,
    val triggerAtMillis: Long,
    val targetDateKey: String,
    val birthDateFingerprint: String,
    val title: String,
    val message: String,
    val requestCode: Int
)

object LeapCalendarCalculator {

    fun dayStartMillis(epochMillis: Long, timeZone: TimeZone = TimeZone.getDefault()): Long {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = epochMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun addDaysAtHour(
        baseDayStartMillis: Long,
        daysOffset: Int,
        hourOfDay: Int = 0,
        minuteOfHour: Int = 0,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = baseDayStartMillis
            set(Calendar.HOUR_OF_DAY, hourOfDay.coerceIn(0, 23))
            set(Calendar.MINUTE, minuteOfHour.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, daysOffset)
        }
        return cal.timeInMillis
    }

    fun daysBetweenLocalDates(
        fromDayStartMillis: Long,
        toDayStartMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Int {
        val fromCal = Calendar.getInstance(timeZone).apply {
            timeInMillis = dayStartMillis(fromDayStartMillis, timeZone)
        }
        val toCal = Calendar.getInstance(timeZone).apply {
            timeInMillis = dayStartMillis(toDayStartMillis, timeZone)
        }
        if (fromCal.timeInMillis == toCal.timeInMillis) return 0
        val forward = toCal.timeInMillis > fromCal.timeInMillis
        val cursor = (if (forward) fromCal else toCal).clone() as Calendar
        val target = if (forward) toCal else fromCal
        var count = 0
        while (cursor.get(Calendar.YEAR) != target.get(Calendar.YEAR) ||
            cursor.get(Calendar.DAY_OF_YEAR) != target.get(Calendar.DAY_OF_YEAR)
        ) {
            cursor.add(Calendar.DAY_OF_YEAR, 1)
            count++
            if (count > 5000) break
        }
        return if (forward) count else -count
    }

    fun formatDateKey(epochMillis: Long, timeZone: TimeZone = TimeZone.getDefault()): String {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = epochMillis }
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun calculateAge(
        baby: BabyProfile,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): BabyAgeBreakdown {
        val birthDay = dayStartMillis(baby.birthDateMillis, timeZone)
        val today = dayStartMillis(nowMillis, timeZone)
        val chronoDays = daysBetweenLocalDates(birthDay, today, timeZone).coerceAtLeast(0)
        val chronoWeeks = chronoDays / 7
        val (chronoMonths, chronoRemDays) = computeCalendarMonthsAndDays(birthDay, today, chronoDays, timeZone)

        val validGestWeeks = baby.gestationalWeeks.toInt().coerceIn(20, 44)
        val appliesCorrected = baby.premature && validGestWeeks < 37 && chronoMonths < 24
        val correctionDays = if (appliesCorrected) ((40 - validGestWeeks) * 7).coerceAtLeast(0) else 0
        val effectiveDays = if (appliesCorrected) (chronoDays - correctionDays).coerceAtLeast(0) else chronoDays
        val effectiveWeeks = effectiveDays / 7
        val effectiveRefDay = if (appliesCorrected) {
            addDaysAtHour(birthDay, correctionDays, 0, 0, timeZone)
        } else {
            birthDay
        }
        val (effMonths, effRemDays) = if (effectiveDays <= 0) {
            0 to 0
        } else {
            computeCalendarMonthsAndDays(effectiveRefDay, today, effectiveDays, timeZone)
        }

        return BabyAgeBreakdown(
            chronologicalDays = chronoDays,
            chronologicalWeeks = chronoWeeks,
            chronologicalMonths = chronoMonths,
            remainingDaysAfterMonths = chronoRemDays,
            effectiveDays = effectiveDays,
            effectiveWeeks = effectiveWeeks,
            effectiveMonths = effMonths,
            effectiveRemainingDaysAfterMonths = effRemDays,
            isCorrectedAgeApplied = appliesCorrected,
            gestationalWeeks = validGestWeeks
        )
    }

    private fun computeCalendarMonthsAndDays(
        fromDayStartMillis: Long,
        toDayStartMillis: Long,
        fallbackDays: Int,
        timeZone: TimeZone
    ): Pair<Int, Int> {
        if (toDayStartMillis <= fromDayStartMillis || fallbackDays <= 0) return 0 to 0
        val startCal = Calendar.getInstance(timeZone).apply { timeInMillis = fromDayStartMillis }
        val endCal = Calendar.getInstance(timeZone).apply { timeInMillis = toDayStartMillis }

        var months = (endCal.get(Calendar.YEAR) - startCal.get(Calendar.YEAR)) * 12 +
            (endCal.get(Calendar.MONTH) - startCal.get(Calendar.MONTH))

        val anchor = (startCal.clone() as Calendar).apply { add(Calendar.MONTH, months) }
        if (anchor.timeInMillis > endCal.timeInMillis && months > 0) {
            months--
            anchor.timeInMillis = startCal.timeInMillis
            anchor.add(Calendar.MONTH, months)
        }
        val remDays = daysBetweenLocalDates(anchor.timeInMillis, endCal.timeInMillis, timeZone).coerceAtLeast(0)
        return months.coerceAtLeast(0) to remDays
    }

    fun developmentalOriginDayMillis(
        baby: BabyProfile,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val birthDay = dayStartMillis(baby.birthDateMillis, timeZone)
        val today = dayStartMillis(nowMillis, timeZone)
        val chronoDays = daysBetweenLocalDates(birthDay, today, timeZone).coerceAtLeast(0)
        val (chronoMonths, _) = computeCalendarMonthsAndDays(birthDay, today, chronoDays, timeZone)
        val validGestWeeks = baby.gestationalWeeks.toInt().coerceIn(20, 44)
        val appliesCorrected = baby.premature && validGestWeeks < 37 && chronoMonths < 24
        if (!appliesCorrected) return birthDay
        val correctionDays = ((40 - validGestWeeks) * 7).coerceAtLeast(0)
        return addDaysAtHour(birthDay, correctionDays, 0, 0, timeZone)
    }

    fun buildSnapshot(
        baby: BabyProfile,
        nowMillis: Long = System.currentTimeMillis(),
        stages: List<DevelopmentalLeapStage> = DevelopmentalLeapCatalog.stages,
        timeZone: TimeZone = TimeZone.getDefault()
    ): LeapCalendarSnapshot {
        val age = calculateAge(baby, nowMillis, timeZone)
        val originDay = developmentalOriginDayMillis(baby, nowMillis, timeZone)
        val todayDay = dayStartMillis(nowMillis, timeZone)
        val effectiveAgeDay = daysBetweenLocalDates(originDay, todayDay, timeZone)

        val sortedStages = stages.sortedBy { it.orderIndex }
        val firstUpcomingId = sortedStages.firstOrNull { effectiveAgeDay < it.startDayInclusive }?.id

        val occurrences = sortedStages.map { stage ->
            val estStart = addDaysAtHour(originDay, stage.startDayInclusive, 0, 0, timeZone)
            val estEnd = addDaysAtHour(originDay, stage.endDayInclusive, 0, 0, timeZone)
            val daysUntilStart = daysBetweenLocalDates(todayDay, estStart, timeZone)
            val daysRemainingInPeriod = (daysBetweenLocalDates(todayDay, estEnd, timeZone) + 1).coerceAtLeast(0)

            val status = when {
                effectiveAgeDay > stage.endDayInclusive -> LeapPeriodStatus.COMPLETED
                effectiveAgeDay in stage.startDayInclusive..stage.endDayInclusive -> LeapPeriodStatus.CURRENT
                stage.id == firstUpcomingId -> LeapPeriodStatus.UPCOMING_NEXT
                else -> LeapPeriodStatus.FUTURE
            }
            LeapStageOccurrence(
                stage = stage,
                status = status,
                estimatedStartMillis = estStart,
                estimatedEndMillis = estEnd,
                daysUntilStart = daysUntilStart,
                daysRemainingInPeriod = daysRemainingInPeriod
            )
        }

        return LeapCalendarSnapshot(
            baby = baby,
            age = age,
            currentStage = occurrences.firstOrNull { it.status == LeapPeriodStatus.CURRENT },
            upcomingStage = occurrences.firstOrNull { it.status == LeapPeriodStatus.UPCOMING_NEXT },
            occurrences = occurrences,
            computedAtDayKey = formatDateKey(todayDay, timeZone)
        )
    }

    fun birthFingerprint(baby: BabyProfile): String =
        "${baby.birthDateMillis}_${baby.premature}_${baby.gestationalWeeks}"

    fun alertDeduplicationKey(
        babyId: String,
        stageId: String,
        alertKind: LeapAlertKind,
        targetDateKey: String,
        birthFingerprint: String
    ): String = "$babyId|$stageId|${alertKind.name}|$targetDateKey|$birthFingerprint"

    fun stableRequestCode(
        userId: String,
        babyId: String,
        stageId: String,
        alertKind: LeapAlertKind
    ): Int {
        val raw = "leap_notif|$userId|$babyId|$stageId|${alertKind.name}"
        val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(StandardCharsets.UTF_8))
        val intVal = ((digest[0].toInt() and 0x7F) shl 24) or
            ((digest[1].toInt() and 0xFF) shl 16) or
            ((digest[2].toInt() and 0xFF) shl 8) or
            (digest[3].toInt() and 0xFF)
        return 100_000 + abs(intVal % 1_900_000_000)
    }

    fun computeScheduledAlerts(
        userId: String,
        babies: List<BabyProfile>,
        settings: LeapSettings,
        nowMillis: Long = System.currentTimeMillis(),
        alreadySentKeys: Set<String> = emptySet(),
        stages: List<DevelopmentalLeapStage> = DevelopmentalLeapCatalog.stages,
        timeZone: TimeZone = TimeZone.getDefault()
    ): List<ScheduledLeapAlert> {
        if (!settings.enabled || babies.isEmpty()) return emptyList()

        val leadDays = settings.clampedLeadDays
        val hour = settings.clampedHour
        val minute = settings.clampedMinute
        val multiBaby = babies.size > 1
        val results = mutableListOf<ScheduledLeapAlert>()

        for (baby in babies) {
            val snapshot = buildSnapshot(baby, nowMillis, stages, timeZone)
            val fp = birthFingerprint(baby)
            val babyLabel = baby.firstName.ifBlank { "Bebeğiniz" }

            for (occ in snapshot.occurrences) {
                if (occ.status == LeapPeriodStatus.COMPLETED) continue

                if (settings.approachingEnabled) {
                    val triggerMillis = addDaysAtHour(
                        baseDayStartMillis = occ.estimatedStartMillis,
                        daysOffset = -leadDays,
                        hourOfDay = hour,
                        minuteOfHour = minute,
                        timeZone = timeZone
                    )
                    if (triggerMillis > nowMillis) {
                        val dateKey = formatDateKey(triggerMillis, timeZone)
                        val dedupKey = alertDeduplicationKey(baby.id, occ.stage.id, LeapAlertKind.APPROACHING, dateKey, fp)
                        if (dedupKey !in alreadySentKeys) {
                            val title = if (multiBaby) {
                                "$babyLabel: Bebeğinizin yeni gelişim dönemi yaklaşıyor! 🌱"
                            } else {
                                "Bebeğinizin yeni gelişim dönemi yaklaşıyor! 🌱"
                            }
                            val message =
                                "Bebeğinizin yeni gelişim dönemine (${occ.stage.titleTr}) yaklaşık $leadDays gün kaldı. " +
                                    "Bu dönemde neler yaşayabileceğini ve ona nasıl destek olabileceğinizi öğrenmek ister misiniz?"
                            results += ScheduledLeapAlert(
                                userId = userId,
                                babyId = baby.id,
                                babyName = babyLabel,
                                stageId = occ.stage.id,
                                stageTitle = occ.stage.titleTr,
                                alertKind = LeapAlertKind.APPROACHING,
                                triggerAtMillis = triggerMillis,
                                targetDateKey = dateKey,
                                birthDateFingerprint = fp,
                                title = title,
                                message = message,
                                requestCode = stableRequestCode(userId, baby.id, occ.stage.id, LeapAlertKind.APPROACHING)
                            )
                        }
                    }
                }

                if (settings.startEnabled) {
                    val triggerMillis = addDaysAtHour(
                        baseDayStartMillis = occ.estimatedStartMillis,
                        daysOffset = 0,
                        hourOfDay = hour,
                        minuteOfHour = minute,
                        timeZone = timeZone
                    )
                    if (triggerMillis > nowMillis) {
                        val dateKey = formatDateKey(triggerMillis, timeZone)
                        val dedupKey = alertDeduplicationKey(baby.id, occ.stage.id, LeapAlertKind.START, dateKey, fp)
                        if (dedupKey !in alreadySentKeys) {
                            val title = if (multiBaby) {
                                "$babyLabel: Yeni bir gelişim dönemi başladı!"
                            } else {
                                "Yeni bir gelişim dönemi başladı!"
                            }
                            val message =
                                "Bebeğinizin tahmini gelişim dönemine (${occ.stage.titleTr}) ulaştınız. " +
                                    "Bu süreçte görülebilecek değişimleri ve faydalı önerilerimizi inceleyebilirsiniz."
                            results += ScheduledLeapAlert(
                                userId = userId,
                                babyId = baby.id,
                                babyName = babyLabel,
                                stageId = occ.stage.id,
                                stageTitle = occ.stage.titleTr,
                                alertKind = LeapAlertKind.START,
                                triggerAtMillis = triggerMillis,
                                targetDateKey = dateKey,
                                birthDateFingerprint = fp,
                                title = title,
                                message = message,
                                requestCode = stableRequestCode(userId, baby.id, occ.stage.id, LeapAlertKind.START)
                            )
                        }
                    }
                }
            }
        }

        return results.sortedBy { it.triggerAtMillis }
    }
}
