package com.example.domain

import kotlin.math.roundToInt

data class WhoPercentilePoint(
    val month: Int,
    val p3: Double,
    val p50: Double,
    val p97: Double
)

enum class GrowthMetric(val labelTr: String, val unit: String) {
    WEIGHT("Kilo", "kg"),
    HEIGHT("Boy", "cm"),
    HEAD("Baş Çevresi", "cm")
}

object WhoGrowthStandards {
    // WHO Child Growth Standards (0-24 months) - Source: World Health Organization
    private val weightBoys = listOf(
        WhoPercentilePoint(0, 2.5, 3.3, 4.4),
        WhoPercentilePoint(1, 3.4, 4.5, 5.8),
        WhoPercentilePoint(2, 4.3, 5.6, 7.1),
        WhoPercentilePoint(3, 5.0, 6.4, 8.0),
        WhoPercentilePoint(4, 5.6, 7.0, 8.7),
        WhoPercentilePoint(5, 6.0, 7.5, 9.3),
        WhoPercentilePoint(6, 6.4, 7.9, 9.8),
        WhoPercentilePoint(9, 7.1, 8.9, 11.0),
        WhoPercentilePoint(12, 7.7, 9.6, 12.0),
        WhoPercentilePoint(15, 8.3, 10.3, 12.8),
        WhoPercentilePoint(18, 8.8, 10.9, 13.7),
        WhoPercentilePoint(24, 9.7, 12.2, 15.3)
    )

    private val weightGirls = listOf(
        WhoPercentilePoint(0, 2.4, 3.2, 4.2),
        WhoPercentilePoint(1, 3.2, 4.2, 5.5),
        WhoPercentilePoint(2, 3.9, 5.1, 6.6),
        WhoPercentilePoint(3, 4.5, 5.8, 7.5),
        WhoPercentilePoint(4, 5.0, 6.4, 8.2),
        WhoPercentilePoint(5, 5.4, 6.9, 8.8),
        WhoPercentilePoint(6, 5.7, 7.3, 9.3),
        WhoPercentilePoint(9, 6.5, 8.2, 10.5),
        WhoPercentilePoint(12, 7.0, 8.9, 11.5),
        WhoPercentilePoint(15, 7.6, 9.6, 12.4),
        WhoPercentilePoint(18, 8.1, 10.2, 13.2),
        WhoPercentilePoint(24, 9.0, 11.5, 14.8)
    )

    private val heightBoys = listOf(
        WhoPercentilePoint(0, 46.1, 49.9, 53.7),
        WhoPercentilePoint(1, 50.8, 54.7, 58.6),
        WhoPercentilePoint(2, 54.4, 58.4, 62.4),
        WhoPercentilePoint(3, 57.3, 61.4, 65.5),
        WhoPercentilePoint(4, 59.7, 63.9, 68.0),
        WhoPercentilePoint(5, 61.7, 65.9, 70.1),
        WhoPercentilePoint(6, 63.3, 67.6, 71.9),
        WhoPercentilePoint(9, 67.5, 72.0, 76.5),
        WhoPercentilePoint(12, 71.0, 75.7, 80.5),
        WhoPercentilePoint(15, 74.1, 79.1, 84.2),
        WhoPercentilePoint(18, 76.9, 82.3, 87.7),
        WhoPercentilePoint(24, 81.7, 87.8, 93.9)
    )

    private val heightGirls = listOf(
        WhoPercentilePoint(0, 45.4, 49.1, 52.9),
        WhoPercentilePoint(1, 49.8, 53.7, 57.6),
        WhoPercentilePoint(2, 53.0, 57.1, 61.1),
        WhoPercentilePoint(3, 55.6, 59.8, 64.0),
        WhoPercentilePoint(4, 57.8, 62.1, 66.4),
        WhoPercentilePoint(5, 59.6, 64.0, 68.5),
        WhoPercentilePoint(6, 61.2, 65.7, 70.3),
        WhoPercentilePoint(9, 65.3, 70.1, 75.0),
        WhoPercentilePoint(12, 68.9, 74.0, 79.2),
        WhoPercentilePoint(15, 72.0, 77.5, 83.0),
        WhoPercentilePoint(18, 74.9, 80.7, 86.5),
        WhoPercentilePoint(24, 80.0, 86.4, 92.9)
    )

