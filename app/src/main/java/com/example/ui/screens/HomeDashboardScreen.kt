package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.DiaperEntity
import com.example.data.local.FeedingEntity
import com.example.data.local.GrowthEntity
import com.example.data.local.HealthEntity
import com.example.data.local.MovementRecordEntity
import com.example.data.local.SleepEntity
import com.example.domain.*
import com.example.ui.components.*
import com.example.ui.theme.*
import java.util.Calendar

@Composable
fun HomeDashboardScreen(
    babies: List<BabyProfile>,
    selectedBaby: BabyProfile?,
    feedings: List<FeedingEntity>,
    sleeps: List<SleepEntity>,
    diapers: List<DiaperEntity>,
    growths: List<GrowthEntity>,
    healths: List<HealthEntity>,
    movementRecords: List<MovementRecordEntity>,
    isPremium: Boolean,
    isPhysioAdmin: Boolean,
    physioQuestionCount: Int,
    pendingPhysioCount: Int,
    isSyncing: Boolean,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onSelectBaby: (String) -> Unit,
    onAddBabyClick: () -> Unit,
    onEditBabyClick: (BabyProfile) -> Unit,
    onJoinInviteClick: () -> Unit,
    onSyncNow: () -> Unit,
    onNavigateToCare: (Int) -> Unit,
    onNavigateToGrowth: () -> Unit,
    onNavigateToHealth: () -> Unit,
    onNavigateToActivities: () -> Unit,
    onNavigateToFirstMoves: () -> Unit,
    onNavigateToMemories: () -> Unit,
    onNavigateToReports: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToPhysioAsk: () -> Unit,
    onNavigateToPremium: () -> Unit,
    onQuickStartSleep: () -> Unit,
    onQuickStopSleep: (SleepEntity) -> Unit,
    onQuickRepeatLastFeed: () -> Unit = {}
) {
    var selectedGrowthMetric by remember { mutableStateOf(GrowthMetric.WEIGHT) }
    var showBabyPickerMenu by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    val startOfDay = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    val hairlineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val topActionTileWidth = ((maxWidth - 32.dp - 24.dp) / 4.6f).coerceIn(60.dp, 74.dp)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Calm Top Bar (TandemBaby minimalist header)
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Minik Adımlar",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isDarkTheme) "Gece Fısıltı Modu • Sakin Takip" else "Günlük Ritim ve Gelişim",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = onNavigateToPremium,
                                shape = CircleShape,
                                color = if (isPremium) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                border = BorderStroke(1.dp, hairlineColor),
                                modifier = Modifier
                                    .size(44.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("home_premium_icon_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.WorkspacePremium,
                                        contentDescription = if (isPremium) "Premium Üyelik Aktif" else "Premium'a Geç",
                                        tint = if (isPremium) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Surface(
                                onClick = onToggleTheme,
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, hairlineColor),
                                modifier = Modifier
                                    .size(44.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("home_theme_toggle_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    AnimatedContent(targetState = isDarkTheme, label = "home_theme_icon") { dark ->
                                        Icon(
                                            imageVector = if (dark) Icons.Rounded.LightMode else Icons.Rounded.NightsStay,
                                            contentDescription = if (dark) "Gündüz temasına geç" else "Fısıltı (gece) moduna geç",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                            Surface(
                                onClick = onNavigateToSettings,
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, hairlineColor),
                                modifier = Modifier
                                    .size(44.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("home_settings_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Settings,
                                        contentDescription = "Ayarlar ve Bildirimler",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (selectedBaby != null) {
                                "${selectedBaby.firstName} için 24 saatlik bakım yörüngesi"
                            } else {
                                "Aile profili ile güvenle başlayın"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        SyncBadge(isSyncing = isSyncing, onClick = onSyncNow)
                    }
                }
            }

            // 2. Baby Profile Strip + Bebek Ekle + Davet Kodu
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        if (selectedBaby == null) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, hairlineColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight()
                                    .heightIn(min = 84.dp)
                                    .testTag("home_baby_profile_empty")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primaryContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Rounded.ChildCare,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Text(
                                            text = "Bebek Profili",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "Sağdan ekleyin veya katılın",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2
                                    )
                                }
                            }
                        } else {
                            val correctedAge = selectedBaby.correctedAgeSummaryTr()
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight()
                                    .heightIn(min = 84.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable(enabled = babies.size > 1) { showBabyPickerMenu = true }
                                    .testTag("home_baby_profile_card")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 10.dp),
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    var nameFontSizeSp by remember(selectedBaby.id, selectedBaby.firstName) {
                                        mutableFloatStateOf(15f)
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primaryContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.ChildCare,
                                                contentDescription = selectedBaby.firstName,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = selectedBaby.firstName,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontSize = nameFontSizeSp.sp,
                                                    lineHeight = (nameFontSizeSp + 3f).sp
                                                ),
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = if (nameFontSizeSp <= 11f) 2 else 1,
                                                overflow = TextOverflow.Ellipsis,
                                                onTextLayout = { result ->
                                                    if (result.hasVisualOverflow && nameFontSizeSp > 11f) {
                                                        nameFontSizeSp = (nameFontSizeSp - 0.5f).coerceAtLeast(11f)
                                                    }
                                                },
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            if (babies.size > 1) {
                                                Icon(
                                                    imageVector = Icons.Rounded.ArrowDropDown,
                                                    contentDescription = "Bebek değiştir",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        IconButton(
                                            onClick = { onEditBabyClick(selectedBaby) },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("edit_baby_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = "Bebek profilini düzenle",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(end = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = selectedBaby.ageSummaryTr(),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 2
                                        )
                                        if (correctedAge != null) {
                                            Text(
                                                text = correctedAge,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2
                                            )
                                        }
                                    }
                                }
                            }

                            if (babies.size > 1) {
                                DropdownMenu(
                                    expanded = showBabyPickerMenu,
                                    onDismissRequest = { showBabyPickerMenu = false }
                                ) {
                                    babies.forEach { babyOption ->
                                        DropdownMenuItem(
                                            text = {
                                                Column {
                                                    Text(
                                                        text = babyOption.firstName,
                                                        fontWeight = if (babyOption.id == selectedBaby.id) FontWeight.Bold else FontWeight.Normal
                                                    )
                                                    Text(
                                                        text = babyOption.ageSummaryTr(),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = if (babyOption.id == selectedBaby.id) {
                                                        Icons.Rounded.CheckCircle
                                                    } else {
                                                        Icons.Rounded.ChildCare
                                                    },
                                                    contentDescription = null
                                                )
                                            },
                                            onClick = {
                                                onSelectBaby(babyOption.id)
                                                showBabyPickerMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    QuickActionTile(
                        label = "Bebek Ekle",
                        icon = Icons.Rounded.Add,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.primary,
                        iconBadgeColor = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, hairlineColor),
                        onClick = onAddBabyClick,
                        modifier = Modifier
                            .width(topActionTileWidth)
                            .fillMaxHeight()
                            .testTag("add_baby_chip")
                    )
                    QuickActionTile(
                        label = "Davet Kodu",
                        icon = Icons.Rounded.QrCode2,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.secondary,
                        iconBadgeColor = MaterialTheme.colorScheme.secondaryContainer,
                        border = BorderStroke(1.dp, hairlineColor),
                        onClick = onJoinInviteClick,
                        modifier = Modifier
                            .width(topActionTileWidth)
                            .fillMaxHeight()
                            .testTag("join_family_chip")
                    )
                }
            }

            if (selectedBaby == null) {
                if (isPhysioAdmin) {
                    item {
                        Surface(
                            onClick = onNavigateToPhysioAsk,
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, hairlineColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_admin_physio_card")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.QuestionAnswer,
                                        contentDescription = "Fizyoterapist Admin Paneli",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "Admin • Fizyoterapiste Sor Paneli",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (pendingPhysioCount > 0) {
                                            "$pendingPhysioCount yanıt bekleyen soru • Toplam $physioQuestionCount soru"
                                        } else {
                                            "Gelen tüm ebeveyn sorularını görüntüleyin ve yanıtlayın ($physioQuestionCount soru)"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(Icons.Rounded.ChevronRight, contentDescription = "Fizyoterapiste Sor panelini aç")
                            }
                        }
                    }
                }
                item {
                    EmptyStateCard(
                        title = "Henüz bebek profili eklenmedi",
                        description = "Yukarıdaki Bebek Ekle veya Davet Kodu butonunu kullanarak bebeğinizin 24 saatlik bakım yörüngesini ve gelişim takibini başlatabilirsiniz.",
                        icon = Icons.Rounded.ChildCare,
                        actionLabel = "Bebek Ekle",
                        onActionClick = onAddBabyClick
                    )
                }
                return@LazyColumn
            }

            // 3. Signature TandemBaby "The Orbit" 24-Hour Radial Clock
            item {
                OrbitDayClockCard(
                    babyName = selectedBaby.firstName,
                    feedings = feedings,
                    sleeps = sleeps,
                    diapers = diapers,
                    isDarkTheme = isDarkTheme
                )
            }

            // 4. TandemBaby "One Tap, Two Taps, Done" + Hold-to-Repeat Quick Action Dock
            item {
                val hasPreviousFeed = feedings.isNotEmpty()
                val activeSleep = sleeps.firstOrNull { it.active }
                SectionHeader(
                    title = "Hızlı Kayıt",
                    subtitle = if (hasPreviousFeed) {
                        "Tek dokunuş • Beslenmeye basılı tutarak son öğünü tekrarla"
                    } else {
                        "Tek dokunuşla günlük bakım kaydı"
                    }
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        label = if (hasPreviousFeed) "Beslenme\n(Basılı tut)" else "Beslenme",
                        icon = Icons.Rounded.LocalDrink,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        iconBadgeColor = MaterialTheme.colorScheme.tertiaryContainer,
                        iconTint = MaterialTheme.colorScheme.tertiary,
                        border = BorderStroke(1.dp, hairlineColor),
                        onClick = { onNavigateToCare(0) },
                        onLongClick = if (hasPreviousFeed) {
                            {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onQuickRepeatLastFeed()
                            }
                        } else null,
                        modifier = Modifier.weight(1f).testTag("quick_feed_button")
                    )
                    QuickActionTile(
                        label = if (activeSleep != null) "Uyandı" else "Uyut",
                        icon = if (activeSleep != null) Icons.Rounded.WbSunny else Icons.Rounded.Bedtime,
                        containerColor = if (activeSleep != null) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        contentColor = if (activeSleep != null) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        iconBadgeColor = if (activeSleep != null) {
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        },
                        iconTint = MaterialTheme.colorScheme.secondary,
                        border = BorderStroke(
                            1.dp,
                            if (activeSleep != null) MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f) else hairlineColor
                        ),
                        onClick = {
                            if (activeSleep != null) onQuickStopSleep(activeSleep) else onQuickStartSleep()
                        },
                        modifier = Modifier.weight(1f).testTag("quick_sleep_button")
                    )
                    QuickActionTile(
                        label = "Bez",
                        icon = Icons.Rounded.BabyChangingStation,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        iconBadgeColor = MaterialTheme.colorScheme.primaryContainer,
                        iconTint = MaterialTheme.colorScheme.primary,
                        border = BorderStroke(1.dp, hairlineColor),
                        onClick = { onNavigateToCare(2) },
                        modifier = Modifier.weight(1f).testTag("quick_diaper_button")
                    )
                    QuickActionTile(
                        label = "Ölçüm",
                        icon = Icons.Rounded.Straighten,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        iconBadgeColor = MaterialTheme.colorScheme.surfaceVariant,
                        iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                        border = BorderStroke(1.dp, hairlineColor),
                        onClick = onNavigateToGrowth,
                        modifier = Modifier.weight(1f).testTag("quick_growth_button")
                    )
                }
            }

            // 5. Daily Summary Cards (Calm Hairline Tiles)
            item {
                val todayFeeds = feedings.filter { it.timestampMillis >= startOfDay }
                val todaySleeps = sleeps.filter { it.startMillis >= startOfDay || it.active }
                val todayDiapers = diapers.filter { it.timestampMillis >= startOfDay }

                val breastMin = todayFeeds.sumOf { it.leftMinutes + it.rightMinutes }
                val bottleMl = todayFeeds.sumOf { it.amountMl }
                val sleepMin = todaySleeps.sumOf { it.durationMinutes }
                val activeSleep = sleeps.firstOrNull { it.active }

                SectionHeader(title = "Bugünkü Özet", subtitle = "Günlük gelişim ve bakım durumu")
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MetricSummaryCard(
                        title = "Beslenme",
                        value = "${todayFeeds.size} öğün",
                        subtitle = buildString {
                            if (breastMin > 0) append("$breastMin dk süt")
                            if (bottleMl > 0) {
                                if (isNotEmpty()) append(" • ")
                                append("$bottleMl ml")
                            }
                            if (isEmpty()) append("Henüz kayıt yok")
                        },
                        icon = Icons.Rounded.Restaurant,
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.tertiary,
                        onClick = { onNavigateToCare(0) },
                        modifier = Modifier.weight(1f)
                    )
                    MetricSummaryCard(
                        title = "Uyku",
                        value = if (activeSleep != null) "Uyuyor" else "${sleepMin / 60}s ${sleepMin % 60}d",
                        subtitle = if (activeSleep != null) "Başlangıç: ${TrDateFormat.time(activeSleep.startMillis)}" else "${todaySleeps.size} uyku kaydı",
                        icon = Icons.Rounded.Bedtime,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.secondary,
                        onClick = { onNavigateToCare(1) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MetricSummaryCard(
                        title = "Bez Değişimi",
                        value = "${todayDiapers.size} kez",
                        subtitle = "Islak: ${todayDiapers.count { it.diaperType == DiaperType.WET.name || it.diaperType == DiaperType.BOTH.name }}",
                        icon = Icons.Rounded.BabyChangingStation,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.primary,
                        onClick = { onNavigateToCare(2) },
                        modifier = Modifier.weight(1f)
                    )
                    val plannedVaccineCount = healths.count {
                        it.recordType == HealthRecordType.VACCINE.name &&
                            it.status == HealthStatus.PLANNED.name
                    }
                    MetricSummaryCard(
                        title = "Aşı Takibi",
                        value = "$plannedVaccineCount planlı",
                        subtitle = if (plannedVaccineCount > 0) "Yaklaşan aşı" else "Takvim güncel",
                        icon = Icons.Rounded.Vaccines,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        onClick = onNavigateToHealth,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 6. Featured Games Spotlight
            item {
                SectionHeader(
                    title = "Gelişim Oyunları",
                    actionLabel = "Tümü",
                    onActionClick = onNavigateToActivities
                )
                Spacer(Modifier.height(8.dp))

                val babyMonth = selectedBaby.correctedMonthsExact().toInt().coerceIn(0, 24)
                val monthGames = remember(babyMonth) { ActivityCatalog.forMonth(babyMonth) }
                val featuredGame = monthGames.firstOrNull()
                Surface(
                    onClick = onNavigateToActivities,
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, hairlineColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_featured_games_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (featuredGame != null) {
                            Image(
                                painter = painterResource(id = activityCoverDrawable(featuredGame.visualKey)),
                                contentDescription = "${featuredGame.title} oyun görseli",
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(18.dp)),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(MaterialTheme.colorScheme.secondaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Toys,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = "Öne Çıkan • $babyMonth. Ay Oyunları",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = "0–24 Ay Gelişim Oyunları",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (featuredGame != null) {
                                    "Öneri: ${featuredGame.title} ve ${monthGames.size} özel etkinlik"
                                } else {
                                    "Yaşa uygun adım adım görselli oyun rehberi"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Oyunlar ekranını aç",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 7. Emekleme & Yürüme (Gelişim Basamakları)
            item {
                SectionHeader(title = "Emekleme & Yürüme")
                Spacer(Modifier.height(8.dp))

                val completedMovementCount = remember(movementRecords) {
                    movementRecords.map { MovementMilestoneType.fromRaw(it.milestoneType) }.distinct().size
                }
                val totalMovementMilestones = MovementMilestoneType.entries.size
                val progressFraction = (completedMovementCount.toFloat() / totalMovementMilestones).coerceIn(0f, 1f)

                Surface(
                    onClick = onNavigateToFirstMoves,
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, hairlineColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_first_moves_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Image(
                            painter = painterResource(
                                id = if (completedMovementCount >= 3 || selectedBaby.correctedMonthsExact() >= 10.0) {
                                    R.drawable.img_first_moves_walking
                                } else {
                                    R.drawable.img_first_moves_crawling
                                }
                            ),
                            contentDescription = "Gelişim Basamakları illüstrasyonu",
                            modifier = Modifier
                                .size(68.dp)
                                .clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Gelişim Basamakları",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Emekleme ve yürüme takibi",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                if (progressFraction > 0f) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(progressFraction)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(50))
                                            .background(MaterialTheme.colorScheme.primary)
                                    )
                                }
                            }
                            Text(
                                text = "$completedMovementCount / $totalMovementMilestones gelişim basamağı",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Gelişim Basamakları modülünü aç",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 8. Informative WHO Growth Chart on Home Screen
            item {
                val latestGrowth = growths.lastOrNull()
                val ageMonths = selectedBaby.correctedMonthsExact()
                SectionHeader(
                    title = "WHO Büyüme Eğrisi",
                    subtitle = if (selectedBaby.premature && selectedBaby.gestationalWeeks < 37L) {
                        "Bilgilendirici grafik • Düzeltilmiş yaş esaslı"
                    } else {
                        "Bilgilendirici grafik • 0–24 Ay WHO referansı"
                    },
                    actionLabel = "Detay",
                    onActionClick = onNavigateToGrowth
                )
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, hairlineColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_who_growth_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(GrowthMetric.entries) { metric ->
                                FilterChip(
                                    selected = selectedGrowthMetric == metric,
                                    onClick = { selectedGrowthMetric = metric },
                                    label = { Text("${metric.labelTr} (${metric.unit})", maxLines = 1) }
                                )
                            }
                        }
                        WhoGrowthCanvasChart(
                            baby = selectedBaby,
                            growths = growths,
                            metric = selectedGrowthMetric
                        )
                        if (latestGrowth != null) {
                            val valNum = when (selectedGrowthMetric) {
                                GrowthMetric.WEIGHT -> latestGrowth.weightKg
                                GrowthMetric.HEIGHT -> latestGrowth.heightCm
                                GrowthMetric.HEAD -> latestGrowth.headCm
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = WhoGrowthStandards.evaluateValue(
                                        metric = selectedGrowthMetric,
                                        gender = BabyGender.fromRaw(selectedBaby.gender),
                                        monthExact = ageMonths,
                                        value = valNum
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                        Text(
                            text = "Grafik bilgilendirme amaçlıdır; tanı yerine geçmez, düzenli hekim kontrolü önerilir.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 9. Günün Gelişim Önerisi
            item {
                val tip = DailyTipsCatalog.tipForAgeMonths(
                    months = selectedBaby.correctedMonthsExact().toInt(),
                    babyName = selectedBaby.firstName
                )
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, hairlineColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.TipsAndUpdates,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Text("Günün Gelişim Önerisi", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = tip,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(
                            onClick = onNavigateToActivities,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text("Yaşa Uygun Oyunları İncele")
                        }
                    }
                }
            }

            // 10. Upcoming Vaccines
            item {
                val upcomingVaccines = healths.filter {
                    it.recordType == HealthRecordType.VACCINE.name && it.status == HealthStatus.PLANNED.name
                }.take(3)

                SectionHeader(
                    title = "Yaklaşan Aşılar",
                    actionLabel = "Tümü",
                    onActionClick = onNavigateToHealth
                )
                Spacer(Modifier.height(8.dp))

                if (upcomingVaccines.isEmpty()) {
                    EmptyStateCard(
                        title = "Planlanmış aşı yok",
                        description = "Aşı Takibi sekmesinden 0–24 ay ulusal aşı takvimini kontrol edebilir veya yeni aşı ekleyebilirsiniz.",
                        icon = Icons.Rounded.Vaccines,
                        actionLabel = "Aşı Takibine Git",
                        onActionClick = onNavigateToHealth
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        upcomingVaccines.forEach { item ->
                            Surface(
                                onClick = onNavigateToHealth,
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, hairlineColor),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Vaccines,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            "${item.subtitle} • ${TrDateFormat.date(item.scheduledMillis)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 11. Fizyoterapiste Sor (Premium Feature) & Modül Kısayolları
            item {
                SectionHeader(title = "Uzman Desteği ve Modüller")
                Spacer(Modifier.height(8.dp))

                Surface(
                    onClick = onNavigateToPhysioAsk,
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (isPremium || isPhysioAdmin) MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f) else hairlineColor
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_physio_ask_card")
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
                                .size(50.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (isPremium || isPhysioAdmin) {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPremium || isPhysioAdmin) Icons.Rounded.QuestionAnswer else Icons.Rounded.Lock,
                                contentDescription = "Fizyoterapiste Sor",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Fizyoterapiste Sor",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(
                                    color = if (isPhysioAdmin || isPremium) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.tertiaryContainer
                                    },
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = when {
                                            isPhysioAdmin -> "Admin"
                                            isPremium -> "Premium Aktif"
                                            else -> "Premium"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isPhysioAdmin || isPremium) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onTertiaryContainer
                                        },
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = when {
                                    isPhysioAdmin -> if (pendingPhysioCount > 0) {
                                        "$pendingPhysioCount yanıt bekleyen soru • Toplam $physioQuestionCount soru"
                                    } else {
                                        "Gelen tüm ebeveyn sorularını inceleyin ve yanıtlayın ($physioQuestionCount soru)"
                                    }
                                    isPremium -> "Çocuk fizyoterapistine hareket gelişimi hakkında soru sorun ($physioQuestionCount soru)"
                                    else -> "Premium üyelik ile çocuk fizyoterapistine bireysel sorularınızı iletin"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Fizyoterapiste Sor ekranını aç",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ModuleNavCard(
                        title = "Anı Defteri",
                        icon = Icons.Rounded.AutoStories,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        iconBadgeColor = MaterialTheme.colorScheme.primaryContainer,
                        iconTint = MaterialTheme.colorScheme.primary,
                        border = BorderStroke(1.dp, hairlineColor),
                        onClick = onNavigateToMemories,
                        modifier = Modifier.weight(1f).testTag("home_memories_card")
                    )
                    ModuleNavCard(
                        title = "Oyunlar",
                        icon = Icons.Rounded.Toys,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        iconBadgeColor = MaterialTheme.colorScheme.secondaryContainer,
                        iconTint = MaterialTheme.colorScheme.secondary,
                        border = BorderStroke(1.dp, hairlineColor),
                        onClick = onNavigateToActivities,
                        modifier = Modifier.weight(1f).testTag("home_activities_card")
                    )
                    ModuleNavCard(
                        title = "Rapor PDF",
                        icon = Icons.Rounded.PictureAsPdf,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        iconBadgeColor = MaterialTheme.colorScheme.tertiaryContainer,
                        iconTint = MaterialTheme.colorScheme.tertiary,
                        border = BorderStroke(1.dp, hairlineColor),
                        onClick = onNavigateToReports,
                        modifier = Modifier.weight(1f).testTag("home_reports_card")
                    )
                    ModuleNavCard(
                        title = if (isPremium) "Premium ✓" else "Premium",
                        icon = Icons.Rounded.WorkspacePremium,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        iconBadgeColor = MaterialTheme.colorScheme.surfaceVariant,
                        iconTint = if (isPremium) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        border = BorderStroke(1.dp, hairlineColor),
                        onClick = onNavigateToPremium,
                        modifier = Modifier.weight(1f).testTag("home_premium_card")
                    )
                }
            }

            // 12. Recent Activities Timeline with Orbit-matched color dots
            item {
                SectionHeader(title = "Son Aktiviteler")
                Spacer(Modifier.height(8.dp))
                val feedColor = if (isDarkTheme) OrbitFeedNight else OrbitFeedDay
                val sleepColor = if (isDarkTheme) OrbitSleepNight else OrbitSleepDay
                val diaperColor = if (isDarkTheme) OrbitDiaperNight else OrbitDiaperDay

                val recentEvents = remember(feedings, sleeps, diapers, feedColor, sleepColor, diaperColor) {
                    val items = mutableListOf<RecentTimelineRow>()
                    feedings.take(4).forEach { f ->
                        val type = FeedingType.fromRaw(f.feedingType).labelTr
                        val detail = when (f.feedingType) {
                            FeedingType.BREAST.name -> "${f.leftMinutes + f.rightMinutes} dk"
                            FeedingType.BOTTLE.name -> "${f.amountMl} ml"
                            else -> f.foodName.ifBlank { "Ek gıda" }
                        }
                        items.add(RecentTimelineRow(f.timestampMillis, "Beslenme ($type)", detail, feedColor))
                    }
                    sleeps.take(4).forEach { s ->
                        val label = if (s.active) "Uyku devam ediyor" else "${s.durationMinutes} dk"
                        items.add(RecentTimelineRow(s.startMillis, SleepType.fromRaw(s.sleepType).labelTr, label, sleepColor))
                    }
                    diapers.take(4).forEach { d ->
                        items.add(RecentTimelineRow(d.timestampMillis, "Bez Değişimi", DiaperType.fromRaw(d.diaperType).labelTr, diaperColor))
                    }
                    items.sortedByDescending { it.timestampMillis }.take(6)
                }

                if (recentEvents.isEmpty()) {
                    EmptyStateCard(
                        title = "Henüz aktivite kaydı yok",
                        description = "Yukarıdaki hızlı kayıt butonlarıyla ilk beslenme, uyku veya bez kaydınızı oluşturun.",
                        icon = Icons.Rounded.History
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, hairlineColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            recentEvents.forEachIndexed { idx, row ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(row.dotColor)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(row.title, style = MaterialTheme.typography.titleSmall)
                                        Text(row.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(
                                        TrDateFormat.dateTime(row.timestampMillis),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (idx < recentEvents.lastIndex) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class RecentTimelineRow(
    val timestampMillis: Long,
    val title: String,
    val detail: String,
    val dotColor: Color
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconBadgeColor: Color = contentColor.copy(alpha = 0.14f),
    iconTint: Color = contentColor,
    border: BorderStroke? = null,
    onLongClick: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier
            .heightIn(min = 84.dp)
            .clip(RoundedCornerShape(20.dp))
            .then(
                if (onLongClick != null) {
                    Modifier.combinedClickable(
                        onClick = onClick,
                        onLongClick = onLongClick
                    )
                } else {
                    Modifier.clickable(onClick = onClick)
                }
            ),
        color = containerColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(20.dp),
        border = border
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(iconBadgeColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = iconTint, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ModuleNavCard(
    title: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    iconBadgeColor: Color,
    iconTint: Color,
    border: BorderStroke?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    QuickActionTile(
        label = title,
        icon = icon,
        containerColor = containerColor,
        contentColor = contentColor,
        iconBadgeColor = iconBadgeColor,
        iconTint = iconTint,
        border = border,
        onClick = onClick,
        modifier = modifier
    )
}
