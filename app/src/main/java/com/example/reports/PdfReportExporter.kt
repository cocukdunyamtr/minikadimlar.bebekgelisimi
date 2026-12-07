package com.example.reports

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.local.DiaperEntity
import com.example.data.local.FeedingEntity
import com.example.data.local.GrowthEntity
import com.example.data.local.HealthEntity
import com.example.data.local.SleepEntity
import com.example.domain.BabyProfile
import com.example.domain.DiaperType
import com.example.domain.FeedingType
import com.example.domain.HealthRecordType
import com.example.domain.HealthStatus
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfReportExporter {
    fun generateAndSharePdf(
        context: Context,
        baby: BabyProfile,
        periodLabel: String,
        feedings: List<FeedingEntity>,
        sleeps: List<SleepEntity>,
        diapers: List<DiaperEntity>,
        growths: List<GrowthEntity>,
        healths: List<HealthEntity>
    ): Result<Uri> {
        return try {
            val document = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas

            val titlePaint = Paint().apply {
                color = Color.parseColor("#1D5C52")
                textSize = 20f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val sectionPaint = Paint().apply {
                color = Color.parseColor("#2B5F8F")
                textSize = 14f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val bodyPaint = Paint().apply {
                color = Color.parseColor("#263238")
                textSize = 11.5f
            }
            val mutedPaint = Paint().apply {
                color = Color.parseColor("#607D8B")
                textSize = 10f
            }
            val linePaint = Paint().apply {
                color = Color.parseColor("#D8E3E0")
                strokeWidth = 1.5f
            }

            val trLocale = Locale.forLanguageTag("tr-TR")
            val dateFmt = SimpleDateFormat("dd MMM yyyy HH:mm", trLocale)

            var y = 48f
            canvas.drawText("Minik Adımlar - Bebek Gelişim ve Bakım Raporu", 40f, y, titlePaint)
            y += 20f
            canvas.drawText("Dönem: $periodLabel  |  Oluşturma: ${dateFmt.format(Date())}", 40f, y, mutedPaint)
            y += 14f
            canvas.drawLine(40f, y, 555f, y, linePaint)
            y += 22f

            // Baby Summary
            canvas.drawText("Bebek Bilgileri", 40f, y, sectionPaint)
            y += 18f
            canvas.drawText("Bebek Adı: ${baby.fullName}   |   Yaş: ${baby.ageSummaryTr()}", 40f, y, bodyPaint)
            y += 16f
            baby.correctedAgeSummaryTr()?.let { corrected ->
                canvas.drawText("Prematüre (${baby.gestationalWeeks} hafta): $corrected", 40f, y, bodyPaint)
                y += 16f
            }
            canvas.drawText(
                "Doğum: ${baby.birthWeightGrams} g, ${baby.birthHeightCm} cm, Baş Çevresi: ${baby.birthHeadCm} cm",
                40f,
                y,
                bodyPaint
            )
            y += 24f

            // Care Stats
            canvas.drawText("Bakım Özeti ($periodLabel)", 40f, y, sectionPaint)
            y += 18f
            val totalBreastMin = feedings.filter { it.feedingType == FeedingType.BREAST.name }
                .sumOf { it.leftMinutes + it.rightMinutes }
            val totalBottleMl = feedings.filter { it.feedingType == FeedingType.BOTTLE.name }
                .sumOf { it.amountMl }
            val solidCount = feedings.count { it.feedingType == FeedingType.SOLID.name }
            canvas.drawText(
                "Beslenme: ${feedings.size} kayıt (Anne sütü: $totalBreastMin dk, Biberon: $totalBottleMl ml, Ek gıda: $solidCount öğün)",
                40f,
                y,
                bodyPaint
            )
            y += 16f
            val totalSleepMin = sleeps.sumOf { it.durationMinutes }
            val sleepHours = totalSleepMin / 60
            val sleepRem = totalSleepMin % 60
            canvas.drawText(
                "Uyku: ${sleeps.size} kayıt (Toplam ${sleepHours} sa ${sleepRem} dk)",
                40f,
                y,
                bodyPaint
            )
            y += 16f
            val wetCount = diapers.count { it.diaperType == DiaperType.WET.name || it.diaperType == DiaperType.BOTH.name }
            val dirtyCount = diapers.count { it.diaperType == DiaperType.DIRTY.name || it.diaperType == DiaperType.BOTH.name }
            canvas.drawText(
                "Bez Değişimi: ${diapers.size} kayıt (Islak: $wetCount, Kirli: $dirtyCount)",
                40f,
                y,
                bodyPaint
            )
            y += 24f

            // Growth
            canvas.drawText("Büyüme Ölçümleri (Son Kayıtlar)", 40f, y, sectionPaint)
            y += 18f
            if (growths.isEmpty()) {
                canvas.drawText("Bu dönem için büyüme ölçümü girilmemiş.", 40f, y, mutedPaint)
                y += 16f
            } else {
                growths.takeLast(5).reversed().forEach { g ->
                    if (y < 760f) {
                        canvas.drawText(
                            "• ${dateFmt.format(Date(g.timestampMillis))}: ${g.weightKg} kg | ${g.heightCm} cm | Baş: ${g.headCm} cm",
                            48f,
                            y,
                            bodyPaint
                        )
                        y += 16f
                    }
                }
            }
            y += 12f

            // Vaccines
            val vaccineRecords = healths.filter { it.recordType == HealthRecordType.VACCINE.name }
            canvas.drawText("Aşı Takibi Durumu", 40f, y, sectionPaint)
            y += 18f
            val completedVaccines = vaccineRecords.count { it.status == HealthStatus.COMPLETED.name }
            val plannedVaccines = vaccineRecords.count { it.status == HealthStatus.PLANNED.name }
            canvas.drawText("Tamamlanan aşı: $completedVaccines  |  Planlanan: $plannedVaccines", 40f, y, bodyPaint)
            y += 18f
            vaccineRecords.take(8).forEach { h ->
                if (y < 785f) {
                    val statusLabel = HealthStatus.fromRaw(h.status).labelTr
                    canvas.drawText("• ${h.title} (${h.subtitle}) — $statusLabel", 48f, y, bodyPaint)
                    y += 15f
                }
            }

            y = 815f
            canvas.drawText(
                "Not: Bu rapor ebeveyn takip verilerinden oluşturulmuştur; tıbbi teşhis yerine geçmez.",
                40f,
                y,
                mutedPaint
            )

            document.finishPage(page)

            val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
            val safeName = baby.firstName.lowercase(trLocale).replace(Regex("[^a-z0-9]"), "_")
            val file = File(reportsDir, "minik_adimlar_rapor_${safeName}_${System.currentTimeMillis()}.pdf")
            FileOutputStream(file).use { out ->
                document.writeTo(out)
            }
            document.close()

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "${baby.fullName} - Minik Adımlar Raporu ($periodLabel)")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Raporu Paylaş").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            Result.success(uri)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