    private val headBoys = listOf(
        WhoPercentilePoint(0, 32.1, 34.5, 36.9),
        WhoPercentilePoint(1, 35.1, 37.3, 39.5),
        WhoPercentilePoint(2, 36.9, 39.1, 41.3),
        WhoPercentilePoint(3, 38.3, 40.5, 42.7),
        WhoPercentilePoint(4, 39.4, 41.6, 43.9),
        WhoPercentilePoint(5, 40.3, 42.6, 44.8),
        WhoPercentilePoint(6, 41.0, 43.3, 45.6),
        WhoPercentilePoint(9, 42.6, 45.0, 47.4),
        WhoPercentilePoint(12, 43.6, 46.1, 48.5),
        WhoPercentilePoint(15, 44.3, 46.8, 49.3),
        WhoPercentilePoint(18, 44.9, 47.4, 49.9),
        WhoPercentilePoint(24, 45.7, 48.3, 50.8)
    )

    private val headGirls = listOf(
        WhoPercentilePoint(0, 31.7, 33.9, 36.1),
        WhoPercentilePoint(1, 34.3, 36.5, 38.8),
        WhoPercentilePoint(2, 36.0, 38.3, 40.5),
        WhoPercentilePoint(3, 37.2, 39.5, 41.9),
        WhoPercentilePoint(4, 38.2, 40.6, 43.0),
        WhoPercentilePoint(5, 39.0, 41.5, 43.9),
        WhoPercentilePoint(6, 39.7, 42.2, 44.7),
        WhoPercentilePoint(9, 41.3, 43.8, 46.3),
        WhoPercentilePoint(12, 42.3, 44.9, 47.5),
        WhoPercentilePoint(15, 43.1, 45.7, 48.3),
        WhoPercentilePoint(18, 43.6, 46.2, 48.9),
        WhoPercentilePoint(24, 44.5, 47.2, 49.8)
    )

    fun curveFor(metric: GrowthMetric, gender: BabyGender): List<WhoPercentilePoint> {
        val isGirl = gender == BabyGender.KIZ
        return when (metric) {
            GrowthMetric.WEIGHT -> if (isGirl) weightGirls else weightBoys
            GrowthMetric.HEIGHT -> if (isGirl) heightGirls else heightBoys
            GrowthMetric.HEAD -> if (isGirl) headGirls else headBoys
        }
    }

    fun evaluateValue(metric: GrowthMetric, gender: BabyGender, monthExact: Double, value: Double): String {
        val points = curveFor(metric, gender)
        val clampedMonth = monthExact.coerceIn(0.0, 24.0)
        val lower = points.lastOrNull { it.month <= clampedMonth } ?: points.first()
        val upper = points.firstOrNull { it.month >= clampedMonth } ?: points.last()
        val t = if (upper.month == lower.month) 0.0 else (clampedMonth - lower.month) / (upper.month - lower.month)
        val p3 = lower.p3 + (upper.p3 - lower.p3) * t
        val p50 = lower.p50 + (upper.p50 - lower.p50) * t
        val p97 = lower.p97 + (upper.p97 - lower.p97) * t
        return when {
            value < p3 -> "3. persentil altında (${formatOne(p3)}–${formatOne(p97)} ${metric.unit} referans) — Çocuk doktorunuzla paylaşmanız önerilir."
            value > p97 -> "97. persentil üzerinde (${formatOne(p3)}–${formatOne(p97)} ${metric.unit} referans) — Doktor kontrolünde değerlendirilmesi faydalı olur."
            value < p50 -> "Normal WHO referans aralığında (3.–50. persentil, medyan: ${formatOne(p50)} ${metric.unit})."
            else -> "Normal WHO referans aralığında (50.–97. persentil, medyan: ${formatOne(p50)} ${metric.unit})."
        }
    }

    private fun formatOne(v: Double): String = ((v * 10.0).roundToInt() / 10.0).toString()
}

data class VaccineTemplate(
    val title: String,
    val subtitle: String,
    val monthDue: Int,
    val notes: String
)

object NationalVaccineSchedule {
    const val SOURCE_ATTRIBUTION = "Kaynak: T.C. Sağlık Bakanlığı Genişletilmiş Bağışıklama Programı Çocukluk Çağı Aşı Takvimi"

