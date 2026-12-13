package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.MovementRecordEntity
import com.example.domain.ActivityCatalog
import com.example.domain.ActivityCategory
import com.example.domain.BabyActivityGuide
import com.example.domain.BabyProfile
import com.example.domain.MovementMilestoneType
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ZoomableGameIllustration
import com.example.ui.components.activityCoverDrawable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GamesScreen(
    selectedBaby: BabyProfile?,
    movementRecords: List<MovementRecordEntity>,
    onAddMovementRecord: (MovementMilestoneType, Long, String) -> Unit,
    onInspectGame: () -> Unit = {}
) {
    val babyCurrentMonth = selectedBaby?.correctedMonthsExact()?.toInt()?.coerceIn(0, 24)
    var selectedMonth by remember(selectedBaby?.id) {
        mutableIntStateOf(babyCurrentMonth ?: 0)
    }
    var showDevelopmentTab by remember { mutableStateOf(false) }
    var filterCategory by remember { mutableStateOf<ActivityCategory?>(null) }
    var activeGuideGame by remember { mutableStateOf<BabyActivityGuide?>(null) }
    var showAddMovementDialog by remember { mutableStateOf(false) }
    var preselectedMilestone by remember { mutableStateOf<MovementMilestoneType?>(null) }

    val monthListState = rememberLazyListState()
    LaunchedEffect(selectedMonth, showDevelopmentTab) {
        if (!showDevelopmentTab) {
            monthListState.animateScrollToItem((selectedMonth - 1).coerceAtLeast(0))
        }
    }

    if (showAddMovementDialog) {
        MovementRecordEditorDialog(
            initialRecord = null,
            preselectedMilestone = preselectedMilestone,
            onDismiss = {
                showAddMovementDialog = false
                preselectedMilestone = null
            },
            onSave = { milestone, dateMs, note ->
                onAddMovementRecord(milestone, dateMs, note)
                showAddMovementDialog = false
                preselectedMilestone = null
            }
        )
    }

    activeGuideGame?.let { guide ->
        GameStepPlayerBottomSheet(
            act = guide,
            onDismiss = { activeGuideGame = null }
        )
    }

    val monthGames = remember(selectedMonth) {
        ActivityCatalog.forMonth(selectedMonth)
    }
    val filteredGames = remember(monthGames, filterCategory) {
        if (filterCategory == null) monthGames else monthGames.filter { it.category == filterCategory }
    }

    val hairlineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)

    Column(modifier = Modifier.fillMaxSize()) {
        // Sleek Compact Control Header (No Search Bar)
        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, hairlineColor),
            tonalElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (selectedBaby != null) {
                                "${selectedBaby.firstName} • Oyunlar"
                            } else {
                                "0–24 Ay Oyunlar"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (showDevelopmentTab) {
                                "Hareket basamakları ve motor gelişim takvimi"
                            } else {
                                "$selectedMonth. Ay • ${filteredGames.size} rehberli etkinlik"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (!showDevelopmentTab && babyCurrentMonth != null && selectedMonth != babyCurrentMonth) {
                        AssistChip(
                            onClick = { selectedMonth = babyCurrentMonth },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.MyLocation,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                            },
                            label = { Text("$babyCurrentMonth. Aya Dön") },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }

                // Segmented Mode Toggle (Oyunlar vs Gelişim Yolculuğu)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val gamesSelected = !showDevelopmentTab
                        Surface(
                            onClick = {
                                showDevelopmentTab = false
                                filterCategory = null
                            },
                            shape = RoundedCornerShape(11.dp),
                            color = if (gamesSelected) MaterialTheme.colorScheme.surface else Color.Transparent,
                            border = if (gamesSelected) BorderStroke(1.dp, hairlineColor) else null,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 38.dp)
                                .testTag("games_category_chip_all")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Toys,
                                    contentDescription = null,
                                    tint = if (gamesSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Oyunlar (${monthGames.size})",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (gamesSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (gamesSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        val devSelected = showDevelopmentTab
                        Surface(
                            onClick = { showDevelopmentTab = true },
                            shape = RoundedCornerShape(11.dp),
                            color = if (devSelected) MaterialTheme.colorScheme.surface else Color.Transparent,
                            border = if (devSelected) BorderStroke(1.dp, hairlineColor) else null,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 38.dp)
                                .testTag("games_category_chip_development")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                                    contentDescription = null,
                                    tint = if (devSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Gelişim Yolculuğu",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (devSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (devSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                if (!showDevelopmentTab) {
                    // Sticky 0-24 Month Selector Ribbon
                    LazyRow(
                        state = monthListState,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(ActivityCatalog.monthsRange.toList()) { month ->
                            val isBabyMonth = babyCurrentMonth == month
                            val isSelected = selectedMonth == month
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedMonth = month },
                                leadingIcon = if (isBabyMonth) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = "Bebeğin mevcut ayı",
                                            modifier = Modifier.size(FilterChipDefaults.IconSize)
                                        )
                                    }
                                } else null,
                                label = {
                                    Text(
                                        text = "$month. Ay",
                                        fontWeight = if (isSelected || isBabyMonth) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("games_month_chip_$month")
                            )
                        }
                    }

                    // Category Pills
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = filterCategory == null,
                                onClick = { filterCategory = null },
                                label = { Text("Tümü") },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            )
                        }
                        items(ActivityCategory.entries) { cat ->
                            val count = monthGames.count { it.category == cat }
                            FilterChip(
                                selected = filterCategory == cat,
                                onClick = {
                                    filterCategory = if (filterCategory == cat) null else cat
                                },
                                label = { Text("${cat.labelTr} ($count)") },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("games_category_chip_${cat.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        }

        if (showDevelopmentTab) {
            if (selectedBaby == null) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyStateCard(
                        title = "Bebek Profili Seçilmedi",
                        description = "Gelişim basamakları ve hareket yolculuğunu görmek için önce Ana Sayfadan bebek profili seçin veya ekleyin.",
                        icon = Icons.AutoMirrored.Rounded.DirectionsWalk
                    )
                }
            } else {
                val recordsByType = remember(movementRecords) {
                    movementRecords
                        .sortedBy { it.achievedDateMillis }
                        .associate {
                            MovementMilestoneType.fromRaw(it.milestoneType) to (it.achievedDateMillis to it.parentNote)
                        }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    JourneyAndRoadmapTab(
                        baby = selectedBaby,
                        recordsByType = recordsByType,
                        onOpenAddForMilestone = { milestone ->
                            preselectedMilestone = milestone
                            showAddMovementDialog = true
                        }
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (filteredGames.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "Bu kategoride oyun bulunmuyor",
                            description = "$selectedMonth. ay için farklı bir kategori seçebilirsiniz.",
                            actionLabel = "Tümünü Göster",
                            onActionClick = { filterCategory = null }
                        )
                    }
                } else {
                    items(filteredGames, key = { it.id }) { act ->
                        SleekGameRowCard(
                            act = act,
                            hairlineColor = hairlineColor,
                            onOpenGuide = {
                                activeGuideGame = act
                                onInspectGame()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SleekGameRowCard(
    act: BabyActivityGuide,
    hairlineColor: Color,
    onOpenGuide: () -> Unit
) {
    Surface(
        onClick = onOpenGuide,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, hairlineColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("game_card_${act.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, hairlineColor),
                modifier = Modifier.size(74.dp)
            ) {
                Image(
                    painter = painterResource(id = activityCoverDrawable(act.visualKey)),
                    contentDescription = "${act.title} oyun görseli",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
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
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
                    ) {
                        Text(
                            text = act.category.labelTr,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = "${act.durationMinutes} dk • ${act.stepGuides.size} adım",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }

                Text(
                    text = act.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = act.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = "Oyunu aç",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GameStepPlayerBottomSheet(
    act: BabyActivityGuide,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeStepIndex by remember(act.id) { mutableIntStateOf(0) }
    val stepGuides = act.stepGuides
    val safeIndex = activeStepIndex.coerceIn(0, (stepGuides.size - 1).coerceAtLeast(0))
    val currentStep = stepGuides[safeIndex]
    val progress = (safeIndex + 1).toFloat() / stepGuides.size.coerceAtLeast(1).toFloat()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "${act.monthAge}. Ay • ${act.category.labelTr}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = "${act.durationMinutes} dk",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Oyun rehberini kapat")
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = act.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = act.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Adım ${safeIndex + 1} / ${stepGuides.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = currentStep.title,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    stepGuides.forEachIndexed { idx, _ ->
                        FilterChip(
                            selected = safeIndex == idx,
                            onClick = { activeStepIndex = idx },
                            label = { Text("Adım ${idx + 1}") },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("game_step_chip_${idx + 1}")
                        )
                    }
                }
            }

            ZoomableGameIllustration(
                motion = currentStep.motion,
                title = currentStep.title,
                cueLabel = currentStep.cueLabel,
                activityId = act.id,
                stepIndex = safeIndex
            )

            AnimatedContent(targetState = safeIndex, label = "game_step_instruction") { idx ->
                val step = stepGuides[idx]
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${idx + 1}. ${step.title}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = step.instruction,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { activeStepIndex = (safeIndex - 1).coerceAtLeast(0) },
                    enabled = safeIndex > 0,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("game_step_prev_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                    Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                    Text("Önceki")
                }
                Button(
                    onClick = {
                        if (safeIndex < stepGuides.lastIndex) {
                            activeStepIndex = safeIndex + 1
                        } else {
                            onDismiss()
                        }
                    },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("game_step_next_button")
                ) {
                    Text(if (safeIndex < stepGuides.lastIndex) "Sonraki Adım" else "Tamamla")
                    Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                    Icon(
                        imageVector = if (safeIndex < stepGuides.lastIndex) {
                            Icons.AutoMirrored.Rounded.ArrowForward
                        } else {
                            Icons.Rounded.Check
                        },
                        contentDescription = null
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Gerekli Malzemeler", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(act.materials) { material ->
                        AssistChip(
                            onClick = {},
                            label = { Text(material) }
                        )
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.HealthAndSafety,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Güvenlik: ${act.safetyWarning}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }
    }
}
