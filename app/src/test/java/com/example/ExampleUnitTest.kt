package com.example

import com.example.data.local.DiaperEntity
import com.example.data.local.FeedingEntity
import com.example.data.local.HealthEntity
import com.example.data.local.MovementActivityCompletionEntity
import com.example.data.local.MovementRecordEntity
import com.example.data.local.PhysioQuestionEntity
import com.example.data.local.SleepEntity
import com.example.domain.ActivityCatalog
import com.example.domain.AdminConfig
import com.example.domain.BabyGender
import com.example.domain.BabyProfile
import com.example.domain.DailyMovementBlockType
import com.example.domain.DailyMovementPlanGenerator
import com.example.domain.FirstMovesCatalog
import com.example.domain.FirstMovesFeaturedPicker
import com.example.domain.GrowthMetric
import com.example.domain.HealthRecordType
import com.example.domain.HealthStatus
import com.example.domain.MilestoneCatalog
import com.example.domain.MovementDomain
import com.example.domain.MovementMilestoneType
import com.example.domain.MovementRoadmapBuilder
import com.example.domain.NationalVaccineSchedule
import com.example.domain.PhysioQuestionStatus
import com.example.domain.PhysioTopic
import com.example.domain.PremiumPlan
import com.example.domain.ReminderCategory
import com.example.domain.RoadmapStageStatus
import com.example.domain.UserProfile
import com.example.domain.WhoGrowthStandards
import com.example.ui.components.OrbitBabyAccessory
import com.example.ui.components.OrbitBabyWallpaperThemes
import com.example.ui.components.OrbitClockMath
import com.example.ui.components.OrbitMarkerKind
import com.example.ui.components.StepActionAnimation
import com.example.ui.components.StepVisualCatalog
import com.example.ui.screens.VaccineListSorter
import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.TimeUnit

class ExampleUnitTest {

    @Test
    fun `baby profile computes chronological and premature corrected age`() {
        val now = 1_750_000_000_000L
        val fourMonthsAgo = now - TimeUnit.DAYS.toMillis(122)
        val prematureBaby = BabyProfile(
            id = "baby_1",
            firstName = "Deniz",
            birthDateMillis = fourMonthsAgo,
            premature = true,
            gestationalWeeks = 32L
        )

        assertTrue(prematureBaby.chronologicalDays(now) == 122L)
        assertTrue(prematureBaby.correctedMonthsExact(now) < prematureBaby.chronologicalMonthsExact(now))
        val correctedSummary = prematureBaby.correctedAgeSummaryTr(now)
        assertNotNull(correctedSummary)
        assertTrue(correctedSummary!!.contains("Düzeltilmiş"))
    }

    @Test
    fun `term baby does not have premature corrected age`() {
        val now = 1_750_000_000_000L
        val baby = BabyProfile(
            id = "baby_2",
            firstName = "Ece",
            birthDateMillis = now - TimeUnit.DAYS.toMillis(90),
            premature = false,
            gestationalWeeks = 40L
        )
        assertNull(baby.correctedAgeSummaryTr(now))
        assertTrue(baby.ageSummaryTr(now).contains("3 aylık"))
    }

    @Test
    fun `who growth evaluation identifies normal percentile range`() {
        val summary = WhoGrowthStandards.evaluateValue(
            metric = GrowthMetric.WEIGHT,
            gender = BabyGender.KIZ,
            monthExact = 6.0,
            value = 7.3
        )
        assertTrue(summary.contains("Normal WHO referans aralığında"))
    }

    @Test
    fun `national vaccine schedule and activity catalog provide Turkish data`() {
        assertTrue(NationalVaccineSchedule.templates.size >= 15)
        assertTrue(NationalVaccineSchedule.SOURCE_ATTRIBUTION.contains("T.C. Sağlık Bakanlığı"))
        assertTrue(MilestoneCatalog.templates.size >= 15)
        assertEquals(0..24, ActivityCatalog.monthsRange)
        assertEquals(250, ActivityCatalog.all.size)
        assertEquals(250, ActivityCatalog.all.map { it.id }.distinct().size)
        assertEquals(listOf(HealthRecordType.VACCINE), HealthRecordType.entries)
        assertEquals(HealthRecordType.VACCINE, HealthRecordType.fromRaw("APPOINTMENT"))
        assertFalse(ReminderCategory.entries.any { it.name == "APPOINTMENT" || it.name == "MEDICATION" })

        for (month in ActivityCatalog.monthsRange) {
            val monthGames = ActivityCatalog.forMonth(month)
            assertEquals("Ay $month için 10 oyun olmalı", 10, monthGames.size)
            assertTrue(monthGames.all {
                it.monthAge == month &&
                    it.safetyWarning.isNotBlank() &&
                    it.steps.isNotEmpty() &&
                    it.stepGuides.size == 3 &&
                    it.stepGuides.all { step ->
                        step.title.isNotBlank() &&
                            step.instruction.isNotBlank() &&
                            step.cueLabel.isNotBlank()
                    }
            })
        }
    }