    val templates = listOf(
        VaccineTemplate("Hepatit B (1. Doz)", "Doğumda", 0, "Doğumdan hemen sonra veya ilk 72 saat içinde uygulanır."),
        VaccineTemplate("Hepatit B (2. Doz)", "1. Ay Sonu", 1, "1. ay kontrolünde uygulanır."),
        VaccineTemplate("BCG (Verem)", "2. Ay Sonu", 2, "Sol omuzdan tek doz uygulanır."),
        VaccineTemplate("DaBT-İPA-Hib (1. Doz)", "2. Ay Sonu", 2, "5'li karma aşı ilk dozu."),
        VaccineTemplate("KPA (1. Doz)", "2. Ay Sonu", 2, "Konjuge Pnömokok Aşısı ilk dozu."),
        VaccineTemplate("DaBT-İPA-Hib (2. Doz)", "4. Ay Sonu", 4, "5'li karma aşı 2. dozu."),
        VaccineTemplate("KPA (2. Doz)", "4. Ay Sonu", 4, "Konjuge Pnömokok Aşısı 2. dozu."),
        VaccineTemplate("Hepatit B (3. Doz)", "6. Ay Sonu", 6, "Hepatit B primer serisi tamamlanır."),
        VaccineTemplate("DaBT-İPA-Hib (3. Doz)", "6. Ay Sonu", 6, "5'li karma aşı 3. dozu."),
        VaccineTemplate("OPA (1. Doz)", "6. Ay Sonu", 6, "Oral Polio (Çocuk Felci) Aşısı."),
        VaccineTemplate("KPA (Pekiştirme)", "12. Ay Sonu", 12, "Pnömokok pekiştirme dozu."),
        VaccineTemplate("KKK (1. Doz)", "12. Ay Sonu", 12, "Kızamık, Kızamıkçık, Kabakulak."),
        VaccineTemplate("Suçiçeği (1. Doz)", "12. Ay Sonu", 12, "Tek doz suçiçeği aşısı."),
        VaccineTemplate("DaBT-İPA-Hib (Pekiştirme)", "18. Ay Sonu", 18, "5'li karma pekiştirme dozu."),
        VaccineTemplate("OPA (2. Doz)", "18. Ay Sonu", 18, "Oral Polio 2. dozu."),
        VaccineTemplate("Hepatit A (1. Doz)", "18. Ay Sonu", 18, "Hepatit A ilk dozu."),
        VaccineTemplate("Hepatit A (2. Doz)", "24. Ay Sonu", 24, "Hepatit A 2. dozu.")
    )
}

data class MilestoneTemplate(
    val key: String,
    val category: MilestoneCategory,
    val title: String,
    val targetMonth: Int
)

