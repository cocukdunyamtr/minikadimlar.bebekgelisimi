package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.DevelopmentalLeapCatalog
import com.example.domain.LeapIconType
import com.example.domain.LeapPeriodStatus
import com.example.domain.LeapStageOccurrence
import com.example.ui.components.TrDateFormat

internal fun leapStageIcon(type: LeapIconType): ImageVector = when (type) {
    LeapIconType.SENSORY -> Icons.Rounded.Visibility
    LeapIconType.PATTERNS -> Icons.Rounded.Grain
    LeapIconType.TRANSITIONS -> Icons.Rounded.Waves
    LeapIconType.EVENTS -> Icons.Rounded.TouchApp
    LeapIconType.RELATIONSHIPS -> Icons.Rounded.Favorite
    LeapIconType.CATEGORIES -> Icons.Rounded.Category
    LeapIconType.SEQUENCES -> Icons.Rounded.FormatListNumbered
    LeapIconType.PROGRAMS -> Icons.AutoMirrored.Rounded.DirectionsRun
    LeapIconType.PRINCIPLES -> Icons.Rounded.Lightbulb
    LeapIconType.SYSTEMS -> Icons.Rounded.Psychology
    LeapIconType.SPEECH_PLAY -> Icons.Rounded.RecordVoiceOver
    LeapIconType.AUTONOMY -> Icons.Rounded.EmojiPeople
}

