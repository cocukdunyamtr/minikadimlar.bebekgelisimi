package com.example.domain

import java.util.Calendar

enum class MovementDomain(val labelTr: String) {
    CRAWLING("Emekleme"),
    WALKING("Yürüme")
}

enum class MovementStageIcon {
    HEAD_CONTROL,
    SITTING,
    ROLLING,
    TUMMY_PUSH,
    PRE_CRAWL,
    FOUR_POINT,
    ROCKING_SHIFT,
    CRAWLING,
    PULL_STAND,
    CRUISING,
    STAND_SOLO,
    FIRST_STEPS,
    INDEPENDENT_WALK
}

enum class MovementMilestoneType(
    val titleTr: String,
    val shortLabelTr: String,
    val orderIndex: Int,
    val stageId: String
) {
    FOUR_POINT_STANCE(
        titleTr = "İlk kez dört ayak pozisyonuna geçti.",
        shortLabelTr = "Dört Ayak Pozisyonu",
        orderIndex = 1,
        stageId = "stage_four_point"
    ),
    FIRST_FORWARD_CRAWL(
        titleTr = "İlk kez ileri doğru emekledi.",
        shortLabelTr = "İleri Emekleme",
        orderIndex = 2,
        stageId = "stage_crawling"
    ),
    PULL_TO_STAND(
        titleTr = "İlk kez tutunarak ayağa kalktı.",
        shortLabelTr = "Tutunarak Ayağa Kalkma",
        orderIndex = 3,
        stageId = "stage_pull_stand"
    ),
    CRUISE_FURNITURE(
        titleTr = "İlk kez mobilyaya tutunarak yan yürüdü.",
        shortLabelTr = "Mobilyaya Tutunarak Yan Yürüme",
        orderIndex = 4,
        stageId = "stage_cruising"
    ),
    STAND_UNSUPPORTED(
        titleTr = "İlk kez desteksiz ayakta durdu.",
        shortLabelTr = "Desteksiz Ayakta Durma",
        orderIndex = 5,
        stageId = "stage_stand_solo"
    ),
    FIRST_INDEPENDENT_STEP(
        titleTr = "İlk bağımsız adımını attı.",
        shortLabelTr = "İlk Bağımsız Adım",
        orderIndex = 6,
        stageId = "stage_first_steps"
    ),
    INDEPENDENT_WALKING(
        titleTr = "İlk kez bağımsız yürüdü.",
        shortLabelTr = "Bağımsız Yürüme",
        orderIndex = 7,
        stageId = "stage_independent_walk"
    );

    companion object {
        fun fromRaw(raw: String?): MovementMilestoneType =
            entries.firstOrNull { it.name == raw } ?: FOUR_POINT_STANCE
    }
}

data class MovementStageGuide(
    val id: String,
    val orderIndex: Int,
    val title: String,
    val generalAgeRange: String,
    val minMonthHint: Int,
    val maxMonthHint: Int,
    val description: String,
    val observableBehaviors: List<String>,
    val parentTips: List<String>,
    val safetyWarnings: List<String>,
    val icon: MovementStageIcon,
    val linkedMilestone: MovementMilestoneType? = null
)

data class CrawlingGuideTopic(
    val id: String,
    val orderIndex: Int,
    val title: String,
    val summary: String,
    val details: List<String>,
    val highlightNote: String? = null
)

data class WalkingStageTopic(
    val id: String,
    val orderIndex: Int,
    val title: String,
    val ageContext: String,
    val description: String,
    val whatParentsCanDo: List<String>,
    val whatToAvoid: List<String>
)

data class MovementGameGuide(
    val id: String,
    val domain: MovementDomain,
    val orderIndex: Int,
    val title: String,
    val description: String,
    val purpose: String,
    val suitableStage: String,
    val minMonth: Int,
    val maxMonth: Int,
    val materials: List<String>,
    val durationMinutes: Int,
    val steps: List<String>,
    val safetyWarnings: List<String>
)