object MilestoneCatalog {
    val templates = listOf(
        // 0-3 Ay
        MilestoneTemplate("m_0_2_smile", MilestoneCategory.SOCIAL, "Sosyal gülümseme ile karşılık verir", 2),
        MilestoneTemplate("m_0_2_head", MilestoneCategory.MOTOR, "Yüzüstü yatarken başını kısa süre kaldırır", 2),
        MilestoneTemplate("m_0_3_track", MilestoneCategory.COGNITIVE, "Hareket eden nesneleri gözleriyle takip eder", 3),
        MilestoneTemplate("m_0_3_coo", MilestoneCategory.LANGUAGE, "Agulama ve sesli heceler çıkarır", 3),
        MilestoneTemplate("m_0_3_soothe", MilestoneCategory.EMOTIONAL, "Tanıdık ses ve kucakta sakinleşir", 2),
        // 4-6 Ay
        MilestoneTemplate("m_4_roll", MilestoneCategory.MOTOR, "Sırtüstünden yanlara veya yüzüstüne döner", 5),
        MilestoneTemplate("m_5_reach", MilestoneCategory.COGNITIVE, "Oyuncağa uzanır ve iki eliyle kavrar", 5),
        MilestoneTemplate("m_6_sit", MilestoneCategory.MOTOR, "Destekli olarak dik oturur", 6),
        MilestoneTemplate("m_6_babble", MilestoneCategory.LANGUAGE, "Hece tekrarları (ba-ba, ma-ma) yapar", 6),
        MilestoneTemplate("m_6_mirror", MilestoneCategory.EMOTIONAL, "Aynadaki görüntüsüne gülümser ve tepki verir", 6),
        // 7-12 Ay
        MilestoneTemplate("m_8_sit_indep", MilestoneCategory.MOTOR, "Desteksiz dengeli biçimde oturur", 8),
        MilestoneTemplate("m_9_stranger", MilestoneCategory.EMOTIONAL, "Yabancılara karşı çekingenlik gösterebilir", 9),
        MilestoneTemplate("m_9_peekaboo", MilestoneCategory.SOCIAL, "Ce-ee oyununa aktif katılır ve güler", 9),
        MilestoneTemplate("m_10_pincer", MilestoneCategory.COGNITIVE, "Baş ve işaret parmağıyla küçük nesneleri tutar", 10),
        MilestoneTemplate("m_11_stand", MilestoneCategory.MOTOR, "Mobilyalara tutunarak ayağa kalkar", 11),
        MilestoneTemplate("m_12_word", MilestoneCategory.LANGUAGE, "Anlamlı ilk kelimesini söyler ve el sallar", 12),
        // 13-24 Ay
        MilestoneTemplate("m_14_walk", MilestoneCategory.MOTOR, "Bağımsız olarak ilk adımlarını atar", 14),
        MilestoneTemplate("m_15_point", MilestoneCategory.SOCIAL, "İstediği nesneyi parmağıyla işaret eder", 15),
        MilestoneTemplate("m_16_spoon", MilestoneCategory.MOTOR, "Kaşıkla kendi kendine yemeyi ve bardaktan içmeyi dener", 16),
        MilestoneTemplate("m_18_tower", MilestoneCategory.COGNITIVE, "İki veya üç küpü üst üste koyar", 18),
        MilestoneTemplate("m_18_empathy", MilestoneCategory.EMOTIONAL, "Sevgi göstermek için sarılır ve öper", 18),
        MilestoneTemplate("m_20_run", MilestoneCategory.MOTOR, "Dengeli şekilde hızlı yürür, koşar ve topa ayakla vurur", 20),
        MilestoneTemplate("m_22_twostep", MilestoneCategory.COGNITIVE, "İki adımlı basit yönergeleri anlar ve uygular", 22),
        MilestoneTemplate("m_24_parallel", MilestoneCategory.SOCIAL, "Diğer çocukların yanında oyun oynar ve taklit eder", 24),
        MilestoneTemplate("m_24_phrases", MilestoneCategory.LANGUAGE, "İki kelimeli basit cümleler kurar", 24)
    )
}

enum class ActivityCategory(val labelTr: String) {
    DAILY("Günlük Oyun"),
    SENSORY("Duyusal Oyun"),
    MOTOR("Motor Beceri"),
    LANGUAGE("Dil Gelişimi"),
    COGNITIVE("Zihinsel Gelişim"),
    BONDING("Ebeveyn-Bebek")
}

enum class ActivityVisualKey {
    TUMMY_CARDS,
    RED_POMPON,
    LULLABY_CHAT,
    MASSAGE_BICYCLE,
    WATER_BATH,
    SENSORY_FABRICS,
    PEEKABOO_MIRROR,
    PEEKABOO_PARENT,
    TREASURE_BASKET,
    CUSHION_CLIMB,
    BABY_ROLLING,
    BALL_PLAY,
    FIRST_STEPS,
    RATTLE_MUSIC,
    NEWBORN_RATTLE,
    KITCHEN_DRUM,
    ANIMAL_BOOK,
    CUP_STACKING,
    PLAY_GYM,
    FINGER_PAINT,
    SUN_SHADOW
}

