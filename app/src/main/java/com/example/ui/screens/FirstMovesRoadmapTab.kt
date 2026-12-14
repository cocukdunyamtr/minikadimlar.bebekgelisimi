package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.*
import com.example.ui.components.TrDateFormat

@Composable
fun JourneyAndRoadmapTab(
    baby: BabyProfile,
    recordsByType: Map<MovementMilestoneType, Pair<Long, String>>,
    bottomInset: Dp = 0.dp,
    onOpenAddForMilestone: (MovementMilestoneType) -> Unit
) {
    val roadmapItems = remember(baby.id, baby.birthDateMillis, baby.premature, baby.gestationalWeeks, recordsByType) {
        MovementRoadmapBuilder.buildRoadmap(baby, recordsByType)
    }
    val completedStagesCount = roadmapItems.count { it.status == RoadmapStageStatus.COMPLETED }
    val progressRatio by animateFloatAsState(
        targetValue = (completedStagesCount.toFloat() / roadmapItems.size.coerceAtLeast(1)).coerceIn(0f, 1f),
        animationSpec = tween(500),
        label = "roadmap_progress"
    )
    var selectedStageId by remember {
        mutableStateOf(
            roadmapItems.firstOrNull { it.status == RoadmapStageStatus.CURRENT }?.stage?.id
                ?: roadmapItems.first().stage.id
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isTabletLayout = maxWidth >= 720.dp

        if (isTabletLayout) {
            val activeItem = roadmapItems.firstOrNull { it.stage.id == selectedStageId } ?: roadmapItems.first()
            Row(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentPadding = PaddingValues(bottom = bottomInset + 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        RoadmapHeaderSummaryCard(
                            completedStagesCount = completedStagesCount,
                            totalStages = roadmapItems.size,
                            progressRatio = progressRatio
                        )
                    }
                    items(roadmapItems, key = { it.stage.id }) { item ->
                        RoadmapStageCard(
                            item = item,
                            expanded = item.stage.id == selectedStageId,
                            showInlineDetail = false,
                            onClick = { selectedStageId = item.stage.id },
                            onAddMilestoneRecord = onOpenAddForMilestone
                        )
                    }
                }
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentPadding = PaddingValues(bottom = bottomInset + 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        StageDetailPanelCard(
                            item = activeItem,
                            onAddMilestoneRecord = onOpenAddForMilestone
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = bottomInset + 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    RoadmapHeaderSummaryCard(
                        completedStagesCount = completedStagesCount,
                        totalStages = roadmapItems.size,
                        progressRatio = progressRatio
                    )
                }
                items(roadmapItems, key = { it.stage.id }) { item ->
                    RoadmapStageCard(
                        item = item,
                        expanded = item.stage.id == selectedStageId,
                        showInlineDetail = true,
                        onClick = {
                            selectedStageId = if (selectedStageId == item.stage.id) "" else item.stage.id
                        },
                        onAddMilestoneRecord = onOpenAddForMilestone
                    )
                }
            }
        }
    }
}

@Composable
private fun RoadmapHeaderSummaryCard(
    completedStagesCount: Int,
    totalStages: Int,
    progressRatio: Float
) {
    ElevatedCard(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Gelişim Yolculuğum", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = "$completedStagesCount / $totalStages aşama",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            LinearProgressIndicator(
                progress = { progressRatio },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
            )
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = FirstMovesCatalog.AGE_FLEXIBILITY_NOTE,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}

@Composable
private fun RoadmapStageCard(
    item: MovementRoadmapStageItem,
    expanded: Boolean,
    showInlineDetail: Boolean,
    onClick: () -> Unit,
    onAddMilestoneRecord: (MovementMilestoneType) -> Unit
) {
    val badgeColor = when (item.status) {
        RoadmapStageStatus.COMPLETED -> MaterialTheme.colorScheme.primaryContainer
        RoadmapStageStatus.CURRENT -> MaterialTheme.colorScheme.secondaryContainer
        RoadmapStageStatus.UNOBSERVED -> MaterialTheme.colorScheme.surfaceVariant
    }
    val badgeContent = when (item.status) {
        RoadmapStageStatus.COMPLETED -> MaterialTheme.colorScheme.onPrimaryContainer
        RoadmapStageStatus.CURRENT -> MaterialTheme.colorScheme.onSecondaryContainer
        RoadmapStageStatus.UNOBSERVED -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    ElevatedCard(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("roadmap_stage_${item.stage.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(badgeColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (item.status == RoadmapStageStatus.COMPLETED) {
                            Icons.Rounded.CheckCircle
                        } else {
                            movementStageIcon(item.stage.icon)
                        },
                        contentDescription = item.stage.title,
                        tint = badgeContent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "${item.stage.orderIndex}. ${item.stage.title}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = item.stage.generalAgeRange,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(color = badgeColor, shape = RoundedCornerShape(50)) {
                    Text(
                        text = when (item.status) {
                            RoadmapStageStatus.COMPLETED -> "Tamamlandı"
                            RoadmapStageStatus.CURRENT -> "Mevcut Aşama"
                            RoadmapStageStatus.UNOBSERVED -> "Gözlemlenmedi"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeContent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            if (item.achievedDateMillis != null) {
                Text(
                    text = "Tarih: ${TrDateFormat.date(item.achievedDateMillis)}" +
                        (item.parentNote?.let { " • $it" } ?: ""),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (showInlineDetail) {
                AnimatedVisibility(visible = expanded) {
                    StageDetailBody(
                        item = item,
                        onAddMilestoneRecord = onAddMilestoneRecord
                    )
                }
            }
        }
    }
}

@Composable
private fun StageDetailPanelCard(
    item: MovementRoadmapStageItem,
    onAddMilestoneRecord: (MovementMilestoneType) -> Unit
) {
    ElevatedCard(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = movementStageIcon(item.stage.icon),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.stage.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(item.stage.generalAgeRange, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
            }
            StageDetailBody(item = item, onAddMilestoneRecord = onAddMilestoneRecord)
        }
    }
}

@Composable
private fun StageDetailBody(
    item: MovementRoadmapStageItem,
    onAddMilestoneRecord: (MovementMilestoneType) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
        Text(item.stage.description, style = MaterialTheme.typography.bodyMedium)

        Text("Gözlemlenebilecek Davranışlar", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        item.stage.observableBehaviors.forEach { b ->
            Text("• $b", style = MaterialTheme.typography.bodySmall)
        }

        Text("Ebeveyn Önerileri", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
        item.stage.parentTips.forEach { t ->
            Text("• $t", style = MaterialTheme.typography.bodySmall)
        }

        Surface(
            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "Güvenlik Uyarıları",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                item.stage.safetyWarnings.forEach { w ->
                    Text("• $w", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onTertiaryContainer)
                }
            }
        }

        if (item.stage.linkedMilestone != null && item.status != RoadmapStageStatus.COMPLETED) {
            FilledTonalButton(
                onClick = { onAddMilestoneRecord(item.stage.linkedMilestone) },
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Bu Basamağı Tarihle Kaydet")
            }
        }
    }
}