    @Test
    fun `every game step has its own unique step visual plan across all 250 games`() {
        assertEquals(250, StepVisualCatalog.allExplicitPlans().size)

        for (act in ActivityCatalog.all) {
            assertTrue("Eksik StepVisualCatalog kaydı: ${act.id}", StepVisualCatalog.hasExplicitPlan(act.id))
            val resolvedPlans = act.stepGuides.mapIndexed { idx, step ->
                StepVisualCatalog.resolve(
                    activityId = act.id,
                    stepIndex = idx,
                    motion = step.motion,
                    cueLabel = step.cueLabel
                )
            }
            assertEquals("${act.id} için 3 adım planı olmalı", 3, resolvedPlans.size)

            val distinctSignatures = resolvedPlans.map {
                listOf(it.action, it.backdropRes, it.variant, it.focalX, it.focalY)
            }.distinct()
            assertEquals(
                "${act.id} (${act.title}) adımları birbirinin aynı olmamalı",
                3,
                distinctSignatures.size
            )

            assertTrue(
                "${act.id} tüm adımlarında actionHint ve zoom aralığı olmalı",
                resolvedPlans.all { it.actionHint.isNotBlank() && it.zoomMax > it.zoomMin }
            )
        }

        val m0g8 = ActivityCatalog.all.first { it.id == "m0_g8" }
        val step1Plan = StepVisualCatalog.resolve("m0_g8", 0, m0g8.stepGuides[0].motion, m0g8.stepGuides[0].cueLabel)
        val step2Plan = StepVisualCatalog.resolve("m0_g8", 1, m0g8.stepGuides[1].motion, m0g8.stepGuides[1].cueLabel)
        val step3Plan = StepVisualCatalog.resolve("m0_g8", 2, m0g8.stepGuides[2].motion, m0g8.stepGuides[2].cueLabel)

        assertEquals(R.drawable.img_step_red_pompon, step1Plan.backdropRes)
        assertEquals(StepActionAnimation.RED_POMPON_CENTER_HOLD, step1Plan.action)
        assertEquals(StepActionAnimation.RED_POMPON_HALF_ARC, step2Plan.action)
        assertEquals(StepActionAnimation.RED_POMPON_DEPTH_ZOOM, step3Plan.action)
    }

    @Test
    fun `first moves catalog has exact counts, safety notes, and no walker encouragement`() {
        assertEquals(13, FirstMovesCatalog.movementStages.size)
        assertEquals(8, FirstMovesCatalog.crawlingGuideTopics.size)
        assertEquals(8, FirstMovesCatalog.crawlingGames.size)
        assertEquals(9, FirstMovesCatalog.walkingStages.size)
        assertEquals(10, FirstMovesCatalog.walkingGames.size)
        assertEquals(7, MovementMilestoneType.entries.size)

        assertTrue(FirstMovesCatalog.AGE_FLEXIBILITY_NOTE.contains("düzeltilmiş yaş"))
        assertTrue(FirstMovesCatalog.CRAWLING_VARIATION_NOTE.contains("her bebekte görülmeyebilir"))
        assertTrue(FirstMovesCatalog.WALKING_NEVER_FORCE_NOTE.contains("yürüteç"))
        assertTrue(FirstMovesCatalog.healthAndSafetyGuidelines.any { it.contains("sırtüstü") })

        FirstMovesCatalog.movementStages.forEach { stage ->
            assertTrue(stage.description.isNotBlank())
            assertTrue(stage.generalAgeRange.isNotBlank())
            assertTrue(stage.observableBehaviors.isNotEmpty())
            assertTrue(stage.parentTips.isNotEmpty())
            assertTrue(stage.safetyWarnings.isNotEmpty())
        }

        (FirstMovesCatalog.crawlingGames + FirstMovesCatalog.walkingGames).forEach { game ->
            assertTrue(game.purpose.isNotBlank())
            assertTrue(game.suitableStage.isNotBlank())
            assertTrue(game.materials.isNotEmpty())
            assertTrue(game.durationMinutes > 0)
            assertTrue(game.steps.isNotEmpty())
            assertTrue(game.safetyWarnings.isNotEmpty())
        }

        // Verify no game recommends forcing walking or using a baby walker
        val walkingStepText = FirstMovesCatalog.walkingGames.flatMap { it.steps }.joinToString(" ").lowercase()
        assertFalse(walkingStepText.contains("yürüteç kullan"))
        assertFalse(walkingStepText.contains("kollarından çekin"))
    }

