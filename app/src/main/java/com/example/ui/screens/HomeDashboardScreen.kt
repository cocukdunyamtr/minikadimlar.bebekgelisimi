package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.layout.ContentScale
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
    onQuickStopSleep: (SleepEntity) -> Unit
) {
    var selectedGrowthMetric by remember { mutableStateOf(GrowthMetric.WEIGHT) }
    var showBabyPickerMenu by remember { mutableStateOf(false) }
    val startOfDay = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val topActionTileWidth = ((maxWidth - 32.dp - 24.dp) / 4.6f).coerceIn(60.dp, 74.dp)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
        // Top Header & Quick Actions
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
                    Text(
                        text = "Minik Adımlar",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilledTonalIconButton(
                            onClick = onNavigateToPremium,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("home_premium_icon_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = if (isPremium) "Premium Üyelik Aktif" else "Premium'a Geç",
                                tint = if (isPremium) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("home_theme_toggle_button")
                        ) {
                            AnimatedContent(targetState = isDarkTheme, label = "home_theme_icon") { dark ->
                                Icon(
                                    imageVector = if (dark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                    contentDescription = if (dark) "Açık temaya geç" else "Koyu temaya geç",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        IconButton(
                            onClick = onNavigateToSettings,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("home_settings_button")
                        ) {
                            Icon(Icons.Rounded.Settings, contentDescription = "Ayarlar ve Bildirimler")
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Günlük Bakım ve Gelişim Paneli",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        modifier = Modifier.weight(1f)
                    )
                    SyncBadge(isSyncing = isSyncing, onClick = onSyncNow)
                }
            }
        }

        // Baby Profile (left of Bebek Ekle) + Bebek Ekle + Davet Kodu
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
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight()
                                .heightIn(min = 84.dp)
                                .testTag("home_baby_profile_empty")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.surface),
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
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight()
                                .heightIn(min = 84.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable(enabled = babies.size > 1) { showBabyPickerMenu = true }
                                .testTag("home_baby_profile_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 10.dp, end = 2.dp, top = 6.dp, bottom = 8.dp),
                                verticalArrangement = Arrangement.Center
                            ) {
                                var nameFontSizeSp by remember(selectedBaby.id, selectedBaby.firstName) {
                                    mutableFloatStateOf(14f)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ChildCare,
                                            contentDescription = selectedBaby.firstName,
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = selectedBaby.firstName,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontSize = nameFontSizeSp.sp,
                                                lineHeight = (nameFontSizeSp + 2f).sp
                                            ),
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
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
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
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
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(end = 6.dp),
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
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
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
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    onClick = onAddBabyClick,
                    modifier = Modifier
                        .width(topActionTileWidth)
                        .fillMaxHeight()
                        .testTag("add_baby_chip")
                )
                QuickActionTile(
                    label = "Davet Kodu",
                    icon = Icons.Rounded.QrCode2,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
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
                    ElevatedCard(
                        onClick = onNavigateToPhysioAsk,
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        ),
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
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.QuestionAnswer,
                                    contentDescription = "Fizyoterapist Admin Paneli",
                                    tint = MaterialTheme.colorScheme.onPrimary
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
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            Icon(Icons.Rounded.ChevronRight, contentDescription = "Fizyoterapiste Sor panelini aç")
                        }
                    }
                }
            }
            item {
                ElevatedCard(
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Henüz bebek profili eklenmedi",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Yukarıdaki Bebek Ekle veya Davet Kodu butonunu kullanarak bebeğinizin gelişim takibini başlatabilirsiniz.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            return@LazyColumn
        }

        // Featured Games Spotlight (front and center)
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
            ElevatedCard(
                onClick = onNavigateToActivities,
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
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
                                .size(74.dp)
                                .clip(RoundedCornerShape(18.dp)),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(74.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Toys,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                        ) {
                            Text(
                                text = "Öne Çıkan • $babyMonth. Ay Oyunları",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = "0–24 Ay Gelişim Oyunları",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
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
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "Oyunlar ekranını aç",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        // "Emekleme & Yürüme" moved directly below "0–24 Ay Gelişim Oyunları"
        item {
            SectionHeader(title = "Emekleme & Yürüme")
            Spacer(Modifier.height(8.dp))

            val completedMovementCount = remember(movementRecords) {
                movementRecords.map { MovementMilestoneType.fromRaw(it.milestoneType) }.distinct().size
            }
            val totalMovementMilestones = MovementMilestoneType.entries.size
            val progressFraction = (completedMovementCount.toFloat() / totalMovementMilestones).coerceIn(0f, 1f)

            ElevatedCard(
                onClick = onNavigateToFirstMoves,
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_first_moves_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Emekleme ve yürüme takibi",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.72f))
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
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "Gelişim Basamakları modülünü aç",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        // Quick Action Buttons
        item {
            SectionHeader(title = "Hızlı Kayıt", subtitle = "Tek dokunuşla günlük takip")
            Spacer(Modifier.height(8.dp))
            val activeSleep = sleeps.firstOrNull { it.active }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile(
                    label = "Beslenme",
                    icon = Icons.Rounded.LocalDrink,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    onClick = { onNavigateToCare(0) },
                    modifier = Modifier.weight(1f).testTag("quick_feed_button")
                )
                QuickActionTile(
                    label = if (activeSleep != null) "Uyandı" else "Uyut",
                    icon = if (activeSleep != null) Icons.Rounded.WbSunny else Icons.Rounded.Bedtime,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    onClick = {
                        if (activeSleep != null) onQuickStopSleep(activeSleep) else onQuickStartSleep()
                    },
                    modifier = Modifier.weight(1f).testTag("quick_sleep_button")
                )
                QuickActionTile(
                    label = "Bez",
                    icon = Icons.Rounded.BabyChangingStation,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    onClick = { onNavigateToCare(2) },
                    modifier = Modifier.weight(1f).testTag("quick_diaper_button")
                )
                QuickActionTile(
                    label = "Ölçüm",
                    icon = Icons.Rounded.Straighten,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    onClick = onNavigateToGrowth,
                    modifier = Modifier.weight(1f).testTag("quick_growth_button")
                )
            }
        }

        // Daily Summary Cards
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
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    onClick = { onNavigateToCare(0) },
                    modifier = Modifier.weight(1f)
                )
                MetricSummaryCard(
                    title = "Uyku",
                    value = if (activeSleep != null) "Uyuyor" else "${sleepMin / 60}s ${sleepMin % 60}d",
                    subtitle = if (activeSleep != null) "Başlangıç: ${TrDateFormat.time(activeSleep.startMillis)}" else "${todaySleeps.size} uyku kaydı",
                    icon = Icons.Rounded.Bedtime,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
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
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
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

        // Informative WHO Growth Chart on Home Screen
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
            ElevatedCard(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_who_growth_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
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

        // Günün Gelişim Önerisi
        item {
            val tip = DailyTipsCatalog.tipForAgeMonths(
                months = selectedBaby.correctedMonthsExact().toInt(),
                babyName = selectedBaby.firstName
            )
            ElevatedCard(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.TipsAndUpdates, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Günün Gelişim Önerisi", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = tip,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(onClick = onNavigateToActivities) {
                        Text("Yaşa Uygun Oyunları İncele")
                    }
                }
            }
        }

        // Upcoming Vaccines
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
                        ElevatedCard(
                            onClick = onNavigateToHealth,
                            shape = RoundedCornerShape(18.dp),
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

        // Fizyoterapiste Sor (Premium Feature) & Modül Kısayolları
        item {
            SectionHeader(title = "Uzman Desteği ve Modüller")
            Spacer(Modifier.height(8.dp))

            ElevatedCard(
                onClick = onNavigateToPhysioAsk,
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = if (isPremium || isPhysioAdmin) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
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
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPremium || isPhysioAdmin) Icons.Rounded.QuestionAnswer else Icons.Rounded.Lock,
                            contentDescription = "Fizyoterapiste Sor",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp)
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
                        contentDescription = "Fizyoterapiste Sor ekranını aç"
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ModuleNavCard(
                    title = "Anı Defteri",
                    icon = Icons.Rounded.AutoStories,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    onClick = onNavigateToMemories,
                    modifier = Modifier.weight(1f).testTag("home_memories_card")
                )
                ModuleNavCard(
                    title = "Oyunlar",
                    icon = Icons.Rounded.Toys,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    onClick = onNavigateToActivities,
                    modifier = Modifier.weight(1f).testTag("home_activities_card")
                )
                ModuleNavCard(
                    title = "Rapor PDF",
                    icon = Icons.Rounded.PictureAsPdf,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    onClick = onNavigateToReports,
                    modifier = Modifier.weight(1f).testTag("home_reports_card")
                )
                ModuleNavCard(
                    title = if (isPremium) "Premium ✓" else "Premium",
                    icon = Icons.Rounded.WorkspacePremium,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    onClick = onNavigateToPremium,
                    modifier = Modifier.weight(1f).testTag("home_premium_card")
                )
            }
        }

        // Recent Activities
        item {
            SectionHeader(title = "Son Aktiviteler")
            Spacer(Modifier.height(8.dp))
            val recentEvents = remember(feedings, sleeps, diapers) {
                val items = mutableListOf<Triple<Long, String, String>>()
                feedings.take(4).forEach { f ->
                    val type = FeedingType.fromRaw(f.feedingType).labelTr
                    val detail = when (f.feedingType) {
                        FeedingType.BREAST.name -> "${f.leftMinutes + f.rightMinutes} dk"
                        FeedingType.BOTTLE.name -> "${f.amountMl} ml"
                        else -> f.foodName.ifBlank { "Ek gıda" }
                    }
                    items.add(Triple(f.timestampMillis, "Beslenme ($type)", detail))
                }
                sleeps.take(4).forEach { s ->
                    val label = if (s.active) "Uyku devam ediyor" else "${s.durationMinutes} dk"
                    items.add(Triple(s.startMillis, SleepType.fromRaw(s.sleepType).labelTr, label))
                }
                diapers.take(4).forEach { d ->
                    items.add(Triple(d.timestampMillis, "Bez Değişimi", DiaperType.fromRaw(d.diaperType).labelTr))
                }
                items.sortedByDescending { it.first }.take(6)
            }

            if (recentEvents.isEmpty()) {
                EmptyStateCard(
                    title = "Henüz aktivite kaydı yok",
                    description = "Yukarıdaki hızlı kayıt butonlarıyla ilk beslenme, uyku veya bez kaydınızı oluşturun.",
                    icon = Icons.Rounded.History
                )
            } else {
                ElevatedCard(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        recentEvents.forEachIndexed { idx, (timeMs, title, detail) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(title, style = MaterialTheme.typography.titleSmall)
                                    Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    TrDateFormat.dateTime(timeMs),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (idx < recentEvents.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                            }
                        }
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    border: BorderStroke? = null
) {
    Surface(
        modifier = modifier
            .heightIn(min = 78.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        color = containerColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(18.dp),
        border = border
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(4.dp))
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
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    QuickActionTile(
        label = title,
        icon = icon,
        containerColor = containerColor,
        contentColor = contentColor,
        onClick = onClick,
        modifier = modifier
    )
}