@Composable
internal fun LeapStatusBadge(status: LeapPeriodStatus, daysUntilStart: Int = 0) {
    val (bg, fg, label) = when (status) {
        LeapPeriodStatus.COMPLETED -> Triple(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
            "Tamamlandı"
        )
        LeapPeriodStatus.CURRENT -> Triple(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
            "Şu Anki Dönem"
        )
        LeapPeriodStatus.UPCOMING_NEXT -> Triple(
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
            if (daysUntilStart > 0) "Yaklaşıyor • $daysUntilStart gün" else "Yaklaşan Dönem"
        )
        LeapPeriodStatus.FUTURE -> Triple(
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
            MaterialTheme.colorScheme.onSurfaceVariant,
            if (daysUntilStart > 0) "$daysUntilStart gün sonra" else "İlerideki Dönem"
        )
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeapStageDetailView(
    babyName: String,
    isCorrectedAgeApplied: Boolean,
    occurrence: LeapStageOccurrence,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val stage = occurrence.stage
    val hairline = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
    val layoutDirection = LocalLayoutDirection.current

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stage.titleTr,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$babyName • ${stage.approxAgeLabelTr}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("leap_detail_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Takvime Dön")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(padding),
            contentPadding = PaddingValues(
                start = padding.calculateStartPadding(layoutDirection) + 16.dp,
                top = padding.calculateTopPadding() + 16.dp,
                end = padding.calculateEndPadding(layoutDirection) + 16.dp,
                bottom = padding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero Header Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, hairline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("leap_detail_hero_card")
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = leapStageIcon(stage.iconType),
                                    contentDescription = stage.titleTr,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                LeapStatusBadge(occurrence.status, occurrence.daysUntilStart)
                                Text(
                                    text = "${stage.orderIndex}. Gelişim Dönemi • ${stage.approxAgeLabelTr}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Tahmini Başlangıç – Bitiş",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${TrDateFormat.date(occurrence.estimatedStartMillis)} – ${TrDateFormat.date(occurrence.estimatedEndMillis)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                if (isCorrectedAgeApplied) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            text = "Düzeltilmiş yaşa göre",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = "Gelişimsel Açıklama",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stage.developmentalExplanationTr,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Not: Belirtilen tarihler yaklaşık zaman aralığıdır; her bebeğin kendi ritmine göre birkaç gün veya hafta farklılık gösterebilir.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 4. Öğrenebileceği Yeni Beceriler
            item {
                LeapBulletSectionCard(
                    title = "Öğrenebileceği Yeni Beceriler",
                    icon = Icons.Rounded.AutoAwesome,
                    tint = MaterialTheme.colorScheme.primary,
                    badgeBg = MaterialTheme.colorScheme.primaryContainer,
                    items = stage.newSkillsTr
                )
            }

            // 5. Görülebilecek Davranış Değişiklikleri
            item {
                LeapBulletSectionCard(
                    title = "Görülebilecek Olası Davranış Değişiklikleri",
                    icon = Icons.Rounded.PsychologyAlt,
                    tint = MaterialTheme.colorScheme.secondary,
                    badgeBg = MaterialTheme.colorScheme.secondaryContainer,
                    items = stage.behaviorChangesTr
                )
            }

            // 6, 7, 8: Uyku, Beslenme ve Ağlama/Huzursuzluk
            item {
                LeapTextSectionCard(
                    title = "Uyku Düzeninde Yaşanabilecek Değişiklikler",
                    icon = Icons.Rounded.Bedtime,
                    tint = MaterialTheme.colorScheme.secondary,
                    badgeBg = MaterialTheme.colorScheme.secondaryContainer,
                    body = stage.sleepChangesTr
                )
            }
            item {
                LeapTextSectionCard(
                    title = "Beslenme Düzeninde Yaşanabilecek Değişiklikler",
                    icon = Icons.Rounded.Restaurant,
                    tint = MaterialTheme.colorScheme.tertiary,
                    badgeBg = MaterialTheme.colorScheme.tertiaryContainer,
                    body = stage.feedingChangesTr
                )
            }
            item {
                LeapTextSectionCard(
                    title = "Ağlama ve Huzursuzluk Eğilimi",
                    icon = Icons.Rounded.SentimentDissatisfied,
                    tint = MaterialTheme.colorScheme.tertiary,
                    badgeBg = MaterialTheme.colorScheme.tertiaryContainer,
                    body = stage.cryingAndFussinessTr
                )
            }

            // 9. Anne ve Babanın Yapması Gerekenler
            item {
                LeapBulletSectionCard(
                    title = "Anne ve Babanın Yapabilecekleri",
                    icon = Icons.Rounded.VolunteerActivism,
                    tint = MaterialTheme.colorScheme.primary,
                    badgeBg = MaterialTheme.colorScheme.primaryContainer,
                    items = stage.parentActionsTr
                )
            }

            // 10. Bebeği Rahatlatmaya Yardımcı Yöntemler
            item {
                LeapBulletSectionCard(
                    title = "Bebeği Rahatlatmaya Yardımcı Yöntemler",
                    icon = Icons.Rounded.Spa,
                    tint = MaterialTheme.colorScheme.primary,
                    badgeBg = MaterialTheme.colorScheme.primaryContainer,
                    items = stage.soothingMethodsTr
                )
            }

            // 11. Bu Dönemde Yapılabilecek Oyunlar ve Etkinlikler
            item {
                LeapBulletSectionCard(
                    title = "Bu Dönemde Yapılabilecek Oyunlar ve Etkinlikler",
                    icon = Icons.Rounded.Toys,
                    tint = MaterialTheme.colorScheme.secondary,
                    badgeBg = MaterialTheme.colorScheme.secondaryContainer,
                    items = stage.activitiesTr
                )
            }

            // 12. Ne Zaman Doktora Danışılmalı? (Highlighted Medical Warning Card)
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("leap_detail_doctor_warning_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.error.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalHospital,
                                    contentDescription = "Doktor uyarısı",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = "Ne Zaman Çocuk Doktoruna Danışılmalı?",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                        Text(
                            text = "Aşağıdaki bulgular normal gelişim dönemi olarak yorumlanmamalı, gecikmeden hekim görüşü alınmalıdır:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        stage.whenToConsultDoctorTr.forEach { bullet ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = "•",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = bullet,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                }
            }

            // Kaynak ve Bilimsel Hatırlatma
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Referans: ${stage.sourceReferenceTr}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = DevelopmentalLeapCatalog.SCIENTIFIC_DISCLAIMER_TR,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LeapTextSectionCard(
    title: String,
    icon: ImageVector,
    tint: Color,
    badgeBg: Color,
    body: String
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(badgeBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(17.dp))
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun LeapBulletSectionCard(
    title: String,
    icon: ImageVector,
    tint: Color,
    badgeBg: Color,
    items: List<String>
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(badgeBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(17.dp))
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            items.forEach { item ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = tint
                    )
                    Text(
                        text = item,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
