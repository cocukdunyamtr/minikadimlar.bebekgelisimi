package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.domain.*
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TrDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeapCalendarScreen(
    babies: List<BabyProfile>,
    selectedBaby: BabyProfile?,
    snapshot: LeapCalendarSnapshot?,
    leapSettings: LeapSettings,
    isDarkTheme: Boolean,
    initialStageId: String? = null,
    onConsumeInitialStageId: () -> Unit = {},
    onSelectBaby: (String) -> Unit,
    onUpdateSettings: (LeapSettings) -> Unit,
    onFeedback: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var activeDetailStageId by remember { mutableStateOf<String?>(null) }
    var showTimePickerDialog by remember { mutableStateOf(false) }

    var hasNotifPermission by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
        if (granted) {
            onFeedback("Atak Takvimi bildirim izni verildi.")
        } else {
            onFeedback("Bildirim izni verilmediği için yaklaşan dönem bildirimleri görünmeyebilir.")
        }
    }

    LaunchedEffect(initialStageId) {
        if (!initialStageId.isNullOrBlank()) {
            activeDetailStageId = initialStageId
            onConsumeInitialStageId()
        }
    }

    val activeOccurrence = remember(snapshot, activeDetailStageId) {
        if (snapshot == null || activeDetailStageId == null) null
        else snapshot.occurrences.firstOrNull { it.stage.id == activeDetailStageId }
    }

    if (activeOccurrence != null && snapshot != null) {
        LeapStageDetailView(
            babyName = snapshot.baby.firstName,
            isCorrectedAgeApplied = snapshot.age.isCorrectedAgeApplied,
            occurrence = activeOccurrence,
            onBack = { activeDetailStageId = null }
        )
        return
    }

    if (showTimePickerDialog) {
        LeapTimePickerDialog(
            initialHour = leapSettings.clampedHour,
            initialMinute = leapSettings.clampedMinute,
            onDismiss = { showTimePickerDialog = false },
            onConfirm = { hour, minute ->
                onUpdateSettings(leapSettings.copy(hourOfDay = hour, minuteOfHour = minute))
                showTimePickerDialog = false
            }
        )
    }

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
                            text = "Atak Takvimi",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "0–24 Ay Gelişim Dönemleri ve Akıllı Bildirimler",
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
                            .testTag("leap_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri")
                    }
                }
            )
        }
    ) { padding ->
        if (selectedBaby == null || snapshot == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .consumeWindowInsets(padding)
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateCard(
                    title = "Bebek Profili Seçilmedi",
                    description = "Bebeğinizin doğum tarihine göre otomatik gelişim takvimi oluşturmak için önce Ana Sayfadan bir bebek profili ekleyin veya seçin.",
                    icon = Icons.Rounded.CalendarMonth
                )
            }
            return@Scaffold
        }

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (babies.size > 1) {
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(babies, key = { it.id }) { baby ->
                            FilterChip(
                                selected = baby.id == selectedBaby.id,
                                onClick = { onSelectBaby(baby.id) },
                                label = { Text(baby.firstName) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.ChildCare,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier.testTag("leap_baby_chip_${baby.id}")
                            )
                        }
                    }
                }
            }

            // Baby Age Card (Auto integrated with profile)
            item {
                LeapAgeSummaryCard(
                    snapshot = snapshot,
                    isDarkTheme = isDarkTheme,
                    hairline = hairline
                )
            }

            // 1. Şu Anki Dönem
            item {
                SectionHeader(
                    title = "Şu Anki Dönem",
                    subtitle = "Bebeğinizin mevcut yaşına göre tahmini gelişim penceresi"
                )
                Spacer(Modifier.height(8.dp))
                LeapCurrentPeriodCard(
                    snapshot = snapshot,
                    isDarkTheme = isDarkTheme,
                    hairline = hairline,
                    onOpenDetail = { stageId -> activeDetailStageId = stageId }
                )
            }

            // 2. Yaklaşan Dönem
            item {
                SectionHeader(
                    title = "Yaklaşan Dönem",
                    subtitle = "Sıradaki gelişimsel geçiş için erken hazırlık"
                )
                Spacer(Modifier.height(8.dp))
                LeapUpcomingPeriodCard(
                    upcoming = snapshot.upcomingStage,
                    isDarkTheme = isDarkTheme,
                    hairline = hairline,
                    onOpenDetail = { stageId -> activeDetailStageId = stageId }
                )
            }

            // 3. Bildirim Ayarları
            item {
                SectionHeader(
                    title = "Akıllı Bildirim Ayarları",
                    subtitle = "Yaklaşan ve başlayan gelişim dönemlerinden haberdar olun"
                )
                Spacer(Modifier.height(8.dp))
                LeapNotificationSettingsCard(
                    settings = leapSettings,
                    hasPermission = hasNotifPermission,
                    hairline = hairline,
                    onRequestPermission = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    },
                    onUpdateSettings = { updated ->
                        if (updated.enabled &&
                            !hasNotifPermission &&
                            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                        ) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        onUpdateSettings(updated)
                    },
                    onOpenTimePicker = { showTimePickerDialog = true }
                )
            }

            // 4. Tüm Gelişim Takvimi (0–24 Ay)
            item {
                SectionHeader(
                    title = "Tüm Gelişim Takvimi (0–24 Ay)",
                    subtitle = "Döneme dokunarak belirtiler, öneriler ve oyun rehberini açın"
                )
            }

            items(snapshot.occurrences, key = { it.stage.id }) { occ ->
                LeapTimelineRowCard(
                    occurrence = occ,
                    isDarkTheme = isDarkTheme,
                    hairline = hairline,
                    onClick = { activeDetailStageId = occ.stage.id }
                )
            }

            // 5. Bilimsel Doğruluk & Doktor Uyarısı
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, hairline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("leap_scientific_disclaimer_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = "Bilimsel Bilgilendirme",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Bilimsel Yaklaşım ve Güvenlik Notu",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = DevelopmentalLeapCatalog.SCIENTIFIC_DISCLAIMER_TR,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LeapAgeSummaryCard(
    snapshot: LeapCalendarSnapshot,
    isDarkTheme: Boolean,
    hairline: Color
) {
    val age = snapshot.age
    val cardBg = if (!isDarkTheme) {
        lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.primaryContainer, 0.35f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = cardBg,
        border = BorderStroke(1.dp, hairline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("leap_age_summary_card")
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
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChildCare,
                        contentDescription = snapshot.baby.firstName,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${snapshot.baby.fullName} • Doğum: ${TrDateFormat.date(snapshot.baby.birthDateMillis)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Kronolojik Yaş: ${age.chronologicalDetailTr()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (age.isCorrectedAgeApplied) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoFixHigh,
                            contentDescription = "Düzeltilmiş yaş",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Düzeltilmiş Yaş (${age.gestationalWeeks} hafta doğum): ${age.effectiveDetailTr()}. Takvim düzeltilmiş yaşa göre hesaplanır.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LeapCurrentPeriodCard(
    snapshot: LeapCalendarSnapshot,
    isDarkTheme: Boolean,
    hairline: Color,
    onOpenDetail: (String) -> Unit
) {
    val current = snapshot.currentStage
    val age = snapshot.age
    val cardBg = if (current != null && !isDarkTheme) {
        lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.primaryContainer, 0.42f)
    } else {
        MaterialTheme.colorScheme.surface
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = cardBg,
        border = BorderStroke(
            width = if (current != null) 1.5.dp else 1.dp,
            color = if (current != null) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else hairline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("leap_current_period_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (current != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = leapStageIcon(current.stage.iconType),
                            contentDescription = current.stage.titleTr,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        LeapStatusBadge(LeapPeriodStatus.CURRENT)
                        Text(
                            text = current.stage.titleTr,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    text = "Mevcut Yaş: ${age.effectiveDetailTr()} • ${current.stage.approxAgeLabelTr} (tahmini ~${current.daysRemainingInPeriod} gün)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = current.stage.developmentalExplanationTr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Olası Değişimler",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                current.stage.behaviorChangesTr.take(2).forEach { change ->
                    Text("• $change", style = MaterialTheme.typography.bodySmall)
                }
                Text(
                    text = "Ebeveynlere Özel Öneriler",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                current.stage.parentActionsTr.take(2).forEach { tip ->
                    Text("• $tip", style = MaterialTheme.typography.bodySmall)
                }
                FilledTonalButton(
                    onClick = { onOpenDetail(current.stage.id) },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("leap_open_current_detail")
                ) {
                    Text("Tüm Belirtileri ve Oyunları İncele")
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Spa,
                            contentDescription = "Sakin Dönem",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Şu an sakin gelişim aralığındasınız",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Mevcut Yaş: ${age.effectiveDetailTr()}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Text(
                    text = "Bebeğiniz şu anda yoğun bir gelişimsel geçiş penceresinin dışındaki sakin uyum aralığında görünüyor. Bu dönemi düzenli uyku, serbest hareket ve neşeli oyun rutinlerini pekiştirmek için değerlendirebilirsiniz.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun LeapUpcomingPeriodCard(
    upcoming: LeapStageOccurrence?,
    isDarkTheme: Boolean,
    hairline: Color,
    onOpenDetail: (String) -> Unit
) {
    val cardBg = if (upcoming != null && !isDarkTheme) {
        lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.secondaryContainer, 0.45f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = cardBg,
        border = BorderStroke(
            width = 1.dp,
            color = if (upcoming != null) MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f) else hairline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("leap_upcoming_period_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (upcoming == null) {
                Text(
                    text = "0–24 Ay Dönemleri Tamamlandı",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Bebeğiniz 24 aylık gelişim takvimindeki tüm pencereleri geride bıraktı. Tüm geçmiş dönem rehberlerini aşağıdan dilediğiniz zaman inceleyebilirsiniz.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = leapStageIcon(upcoming.stage.iconType),
                                contentDescription = upcoming.stage.titleTr,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = upcoming.stage.titleTr,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = upcoming.stage.approxAgeLabelTr,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = if (upcoming.daysUntilStart <= 1) "Çok yakında" else "${upcoming.daysUntilStart} gün kaldı",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Tahmini Başlangıç", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(TrDateFormat.date(upcoming.estimatedStartMillis), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Tahmini Bitiş", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(TrDateFormat.date(upcoming.estimatedEndMillis), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                Text(
                    text = upcoming.stage.developmentalExplanationTr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                OutlinedButton(
                    onClick = { onOpenDetail(upcoming.stage.id) },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("leap_open_upcoming_detail")
                ) {
                    Text("Yaklaşan Dönem Detayını Gör")
                }
            }
        }
    }
}

@Composable
private fun LeapNotificationSettingsCard(
    settings: LeapSettings,
    hasPermission: Boolean,
    hairline: Color,
    onRequestPermission: () -> Unit,
    onUpdateSettings: (LeapSettings) -> Unit,
    onOpenTimePicker: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, hairline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("leap_notification_settings_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Akıllı bildirimler için Android bildirim izni gerekiyor.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        FilledTonalButton(
                            onClick = onRequestPermission,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("leap_request_notif_permission_button")
                        ) {
                            Text("İzin Ver")
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Atak Takvimi Bildirimleri", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        text = if (settings.enabled) "Açık • Uygulama kapalıyken de çalışır" else "Kapalı",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = settings.enabled,
                    onCheckedChange = { onUpdateSettings(settings.copy(enabled = it)) },
                    modifier = Modifier.testTag("leap_notif_master_switch")
                )
            }

            if (settings.enabled) {
                HorizontalDivider(color = hairline)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Gelişim dönemi yaklaşınca bildir", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text("${settings.clampedLeadDays} gün kala haber ver", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = settings.approachingEnabled,
                        onCheckedChange = { onUpdateSettings(settings.copy(approachingEnabled = it)) },
                        modifier = Modifier.testTag("leap_notif_approaching_switch")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Dönem başladığında bildir", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text("Tahmini başlangıç tarihinde bildirim gönder", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = settings.startEnabled,
                        onCheckedChange = { onUpdateSettings(settings.copy(startEnabled = it)) },
                        modifier = Modifier.testTag("leap_notif_start_switch")
                    )
                }

                Text(
                    text = "Kaç gün önce haber verilsin?",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val dayOptions = listOf(3, 5, 7, 10, 14)
                    items(dayOptions) { days ->
                        FilterChip(
                            selected = settings.clampedLeadDays == days,
                            onClick = { onUpdateSettings(settings.copy(leadDays = days)) },
                            label = { Text(if (days == 7) "7 gün (Varsayılan)" else "$days gün") },
                            modifier = Modifier.testTag("leap_lead_days_$days")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Bildirim Saati", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text("Cihaz yerel saatine göre gönderilir", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    FilledTonalButton(
                        onClick = onOpenTimePicker,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("leap_notif_time_button")
                    ) {
                        Icon(Icons.Rounded.Schedule, contentDescription = "Bildirim saati", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(settings.formattedTime())
                    }
                }
            }
        }
    }
}

@Composable
private fun LeapTimelineRowCard(
    occurrence: LeapStageOccurrence,
    isDarkTheme: Boolean,
    hairline: Color,
    onClick: () -> Unit
) {
    val isCurrent = occurrence.status == LeapPeriodStatus.CURRENT
    val isUpcoming = occurrence.status == LeapPeriodStatus.UPCOMING_NEXT
    val isCompleted = occurrence.status == LeapPeriodStatus.COMPLETED

    val containerColor = when {
        isCurrent && !isDarkTheme -> lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.primaryContainer, 0.36f)
        isUpcoming && !isDarkTheme -> lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.secondaryContainer, 0.34f)
        isCompleted -> MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
        else -> MaterialTheme.colorScheme.surface
    }

    val borderColor = when {
        isCurrent -> MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
        isUpcoming -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
        else -> hairline
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(if (isCurrent || isUpcoming) 1.3.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("leap_timeline_item_${occurrence.stage.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isCurrent -> MaterialTheme.colorScheme.primaryContainer
                            isUpcoming -> MaterialTheme.colorScheme.secondaryContainer
                            isCompleted -> MaterialTheme.colorScheme.surfaceVariant
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isCompleted) Icons.Rounded.CheckCircle else leapStageIcon(occurrence.stage.iconType),
                    contentDescription = occurrence.stage.titleTr,
                    tint = when {
                        isCurrent -> MaterialTheme.colorScheme.primary
                        isUpcoming -> MaterialTheme.colorScheme.secondary
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = occurrence.stage.approxAgeLabelTr,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    LeapStatusBadge(occurrence.status, occurrence.daysUntilStart)
                }
                Text(
                    text = occurrence.stage.titleTr,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${TrDateFormat.date(occurrence.estimatedStartMillis)} – ${TrDateFormat.date(occurrence.estimatedEndMillis)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "Detayı aç",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LeapTimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit
) {
    val state = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = true
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Bildirim Saatini Seçin") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TimePicker(state = state)
                Text(
                    text = "Seçilen saat: ${String.format(Locale.US, "%02d:%02d", state.hour, state.minute)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(state.hour, state.minute) },
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text("Kaydet")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text("İptal")
            }
        }
    )
}