    @Test
    fun `first moves daily program, featured game picker, and roadmap work cleanly`() {
        val now = 1_750_000_000_000L
        val baby = BabyProfile(
            id = "baby_mov_1",
            firstName = "Can",
            birthDateMillis = now - TimeUnit.DAYS.toMillis(270), // ~9 months
            premature = true,
            gestationalWeeks = 34L
        )

        val completed = setOf(
            MovementMilestoneType.FOUR_POINT_STANCE,
            MovementMilestoneType.FIRST_FORWARD_CRAWL
        )
        val program = DailyMovementPlanGenerator.generateForBaby(baby, completed, now)
        assertTrue(program.isCorrectedAgeApplied)
        assertEquals(DailyMovementBlockType.entries.size, program.blocks.size)
        assertTrue(program.flexibilityNote.contains("uyku"))

        val todayGame = FirstMovesFeaturedPicker.pickGameForToday(baby, completed, now)
        assertTrue(todayGame.domain == MovementDomain.CRAWLING || todayGame.domain == MovementDomain.WALKING)
        assertTrue(FirstMovesFeaturedPicker.todayDateKey(now).matches(Regex("^\\d{4}-\\d{2}-\\d{2}$")))

        val roadmap = MovementRoadmapBuilder.buildRoadmap(
            baby = baby,
            recordsByType = mapOf(
                MovementMilestoneType.FOUR_POINT_STANCE to (now - 86400000L * 10 to "Halıda dört ayak durdu"),
                MovementMilestoneType.FIRST_FORWARD_CRAWL to (now - 86400000L * 2 to "Oyuncağa doğru emekledi")
            ),
            nowMillis = now
        )
        assertEquals(13, roadmap.size)
        assertEquals(RoadmapStageStatus.COMPLETED, roadmap[7].status) // stage_crawling
        assertEquals(RoadmapStageStatus.CURRENT, roadmap[8].status) // stage_pull_stand
        assertEquals(RoadmapStageStatus.UNOBSERVED, roadmap[12].status)
        assertEquals("Henüz Gözlemlenmedi", roadmap[12].status.labelTr)
    }

    @Test
    fun `movement Room entities have strictly zero photo or video fields`() {
        val recordFields = MovementRecordEntity::class.java.declaredFields.map { it.name.lowercase() }
        val completionFields = MovementActivityCompletionEntity::class.java.declaredFields.map { it.name.lowercase() }
        val forbidden = listOf("photo", "video", "media", "image", "uri", "camera", "file")

        forbidden.forEach { term ->
            assertTrue("MovementRecordEntity yasaklı alan içeremez: $term", recordFields.none { it.contains(term) })
            assertTrue("MovementActivityCompletionEntity yasaklı alan içeremez: $term", completionFields.none { it.contains(term) })
        }

        assertTrue(recordFields.contains("milestonetype"))
        assertTrue(recordFields.contains("achieveddatemillis"))
        assertTrue(recordFields.contains("parentnote"))
        assertTrue(recordFields.contains("createdatmillis"))
    }

