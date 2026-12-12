package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.GrowthEntity
import com.example.domain.BabyGender
import com.example.domain.BabyProfile
import com.example.domain.GrowthMetric
import com.example.domain.WhoGrowthStandards
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object TrDateFormat {
    private val tr = Locale.forLanguageTag("tr-TR")
    private val dateFmt = SimpleDateFormat("dd MMM yyyy", tr)
    private val timeFmt = SimpleDateFormat("HH:mm", tr)
    private val dateTimeFmt = SimpleDateFormat("dd MMM, HH:mm", tr)
    private val dayShortFmt = SimpleDateFormat("EEE", tr)

    fun date(ms: Long): String = dateFmt.format(Date(ms))
    fun time(ms: Long): String = timeFmt.format(Date(ms))
    fun dateTime(ms: Long): String = dateTimeFmt.format(Date(ms))
    fun dayShort(ms: Long): String = dayShortFmt.format(Date(ms))
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (actionLabel != null && onActionClick != null) {
            TextButton(
                onClick = onActionClick,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
fun MetricSummaryCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(containerColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = contentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun EmptyStateCard(
    title: String,
    description: String,
    icon: ImageVector = Icons.Rounded.ChildCare,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(26.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onActionClick != null) {
                FilledTonalButton(
                    onClick = onActionClick,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
fun SyncBadge(isSyncing: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 34.dp)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (isSyncing) Icons.Rounded.CloudSync else Icons.Rounded.CloudDone,
                contentDescription = "Senkronizasyon durumu",
                tint = if (isSyncing) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = if (isSyncing) "Eşitleniyor" else "Senkron",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SafetyNoticeBanner(
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.HealthAndSafety,
                contentDescription = "Güvenlik bilgilendirmesi",
                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
    }
}

@Composable
fun WhoGrowthCanvasChart(
    baby: BabyProfile,
    growths: List<GrowthEntity>,
    metric: GrowthMetric,
    modifier: Modifier = Modifier
) {
    val gender = BabyGender.fromRaw(baby.gender)
    val curve = WhoGrowthStandards.curveFor(metric, gender)
    val bandColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
    val medianColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.75f)
    val babyLineColor = MaterialTheme.colorScheme.primary
    val babyDotBorder = MaterialTheme.colorScheme.surface
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)

    val minVal = curve.minOf { it.p3 } * 0.92
    val maxVal = (curve.maxOf { it.p97 } * 1.06).coerceAtLeast(
        (growths.maxOfOrNull {
            when (metric) {
                GrowthMetric.WEIGHT -> it.weightKg
                GrowthMetric.HEIGHT -> it.heightCm
                GrowthMetric.HEAD -> it.headCm
            }
        } ?: 0.0) * 1.08
    )

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.surface,
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val maxMonth = 24f

                fun xForMonth(m: Float): Float = (m.coerceIn(0f, maxMonth) / maxMonth) * w
                fun yForVal(v: Double): Float {
                    val norm = ((v - minVal) / (maxVal - minVal)).toFloat().coerceIn(0f, 1f)
                    return h - norm * h
                }

                // Horizontal grid lines
                for (i in 0..4) {
                    val y = (h / 4f) * i
                    drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.dp.toPx())
                }

                // WHO 3rd-97th shaded band
                val bandPath = Path().apply {
                    curve.forEachIndexed { idx, pt ->
                        val x = xForMonth(pt.month.toFloat())
                        val y = yForVal(pt.p97)
                        if (idx == 0) moveTo(x, y) else lineTo(x, y)
                    }
                    curve.reversed().forEach { pt ->
                        lineTo(xForMonth(pt.month.toFloat()), yForVal(pt.p3))
                    }
                    close()
                }
                drawPath(path = bandPath, color = bandColor)

                // WHO 50th median dashed curve
                val medianPath = Path().apply {
                    curve.forEachIndexed { idx, pt ->
                        val x = xForMonth(pt.month.toFloat())
                        val y = yForVal(pt.p50)
                        if (idx == 0) moveTo(x, y) else lineTo(x, y)
                    }
                }
                drawPath(
                    path = medianPath,
                    color = medianColor,
                    style = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                    )
                )

                // Baby actual measurements
                val babyPoints = growths.map { g ->
                    val monthVal = if (baby.premature && baby.gestationalWeeks < 37L) {
                        val ageAtRecord = ((g.timestampMillis - baby.birthDateMillis).coerceAtLeast(0L) / 86400000.0) / 30.4375
                        val corr = ((40L - baby.gestationalWeeks) * 7.0) / 30.4375
                        (ageAtRecord - corr).coerceAtLeast(0.0).toFloat()
                    } else {
                        (((g.timestampMillis - baby.birthDateMillis).coerceAtLeast(0L) / 86400000.0) / 30.4375).toFloat()
                    }
                    val valNum = when (metric) {
                        GrowthMetric.WEIGHT -> g.weightKg
                        GrowthMetric.HEIGHT -> g.heightCm
                        GrowthMetric.HEAD -> g.headCm
                    }
                    Offset(xForMonth(monthVal), yForVal(valNum))
                }

                if (babyPoints.size >= 2) {
                    val linePath = Path().apply {
                        babyPoints.forEachIndexed { idx, pt ->
                            if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                        }
                    }
                    drawPath(
                        path = linePath,
                        color = babyLineColor,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                babyPoints.forEach { pt ->
                    drawCircle(color = babyDotBorder, radius = 6.dp.toPx(), center = pt)
                    drawCircle(color = babyLineColor, radius = 4.dp.toPx(), center = pt)
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("0 ay", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("6 ay", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("12 ay", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("18 ay", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("24 ay", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendDot(color = MaterialTheme.colorScheme.secondaryContainer, label = "WHO %3–%97 Aralığı")
            LegendDot(color = MaterialTheme.colorScheme.secondary, label = "WHO %50 Medyan")
            LegendDot(color = MaterialTheme.colorScheme.primary, label = baby.firstName)
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
