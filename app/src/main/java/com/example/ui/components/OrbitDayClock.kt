package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.local.DiaperEntity
import com.example.data.local.FeedingEntity
import com.example.data.local.SleepEntity
import com.example.domain.BabyGender
import com.example.domain.DiaperType
import com.example.domain.FeedingType
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.concurrent.TimeUnit
import kotlin.math.cos
import kotlin.math.sin

enum class OrbitMarkerKind {
    FEED,
    DIAPER
}

data class OrbitSleepSegment(
    val startAngleDeg: Float,
    val sweepAngleDeg: Float,
    val durationMinutes: Long,
    val active: Boolean
)

data class OrbitEventMarker(
    val angleDeg: Float,
    val kind: OrbitMarkerKind,
    val timestampMillis: Long,
    val labelTr: String
)

data class OrbitCenterStatus(
    val eyebrowLabel: String,
    val primaryValue: String,
    val secondaryCaption: String,
    val isActiveSleep: Boolean
)

object OrbitClockMath {
    private const val MINUTES_PER_DAY = 1440f

    fun isWhisperHoursNow(hourOfDay: Int): Boolean {
        val h = ((hourOfDay % 24) + 24) % 24
        return h >= 22 || h < 6
    }

    fun dayBounds(dayOffset: Int, nowMillis: Long): Pair<Long, Long> {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, dayOffset)
        }
        val start = cal.timeInMillis
        val end = start + TimeUnit.DAYS.toMillis(1)
        return start to end
    }

    fun minuteOfDay(timestampMillis: Long, dayStartMillis: Long): Float {
        val diffMinutes = (timestampMillis - dayStartMillis) / 60_000f
        return diffMinutes.coerceIn(0f, MINUTES_PER_DAY)
    }

    /** 00:00 sits at 12 o'clock (-90°), progressing clockwise through 06:00 (0°), 12:00 (90°), 18:00 (180°). */
    fun angleForMinute(minuteOfDay: Float): Float {
        return -90f + (minuteOfDay.coerceIn(0f, MINUTES_PER_DAY) / MINUTES_PER_DAY) * 360f
    }

    fun computeSleepSegments(
        sleeps: List<SleepEntity>,
        dayStartMillis: Long,
        dayEndMillis: Long,
        nowMillis: Long,
        isToday: Boolean
    ): List<OrbitSleepSegment> {
        return sleeps.mapNotNull { sleep ->
            val rawStart = sleep.startMillis
            val rawEnd = when {
                sleep.active && isToday -> maxOf(rawStart + 60_000L, nowMillis)
                sleep.active -> maxOf(rawStart + 60_000L, minOf(nowMillis, dayEndMillis))
                sleep.endMillis > rawStart -> sleep.endMillis
                else -> rawStart + maxOf(1L, sleep.durationMinutes) * 60_000L
            }
            if (rawEnd <= dayStartMillis || rawStart >= dayEndMillis) {
                return@mapNotNull null
            }
            val clippedStart = maxOf(rawStart, dayStartMillis)
            val clippedEnd = minOf(rawEnd, dayEndMillis)
            if (clippedEnd <= clippedStart) return@mapNotNull null

            val startMin = minuteOfDay(clippedStart, dayStartMillis)
            val endMin = minuteOfDay(clippedEnd, dayStartMillis)
            val startAngle = angleForMinute(startMin)
            val sweepAngle = (((endMin - startMin) / MINUTES_PER_DAY) * 360f).coerceAtLeast(3.5f)
            val durationMin = ((clippedEnd - clippedStart) / 60_000L).coerceAtLeast(1L)

            OrbitSleepSegment(
                startAngleDeg = startAngle,
                sweepAngleDeg = sweepAngle,
                durationMinutes = durationMin,
                active = sleep.active
            )
        }
    }

    fun computeMarkerEvents(
        feedings: List<FeedingEntity>,
        diapers: List<DiaperEntity>,
        dayStartMillis: Long,
        dayEndMillis: Long
    ): List<OrbitEventMarker> {
        val feedMarkers = feedings.filter { it.timestampMillis in dayStartMillis until dayEndMillis }
            .map { f ->
                val min = minuteOfDay(f.timestampMillis, dayStartMillis)
                OrbitEventMarker(
                    angleDeg = angleForMinute(min),
                    kind = OrbitMarkerKind.FEED,
                    timestampMillis = f.timestampMillis,
                    labelTr = FeedingType.fromRaw(f.feedingType).labelTr
                )
            }
        val diaperMarkers = diapers.filter { it.timestampMillis in dayStartMillis until dayEndMillis }
            .map { d ->
                val min = minuteOfDay(d.timestampMillis, dayStartMillis)
                OrbitEventMarker(
                    angleDeg = angleForMinute(min),
                    kind = OrbitMarkerKind.DIAPER,
                    timestampMillis = d.timestampMillis,
                    labelTr = DiaperType.fromRaw(d.diaperType).labelTr
                )
            }
        return (feedMarkers + diaperMarkers).sortedBy { it.timestampMillis }
    }

    fun formatDurationCompactTr(totalMinutes: Long): String {
        val safe = totalMinutes.coerceAtLeast(0L)
        val hours = safe / 60L
        val mins = safe % 60L
        return if (hours > 0L) "${hours}s ${mins}d" else "${mins} dk"
    }

    fun formatElapsedAgoTr(elapsedMillis: Long): String {
        val mins = (elapsedMillis.coerceAtLeast(0L)) / 60_000L
        return when {
            mins < 1L -> "az önce"
            mins < 60L -> "$mins dk önce"
            else -> {
                val hrs = mins / 60L
                val rem = mins % 60L
                if (rem == 0L) "${hrs} sa önce" else "${hrs}s ${rem}d önce"
            }
        }
    }

    fun computeCenterStatus(
        sleeps: List<SleepEntity>,
        feedings: List<FeedingEntity>,
        diapers: List<DiaperEntity>,
        dayOffset: Int,
        daySleepMinutes: Long,
        nowMillis: Long
    ): OrbitCenterStatus {
        val activeSleep = sleeps.firstOrNull { it.active }
        val lastFeed = feedings.maxByOrNull { it.timestampMillis }
        val lastDiaper = diapers.maxByOrNull { it.timestampMillis }

        if (dayOffset != 0) {
            return OrbitCenterStatus(
                eyebrowLabel = "GÜNLÜK UYKU",
                primaryValue = formatDurationCompactTr(daySleepMinutes),
                secondaryCaption = if (daySleepMinutes > 0L) "24 saatlik toplam uyku" else "Bu günde uyku kaydı yok",
                isActiveSleep = false
            )
        }

        if (activeSleep != null) {
            val sleepMins = ((nowMillis - activeSleep.startMillis).coerceAtLeast(0L)) / 60_000L
            return OrbitCenterStatus(
                eyebrowLabel = "UYKUDA",
                primaryValue = formatDurationCompactTr(sleepMins),
                secondaryCaption = "Başlangıç: ${TrDateFormat.time(activeSleep.startMillis)}",
                isActiveSleep = true
            )
        }

        val lastCompletedSleep = sleeps
            .filter { !it.active && it.endMillis <= nowMillis }
            .maxByOrNull { it.endMillis }

        if (lastCompletedSleep != null) {
            val wakeMillis = (nowMillis - lastCompletedSleep.endMillis).coerceAtLeast(0L)
            if (wakeMillis <= TimeUnit.HOURS.toMillis(18)) {
                val secondary = when {
                    lastFeed != null -> "Son öğün ${formatElapsedAgoTr(nowMillis - lastFeed.timestampMillis)}"
                    lastDiaper != null -> "Son bez ${formatElapsedAgoTr(nowMillis - lastDiaper.timestampMillis)}"
                    else -> "Son uyanış: ${TrDateFormat.time(lastCompletedSleep.endMillis)}"
                }
                return OrbitCenterStatus(
                    eyebrowLabel = "UYANIKLIK",
                    primaryValue = formatDurationCompactTr(wakeMillis / 60_000L),
                    secondaryCaption = secondary,
                    isActiveSleep = false
                )
            }
        }

        val fallbackCaption = when {
            lastFeed != null -> "Son öğün ${formatElapsedAgoTr(nowMillis - lastFeed.timestampMillis)}"
            lastDiaper != null -> "Son bez ${formatElapsedAgoTr(nowMillis - lastDiaper.timestampMillis)}"
            else -> "İlk bakım kaydını ekleyin"
        }
        return OrbitCenterStatus(
            eyebrowLabel = "GÜNLÜK RİTİM",
            primaryValue = if (daySleepMinutes > 0L) formatDurationCompactTr(daySleepMinutes) else "Hazır",
            secondaryCaption = fallbackCaption,
            isActiveSleep = false
        )
    }
}