    @Test
    fun `premium plans and physiotherapist question models have valid Turkish defaults`() {
        val defaultProfile = UserProfile(userId = "u1", displayName = "Elif")
        assertFalse(defaultProfile.premiumActive)
        assertNull(defaultProfile.premiumPlan)

        assertEquals(PremiumPlan.MONTHLY, PremiumPlan.fromRaw("UNKNOWN"))
        assertEquals(PremiumPlan.YEARLY, PremiumPlan.fromRaw("YEARLY"))
        assertEquals(PhysioTopic.CRAWLING, PhysioTopic.fromRaw("CRAWLING"))
        assertEquals(PhysioTopic.GENERAL, PhysioTopic.fromRaw("OTHER"))
        assertEquals(PhysioQuestionStatus.PENDING, PhysioQuestionStatus.fromRaw("UNKNOWN"))

        val q = PhysioQuestionEntity(
            id = "pq_1",
            userId = "u1",
            parentName = "Elif",
            babyId = "b1",
            babyName = "Defne",
            babyAgeMonths = 8L,
            topic = PhysioTopic.CRAWLING.name,
            questionText = "Bebeğim karın üstünde ileri doğru hamle yapıyor.",
            status = PhysioQuestionStatus.ANSWERED.name,
            answerText = "Yüzüstü zamanını güvenli zeminde kısa ve sık aralıklarla destekleyebilirsiniz.",
            answeredBy = AdminConfig.PHYSIO_ADMIN_DISPLAY_NAME,
            answeredAtMillis = 2500L,
            createdAtMillis = 1000L,
            updatedAtMillis = 2500L
        )
        assertEquals(PhysioTopic.CRAWLING.name, q.topic)
        assertEquals(PhysioQuestionStatus.ANSWERED.name, q.status)
        assertEquals("Elif", q.parentName)
        assertEquals(2500L, q.answeredAtMillis)
        assertEquals(AdminConfig.PHYSIO_ADMIN_DISPLAY_NAME, q.answeredBy)
    }

    @Test
    fun `physio admin email detection matches authorized admin accounts`() {
        assertTrue(AdminConfig.isPhysioAdmin("tvmutfakankara@gmail.com"))
        assertTrue(AdminConfig.isPhysioAdmin("  TVMUTFAKANKARA@GMAIL.COM "))
        assertTrue(AdminConfig.isPhysioAdmin("uzm.fizyoterapistanne@gmail.com"))
        assertTrue(AdminConfig.isPhysioAdmin("  UZM.FIZYOTERAPISTANNE@GMAIL.COM "))
        assertFalse(AdminConfig.isPhysioAdmin("ebeveyn@gmail.com"))
        assertFalse(AdminConfig.isPhysioAdmin(null))
        assertFalse(AdminConfig.isPhysioAdmin(""))
    }

    @Test
    fun `google auth diagnostics detects technical cancellations and formats errors cleanly`() {
        assertFalse(com.example.firebase.GoogleAuthDiagnostics.hasTechnicalErrorMessage("Activity is cancelled by the user."))
        assertTrue(com.example.firebase.GoogleAuthDiagnostics.hasTechnicalErrorMessage("[28444] Developer console is not set up correctly"))
        assertTrue(com.example.firebase.GoogleAuthDiagnostics.isLikelyTechnicalCancellation("Activity is cancelled by the user.", 120L))
        assertTrue(com.example.firebase.GoogleAuthDiagnostics.isLikelyTechnicalCancellation("[28444] Developer console is not set up correctly", 2500L))
        assertTrue(com.example.firebase.GoogleAuthDiagnostics.isLikelyTechnicalCancellation("Caller has been temporarily blocked due to cool-off", 2500L))
        assertFalse(com.example.firebase.GoogleAuthDiagnostics.isLikelyTechnicalCancellation("Activity is cancelled by the user.", 2000L))

        val noCredMsg = com.example.firebase.GoogleAuthDiagnostics.formatAuthErrorMessage(
            androidx.credentials.exceptions.NoCredentialException("No credentials available")
        )
        assertTrue(noCredMsg.contains("Google hesabı"))
        assertTrue(noCredMsg.contains("tarayıcı"))

        val providerMsg = com.example.firebase.GoogleAuthDiagnostics.formatAuthErrorMessage(
            androidx.credentials.exceptions.GetCredentialProviderConfigurationException("missing provider")
        )
        assertTrue(providerMsg.contains("Play Hizmetleri"))

        val webCanceledMsg = com.example.firebase.GoogleAuthDiagnostics.formatFirebaseAuthErrorCode(
            "ERROR_WEB_CONTEXT_CANCELED"
        )
        assertTrue(webCanceledMsg.contains("iptal"))
        val notAuthorizedMsg = com.example.firebase.GoogleAuthDiagnostics.formatFirebaseAuthErrorCode(
            "ERROR_APP_NOT_AUTHORIZED"
        )
        assertTrue(notAuthorizedMsg.contains("yetkilendirilmemiş"))
        val invalidCertMsg = com.example.firebase.GoogleAuthDiagnostics.formatFirebaseAuthErrorCode(
            "ERROR_INVALID_CERT_HASH",
            "AA:BB:CC"
        )
        assertTrue(invalidCertMsg.contains("SHA-1"))
        assertTrue(invalidCertMsg.contains("AA:BB:CC"))
    }