enum class DailyMovementBlockType(val labelTr: String) {
    MORNING_WARMUP("Sabah Hareket Oyunları"),
    TUMMY_TIME("Yüzüstü Oyun Zamanı"),
    CRAWL_PLAY("Emekleme Etkinlikleri"),
    BALANCE_PLAY("Denge Oyunları"),
    STANDING_PRACTICE("Ayakta Durma Çalışmaları"),
    WALK_PREP("Yürüme Hazırlığı"),
    PARENT_BONDING_MOVE("Ebeveynle Birlikte Hareket Oyunları")
}

data class DailyMovementBlock(
    val type: DailyMovementBlockType,
    val suggestedWindow: String,
    val durationText: String,
    val activitySummary: String,
    val suggestedGameId: String? = null
)

data class DailyMovementProgram(
    val ageMonthEvaluated: Int,
    val isCorrectedAgeApplied: Boolean,
    val developmentalPhaseTitle: String,
    val flexibilityNote: String,
    val blocks: List<DailyMovementBlock>
)

enum class RoadmapStageStatus(val labelTr: String) {
    COMPLETED("Tamamlandı"),
    CURRENT("Mevcut Gelişim Aşaması"),
    UNOBSERVED("Henüz Gözlemlenmedi")
}

data class MovementRoadmapStageItem(
    val stage: MovementStageGuide,
    val status: RoadmapStageStatus,
    val achievedDateMillis: Long? = null,
    val parentNote: String? = null
)

object DailyMovementPlanGenerator {