enum class ActivityStepMotion {
    BABY_TUMMY_LIFT,
    CARD_FOCUS_TRACKING,
    RED_POMPON_TRACK,
    PARENT_BABY_FACE_CHAT,
    VOICE_LULLABY_CHAT,
    SOUND_LISTEN_WAVES,
    NEWBORN_PALM_RATTLE,
    SKIN_TO_SKIN_CUDDLE,
    GENTLE_MASSAGE_STROKES,
    BICYCLE_LEGS_EXERCISE,
    FABRIC_TOUCH_HAND_FOOT,
    GRASP_RATTLE_SHAKE,
    PLAY_GYM_REACH,
    MIRROR_PEEKABOO_CLOTHS,
    MIRROR_SIT_TOGETHER,
    PARENT_CLOTH_PEEKABOO,
    ROLLING_SIDE_TO_TUMMY,
    HAND_TO_HAND_PASS,
    TREASURE_BASKET_PLAY,
    SITTING_BALANCE_REACH,
    ROLL_BALL_BACK_FORTH,
    CUSHION_CRAWL_COURSE,
    CRUISING_ALONG_SOFA,
    FIRST_STEPS_WALK,
    CUP_NEST_AND_STACK,
    BOX_DROP_AND_FIND,
    BOOK_OPEN_AND_POINT,
    CLAP_AND_RHYTHM_DRUM,
    KITCHEN_SPOON_DRUM,
    WATER_SPLASH_BATH,
    BABY_GRASP_CLOTH,
    TOY_TARGET_BOUNCE,
    STRETCH_SHADOW_LIGHT,
    FINGER_PAINT_PLAY
}

data class ActivityStepGuide(
    val title: String,
    val instruction: String,
    val motion: ActivityStepMotion,
    val cueLabel: String
)

data class BabyActivityGuide(
    val id: String,
    val monthAge: Int,
    val title: String,
    val category: ActivityCategory,
    val durationMinutes: Int,
    val visualKey: ActivityVisualKey,
    val description: String,
    val materials: List<String>,
    val stepGuides: List<ActivityStepGuide>,
    val safetyWarning: String
) {
    val minMonth: Int get() = monthAge
    val maxMonth: Int get() = monthAge
    val steps: List<String> get() = stepGuides.map { it.instruction }
}

object ActivityCatalog {
    val monthsRange: IntRange = 0..24

    val all: List<BabyActivityGuide> by lazy {
        ActivitiesMonths0To3.all +
            ActivitiesMonths4To7.all +
            ActivitiesMonths8To12.all +
            ActivitiesMonths13To18.all +
            ActivitiesMonths19To24.all
    }

    fun forMonth(month: Int): List<BabyActivityGuide> {
        val target = month.coerceIn(0, 24)
        return all.filter { it.monthAge == target }
    }

    fun recommendedForMonth(month: Int): List<BabyActivityGuide> = forMonth(month)
}

object DailyTipsCatalog {
    fun tipForAgeMonths(months: Int, babyName: String): String = when {
        months < 2 -> "$babyName ile bugün sakin bir anda 5-10 dakika ten tene temas ve yumuşak sesli sohbet yapabilirsiniz. Göz teması güvenli bağlanmayı güçlendirir."
        months < 4 -> "$babyName uyanık ve keyifliyken kısa süreli karın üstü zamanı (tummy time) boyun ve omuz kaslarını destekler. Yanında göz hizasında eşlik edin."
        months < 6 -> "$babyName çıkardığı seslere gülümseyerek karşılık verdiğinizde sohbet sırası kavramını öğrenmeye başlar. Bugün birkaç kez tekrar oyunu oynayın."
        months < 9 -> "$babyName destekli otururken önüne büyük ve güvenli nesneler koyarak uzanma ve aktarma becerilerini destekleyebilirsiniz."
        months < 12 -> "$babyName ile ce-ee ve el sallama gibi taklit oyunları oynamak hem sosyal iletişimi hem de nesne sürekliliği algısını güçlendirir."
        months < 15 -> "$babyName günlük rutinlerde ('şapkanı alalım', 'bardağı koyalım') basit tek adımlı yönergelerle dil gelişimini hızla pekiştirecektir."
        months < 18 -> "$babyName kelimeleri eylemlerle birleştirmeye bayılır. Bugün kitapta gördüğünüz hayvanların seslerini ve hareketlerini birlikte taklit edin."
        months < 21 -> "$babyName ile büyük blokları renklerine göre ayırmak ve iki adımlı ev içi küçük görevler vermek özgüven ve dikkat süresini artırır."
        else -> "$babyName ile kalın sayfalı kitaplardaki nesneleri anlatmak ve seçim hakkı sunmak ('mavi top mu, sarı ördek mi?') iki-üç kelimeli cümle gelişimini güçlendirir."
    }
}
