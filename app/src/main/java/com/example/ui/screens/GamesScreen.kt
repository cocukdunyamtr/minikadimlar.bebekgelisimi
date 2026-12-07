package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Toys
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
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
    var expandedId by remember { mutableStateOf<String?>(null) }
    var showAddMovementDialog by remember { mutableStateOf(false) }
    var preselectedMilestone by remember { mutableStateOf<MovementMilestoneType?>(null) }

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

    val monthGames = remember(selectedMonth) {
        ActivityCatalog.forMonth(selectedMonth)
    }
    val filteredGames = remember(monthGames, filterCategory) {
        if (filterCategory == null) monthGames else monthGames.filter { it.category == filterCategory }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ElevatedCard(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (showDevelopmentTab) {
                                    Icons.AutoMirrored.Rounded.DirectionsWalk
                                } else {
                                    Icons.Rounded.Toys
                                },
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (selectedBaby != null) {
                                "${selectedBaby.firstName} için Oyun ve Gelişim"
                            } else {
                                "0–24 Ay Gelişim Oyunları"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = if (showDevelopmentTab) {
                                "Gelişim Basamakları • Adım adım hareket yolculuğu"
                            } else {
                                "$selectedMonth. Ay için ${filteredGames.size} oyun • Her ay için 10 özel etkinlik"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            // Category Filter Chips ("Gelişim" placed to the left of "Tümü")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = showDevelopmentTab,
                        onClick = { showDevelopmentTab = true },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                                contentDescription = null,
                                modifier = Modifier.size(FilterChipDefaults.IconSize)
                            )
                        },
                        label = { Text("Gelişim") },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("games_category_chip_development")
                    )
                }
                item {
                    FilterChip(
                        selected = !showDevelopmentTab && filterCategory == null,
                        onClick = {
                            showDevelopmentTab = false
                            filterCategory = null
                        },
                        label = { Text("Tümü (${monthGames.size})") },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("games_category_chip_all")
                    )
                }
                items(ActivityCategory.entries) { cat ->
                    val count = monthGames.count { it.category == cat }
                    FilterChip(
                        selected = !showDevelopmentTab && filterCategory == cat,
                        onClick = {
                            showDevelopmentTab = false
                            filterCategory = cat
                        },
                        label = { Text("${cat.labelTr} ($count)") },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("games_category_chip_${cat.name.lowercase()}")
                    )
                }
            }
        }

        if (showDevelopmentTab) {
            if (selectedBaby == null) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(16.dp)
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
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 0-24 Month Selector
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Ay Seçimi (0–24 Ay)",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (babyCurrentMonth != null) {
                                Text(
                                    text = "Bebeğiniz: $babyCurrentMonth. Ay",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ActivityCatalog.monthsRange.toList()) { month ->
                                val isBabyMonth = babyCurrentMonth == month
                                val isSelected = selectedMonth == month
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        selectedMonth = month
                                        expandedId = null
                                    },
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
                    }
                }

                if (filteredGames.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "Bu kategoride oyun bulunmuyor",
                            description = "$selectedMonth. ay için farklı bir oyun kategorisi seçebilirsiniz."
                        )
                    }
                } else {
                    items(filteredGames, key = { it.id }) { act ->
                        val expanded = expandedId == act.id
                        GameActivityCard(
                            act = act,
                            expanded = expanded,
                            onToggleExpand = {
                                val opening = !expanded
                                expandedId = if (expanded) null else act.id
                                if (opening) {
                                    onInspectGame()
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GameActivityCard(
    act: BabyActivityGuide,
    expanded: Boolean,
    onToggleExpand: () -> Unit
) {
    var activeStepIndex by remember(act.id) { mutableIntStateOf(0) }

    ElevatedCard(
        onClick = onToggleExpand,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("game_card_${act.id}")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
            ) {
                Image(
                    painter = painterResource(id = activityCoverDrawable(act.visualKey)),
                    contentDescription = "${act.title} oyun görseli",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.08f))
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "${act.monthAge}. Ay • ${act.category.labelTr}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.94f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "${act.durationMinutes} dk",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = act.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (expanded) "Detayları kapat" else "Detayları aç"
                    )
                }
                Text(
                    text = act.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (expanded) {
                    val stepGuides = act.stepGuides
                    val safeIndex = activeStepIndex.coerceIn(0, (stepGuides.size - 1).coerceAtLeast(0))
                    val currentStep = stepGuides[safeIndex]

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        HorizontalDivider()

                        Text("Malzemeler", style = MaterialTheme.typography.titleSmall)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(act.materials) { material ->
                                AssistChip(
                                    onClick = {},
                                    label = { Text(material) }
                                )
                            }
                        }

                        Text(
                            text = "Uygulama Adımları",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )

                        ZoomableGameIllustration(
                            motion = currentStep.motion,
                            title = currentStep.title,
                            cueLabel = currentStep.cueLabel,
                            activityId = act.id,
                            stepIndex = safeIndex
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

                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Adım ${safeIndex + 1}: ${currentStep.title}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = currentStep.instruction,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            OutlinedButton(
                                onClick = { activeStepIndex = (safeIndex - 1).coerceAtLeast(0) },
                                enabled = safeIndex > 0,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("game_step_prev_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                                Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                                Text("Önceki")
                            }
                            FilledTonalButton(
                                onClick = {
                                    activeStepIndex = if (safeIndex < stepGuides.lastIndex) safeIndex + 1 else 0
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("game_step_next_button")
                            ) {
                                Text(if (safeIndex < stepGuides.lastIndex) "Sonraki Adım" else "Başa Dön")
                                Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                            }
                        }

                        stepGuides.forEachIndexed { idx, step ->
                            val isCurrent = idx == safeIndex
                            Surface(
                                onClick = { activeStepIndex = idx },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isCurrent) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "${idx + 1}. ${step.instruction}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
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
        }
    }
}