    fun generateForBaby(
        baby: BabyProfile,
        completedMilestones: Set<MovementMilestoneType>,
        nowMillis: Long = System.currentTimeMillis()
    ): DailyMovementProgram {
        val effectiveMonths = baby.correctedMonthsExact(nowMillis).toInt().coerceIn(0, 24)
        val isCorrected = baby.premature && baby.gestationalWeeks < 37L && baby.chronologicalMonthsExact(nowMillis) < 24.0

        val highestCompletedOrder = completedMilestones.maxOfOrNull { it.orderIndex } ?: 0

        val phaseTitle = when {
            highestCompletedOrder >= 6 || effectiveMonths >= 13 -> "İlk Bağımsız Adımlar & Yürüme Dönemi"
            highestCompletedOrder >= 4 || effectiveMonths >= 10 -> "Tutunarak Kalkma, Yan Adımlama ve Denge"
            highestCompletedOrder >= 2 || effectiveMonths >= 7 -> "Aktif Emekleme ve Keşif Dönemi"
            highestCompletedOrder >= 1 || effectiveMonths >= 5 -> "Dört Ayak & Emeklemeye Hazırlık"
            else -> "Baş Kontrolü, Dönme ve Yüzüstü Güçlenme"
        }

        val morningActivity = when {
            highestCompletedOrder >= 5 || effectiveMonths >= 11 ->
                DailyMovementBlock(
                    type = DailyMovementBlockType.MORNING_WARMUP,
                    suggestedWindow = "Uyandıktan sonraki sakin saat",
                    durationText = "5–8 dk",
                    activitySummary = "Yumuşak mat üzerinde serbest gerinme, oturup kalkma ve kısa adımlama ısınması.",
                    suggestedGameId = "walk_6"
                )
            highestCompletedOrder >= 2 || effectiveMonths >= 7 ->
                DailyMovementBlock(
                    type = DailyMovementBlockType.MORNING_WARMUP,
                    suggestedWindow = "Uyandıktan sonraki keyifli saat",
                    durationText = "5–8 dk",
                    activitySummary = "Mat üzerinde dönme, uzanma ve hafif sallanma ile sabah hareket uyanışı.",
                    suggestedGameId = "crawl_3"
                )
            else ->
                DailyMovementBlock(
                    type = DailyMovementBlockType.MORNING_WARMUP,
                    suggestedWindow = "Sabah beslenmeden 20–30 dk sonra",
                    durationText = "3–5 dk",
                    activitySummary = "Sırtüstü bacak bisikleti, elleri orta hatta buluşturma ve yanlara nazik dönme.",
                    suggestedGameId = "crawl_8"
                )
        }

        val tummyActivity = DailyMovementBlock(
            type = DailyMovementBlockType.TUMMY_TIME,
            suggestedWindow = "Gündüz uyanık ve gözetimli anda",
            durationText = if (effectiveMonths < 4) "3–5 dk (kısa seanslar)" else "8–10 dk",
            activitySummary = if (effectiveMonths >= 7)
                "Yüzüstü pozisyonda büyük bloklara ve yumuşak minderlere uzanarak omuz-sırt kaslarını destekleme."
            else
                "Yüzüstü pozisyonda göz hizasında sevdiği bir oyuncağa başını kaldırıp kollarıyla yükselme.",
            suggestedGameId = "crawl_8"
        )

        val crawlActivity = when {
            highestCompletedOrder >= 2 || effectiveMonths >= 7 ->
                DailyMovementBlock(
                    type = DailyMovementBlockType.CRAWL_PLAY,
                    suggestedWindow = "Kuşluk oyun zamanı",
                    durationText = "8–12 dk",
                    activitySummary = "Yumuşak minder engel parkuru veya kumaş tünel üzerinden oyuncağa doğru ilerleme.",
                    suggestedGameId = "crawl_4"
                )
            else ->
                DailyMovementBlock(
                    type = DailyMovementBlockType.CRAWL_PLAY,
                    suggestedWindow = "Kuşluk oyun zamanı",
                    durationText = "5–8 dk",
                    activitySummary = "Göğüs altına rulo havlu desteğiyle ağırlık aktarma ve 20 cm ötedeki oyuncağa uzanma.",
                    suggestedGameId = "crawl_6"
                )
        }

        val balanceActivity = DailyMovementBlock(
            type = DailyMovementBlockType.BALANCE_PLAY,
            suggestedWindow = "Öğle uykusu sonrası",
            durationText = "6–10 dk",
            activitySummary = if (effectiveMonths >= 9 || highestCompletedOrder >= 3)
                "Desteksiz otururken sağa-sola uzanma, destekli diz üstünde durma ve oyuncakla ağırlık aktarma."
            else
                "Yastık çevrili alanda oturma dengesini korurken iki elle oyuncak tutup bırakma.",
            suggestedGameId = "crawl_7"
        )

        val standingActivity = DailyMovementBlock(
            type = DailyMovementBlockType.STANDING_PRACTICE,
            suggestedWindow = "Öğleden sonra",
            durationText = if (effectiveMonths >= 9) "8–10 dk" else "3–5 dk",
            activitySummary = if (effectiveMonths >= 9 || highestCompletedOrder >= 3)
                "Alçak ve sabit kanepe kenarında ayak tabanları çıplakken tutunup ayakta durma ve çömelip kalkma."
            else
                "Kucakta veya diz üzerinde ayak tabanlarını yere nazikçe bastırıp gövde dengesi hissetme.",
            suggestedGameId = "walk_7"
        )

        val walkPrepActivity = DailyMovementBlock(
            type = DailyMovementBlockType.WALK_PREP,
            suggestedWindow = "İkindi oyun saati",
            durationText = if (effectiveMonths >= 10) "8–12 dk" else "5 dk",
            activitySummary = if (highestCompletedOrder >= 5 || effectiveMonths >= 11)
                "Ebeveynin bebek hizasında diz çöküp kollarını açtığı 1–2 adımlık güvenli davet oyunu (ellerden çekmeden)."
            else
                "Alçak koltuk kenarına konulan oyuncağa yan yan adım atarak uzanma hazırlığı.",
            suggestedGameId = if (highestCompletedOrder >= 5 || effectiveMonths >= 11) "walk_1" else "walk_4"
        )

        val parentBondingActivity = DailyMovementBlock(
            type = DailyMovementBlockType.PARENT_BONDING_MOVE,
            suggestedWindow = "Akşam sakinleşme öncesi",
            durationText = "8–10 dk",
            activitySummary = "Yerde karşılıklı oturup yumuşak top yuvarlama, alkışlı şarkıyla ritim tutma ve kucaklaşma.",
            suggestedGameId = "walk_5"
        )

        return DailyMovementProgram(
            ageMonthEvaluated = effectiveMonths,
            isCorrectedAgeApplied = isCorrected,
            developmentalPhaseTitle = phaseTitle,
            flexibilityNote = "Bu program kesin bir zorunluluk değildir; bebeğinizin uyku saatine, beslenme düzenine, açlık/tokluk durumuna ve o günkü keyfine göre süreleri kısaltabilir veya oyunların sırasını esnek biçimde değiştirebilirsiniz.",
            blocks = listOf(
                morningActivity,
                tummyActivity,
                crawlActivity,
                balanceActivity,
                standingActivity,
                walkPrepActivity,
                parentBondingActivity
            )
        )
    }
}