enum class OrbitBabyAccessory {
    BOY_QUIFF_AND_STAR,
    GIRL_BOW_AND_HEART,
    NEUTRAL_CURL_AND_SPARKLE
}

data class OrbitBabyWallpaperStyle(
    val romperColor: Color,
    val accentColor: Color,
    val skinColor: Color,
    val hairColor: Color,
    val lineColor: Color,
    val cheekColor: Color,
    val auraColor: Color,
    val masterAlpha: Float,
    val accessory: OrbitBabyAccessory
)

object OrbitBabyWallpaperThemes {
    fun resolve(gender: BabyGender, isDarkTheme: Boolean): OrbitBabyWallpaperStyle {
        val alpha = if (isDarkTheme) 0.78f else 0.50f
        val skin = if (isDarkTheme) Color(0xFFF3D4BE) else Color(0xFFF0D4C2)
        val hair = if (isDarkTheme) Color(0xFF9C765C) else Color(0xFF816B5D)
        val line = if (isDarkTheme) Color(0xFF2B1F19) else Color(0xFF54433B)
        return when (gender) {
            BabyGender.ERKEK -> OrbitBabyWallpaperStyle(
                romperColor = if (isDarkTheme) Color(0xFF7CAEE6) else Color(0xFF839EC2),
                accentColor = if (isDarkTheme) Color(0xFFA9CEFA) else Color(0xFF6B84A8),
                skinColor = skin,
                hairColor = hair,
                lineColor = line,
                cheekColor = if (isDarkTheme) Color(0xFFF29D90) else Color(0xFFE7ACA6),
                auraColor = if (isDarkTheme) Color(0xFF7CAEE6) else Color(0xFF839EC2),
                masterAlpha = alpha,
                accessory = OrbitBabyAccessory.BOY_QUIFF_AND_STAR
            )
            BabyGender.KIZ -> OrbitBabyWallpaperStyle(
                romperColor = if (isDarkTheme) Color(0xFFEA9BA3) else Color(0xFFD59A9E),
                accentColor = if (isDarkTheme) Color(0xFFFFC1C7) else Color(0xFFC48289),
                skinColor = skin,
                hairColor = hair,
                lineColor = line,
                cheekColor = if (isDarkTheme) Color(0xFFF59CA7) else Color(0xFFE8A4AC),
                auraColor = if (isDarkTheme) Color(0xFFEA9BA3) else Color(0xFFD59A9E),
                masterAlpha = alpha,
                accessory = OrbitBabyAccessory.GIRL_BOW_AND_HEART
            )
            BabyGender.BELIRTILMEDI -> OrbitBabyWallpaperStyle(
                romperColor = if (isDarkTheme) Color(0xFF7EC5B6) else Color(0xFF79A398),
                accentColor = if (isDarkTheme) Color(0xFFA7DFD3) else Color(0xFF5E8F84),
                skinColor = skin,
                hairColor = hair,
                lineColor = line,
                cheekColor = if (isDarkTheme) Color(0xFFF29D90) else Color(0xFFE7ACA6),
                auraColor = if (isDarkTheme) Color(0xFF7EC5B6) else Color(0xFF79A398),
                masterAlpha = alpha,
                accessory = OrbitBabyAccessory.NEUTRAL_CURL_AND_SPARKLE
            )
        }
    }
}

