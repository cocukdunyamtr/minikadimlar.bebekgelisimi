package com.example.domain

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import java.util.concurrent.TimeUnit

enum class RelationRole(val labelTr: String) {
    ANNE("Anne"),
    BABA("Baba"),
    BAKICI("Bakıcı / Aile Büyüğü"),
    DIGER("Diğer");

    companion object {
        fun fromRaw(raw: String?): RelationRole =
            entries.firstOrNull { it.name == raw } ?: ANNE
    }
}

enum class BabyGender(val labelTr: String) {
    KIZ("Kız"),
    ERKEK("Erkek"),
    BELIRTILMEDI("Belirtilmedi");

    companion object {
        fun fromRaw(raw: String?): BabyGender =
            entries.firstOrNull { it.name == raw } ?: BELIRTILMEDI
    }
}

enum class FeedingType(val labelTr: String) {
    BREAST("Anne Sütü"),
    BOTTLE("Biberon"),
    SOLID("Ek Gıda");

    companion object {
        fun fromRaw(raw: String?): FeedingType =
            entries.firstOrNull { it.name == raw } ?: BREAST
    }
}

enum class BreastSide(val labelTr: String) {
    LEFT("Sol"),
    RIGHT("Sağ"),
    BOTH("Her İkisi"),
    NONE("Yok");

    companion object {
        fun fromRaw(raw: String?): BreastSide =
            entries.firstOrNull { it.name == raw } ?: NONE
    }
}

enum class SleepType(val labelTr: String) {
    DAY_NAP("Gündüz Uykusu"),
    NIGHT("Gece Uykusu");

    companion object {
        fun fromRaw(raw: String?): SleepType =
            entries.firstOrNull { it.name == raw } ?: DAY_NAP
    }
}

enum class SleepQuality(val labelTr: String) {
    PEACEFUL("Huzurlu"),
    RESTLESS("Huzursuz"),
    FREQUENT_WAKE("Sık Uyanmalı");

    companion object {
        fun fromRaw(raw: String?): SleepQuality =
            entries.firstOrNull { it.name == raw } ?: PEACEFUL
    }
}

enum class DiaperType(val labelTr: String) {
    WET("Islak"),
    DIRTY("Kirli"),
    BOTH("Islak ve Kirli"),
    DRY("Kuru Kontrol");

    companion object {
        fun fromRaw(raw: String?): DiaperType =
            entries.firstOrNull { it.name == raw } ?: WET
    }
}

enum class MilestoneCategory(val labelTr: String) {
    MOTOR("Motor Gelişim"),
    COGNITIVE("Bilişsel Gelişim"),
    LANGUAGE("Dil Gelişimi"),
    SOCIAL("Sosyal Gelişim"),
    EMOTIONAL("Duygusal Gelişim");

    companion object {
        fun fromRaw(raw: String?): MilestoneCategory =
            entries.firstOrNull { it.name == raw } ?: MOTOR
    }
}

enum class HealthRecordType(val labelTr: String) {
    VACCINE("Aşı");

    companion object {
        fun fromRaw(raw: String?): HealthRecordType =
            entries.firstOrNull { it.name == raw } ?: VACCINE
    }
}

enum class HealthStatus(val labelTr: String) {
    PLANNED("Planlandı"),
    COMPLETED("Tamamlandı"),
    CANCELLED("İptal");

    companion object {
        fun fromRaw(raw: String?): HealthStatus =
            entries.firstOrNull { it.name == raw } ?: PLANNED
    }
}

enum class MemoryTag(val labelTr: String) {
    FIRST_SMILE("İlk Gülüş"),
    FIRST_WORD("İlk Kelime"),
    FIRST_STEP("İlk Adım"),
    FIRST_TOOTH("İlk Diş"),
    SPECIAL_DAY("Özel Gün"),
    ALBUM("Fotoğraf / Anı");

    companion object {
        fun fromRaw(raw: String?): MemoryTag =
            entries.firstOrNull { it.name == raw } ?: ALBUM
    }
}

enum class MemoryMediaType(val labelTr: String) {
    PHOTO("Fotoğraf"),
    VIDEO("Video"),
    NOTE("Anı Notu");

    companion object {
        fun fromRaw(raw: String?): MemoryMediaType =
            entries.firstOrNull { it.name == raw } ?: NOTE
    }
}

enum class ReminderCategory(val labelTr: String) {
    FEEDING("Beslenme"),
    SLEEP("Uyku"),
    VACCINE("Aşı"),
    DAILY_TIP("Günlük Gelişim Önerisi"),
    SPECIAL_DAY("Özel Gün");

    companion object {
        fun fromRaw(raw: String?): ReminderCategory =
            entries.firstOrNull { it.name == raw } ?: FEEDING
    }
}

enum class PremiumPlan(
    val labelTr: String,
    val priceLabelTr: String,
    val periodLabelTr: String,
    val badgeTr: String?,
    val descriptionTr: String
) {
    MONTHLY(
        labelTr = "Aylık Premium",
        priceLabelTr = "₺149,90",
        periodLabelTr = "/ ay",
        badgeTr = null,
        descriptionTr = "Uzm. Fizyoterapiste soru sorma ve tüm gelişim rehberlerine kesintisiz erişim"
    ),
    YEARLY(
        labelTr = "Yıllık Premium",
        priceLabelTr = "₺999,90",
        periodLabelTr = "/ yıl",
        badgeTr = "%44 Avantajlı",
        descriptionTr = "12 ay boyunca Uzm. Fizyoterapiste soru sorma ve öncelikli değerlendirme desteği"
    );

    companion object {
        fun fromRaw(raw: String?): PremiumPlan =
            entries.firstOrNull { it.name == raw } ?: MONTHLY
    }
}