object FirstMovesFeaturedPicker {
    fun todayDateKey(nowMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        return "%04d-%02d-%02d".format(y, m, d)
    }

    fun pickGameForToday(
        baby: BabyProfile,
        completedMilestones: Set<MovementMilestoneType>,
        nowMillis: Long = System.currentTimeMillis()
    ): MovementGameGuide {
        val months = baby.correctedMonthsExact(nowMillis).toInt().coerceIn(0, 24)
        val highestMilestone = completedMilestones.maxOfOrNull { it.orderIndex } ?: 0
        val allGames = FirstMovesCatalog.crawlingGames + FirstMovesCatalog.walkingGames

        val ageMatched = allGames.filter { game ->
            val domainFits = when {
                highestMilestone >= 4 || months >= 11 -> game.domain == MovementDomain.WALKING
                highestMilestone >= 2 && months >= 9 -> true
                else -> game.domain == MovementDomain.CRAWLING
            }
            domainFits && months in (game.minMonth - 1)..(game.maxMonth + 2)
        }.ifEmpty {
            if (months >= 10 || highestMilestone >= 3) FirstMovesCatalog.walkingGames else FirstMovesCatalog.crawlingGames
        }

        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val daySeed = cal.get(Calendar.YEAR) * 366 + cal.get(Calendar.DAY_OF_YEAR)
        val idx = ((daySeed + baby.id.hashCode()).let { kotlin.math.abs(it) }) % ageMatched.size
        return ageMatched[idx]
    }
}

object MovementRoadmapBuilder {
    fun buildRoadmap(
        baby: BabyProfile,
        recordsByType: Map<MovementMilestoneType, Pair<Long, String>>,
        nowMillis: Long = System.currentTimeMillis()
    ): List<MovementRoadmapStageItem> {
        val stages = FirstMovesCatalog.movementStages
        val effectiveMonths = baby.correctedMonthsExact(nowMillis).toInt().coerceIn(0, 24)
        val highestRecordedStageIdx = stages.indexOfLast { st ->
            st.linkedMilestone != null && recordsByType.containsKey(st.linkedMilestone)
        }

        val currentIndex = when {
            highestRecordedStageIdx in 0 until stages.lastIndex -> highestRecordedStageIdx + 1
            highestRecordedStageIdx == stages.lastIndex -> stages.lastIndex
            else -> stages.indexOfFirst { effectiveMonths <= it.maxMonthHint }.let {
                if (it >= 0) it else 0
            }
        }

        return stages.mapIndexed { idx, stage ->
            val linked = stage.linkedMilestone
            val recordPair = if (linked != null) recordsByType[linked] else null
            val status = when {
                recordPair != null -> RoadmapStageStatus.COMPLETED
                idx < highestRecordedStageIdx -> RoadmapStageStatus.COMPLETED
                idx == currentIndex -> RoadmapStageStatus.CURRENT
                else -> RoadmapStageStatus.UNOBSERVED
            }
            MovementRoadmapStageItem(
                stage = stage,
                status = status,
                achievedDateMillis = recordPair?.first,
                parentNote = recordPair?.second?.takeIf { it.isNotBlank() }
            )
        }
    }
}