@Composable
fun OrbitDayClockCard(
    babyName: String,
    babyGender: BabyGender = BabyGender.BELIRTILMEDI,
    feedings: List<FeedingEntity>,
    sleeps: List<SleepEntity>,
    diapers: List<DiaperEntity>,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier
) {
    var dayOffset by remember { mutableIntStateOf(0) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var resumeTrigger by remember { mutableIntStateOf(0) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                resumeTrigger++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(sleeps) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(30_000L)
        }
    }

    val (dayStart, dayEnd) = remember(dayOffset, nowMillis) {
        OrbitClockMath.dayBounds(dayOffset, nowMillis)
    }
    val sleepSegments = remember(sleeps, dayStart, dayEnd, nowMillis, dayOffset) {
        OrbitClockMath.computeSleepSegments(
            sleeps = sleeps,
            dayStartMillis = dayStart,
            dayEndMillis = dayEnd,
            nowMillis = nowMillis,
            isToday = dayOffset == 0
        )
    }
    val markers = remember(feedings, diapers, dayStart, dayEnd) {
        OrbitClockMath.computeMarkerEvents(feedings, diapers, dayStart, dayEnd)
    }

    val dayFeedsCount = remember(markers) { markers.count { it.kind == OrbitMarkerKind.FEED } }
    val dayDiapersCount = remember(markers) { markers.count { it.kind == OrbitMarkerKind.DIAPER } }
    val daySleepMinutes = remember(sleepSegments) { sleepSegments.sumOf { it.durationMinutes } }

    val centerStatus = remember(sleeps, feedings, diapers, dayOffset, daySleepMinutes, nowMillis) {
        OrbitClockMath.computeCenterStatus(
            sleeps = sleeps,
            feedings = feedings,
            diapers = diapers,
            dayOffset = dayOffset,
            daySleepMinutes = daySleepMinutes,
            nowMillis = nowMillis
        )
    }

    val dayTitle = when (dayOffset) {
        0 -> "Bugün"
        -1 -> "Dün"
        else -> TrDateFormat.date(dayStart)
    }

    val sleepArcColor = if (isDarkTheme) OrbitSleepNight else OrbitSleepDay
    val feedDotColor = if (isDarkTheme) OrbitFeedNight else OrbitFeedDay
    val diaperDotColor = if (isDarkTheme) OrbitDiaperNight else OrbitDiaperDay
    val nowCursorColor = if (isDarkTheme) OrbitNowNight else OrbitNowDay
    val trackColor = MaterialTheme.colorScheme.outline.copy(alpha = if (isDarkTheme) 0.45f else 0.55f)
    val surfaceColor = MaterialTheme.colorScheme.surface
    val tickColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = surfaceColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        tonalElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("orbit_day_clock_card")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Soft Gender-Matched Animated Baby Background Wall (behind ring & text)
            OrbitBackgroundBabyWallpaper(
                gender = babyGender,
                isDarkTheme = isDarkTheme,
                surfaceColor = surfaceColor,
                celebrationSeed = resumeTrigger,
                modifier = Modifier.matchParentSize()
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
            // Card top bar: Day Switcher + Whisper / Summary Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = { if (dayOffset > -6) dayOffset-- },
                        enabled = dayOffset > -6,
                        modifier = Modifier
                            .size(40.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("orbit_prev_day_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = "Önceki gün",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = dayTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$babyName • 24s Yörünge",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = { if (dayOffset < 0) dayOffset++ },
                        enabled = dayOffset < 0,
                        modifier = Modifier
                            .size(40.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("orbit_next_day_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Sonraki gün",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                if (isDarkTheme) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NightsStay,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "Fısıltı",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f)
                    ) {
                        Text(
                            text = "${dayFeedsCount} öğün • ${dayDiapersCount} bez",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Compact 24-Hour Radial Orbit Ring
            Box(
                modifier = Modifier
                    .size(188.dp)
                    .padding(2.dp),
                contentAlignment = Alignment.Center
            ) {
                // Cardinal Hour Labels
                Text(
                    text = "00",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
                Text(
                    text = "06",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.CenterEnd)
                )
                Text(
                    text = "12",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
                Text(
                    text = "18",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.CenterStart)
                )

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp)
                ) {
                    val strokeWidthPx = 13.dp.toPx()
                    val diameter = size.minDimension - strokeWidthPx
                    val radius = diameter / 2f
                    val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                    val arcSize = Size(diameter, diameter)
                    val center = Offset(size.width / 2f, size.height / 2f)

                    // Base 24h orbital track
                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidthPx)
                    )

                    // Subtle 24 hour tick marks along inner rim
                    for (hour in 0 until 24) {
                        val angleRad = Math.toRadians((-90.0 + hour * 15.0))
                        val isMajor = hour % 6 == 0
                        val innerR = radius - strokeWidthPx / 2f - if (isMajor) 6.dp.toPx() else 3.dp.toPx()
                        val outerR = radius - strokeWidthPx / 2f - 1.dp.toPx()
                        val start = Offset(
                            center.x + (innerR * cos(angleRad)).toFloat(),
                            center.y + (innerR * sin(angleRad)).toFloat()
                        )
                        val end = Offset(
                            center.x + (outerR * cos(angleRad)).toFloat(),
                            center.y + (outerR * sin(angleRad)).toFloat()
                        )
                        drawLine(
                            color = if (isMajor) tickColor.copy(alpha = 0.7f) else tickColor,
                            start = start,
                            end = end,
                            strokeWidth = if (isMajor) 1.4.dp.toPx() else 0.9.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }

                    // Sleep arc segments
                    sleepSegments.forEach { seg ->
                        if (seg.active) {
                            drawArc(
                                color = sleepArcColor.copy(alpha = 0.25f),
                                startAngle = seg.startAngleDeg,
                                sweepAngle = seg.sweepAngleDeg,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidthPx + 4.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        drawArc(
                            color = sleepArcColor,
                            startAngle = seg.startAngleDeg,
                            sweepAngle = seg.sweepAngleDeg,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
                        )
                    }

                    // Feeding & Diaper markers positioned at exact clock angle
                    markers.forEach { marker ->
                        val angleRad = Math.toRadians(marker.angleDeg.toDouble())
                        val markerRadius = if (marker.kind == OrbitMarkerKind.FEED) {
                            radius
                        } else {
                            radius + strokeWidthPx * 0.26f
                        }
                        val pt = Offset(
                            center.x + (markerRadius * cos(angleRad)).toFloat(),
                            center.y + (markerRadius * sin(angleRad)).toFloat()
                        )
                        val dotColor = if (marker.kind == OrbitMarkerKind.FEED) feedDotColor else diaperDotColor
                        drawCircle(color = surfaceColor, radius = 5.5.dp.toPx(), center = pt)
                        drawCircle(color = dotColor, radius = 3.8.dp.toPx(), center = pt)
                    }

                    // Current time cursor dot on today
                    if (dayOffset == 0) {
                        val currentMin = OrbitClockMath.minuteOfDay(nowMillis, dayStart)
                        val nowAngleRad = Math.toRadians(OrbitClockMath.angleForMinute(currentMin).toDouble())
                        val nowPt = Offset(
                            center.x + (radius * cos(nowAngleRad)).toFloat(),
                            center.y + (radius * sin(nowAngleRad)).toFloat()
                        )
                        drawCircle(color = nowCursorColor.copy(alpha = 0.18f), radius = 8.dp.toPx(), center = nowPt)
                        drawCircle(color = surfaceColor, radius = 4.5.dp.toPx(), center = nowPt)
                        drawCircle(color = nowCursorColor, radius = 2.8.dp.toPx(), center = nowPt)
                    }
                }

                // Center status readout
                Column(
                    modifier = Modifier.widthIn(max = 104.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    if (centerStatus.isActiveSleep) {
                        Icon(
                            imageVector = Icons.Rounded.Bedtime,
                            contentDescription = "Uyuyor",
                            tint = sleepArcColor,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = centerStatus.eyebrowLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (centerStatus.isActiveSleep) sleepArcColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Text(
                        text = centerStatus.primaryValue,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = centerStatus.secondaryCaption,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Compact Color Legend & Daily Breakdown Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OrbitLegendItem(
                    color = sleepArcColor,
                    label = "Uyku (${OrbitClockMath.formatDurationCompactTr(daySleepMinutes)})"
                )
                OrbitLegendItem(
                    color = feedDotColor,
                    label = "Öğün ($dayFeedsCount)"
                )
                OrbitLegendItem(
                    color = diaperDotColor,
                    label = "Bez ($dayDiapersCount)"
                )
            }
        }
        }
    }
}

@Composable
private fun OrbitBackgroundBabyWallpaper(
    gender: BabyGender,
    isDarkTheme: Boolean,
    surfaceColor: Color,
    celebrationSeed: Int,
    modifier: Modifier = Modifier
) {
    val style = remember(gender, isDarkTheme) {
        OrbitBabyWallpaperThemes.resolve(gender, isDarkTheme)
    }

    val bounceAnim = remember { Animatable(0f) }
    val joyBurstAnim = remember { Animatable(1f) }
    LaunchedEffect(gender, celebrationSeed) {
        bounceAnim.snapTo(0f)
        joyBurstAnim.snapTo(1f)
        launch {
            // Cheerful spring bounce every time app opens or returns to Home
            bounceAnim.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
            bounceAnim.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing)
            )
        }
        launch {
            joyBurstAnim.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 2400, easing = FastOutSlowInEasing)
            )
        }
    }

    val infinite = rememberInfiniteTransition(label = "orbit_happy_baby_loop")
    val floatPhase by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "baby_float_phase"
    )
    val waveAngle by infinite.animateFloat(
        initialValue = -14f,
        targetValue = 18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "baby_hand_wave"
    )
    val sparklePulse by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "baby_sparkle_pulse"
    )

    val masterAlpha = style.masterAlpha

    Canvas(
        modifier = modifier.testTag("orbit_baby_wallpaper_${gender.name.lowercase()}")
    ) {
        val w = size.width
        val h = size.height
        val ringHalfWidth = 92.dp.toPx()
        val ringRightEdge = (w / 2f + ringHalfWidth).coerceAtMost(w * 0.82f)
        val ringLeftEdge = (w / 2f - ringHalfWidth).coerceAtLeast(w * 0.18f)
        val rightMarginWidth = (w - ringRightEdge).coerceAtLeast(48.dp.toPx())

        // 1. Soft pastel nursery aura on the right & left wall margins (moonlit glow in Whisper mode)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    style.auraColor.copy(alpha = if (isDarkTheme) 0.24f else 0.12f),
                    Color.Transparent
                ),
                center = Offset(w * 0.86f, h * 0.63f),
                radius = h * 0.56f
            ),
            radius = h * 0.56f,
            center = Offset(w * 0.86f, h * 0.63f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    style.auraColor.copy(alpha = if (isDarkTheme) 0.16f else 0.09f),
                    Color.Transparent
                ),
                center = Offset(w * 0.13f, h * 0.56f),
                radius = h * 0.44f
            ),
            radius = h * 0.44f,
            center = Offset(w * 0.13f, h * 0.56f)
        )

        // Protective center surface halo strictly behind the 24h Orbit Ring
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    surfaceColor.copy(alpha = 0.90f),
                    surfaceColor.copy(alpha = 0.68f),
                    Color.Transparent
                ),
                center = Offset(w / 2f, h * 0.50f),
                radius = 90.dp.toPx()
            ),
            radius = 90.dp.toPx(),
            center = Offset(w / 2f, h * 0.50f)
        )

        // 2. Left-flank gentle floating nursery stars / hearts clear of the ring edge
        val leftX = (ringLeftEdge * 0.48f).coerceIn(18.dp.toPx(), w * 0.20f)
        val leftY = h * 0.56f + floatPhase * 4.dp.toPx()
        if (style.accessory == OrbitBabyAccessory.GIRL_BOW_AND_HEART) {
            drawTinyHeart(
                center = Offset(leftX, leftY),
                sizePx = 11.dp.toPx(),
                color = style.accentColor.copy(alpha = (masterAlpha * 0.85f * sparklePulse).coerceAtMost(0.9f))
            )
            drawTinyHeart(
                center = Offset(leftX + 14.dp.toPx(), leftY - 22.dp.toPx()),
                sizePx = 7.dp.toPx(),
                color = style.romperColor.copy(alpha = (masterAlpha * 0.72f).coerceAtMost(0.85f))
            )
        } else {
            drawTinySparkleStar(
                center = Offset(leftX, leftY),
                radiusPx = 7.dp.toPx(),
                color = style.accentColor.copy(alpha = (masterAlpha * 0.85f * sparklePulse).coerceAtMost(0.9f))
            )
            drawTinySparkleStar(
                center = Offset(leftX + 14.dp.toPx(), leftY - 22.dp.toPx()),
                radiusPx = 4.5.dp.toPx(),
                color = style.romperColor.copy(alpha = (masterAlpha * 0.72f).coerceAtMost(0.85f))
            )
        }

        // 3. Happy animated Baby Character cleanly anchored in the open right wall outside the ring
        val unit = minOf(h * 0.17f, rightMarginWidth * 0.45f).coerceIn(22.dp.toPx(), 42.dp.toPx())
        val jumpOffset = -bounceAnim.value * 8.dp.toPx() + floatPhase * 3.dp.toPx()
        val babyCenter = Offset(
            x = (ringRightEdge + rightMarginWidth * 0.52f).coerceIn(w * 0.78f, w - unit * 0.92f),
            y = h * 0.62f + jumpOffset
        )

        // Subtle warm nightlight / floor shadow around baby
        if (isDarkTheme) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        style.auraColor.copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    center = babyCenter,
                    radius = unit * 1.45f
                ),
                radius = unit * 1.45f,
                center = babyCenter
            )
        }
        drawOval(
            color = style.auraColor.copy(alpha = (if (isDarkTheme) 0.20f else 0.12f) * (1f - bounceAnim.value * 0.4f)),
            topLeft = Offset(babyCenter.x - unit * 0.58f, babyCenter.y + unit * 0.82f - jumpOffset),
            size = Size(unit * 1.16f, unit * 0.20f)
        )

        // Waving Left Arm (raised happily!)
        rotate(
            degrees = waveAngle - bounceAnim.value * 14f,
            pivot = Offset(babyCenter.x - unit * 0.34f, babyCenter.y + unit * 0.22f)
        ) {
            drawRoundRect(
                color = style.skinColor.copy(alpha = masterAlpha),
                topLeft = Offset(babyCenter.x - unit * 0.76f, babyCenter.y + unit * 0.08f),
                size = Size(unit * 0.44f, unit * 0.19f),
                cornerRadius = CornerRadius(unit * 0.1f, unit * 0.1f)
            )
        }
        // Cheerful Right Arm
        rotate(
            degrees = -waveAngle * 0.65f,
            pivot = Offset(babyCenter.x + unit * 0.34f, babyCenter.y + unit * 0.22f)
        ) {
            drawRoundRect(
                color = style.skinColor.copy(alpha = masterAlpha),
                topLeft = Offset(babyCenter.x + unit * 0.32f, babyCenter.y + unit * 0.14f),
                size = Size(unit * 0.42f, unit * 0.19f),
                cornerRadius = CornerRadius(unit * 0.1f, unit * 0.1f)
            )
        }

        // Cozy Baby Romper Body
        drawRoundRect(
            color = style.romperColor.copy(alpha = masterAlpha),
            topLeft = Offset(babyCenter.x - unit * 0.42f, babyCenter.y + unit * 0.14f),
            size = Size(unit * 0.84f, unit * 0.66f),
            cornerRadius = CornerRadius(unit * 0.34f, unit * 0.34f)
        )
        // Little feet poking out happily
        drawOval(
            color = style.skinColor.copy(alpha = masterAlpha),
            topLeft = Offset(babyCenter.x - unit * 0.38f, babyCenter.y + unit * 0.72f),
            size = Size(unit * 0.26f, unit * 0.18f)
        )
        drawOval(
            color = style.skinColor.copy(alpha = masterAlpha),
            topLeft = Offset(babyCenter.x + unit * 0.12f, babyCenter.y + unit * 0.72f),
            size = Size(unit * 0.26f, unit * 0.18f)
        )

        // Chest emblem (Star for Boy, Heart for Girl, Sparkle for Unspecified)
        val chestCenter = Offset(babyCenter.x, babyCenter.y + unit * 0.46f)
        val emblemAlpha = (masterAlpha * 1.15f).coerceAtMost(0.95f)
        when (style.accessory) {
            OrbitBabyAccessory.BOY_QUIFF_AND_STAR ->
                drawTinySparkleStar(chestCenter, unit * 0.14f, surfaceColor.copy(alpha = emblemAlpha))
            OrbitBabyAccessory.GIRL_BOW_AND_HEART ->
                drawTinyHeart(chestCenter, unit * 0.22f, surfaceColor.copy(alpha = emblemAlpha))
            OrbitBabyAccessory.NEUTRAL_CURL_AND_SPARKLE ->
                drawCircle(surfaceColor.copy(alpha = emblemAlpha), radius = unit * 0.1f, center = chestCenter)
        }

        // Baby Head & Ears (with gentle happy tilt)
        val headCenter = Offset(babyCenter.x, babyCenter.y - unit * 0.20f)
        val headTilt = floatPhase * 3.5f
        rotate(degrees = headTilt, pivot = headCenter) {
            val headR = unit * 0.44f
            // Cute ears
            drawCircle(
                color = style.skinColor.copy(alpha = masterAlpha),
                radius = unit * 0.11f,
                center = Offset(headCenter.x - headR * 0.94f, headCenter.y + unit * 0.04f)
            )
            drawCircle(
                color = style.skinColor.copy(alpha = masterAlpha),
                radius = unit * 0.11f,
                center = Offset(headCenter.x + headR * 0.94f, headCenter.y + unit * 0.04f)
            )
            // Face circle
            drawCircle(
                color = style.skinColor.copy(alpha = masterAlpha),
                radius = headR,
                center = headCenter
            )

            // Gender-specific hair & accessory
            when (style.accessory) {
                OrbitBabyAccessory.BOY_QUIFF_AND_STAR -> {
                    drawCircle(
                        color = style.hairColor.copy(alpha = masterAlpha),
                        radius = unit * 0.14f,
                        center = Offset(headCenter.x - unit * 0.06f, headCenter.y - headR * 0.88f)
                    )
                    drawCircle(
                        color = style.hairColor.copy(alpha = masterAlpha),
                        radius = unit * 0.11f,
                        center = Offset(headCenter.x + unit * 0.10f, headCenter.y - headR * 0.82f)
                    )
                }
                OrbitBabyAccessory.GIRL_BOW_AND_HEART -> {
                    drawCircle(
                        color = style.hairColor.copy(alpha = masterAlpha),
                        radius = unit * 0.15f,
                        center = Offset(headCenter.x - headR * 0.72f, headCenter.y - headR * 0.76f)
                    )
                    drawCircle(
                        color = style.hairColor.copy(alpha = masterAlpha),
                        radius = unit * 0.15f,
                        center = Offset(headCenter.x + headR * 0.72f, headCenter.y - headR * 0.76f)
                    )
                    val bowCenter = Offset(headCenter.x + headR * 0.62f, headCenter.y - headR * 0.94f)
                    val bowAlpha = (masterAlpha * 1.15f).coerceAtMost(0.95f)
                    drawOval(
                        color = style.accentColor.copy(alpha = bowAlpha),
                        topLeft = Offset(bowCenter.x - unit * 0.17f, bowCenter.y - unit * 0.07f),
                        size = Size(unit * 0.16f, unit * 0.13f)
                    )
                    drawOval(
                        color = style.accentColor.copy(alpha = bowAlpha),
                        topLeft = Offset(bowCenter.x + unit * 0.01f, bowCenter.y - unit * 0.07f),
                        size = Size(unit * 0.16f, unit * 0.13f)
                    )
                    drawCircle(
                        color = style.romperColor.copy(alpha = bowAlpha),
                        radius = unit * 0.05f,
                        center = bowCenter
                    )
                }
                OrbitBabyAccessory.NEUTRAL_CURL_AND_SPARKLE -> {
                    drawCircle(
                        color = style.hairColor.copy(alpha = masterAlpha),
                        radius = unit * 0.12f,
                        center = Offset(headCenter.x, headCenter.y - headR * 0.9f)
                    )
                }
            }

            // Rosy happy cheeks
            val cheekAlpha = (masterAlpha * 0.88f).coerceAtMost(0.85f)
            drawCircle(
                color = style.cheekColor.copy(alpha = cheekAlpha),
                radius = unit * 0.09f,
                center = Offset(headCenter.x - headR * 0.56f, headCenter.y + unit * 0.10f)
            )
            drawCircle(
                color = style.cheekColor.copy(alpha = cheekAlpha),
                radius = unit * 0.09f,
                center = Offset(headCenter.x + headR * 0.56f, headCenter.y + unit * 0.10f)
            )

            // Happy smiling eyes (cheerful upward arcs "^ ^")
            val eyeStroke = (unit * 0.06f).coerceAtLeast(1.5.dp.toPx())
            val featureAlpha = (masterAlpha * 1.12f).coerceAtMost(0.92f)
            drawArc(
                color = style.lineColor.copy(alpha = featureAlpha),
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(headCenter.x - headR * 0.55f, headCenter.y - unit * 0.10f),
                size = Size(unit * 0.18f, unit * 0.13f),
                style = Stroke(width = eyeStroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = style.lineColor.copy(alpha = featureAlpha),
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(headCenter.x + headR * 0.14f, headCenter.y - unit * 0.10f),
                size = Size(unit * 0.18f, unit * 0.13f),
                style = Stroke(width = eyeStroke, cap = StrokeCap.Round)
            )

            // Big cheerful smile!
            drawArc(
                color = style.lineColor.copy(alpha = featureAlpha),
                startAngle = 20f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(headCenter.x - unit * 0.16f, headCenter.y + unit * 0.04f),
                size = Size(unit * 0.32f, unit * 0.22f),
                style = Stroke(width = eyeStroke, cap = StrokeCap.Round)
            )
        }

        // Joy burst floating sparkles/hearts above waving baby upon opening / returning to Home
        val burstProgress = 1f - joyBurstAnim.value
        val burstAlpha = (joyBurstAnim.value * masterAlpha * 1.25f).coerceIn(0f, 0.9f)
        if (burstAlpha > 0.02f) {
            val rise = burstProgress * 22.dp.toPx()
            val p1 = Offset(babyCenter.x - unit * 0.80f, babyCenter.y - unit * 0.55f - rise)
            val p2 = Offset(babyCenter.x + unit * 0.45f, babyCenter.y - unit * 0.72f - rise * 1.25f)
            if (style.accessory == OrbitBabyAccessory.GIRL_BOW_AND_HEART) {
                drawTinyHeart(p1, 9.dp.toPx(), style.accentColor.copy(alpha = burstAlpha))
                drawTinyHeart(p2, 7.dp.toPx(), style.romperColor.copy(alpha = burstAlpha))
            } else {
                drawTinySparkleStar(p1, 6.dp.toPx(), style.accentColor.copy(alpha = burstAlpha))
                drawTinySparkleStar(p2, 4.5.dp.toPx(), style.romperColor.copy(alpha = burstAlpha))
            }
        }
    }
}

private fun DrawScope.drawTinySparkleStar(center: Offset, radiusPx: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y - radiusPx)
        quadraticTo(center.x, center.y, center.x + radiusPx, center.y)
        quadraticTo(center.x, center.y, center.x, center.y + radiusPx)
        quadraticTo(center.x, center.y, center.x - radiusPx, center.y)
        quadraticTo(center.x, center.y, center.x, center.y - radiusPx)
        close()
    }
    drawPath(path = path, color = color)
}

private fun DrawScope.drawTinyHeart(center: Offset, sizePx: Float, color: Color) {
    val half = sizePx / 2f
    val path = Path().apply {
        moveTo(center.x, center.y + half * 0.85f)
        cubicTo(
            center.x - sizePx * 0.95f, center.y + half * 0.1f,
            center.x - half * 0.85f, center.y - sizePx * 0.58f,
            center.x, center.y - half * 0.18f
        )
        cubicTo(
            center.x + half * 0.85f, center.y - sizePx * 0.58f,
            center.x + sizePx * 0.95f, center.y + half * 0.1f,
            center.x, center.y + half * 0.85f
        )
        close()
    }
    drawPath(path = path, color = color)
}

@Composable
private fun OrbitLegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}