    @Test
    fun `bundled fonts and image assets are valid and safely sized`() {
        val resDir = listOf(
            java.io.File("src/main/res"),
            java.io.File("app/src/main/res")
        ).firstOrNull { it.exists() && it.isDirectory }
        assertNotNull("src/main/res directory should exist", resDir)

        val fontFiles = java.io.File(resDir!!, "font").listFiles()?.toList().orEmpty()
        assertTrue("Expected bundled .ttf font files", fontFiles.isNotEmpty())
        fontFiles.forEach { fontFile ->
            assertTrue("Font ${fontFile.name} should be non-empty", fontFile.length() > 1024L)
            val font = java.awt.Font.createFont(java.awt.Font.TRUETYPE_FONT, fontFile)
            assertNotNull("Font ${fontFile.name} must parse cleanly", font)
        }

        val drawableImages = java.io.File(resDir, "drawable")
            .listFiles { f -> f.extension.lowercase() in setOf("jpg", "jpeg", "png", "webp") }
            ?.toList()
            .orEmpty()
        assertTrue("Expected drawable bitmap assets", drawableImages.isNotEmpty())
        drawableImages.forEach { imgFile ->
            assertTrue("Image ${imgFile.name} should be non-empty", imgFile.length() > 100L)
            val decoded = javax.imageio.ImageIO.read(imgFile)
            assertNotNull("Image ${imgFile.name} must decode cleanly", decoded)
            assertTrue(
                "Image ${imgFile.name} dimensions (${decoded!!.width}x${decoded.height}) must not exceed 2560px",
                decoded.width in 1..2560 && decoded.height in 1..2560
            )
        }

        resDir.listFiles { f -> f.isDirectory && f.name.startsWith("mipmap-") && !f.name.contains("anydpi") }
            ?.forEach { mipmapDir ->
                mipmapDir.listFiles { f -> f.extension.lowercase() == "png" }?.forEach { pngFile ->
                    val decoded = javax.imageio.ImageIO.read(pngFile)
                    assertNotNull("Mipmap ${mipmapDir.name}/${pngFile.name} must decode cleanly", decoded)
                }
            }
    }

