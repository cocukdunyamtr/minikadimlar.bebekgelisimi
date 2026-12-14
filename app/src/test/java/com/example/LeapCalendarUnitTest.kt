package com.example

import com.example.data.local.AppDatabase
import com.example.data.local.LeapNotificationLogEntity
import com.example.domain.BabyGender
import com.example.domain.BabyProfile
import com.example.domain.DevelopmentalLeapCatalog
import com.example.domain.LeapAlertKind
import com.example.domain.LeapCalendarCalculator
import com.example.domain.LeapPeriodStatus
import com.example.domain.LeapSettings
import com.example.notifications.LeapBootReceiver
import com.example.notifications.LeapNotificationReceiver
import com.example.notifications.LeapNotificationScheduler
import org.junit.Assert.*
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class LeapCalendarUnitTest {

    private val istanbulTz: TimeZone = TimeZone.getTimeZone("Europe/Istanbul")

    private fun localMillis(year: Int, month1Based: Int, day: Int, hour: Int = 9, minute: Int = 0): Long {
        return Calendar.getInstance(istanbulTz).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month1Based - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    @Test
    fun `scenario 1 and 2 - new baby auto-builds 0-24m calendar and computes day week month age accurately`() {
        val birth = localMillis(2025, 1, 1)
        val now = localMillis(2025, 2, 12, 11, 0) // 42 days = 6 weeks = 1 month 11 days
        val baby = BabyProfile(
            id = "baby_ela",
            firstName = "Ela",
            gender = BabyGender.KIZ.name,
            birthDateMillis = birth,
            premature = false,
            gestationalWeeks = 40L
        )

        val snapshot = LeapCalendarCalculator.buildSnapshot(baby, now, timeZone = istanbulTz)
        assertEquals(12, snapshot.occurrences.size)
        assertEquals(42, snapshot.age.chronologicalDays)
        assertEquals(6, snapshot.age.chronologicalWeeks)
        assertEquals(1, snapshot.age.chronologicalMonths)
        assertEquals(11, snapshot.age.remainingDaysAfterMonths)
        assertFalse(snapshot.age.isCorrectedAgeApplied)
        assertTrue(snapshot.age.chronologicalDetailTr().contains("42 gün"))
        assertTrue(snapshot.age.chronologicalDetailTr().contains("6 hafta"))
        assertTrue(snapshot.age.chronologicalDetailTr().contains("1 ay 11 gün"))

        // Premature baby (32 weeks -> 8 weeks = 56 days correction)
        val preemieNow = localMillis(2025, 4, 1, 11, 0) // 90 chrono days -> 34 corrected days
        val preemie = baby.copy(id = "baby_pre", premature = true, gestationalWeeks = 32L)
        val preSnapshot = LeapCalendarCalculator.buildSnapshot(preemie, preemieNow, timeZone = istanbulTz)
        assertTrue(preSnapshot.age.isCorrectedAgeApplied)
        assertEquals(90, preSnapshot.age.chronologicalDays)
        assertEquals(34, preSnapshot.age.effectiveDays)
        assertEquals(4, preSnapshot.age.effectiveWeeks)
        assertEquals("leap_w5", preSnapshot.currentStage?.stage?.id)
    }

    @Test
    fun `scenario 3 - upcoming period, countdown days, and status transitions compute accurately`() {
        val birth = localMillis(2025, 1, 1)
        val now = localMillis(2025, 1, 20, 8, 0) // Day 19: before leap_w5 (day 28..42)
        val baby = BabyProfile(id = "b1", firstName = "Mert", birthDateMillis = birth)

        val snapshot = LeapCalendarCalculator.buildSnapshot(baby, now, timeZone = istanbulTz)
        assertNull(snapshot.currentStage)
        assertNotNull(snapshot.upcomingStage)
        assertEquals("leap_w5", snapshot.upcomingStage?.stage?.id)
        assertEquals(9, snapshot.upcomingStage?.daysUntilStart) // 28 - 19 = 9 days
        assertEquals(LeapPeriodStatus.UPCOMING_NEXT, snapshot.upcomingStage?.status)
        assertEquals(LeapPeriodStatus.FUTURE, snapshot.occurrences[1].status)

        // Advance to Day 55 (inside leap_w8 day 49..63, after leap_w5)
        val day55Now = localMillis(2025, 2, 25, 12, 0)
        val snapshot55 = LeapCalendarCalculator.buildSnapshot(baby, day55Now, timeZone = istanbulTz)
        assertEquals(LeapPeriodStatus.COMPLETED, snapshot55.occurrences[0].status)
        assertEquals("leap_w8", snapshot55.currentStage?.stage?.id)
        assertEquals(LeapPeriodStatus.CURRENT, snapshot55.occurrences[1].status)
        assertEquals("leap_w12", snapshot55.upcomingStage?.stage?.id)
        assertEquals(22, snapshot55.upcomingStage?.daysUntilStart) // 77 - 55 = 22 days
    }

    @Test
    fun `scenario 4, 5, and 6 - schedules 7-days-before and start-date at 10_00 and skips past periods`() {
        val birth = localMillis(2025, 1, 1)
        val now = localMillis(2025, 2, 16, 9, 0) // Day 46: leap_w5 (day 28..42) is past; leap_w8 starts day 49 (Feb 19)
        val baby = BabyProfile(id = "b1", firstName = "Defne", birthDateMillis = birth)
        val settings = LeapSettings() // default: enabled=true, approaching=true, start=true, leadDays=7, 10:00

        val alerts = LeapCalendarCalculator.computeScheduledAlerts(
            userId = "u1",
            babies = listOf(baby),
            settings = settings,
            nowMillis = now,
            timeZone = istanbulTz
        )

        // leap_w5 is COMPLETED -> zero alerts for leap_w5
        assertFalse(alerts.any { it.stageId == "leap_w5" })

        // leap_w8: Feb 19 start -> approaching Feb 12 (already in past relative to Feb 16), start Feb 19 10:00 (future!)
        assertFalse(alerts.any { it.stageId == "leap_w8" && it.alertKind == LeapAlertKind.APPROACHING })
        val w8Start = alerts.firstOrNull { it.stageId == "leap_w8" && it.alertKind == LeapAlertKind.START }
        assertNotNull(w8Start)
        assertEquals(localMillis(2025, 2, 19, 10, 0), w8Start!!.triggerAtMillis)
        assertEquals("Yeni bir gelişim dönemi başladı!", w8Start.title)

        // leap_w12: day 77 = Mar 19 -> approaching 7 days before = Mar 12 10:00, start = Mar 19 10:00
        val w12Approaching = alerts.firstOrNull { it.stageId == "leap_w12" && it.alertKind == LeapAlertKind.APPROACHING }
        val w12Start = alerts.firstOrNull { it.stageId == "leap_w12" && it.alertKind == LeapAlertKind.START }
        assertNotNull(w12Approaching)
        assertNotNull(w12Start)
        assertEquals(localMillis(2025, 3, 12, 10, 0), w12Approaching!!.triggerAtMillis)
        assertEquals(localMillis(2025, 3, 19, 10, 0), w12Start!!.triggerAtMillis)
        assertEquals("Bebeğinizin yeni gelişim dönemi yaklaşıyor! 🌱", w12Approaching.title)
        assertTrue(w12Approaching.message.contains("yaklaşık 7 gün kaldı"))
    }

    @Test
    fun `scenario 7 - catalog resolves every stage for notification deep-link routing`() {
        assertEquals(12, DevelopmentalLeapCatalog.stages.size)
        DevelopmentalLeapCatalog.stages.forEach { stage ->
            val resolved = DevelopmentalLeapCatalog.findById(stage.id)
            assertNotNull(resolved)
            assertEquals(stage.id, resolved?.id)
        }
        assertEquals("leap_calendar", LeapNotificationScheduler.ROUTE_LEAP_CALENDAR)
        assertEquals("extra_open_baby_id", LeapNotificationScheduler.EXTRA_OPEN_BABY_ID)
        assertEquals("extra_open_leap_stage_id", LeapNotificationScheduler.EXTRA_OPEN_LEAP_STAGE_ID)
    }

    @Test
    fun `scenario 8 - disabling notifications or sub-toggles suppresses alerts cleanly`() {
        val birth = localMillis(2025, 1, 1)
        val now = localMillis(2025, 1, 10, 8, 0)
        val baby = BabyProfile(id = "b1", firstName = "Can", birthDateMillis = birth)

        val disabledAll = LeapCalendarCalculator.computeScheduledAlerts(
            userId = "u1",
            babies = listOf(baby),
            settings = LeapSettings(enabled = false),
            nowMillis = now,
            timeZone = istanbulTz
        )
        assertTrue(disabledAll.isEmpty())

        val onlyStart = LeapCalendarCalculator.computeScheduledAlerts(
            userId = "u1",
            babies = listOf(baby),
            settings = LeapSettings(enabled = true, approachingEnabled = false, startEnabled = true, leadDays = 5, hourOfDay = 11, minuteOfHour = 30),
            nowMillis = now,
            timeZone = istanbulTz
        )
        assertTrue(onlyStart.isNotEmpty())
        assertTrue(onlyStart.all { it.alertKind == LeapAlertKind.START })
        val firstCal = Calendar.getInstance(istanbulTz).apply { timeInMillis = onlyStart.first().triggerAtMillis }
        assertEquals(11, firstCal.get(Calendar.HOUR_OF_DAY))
        assertEquals(30, firstCal.get(Calendar.MINUTE))
    }

    @Test
    fun `scenario 9 - deduplication prevents repeat alerts and recalculates when birth date changes`() {
        val birth1 = localMillis(2025, 1, 1)
        val now = localMillis(2025, 1, 10, 8, 0)
        val baby = BabyProfile(id = "b1", firstName = "Kaan", birthDateMillis = birth1)
        val settings = LeapSettings()

        val initialAlerts = LeapCalendarCalculator.computeScheduledAlerts(
            userId = "u1",
            babies = listOf(baby),
            settings = settings,
            nowMillis = now,
            timeZone = istanbulTz
        )
        val firstAlert = initialAlerts.first()
        val dedupKey = LeapCalendarCalculator.alertDeduplicationKey(
            babyId = firstAlert.babyId,
            stageId = firstAlert.stageId,
            alertKind = firstAlert.alertKind,
            targetDateKey = firstAlert.targetDateKey,
            birthFingerprint = firstAlert.birthDateFingerprint
        )

        val afterSentAlerts = LeapCalendarCalculator.computeScheduledAlerts(
            userId = "u1",
            babies = listOf(baby),
            settings = settings,
            nowMillis = now,
            alreadySentKeys = setOf(dedupKey),
            timeZone = istanbulTz
        )
        assertFalse(afterSentAlerts.any { it.stageId == firstAlert.stageId && it.alertKind == firstAlert.alertKind })

        // Birth date updated -> fingerprint changes -> alerts recalculated cleanly for new dates
        val updatedBaby = baby.copy(birthDateMillis = localMillis(2025, 1, 6))
        val recalculatedAlerts = LeapCalendarCalculator.computeScheduledAlerts(
            userId = "u1",
            babies = listOf(updatedBaby),
            settings = settings,
            nowMillis = now,
            alreadySentKeys = setOf(dedupKey),
            timeZone = istanbulTz
        )
        val newMatching = recalculatedAlerts.firstOrNull {
            it.stageId == firstAlert.stageId && it.alertKind == firstAlert.alertKind
        }
        assertNotNull(newMatching)
        assertNotEquals(firstAlert.triggerAtMillis, newMatching!!.triggerAtMillis)
        assertNotEquals(firstAlert.birthDateFingerprint, newMatching.birthDateFingerprint)

        // Verify receivers and migration class exist on classpath
        assertNotNull(LeapNotificationReceiver::class.java)
        assertNotNull(LeapBootReceiver::class.java)
        assertNotNull(AppDatabase.MIGRATION_4_5)
        assertEquals(dedupKey, LeapNotificationLogEntity(dedupKey, "u1", "b1", firstAlert.stageId, firstAlert.alertKind.name, firstAlert.targetDateKey, firstAlert.birthDateFingerprint, now).id)
    }

    @Test
    fun `scenario 10 - multiple babies maintain completely independent timelines and non-colliding alarm request codes`() {
        val now = localMillis(2025, 3, 1, 9, 0)
        val olderBaby = BabyProfile(
            id = "baby_older",
            firstName = "Zeynep",
            birthDateMillis = localMillis(2024, 9, 1) // ~6 months
        )
        val youngerBaby = BabyProfile(
            id = "baby_younger",
            firstName = "Kerem",
            birthDateMillis = localMillis(2025, 2, 10) // ~19 days
        )

        val olderSnapshot = LeapCalendarCalculator.buildSnapshot(olderBaby, now, timeZone = istanbulTz)
        val youngerSnapshot = LeapCalendarCalculator.buildSnapshot(youngerBaby, now, timeZone = istanbulTz)

        assertNotEquals(olderSnapshot.upcomingStage?.stage?.id, youngerSnapshot.upcomingStage?.stage?.id)
        assertEquals("leap_w5", youngerSnapshot.upcomingStage?.stage?.id)

        val alerts = LeapCalendarCalculator.computeScheduledAlerts(
            userId = "u1",
            babies = listOf(olderBaby, youngerBaby),
            settings = LeapSettings(),
            nowMillis = now,
            timeZone = istanbulTz
        )

        val olderAlerts = alerts.filter { it.babyId == olderBaby.id }
        val youngerAlerts = alerts.filter { it.babyId == youngerBaby.id }
        assertTrue(olderAlerts.isNotEmpty())
        assertTrue(youngerAlerts.isNotEmpty())
        assertTrue(olderAlerts.all { it.title.startsWith("Zeynep:") })
        assertTrue(youngerAlerts.all { it.title.startsWith("Kerem:") })

        // Every request code across all babies & stages must be strictly unique
        val allCodes = alerts.map { it.requestCode }
        assertEquals(allCodes.size, allCodes.distinct().size)
    }

    @Test
    fun `curated 0-24 month catalog satisfies all 12 content fields and scientific safety rules`() {
        val stages = DevelopmentalLeapCatalog.stages
        assertEquals(12, stages.size)
        assertTrue(stages.first().startDayInclusive <= 35)
        assertTrue(stages.last().endDayInclusive >= 720)

        var previousStart = -1
        stages.forEach { stage ->
            assertTrue("${stage.id} kronolojik olmalı", stage.startDayInclusive > previousStart)
            assertTrue("${stage.id} bitiş >= başlangıç olmalı", stage.endDayInclusive >= stage.startDayInclusive)
            previousStart = stage.startDayInclusive

            assertTrue(stage.titleTr.isNotBlank())
            assertTrue(stage.approxAgeLabelTr.isNotBlank())
            assertTrue(stage.developmentalExplanationTr.isNotBlank())
            assertTrue(stage.newSkillsTr.isNotEmpty())
            assertTrue(stage.behaviorChangesTr.isNotEmpty())
            assertTrue(stage.sleepChangesTr.isNotBlank())
            assertTrue(stage.feedingChangesTr.isNotBlank())
            assertTrue(stage.cryingAndFussinessTr.isNotBlank())
            assertTrue(stage.parentActionsTr.isNotEmpty())
            assertTrue(stage.soothingMethodsTr.isNotEmpty())
            assertTrue(stage.activitiesTr.isNotEmpty())
            assertTrue(stage.whenToConsultDoctorTr.isNotEmpty())
            assertTrue(
                "${stage.id} CDC/AAP/NHS referansı içermeli",
                stage.sourceReferenceTr.contains("CDC") ||
                    stage.sourceReferenceTr.contains("AAP") ||
                    stage.sourceReferenceTr.contains("NHS")
            )
            val doctorText = stage.whenToConsultDoctorTr.joinToString(" ").lowercase()
            assertTrue("${stage.id} ateş kırmızı bayrağı içermeli", doctorText.contains("ateş"))
        }

        val disclaimer = DevelopmentalLeapCatalog.SCIENTIFIC_DISCLAIMER_TR.lowercase()
        assertTrue(disclaimer.contains("yaklaşık"))
        assertTrue(disclaimer.contains("cdc"))
        assertTrue(disclaimer.contains("american academy of pediatrics"))
        assertTrue(disclaimer.contains("nhs"))
        assertTrue(disclaimer.contains("ateş"))
    }
}