enum class PhysioTopic(val labelTr: String) {
    CRAWLING("Emekleme"),
    WALKING("Yürüme"),
    POSTURE_BALANCE("Duruş & Denge"),
    MUSCLE_TONE("Kas & Motor Gelişim"),
    PREMATURE_MOVEMENT("Prematüre Hareket"),
    GENERAL("Genel Gelişim");

    companion object {
        fun fromRaw(raw: String?): PhysioTopic =
            entries.firstOrNull { it.name == raw } ?: GENERAL
    }
}

enum class PhysioQuestionStatus(val labelTr: String) {
    PENDING("Uzm. Fizyoterapist İncelemesinde"),
    ANSWERED("Yanıtlandı");

    companion object {
        fun fromRaw(raw: String?): PhysioQuestionStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

object AdminConfig {
    const val PHYSIO_ADMIN_EMAIL = "tvmutfakankara@gmail.com"
    const val PHYSIO_ADMIN_DISPLAY_NAME = "Uzm. Fizyoterapist Anne"
    private val ADMIN_EMAILS = setOf(
        "tvmutfakankara@gmail.com",
        "uzm.fizyoterapistanne@gmail.com"
    )

    fun isPhysioAdmin(email: String?): Boolean {
        val normalized = email?.trim()?.lowercase() ?: return false
        return normalized in ADMIN_EMAILS
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val relationRole: String = RelationRole.ANNE.name,
    val photoUrl: String? = null,
    val premiumActive: Boolean = false,
    @get:PropertyName("isPremium")
    @field:PropertyName("isPremium")
    val isPremium: Boolean = false,
    val premiumPlan: String? = null,
    val premiumActivatedAtMillis: Long = 0L,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    val hasActivePremium: Boolean
        get() = premiumActive || isPremium
}

@Keep
@IgnoreExtraProperties
data class BabyProfile(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val memberUids: List<String> = emptyList(),
    val inviteCode: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val gender: String = BabyGender.BELIRTILMEDI.name,
    val birthDateMillis: Long = System.currentTimeMillis(),
    val birthTimeText: String = "09:00",
    val birthWeightGrams: Long = 3200L,
    val birthHeightCm: Double = 50.0,
    val birthHeadCm: Double = 34.5,
    val premature: Boolean = false,
    val gestationalWeeks: Long = 39L,
    val bloodType: String? = null,
    val photoUri: String? = null,
    val notes: String? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    val fullName: String
        get() = listOf(firstName, lastName).filter { it.isNotBlank() }.joinToString(" ").ifBlank { "Bebek" }

    fun chronologicalDays(nowMillis: Long = System.currentTimeMillis()): Long {
        val diff = (nowMillis - birthDateMillis).coerceAtLeast(0L)
        return TimeUnit.MILLISECONDS.toDays(diff)
    }

    fun chronologicalMonthsExact(nowMillis: Long = System.currentTimeMillis()): Double =
        chronologicalDays(nowMillis) / 30.4375

    fun correctedMonthsExact(nowMillis: Long = System.currentTimeMillis()): Double {
        val chrono = chronologicalMonthsExact(nowMillis)
        if (!premature || gestationalWeeks >= 37L || chrono >= 24.0) return chrono
        val missingWeeks = (40L - gestationalWeeks).coerceAtLeast(0L)
        val correctionMonths = (missingWeeks * 7.0) / 30.4375
        return (chrono - correctionMonths).coerceAtLeast(0.0)
    }

    fun ageSummaryTr(nowMillis: Long = System.currentTimeMillis()): String {
        val days = chronologicalDays(nowMillis)
        val months = (days / 30L).toInt()
        val remDays = (days % 30L).toInt()
        return when {
            days < 30L -> "$days günlük"
            months < 12 -> if (remDays > 0) "$months ay $remDays günlük" else "$months aylık"
            else -> {
                val years = months / 12
                val remMonths = months % 12
                if (remMonths > 0) "$years yaş $remMonths aylık" else "$years yaşında"
            }
        }
    }

    fun correctedAgeSummaryTr(nowMillis: Long = System.currentTimeMillis()): String? {
        if (!premature || gestationalWeeks >= 37L) return null
        val chronoMonths = chronologicalMonthsExact(nowMillis)
        if (chronoMonths >= 24.0) return null
        val correctedDays = (correctedMonthsExact(nowMillis) * 30.4375).toLong().coerceAtLeast(0L)
        val months = (correctedDays / 30L).toInt()
        val remDays = (correctedDays % 30L).toInt()
        return when {
            correctedDays < 30L -> "$correctedDays günlük (Düzeltilmiş)"
            else -> if (remDays > 0) "$months ay $remDays günlük (Düzeltilmiş)" else "$months aylık (Düzeltilmiş)"
        }
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