    @Test
    fun `orbit clock computes 24h angles, clips overnight sleeps, markers, wake window, and whisper hours`() {
        assertEquals(-90f, OrbitClockMath.angleForMinute(0f), 0.01f)
        assertEquals(0f, OrbitClockMath.angleForMinute(360f), 0.01f)
        assertEquals(90f, OrbitClockMath.angleForMinute(720f), 0.01f)
        assertEquals(180f, OrbitClockMath.angleForMinute(1080f), 0.01f)

        assertTrue(OrbitClockMath.isWhisperHoursNow(22))
        assertTrue(OrbitClockMath.isWhisperHoursNow(2))
        assertTrue(OrbitClockMath.isWhisperHoursNow(5))
        assertFalse(OrbitClockMath.isWhisperHoursNow(6))
        assertFalse(OrbitClockMath.isWhisperHoursNow(14))
        assertFalse(OrbitClockMath.isWhisperHoursNow(21))

        val dayStart = 1_750_000_000_000L
        val dayEnd = dayStart + TimeUnit.DAYS.toMillis(1)
        val nowMillis = dayStart + TimeUnit.HOURS.toMillis(10)

        val overnightSleep = SleepEntity(
            id = "s_overnight",
            babyId = "b1",
            userId = "u1",
            memberUidsCsv = "u1",
            sleepType = "NIGHT_SLEEP",
            startMillis = dayStart - TimeUnit.HOURS.toMillis(2), // 22:00 yesterday
            endMillis = dayStart + TimeUnit.HOURS.toMillis(6),   // 06:00 today
            durationMinutes = 480L,
            quality = "PEACEFUL",
            active = false,
            notes = null,
            createdAtMillis = dayStart,
            updatedAtMillis = dayStart
        )
        val segments = OrbitClockMath.computeSleepSegments(
            sleeps = listOf(overnightSleep),
            dayStartMillis = dayStart,
            dayEndMillis = dayEnd,
            nowMillis = nowMillis,
            isToday = true
        )
        assertEquals(1, segments.size)
        assertEquals(-90f, segments[0].startAngleDeg, 0.1f)
        assertEquals(90f, segments[0].sweepAngleDeg, 0.1f)
        assertEquals(360L, segments[0].durationMinutes)

        val feed = FeedingEntity(
            id = "f1",
            babyId = "b1",
            userId = "u1",
            memberUidsCsv = "u1",
            feedingType = "BOTTLE",
            side = "NONE",
            leftMinutes = 0L,
            rightMinutes = 0L,
            amountMl = 120L,
            formulaType = "Anne Sütü",
            foodName = "",
            allergyReaction = "",
            reactionNotes = null,
            timestampMillis = dayStart + TimeUnit.HOURS.toMillis(9), // 09:00
            notes = null,
            createdAtMillis = dayStart,
            updatedAtMillis = dayStart
        )
        val diaper = DiaperEntity(
            id = "d1",
            babyId = "b1",
            userId = "u1",
            memberUidsCsv = "u1",
            diaperType = "WET",
            stoolColor = "",
            stoolConsistency = "",
            rashObserved = false,
            timestampMillis = dayStart + TimeUnit.HOURS.toMillis(9) + TimeUnit.MINUTES.toMillis(30),
            notes = null,
            createdAtMillis = dayStart,
            updatedAtMillis = dayStart
        )

        val markers = OrbitClockMath.computeMarkerEvents(listOf(feed), listOf(diaper), dayStart, dayEnd)
        assertEquals(2, markers.size)
        assertEquals(OrbitMarkerKind.FEED, markers[0].kind)
        assertEquals(45f, markers[0].angleDeg, 0.1f)
        assertEquals(OrbitMarkerKind.DIAPER, markers[1].kind)

        val wakeStatus = OrbitClockMath.computeCenterStatus(
            sleeps = listOf(overnightSleep),
            feedings = listOf(feed),
            diapers = listOf(diaper),
            dayOffset = 0,
            daySleepMinutes = 360L,
            nowMillis = nowMillis
        )
        assertFalse(wakeStatus.isActiveSleep)
        assertEquals("UYANIKLIK", wakeStatus.eyebrowLabel)
        assertEquals("4s 0d", wakeStatus.primaryValue)
        assertTrue(wakeStatus.secondaryCaption.contains("1 sa önce"))
    }

    @Test
    fun `orbit baby wallpaper resolves distinct boy, girl, and neutral styles for day and night`() {
        val boyDay = OrbitBabyWallpaperThemes.resolve(BabyGender.ERKEK, isDarkTheme = false)
        val girlDay = OrbitBabyWallpaperThemes.resolve(BabyGender.KIZ, isDarkTheme = false)
        val neutralDay = OrbitBabyWallpaperThemes.resolve(BabyGender.BELIRTILMEDI, isDarkTheme = false)

        assertEquals(OrbitBabyAccessory.BOY_QUIFF_AND_STAR, boyDay.accessory)
        assertEquals(OrbitBabyAccessory.GIRL_BOW_AND_HEART, girlDay.accessory)
        assertEquals(OrbitBabyAccessory.NEUTRAL_CURL_AND_SPARKLE, neutralDay.accessory)

        assertNotEquals(boyDay.romperColor, girlDay.romperColor)
        assertNotEquals(boyDay.accentColor, girlDay.accentColor)
        assertNotEquals(girlDay.romperColor, neutralDay.romperColor)

        val boyNight = OrbitBabyWallpaperThemes.resolve(BabyGender.ERKEK, isDarkTheme = true)
        val girlNight = OrbitBabyWallpaperThemes.resolve(BabyGender.KIZ, isDarkTheme = true)
        assertEquals(OrbitBabyAccessory.BOY_QUIFF_AND_STAR, boyNight.accessory)
        assertEquals(OrbitBabyAccessory.GIRL_BOW_AND_HEART, girlNight.accessory)
        assertNotEquals(boyNight.romperColor, boyDay.romperColor)
        assertNotEquals(girlNight.romperColor, girlDay.romperColor)
        assertTrue(boyNight.masterAlpha > dayAlphaOrCheck(boyDay.masterAlpha))
        assertTrue(boyNight.masterAlpha >= 0.70f)
        assertNotEquals(boyNight.hairColor, boyDay.hairColor)
        assertNotEquals(boyNight.lineColor, boyNight.skinColor)
    }

