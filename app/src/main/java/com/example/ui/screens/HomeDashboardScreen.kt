package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DiaperEntity
import com.example.data.local.FeedingEntity
import com.example.data.local.GrowthEntity
import com.example.data.local.HealthEntity
import com.example.data.local.MovementRecordEntity
import com.example.data.local.SleepEntity
import com.example.domain.*
import com.example.ui.components.*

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
    leapSnapshot: LeapCalendarSnapshot? = null,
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
    onNavigateToLeapCalendar: () -> Unit = {},
    onQuickStartSleep: () -> Unit,
    onQuickStopSleep: (SleepEntity) -> Unit,
    onQuickRepeatLastFeed: () -> Unit = {}
) {
    var showBabyPickerMenu by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    val hairlineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val topActionTileWidth = ((maxWidth - 32.dp - 24.dp) / 4.6f).coerceIn(60.dp, 74.dp)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Calm Top Bar
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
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
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = onNavigateToPremium,
                                shape = CircleShape,
                                color = if (isPremium) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else if (!isDarkTheme) {
                                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                border = BorderStroke(1.dp, hairlineColor),
                                modifier = Modifier
                                    .size(42.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("home_premium_icon_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.WorkspacePremium,
                                        contentDescription = if (isPremium) "Premium Üyelik Aktif" else "Premium'a Geç",
                                        tint = if (isPremium) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                            Surface(
                                onClick = onToggleTheme,
                                shape = CircleShape,
                                color = if (!isDarkTheme) {
                                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                border = BorderStroke(1.dp, hairlineColor),
                                modifier = Modifier
                                    .size(42.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("home_theme_toggle_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    AnimatedContent(targetState = isDarkTheme, label = "home_theme_icon") { dark ->
                                        Icon(
                                            imageVector = if (dark) Icons.Rounded.LightMode else Icons.Rounded.NightsStay,
                                            contentDescription = if (dark) "Gündüz temasına geç" else "Fısıltı (gece) moduna geç",
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                            }
                            Surface(
                                onClick = onNavigateToSettings,
                                shape = CircleShape,
                                color = if (!isDarkTheme) {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                border = BorderStroke(1.dp, hairlineColor),
                                modifier = Modifier
                                    .size(42.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("home_settings_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Settings,
                                        contentDescription = "Ayarlar ve Bildirimler",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(19.dp)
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
                                    .heightIn(min = 78.dp)
                                    .testTag("home_baby_profile_empty")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primaryContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Rounded.ChildCare,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(15.dp)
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
                                    Spacer(Modifier.height(3.dp))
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
                            val profileCardBg = if (!isDarkTheme) {
                                lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.primaryContainer, 0.42f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = profileCardBg,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight()
                                    .heightIn(min = 78.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable(enabled = babies.size > 1) { showBabyPickerMenu = true }
                                    .testTag("home_baby_profile_card")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .then(
                                            if (!isDarkTheme) {
                                                Modifier.background(
                                                    Brush.linearGradient(
                                                        colors = listOf(
                                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                                            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.28f)
                                                        )
                                                    )
                                                )
                                            } else Modifier
                                        )
                                ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 8.dp),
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
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primaryContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.ChildCare,
                                                contentDescription = selectedBaby.firstName,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(15.dp)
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
                                                modifier = Modifier.size(17.dp)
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
                        containerColor = if (!isDarkTheme) {
                            lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.primaryContainer, 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        contentColor = MaterialTheme.colorScheme.primary,
                        iconBadgeColor = if (!isDarkTheme) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                        onClick = onAddBabyClick,
                        modifier = Modifier
                            .width(topActionTileWidth)
                            .fillMaxHeight()
                            .testTag("add_baby_chip")
                    )
                    QuickActionTile(
                        label = "Davet Kodu",
                        icon = Icons.Rounded.QrCode2,
                        containerColor = if (!isDarkTheme) {
                            lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.secondaryContainer, 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        contentColor = MaterialTheme.colorScheme.secondary,
                        iconBadgeColor = if (!isDarkTheme) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.secondaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)),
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
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.QuestionAnswer,
                                        contentDescription = "Uzm. Fizyoterapist Admin Paneli",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "Admin • Uzm. Fizyoterapiste Sor Paneli",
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
                                Icon(Icons.Rounded.ChevronRight, contentDescription = "Uzm. Fizyoterapiste Sor panelini aç")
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

            // 3. Compact 24-Hour Orbit Clock
            item {
                OrbitDayClockCard(
                    babyName = selectedBaby.firstName,
                    babyGender = BabyGender.fromRaw(selectedBaby.gender),
                    feedings = feedings,
                    sleeps = sleeps,
                    diapers = diapers,
                    isDarkTheme = isDarkTheme
                )
            }

            // 4. Hızlı Kayıt (4 boxed tiles)
            item {
                val hasPreviousFeed = feedings.isNotEmpty()
                val activeSleep = sleeps.firstOrNull { it.active }
                SectionHeader(
                    title = "Hızlı Kayıt",
                    subtitle = if (hasPreviousFeed) {
                        "Tek dokunuş • Beslenmeye basılı tutarak tekrarla"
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
                        label = "Beslenme",
                        icon = Icons.Rounded.LocalDrink,
                        containerColor = if (!isDarkTheme) {
                            lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.tertiaryContainer, 0.55f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        iconBadgeColor = if (!isDarkTheme) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.tertiaryContainer,
                        iconTint = MaterialTheme.colorScheme.tertiary,
                        border = BorderStroke(1.dp, if (!isDarkTheme) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.25f) else hairlineColor),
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
                        } else if (!isDarkTheme) {
                            lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.secondaryContainer, 0.55f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        contentColor = if (activeSleep != null) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        iconBadgeColor = if (activeSleep != null) {
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                        } else if (!isDarkTheme) {
                            MaterialTheme.colorScheme.surface
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        },
                        iconTint = MaterialTheme.colorScheme.secondary,
                        border = BorderStroke(
                            1.dp,
                            if (activeSleep != null) MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
                            else if (!isDarkTheme) MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)
                            else hairlineColor
                        ),
                        onClick = {
                            if (activeSleep != null) onQuickStopSleep(activeSleep) else onQuickStartSleep()
                        },
                        modifier = Modifier.weight(1f).testTag("quick_sleep_button")
                    )
                    QuickActionTile(
                        label = "Bez",
                        icon = Icons.Rounded.BabyChangingStation,
                        containerColor = if (!isDarkTheme) {
                            lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.primaryContainer, 0.55f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        iconBadgeColor = if (!isDarkTheme) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primaryContainer,
                        iconTint = MaterialTheme.colorScheme.primary,
                        border = BorderStroke(1.dp, if (!isDarkTheme) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f) else hairlineColor),
                        onClick = { onNavigateToCare(2) },
                        modifier = Modifier.weight(1f).testTag("quick_diaper_button")
                    )
                    QuickActionTile(
                        label = "Ölçüm",
                        icon = Icons.Rounded.Straighten,
                        containerColor = if (!isDarkTheme) {
                            lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surfaceVariant, 0.65f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        iconBadgeColor = if (!isDarkTheme) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant,
                        iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                        border = BorderStroke(1.dp, hairlineColor),
                        onClick = onNavigateToGrowth,
                        modifier = Modifier.weight(1f).testTag("quick_growth_button")
                    )
                }
            }

            // 5. Tüm Ana Sayfa Modülleri — Hızlı Kayıt formatında kutulu menüler (çakışma yok, başka kart yok)
            item {
                val plannedVaccineCount = healths.count {
                    it.recordType == HealthRecordType.VACCINE.name &&
                        it.status == HealthStatus.PLANNED.name
                }
                val completedMovementCount = remember(movementRecords) {
                    movementRecords.map { MovementMilestoneType.fromRaw(it.milestoneType) }.distinct().size
                }
                val latestGrowth = growths.lastOrNull()

                SectionHeader(
                    title = "Modüller & Gelişim",
                    subtitle = "Tüm özelliklere tek dokunuşla ulaşın"
                )
                Spacer(Modifier.height(8.dp))

                // Row 1: Gelişim Oyunları, Anı Defteri, Rapor PDF, Premium
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        label = "Gelişim Oyunları",
                        icon = Icons.Rounded.Toys,
                        containerColor = if (!isDarkTheme) {
                            lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.secondaryContainer, 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        iconBadgeColor = if (!isDarkTheme) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.secondaryContainer,
                        iconTint = MaterialTheme.colorScheme.secondary,
                        border = BorderStroke(1.dp, if (!isDarkTheme) MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f) else hairlineColor),
                        onClick = onNavigateToActivities,
                        modifier = Modifier.weight(1f).testTag("home_activities_card")
                    )
                    QuickActionTile(
                        label = "Anı Defteri",
                        icon = Icons.Rounded.AutoStories,
                        containerColor = if (!isDarkTheme) {
                            lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.primaryContainer, 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        iconBadgeColor = if (!isDarkTheme) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primaryContainer,
                        iconTint = MaterialTheme.colorScheme.primary,
                        border = BorderStroke(1.dp, if (!isDarkTheme) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f) else hairlineColor),
                        onClick = onNavigateToMemories,
                        modifier = Modifier.weight(1f).testTag("home_memories_card")
                    )
                    QuickActionTile(
                        label = "Rapor PDF",
                        icon = Icons.Rounded.PictureAsPdf,
                        containerColor = if (!isDarkTheme) {
                            lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.tertiaryContainer, 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        iconBadgeColor = if (!isDarkTheme) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.tertiaryContainer,
                        iconTint = MaterialTheme.colorScheme.tertiary,
                        border = BorderStroke(1.dp, if (!isDarkTheme) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.22f) else hairlineColor),
                        onClick = onNavigateToReports,
                        modifier = Modifier.weight(1f).testTag("home_reports_card")
                    )
                    QuickActionTile(
                        label = if (isPremium) "Premium ✓" else "Premium",
                        icon = Icons.Rounded.WorkspacePremium,
                        containerColor = if (isPremium) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                        } else if (!isDarkTheme) {
                            lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surfaceVariant, 0.6f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        iconBadgeColor = if (!isDarkTheme) MaterialTheme.colorScheme.surface else if (isPremium) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        iconTint = if (isPremium) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                        border = BorderStroke(
                            1.dp,
                            if (isPremium) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else hairlineColor
                        ),
                        onClick = onNavigateToPremium,
                        modifier = Modifier.weight(1f).testTag("home_premium_card")
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Row 2: Gelişim Basamakları, WHO Büyüme, Aşı Takibi, Uzm. Fizyoterapiste Sor
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        label = "Gelişim (${completedMovementCount}/${MovementMilestoneType.entries.size})",
                        icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                        containerColor = if (!isDarkTheme) {
                            lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.primaryContainer, 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        iconBadgeColor = if (!isDarkTheme) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primaryContainer,
                        iconTint = MaterialTheme.colorScheme.primary,
                        border = BorderStroke(1.dp, if (!isDarkTheme) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f) else hairlineColor),
                        onClick = onNavigateToFirstMoves,
                        modifier = Modifier.weight(1f).fillMaxHeight().testTag("home_first_moves_card")
                    )
                    QuickActionTile(
                        label = if (latestGrowth != null) "WHO ${latestGrowth.weightKg}kg" else "WHO Büyüme",
                        icon = Icons.AutoMirrored.Rounded.ShowChart,
                        containerColor = if (!isDarkTheme) {
                            lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.secondaryContainer, 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        iconBadgeColor = if (!isDarkTheme) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.secondaryContainer,
                        iconTint = MaterialTheme.colorScheme.secondary,
                        border = BorderStroke(1.dp, if (!isDarkTheme) MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f) else hairlineColor),
                        onClick = onNavigateToGrowth,
                        modifier = Modifier.weight(1f).fillMaxHeight().testTag("home_who_growth_card")
                    )
                    QuickActionTile(
                        label = if (plannedVaccineCount > 0) "Aşı ($plannedVaccineCount)" else "Aşı Takibi",
                        icon = Icons.Rounded.Vaccines,
                        containerColor = if (!isDarkTheme) {
                            lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.tertiaryContainer, 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        iconBadgeColor = if (!isDarkTheme) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.tertiaryContainer,
                        iconTint = MaterialTheme.colorScheme.tertiary,
                        border = BorderStroke(1.dp, if (!isDarkTheme) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.22f) else hairlineColor),
                        onClick = onNavigateToHealth,
                        modifier = Modifier.weight(1f).fillMaxHeight().testTag("home_vaccines_card")
                    )
                    QuickActionTile(
                        label = if (isPhysioAdmin && pendingPhysioCount > 0) {
                            "Uzm. Fizyoterapist ($pendingPhysioCount)"
                        } else {
                            "Uzm. Fizyoterapiste Sor"
                        },
                        icon = if (isPremium || isPhysioAdmin) Icons.Rounded.QuestionAnswer else Icons.Rounded.Lock,
                        containerColor = if (!isDarkTheme) {
                            lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.secondaryContainer, 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        iconBadgeColor = if (!isDarkTheme) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.secondaryContainer,
                        iconTint = MaterialTheme.colorScheme.secondary,
                        border = BorderStroke(1.dp, if (!isDarkTheme) MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f) else hairlineColor),
                        onClick = onNavigateToPhysioAsk,
                        modifier = Modifier.weight(1f).fillMaxHeight().testTag("home_physio_ask_card")
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Atak Takvimi Kartı
                val currentLeap = leapSnapshot?.currentStage
                val upcomingLeap = leapSnapshot?.upcomingStage
                val leapSubtitle = when {
                    currentLeap != null -> "Şu anki dönem: ${currentLeap.stage.titleTr} (~${currentLeap.daysRemainingInPeriod} gün)"
                    upcomingLeap != null -> "Yaklaşan: ${upcomingLeap.stage.titleTr} (${upcomingLeap.daysUntilStart} gün kaldı)"
                    else -> "0–24 ay gelişim dönemleri ve akıllı bildirim takvimi"
                }
                val leapBadgeText = when {
                    currentLeap != null -> "Şu An Aktif"
                    upcomingLeap != null -> "${upcomingLeap.daysUntilStart} gün"
                    else -> "Takvim"
                }
                val leapContainerBg = if (!isDarkTheme) {
                    lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.primaryContainer, 0.42f)
                } else {
                    MaterialTheme.colorScheme.surface
                }
                Surface(
                    onClick = onNavigateToLeapCalendar,
                    shape = RoundedCornerShape(20.dp),
                    color = leapContainerBg,
                    border = BorderStroke(
                        1.dp,
                        if (currentLeap != null) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else hairlineColor
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("home_leap_calendar_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    if (!isDarkTheme) MaterialTheme.colorScheme.surface
                                    else MaterialTheme.colorScheme.primaryContainer
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = "Atak Takvimi",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Atak Takvimi",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = leapSubtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (currentLeap != null) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer
                            }
                        ) {
                            Text(
                                text = leapBadgeText,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (currentLeap != null) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                },
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Atak Takvimini aç",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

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
            .heightIn(min = 82.dp)
            .clip(RoundedCornerShape(18.dp))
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
        shape = RoundedCornerShape(18.dp),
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
            val isCompactLabel = label.length > 18
            Text(
                text = label,
                style = if (isCompactLabel) {
                    MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.5.sp,
                        lineHeight = 11.sp
                    )
                } else {
                    MaterialTheme.typography.labelSmall
                },
                fontWeight = FontWeight.SemiBold,
                maxLines = if (isCompactLabel) 3 else 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}