    private fun dayAlphaOrCheck(value: Float): Float = value

    @Test
    fun `vaccine list sorter preserves exact order when same-month vaccine status toggles`() {
        val monthTwoMillis = 1_755_000_000_000L
        val v1 = HealthEntity(
            id = "vac_kpa",
            babyId = "b1",
            userId = "u1",
            memberUidsCsv = "u1",
            recordType = HealthRecordType.VACCINE.name,
            title = "KPA (Konjuge Pnömokok) 1. Doz",
            subtitle = "2. Ay Sonu",
            doseOrDetail = null,
            status = HealthStatus.PLANNED.name,
            scheduledMillis = monthTwoMillis,
            completedMillis = 0L,
            doctorName = null,
            clinicName = null,
            sourceInfo = NationalVaccineSchedule.SOURCE_ATTRIBUTION,
            notes = null,
            createdAtMillis = 100L,
            updatedAtMillis = 100L,
            synced = true
        )
        val v2 = v1.copy(id = "vac_dabt", title = "DaBT-İPA-Hib 1. Doz")
        val v3 = v1.copy(id = "vac_bcg", title = "BCG (Verem)")

        val initialOrder = VaccineListSorter.extractVaccines(listOf(v1, v2, v3)).map { it.id }
        // Simulate SQLite re-inserting toggled middle row at the tail with different status & synced=false
        val toggledV2 = v2.copy(status = HealthStatus.COMPLETED.name, completedMillis = 200L, synced = false)
        val afterToggleOrder = VaccineListSorter.extractVaccines(listOf(v1, v3, toggledV2)).map { it.id }

        assertEquals(listOf("vac_bcg", "vac_dabt", "vac_kpa"), initialOrder)
        assertEquals(initialOrder, afterToggleOrder)
    }

    @Test
    fun `interstitial ad counter policy triggers every 6 saves and suppresses ads for premium users`() {
        assertEquals(6, com.example.ads.InterstitialAdCounterPolicy.ACTIONS_PER_AD)

        for (count in 0..18) {
            val expectedFree = count > 0 && count % 6 == 0
            assertEquals(
                "Count $count için ücretsiz kullanıcı sonucu hatalı",
                expectedFree,
                com.example.ads.InterstitialAdCounterPolicy.shouldShowInterstitialOnSave(
                    newSavedCount = count,
                    isPremium = false
                )
            )
            assertFalse(
                "Count $count için Premium kullanıcıda reklam gösterilmemeli",
                com.example.ads.InterstitialAdCounterPolicy.shouldShowInterstitialOnSave(
                    newSavedCount = count,
                    isPremium = true
                )
            )
        }
    }

    @Test
    fun `play billing uses minik_adimlar_premium_aylik product id and recognizes isPremium field`() {
        assertEquals(
            "minik_adimlar_premium_aylik",
            com.example.billing.PlayBillingManager.PRODUCT_ID_MONTHLY
        )
        assertEquals(
            "minik_adimlar_premium_aylik",
            com.example.billing.PlayBillingManager.productIdForPlan(PremiumPlan.MONTHLY)
        )
        assertEquals(
            PremiumPlan.MONTHLY,
            com.example.billing.PlayBillingManager.planForProductId("minik_adimlar_premium_aylik")
        )

        assertFalse(UserProfile(userId = "u1").hasActivePremium)
        assertTrue(UserProfile(userId = "u1", isPremium = true).hasActivePremium)
        assertTrue(UserProfile(userId = "u1", premiumActive = true).hasActivePremium)
    }
}



