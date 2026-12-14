package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.MovementActivityCompletionEntity
import com.example.data.local.MovementRecordEntity
import com.example.domain.*
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FirstMovesScreen(
    selectedBaby: BabyProfile?,
    movementRecords: List<MovementRecordEntity>,
    movementCompletions: List<MovementActivityCompletionEntity>,
    onBack: () -> Unit,
    onAddRecord: (MovementMilestoneType, Long, String) -> Unit,
    onUpdateRecord: (MovementRecordEntity, MovementMilestoneType, Long, String) -> Unit,
    onDeleteRecord: (String) -> Unit,
    onToggleActivityCompleted: (MovementGameGuide, String, MovementActivityCompletionEntity?) -> Unit
) {
    var activeTab by remember { mutableIntStateOf(0) }
    var showSafetyDialog by remember { mutableStateOf(false) }
    var editingRecord by remember { mutableStateOf<MovementRecordEntity?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var preselectedMilestone by remember { mutableStateOf<MovementMilestoneType?>(null) }
    var deletingRecord by remember { mutableStateOf<MovementRecordEntity?>(null) }

    if (showSafetyDialog) {
        FirstMovesHealthSafetyDialog(onDismiss = { showSafetyDialog = false })
    }

    if (showAddDialog || editingRecord != null) {
        MovementRecordEditorDialog(
            initialRecord = editingRecord,
            preselectedMilestone = preselectedMilestone,
            onDismiss = {
                showAddDialog = false
                editingRecord = null
                preselectedMilestone = null
            },
            onSave = { milestone, dateMs, note ->
                val target = editingRecord
                if (target == null) {
                    onAddRecord(milestone, dateMs, note)
                } else {
                    onUpdateRecord(target, milestone, dateMs, note)
                }
                showAddDialog = false
                editingRecord = null
                preselectedMilestone = null
            }
        )
    }

    deletingRecord?.let { target ->
        MovementDeleteConfirmDialog(
            record = target,
            onDismiss = { deletingRecord = null },
            onConfirmDelete = {
                onDeleteRecord(target.id)
                deletingRecord = null
            }
        )
    }

    val layoutDirection = LocalLayoutDirection.current

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Text("Gelişim Basamakları", maxLines = 1, overflow = TextOverflow.Ellipsis)
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("first_moves_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showSafetyDialog = true },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("first_moves_safety_button")
                    ) {
                        Icon(
                            Icons.Rounded.HealthAndSafety,
                            contentDescription = "Sağlık ve Güvenlik Rehberi",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            if (selectedBaby != null && activeTab == 4) {
                ExtendedFloatingActionButton(
                    onClick = {
                        preselectedMilestone = null
                        showAddDialog = true
                    },
                    icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                    text = { Text("Kayıt Ekle") },
                    modifier = Modifier.testTag("first_moves_fab_add_record")
                )
            }
        }
    ) { padding ->
        if (selectedBaby == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .consumeWindowInsets(padding)
                    .padding(16.dp)
            ) {
                EmptyStateCard(
                    title = "Bebek Profili Seçilmedi",
                    description = "Emekleme ve yürüme gelişim rehberi ile yazılı gelişim takibi için önce Ana Sayfadan bebek profili seçin veya ekleyin.",
                    icon = Icons.AutoMirrored.Rounded.DirectionsWalk
                )
            }
            return@Scaffold
        }

        val todayKey = remember { FirstMovesFeaturedPicker.todayDateKey() }
        val completedMilestones = remember(movementRecords) {
            movementRecords.map { MovementMilestoneType.fromRaw(it.milestoneType) }.toSet()
        }
        val recordsByType = remember(movementRecords) {
            movementRecords
                .sortedBy { it.achievedDateMillis }
                .associate { MovementMilestoneType.fromRaw(it.milestoneType) to (it.achievedDateMillis to it.parentNote) }
        }
        val todayCompletionByGameId = remember(movementCompletions, todayKey) {
            movementCompletions
                .filter { it.dateKey == todayKey }
                .associateBy { it.activityId }
        }

        val tabTitles = listOf("Bugün", "Gelişim", "Emekleme", "Yürüme", "Kayıtlar")
        val bottomInset = padding.calculateBottomPadding()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = padding.calculateStartPadding(layoutDirection),
                    top = padding.calculateTopPadding(),
                    end = padding.calculateEndPadding(layoutDirection)
                )
                .consumeWindowInsets(padding)
        ) {
            ScrollableTabRow(
                selectedTabIndex = activeTab,
                edgePadding = 12.dp
            ) {
                tabTitles.forEachIndexed { idx, label ->
                    Tab(
                        selected = activeTab == idx,
                        onClick = { activeTab = idx },
                        text = { Text(label, maxLines = 1) },
                        modifier = Modifier.testTag("first_moves_tab_$idx")
                    )
                }
            }

            when (activeTab) {
                0 -> TodayAndProgramTab(
                    baby = selectedBaby,
                    completedMilestones = completedMilestones,
                    todayCompletionByGameId = todayCompletionByGameId,
                    todayKey = todayKey,
                    bottomInset = bottomInset,
                    onOpenSafety = { showSafetyDialog = true },
                    onToggleComplete = { game ->
                        onToggleActivityCompleted(game, todayKey, todayCompletionByGameId[game.id])
                    },
                    onOpenDomainTab = { domain ->
                        activeTab = if (domain == MovementDomain.CRAWLING) 2 else 3
                    }
                )

                1 -> JourneyAndRoadmapTab(
                    baby = selectedBaby,
                    recordsByType = recordsByType,
                    bottomInset = bottomInset,
                    onOpenAddForMilestone = { milestone ->
                        preselectedMilestone = milestone
                        showAddDialog = true
                    }
                )

                2 -> CrawlingModuleTab(
                    todayCompletionByGameId = todayCompletionByGameId,
                    bottomInset = bottomInset,
                    onToggleComplete = { game ->
                        onToggleActivityCompleted(game, todayKey, todayCompletionByGameId[game.id])
                    }
                )

                3 -> WalkingModuleTab(
                    todayCompletionByGameId = todayCompletionByGameId,
                    bottomInset = bottomInset,
                    onToggleComplete = { game ->
                        onToggleActivityCompleted(game, todayKey, todayCompletionByGameId[game.id])
                    }
                )

                4 -> MovementRecordsTab(
                    baby = selectedBaby,
                    records = movementRecords,
                    completedMilestones = completedMilestones,
                    completedTodayCount = todayCompletionByGameId.size,
                    bottomInset = bottomInset,
                    onAddForMilestone = { milestone ->
                        preselectedMilestone = milestone
                        showAddDialog = true
                    },
                    onEdit = { editingRecord = it },
                    onDeleteRequest = { deletingRecord = it }
                )
            }
        }
    }
}

@Composable
private fun TodayAndProgramTab(
    baby: BabyProfile,
    completedMilestones: Set<MovementMilestoneType>,
    todayCompletionByGameId: Map<String, MovementActivityCompletionEntity>,
    todayKey: String,
    bottomInset: Dp,
    onOpenSafety: () -> Unit,
    onToggleComplete: (MovementGameGuide) -> Unit,
    onOpenDomainTab: (MovementDomain) -> Unit
) {
    val todayGame = remember(baby.id, completedMilestones, todayKey) {
        FirstMovesFeaturedPicker.pickGameForToday(baby, completedMilestones)
    }
    val program = remember(baby.id, baby.birthDateMillis, baby.premature, baby.gestationalWeeks, completedMilestones) {
        DailyMovementPlanGenerator.generateForBaby(baby, completedMilestones)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = bottomInset + 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            FirstMovesHeroBanner(
                baby = baby,
                completedMilestonesCount = completedMilestones.size,
                onOpenSafetyDialog = onOpenSafety
            )
        }
        item {
            TodayFeaturedGameCard(
                game = todayGame,
                isCompleted = todayCompletionByGameId.containsKey(todayGame.id),
                onToggleComplete = { onToggleComplete(todayGame) }
            )
        }
        item {
            DailyMovementPlanSection(
                program = program,
                completedGameIdsToday = todayCompletionByGameId.keys,
                onInspectGame = { linked -> onOpenDomainTab(linked.domain) }
            )
        }
        item {
            ElevatedCard(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.HealthAndSafety,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Güvenli Hareket Hatırlatması",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Text(
                            text = "Yüzüstü oyunlar yalnızca bebek uyanıkken ve gözetimde yapılmalıdır; uykuda daima sırtüstü yatırın.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                    TextButton(onClick = onOpenSafety) { Text("Detay") }
                }
            }
        }
    }
}

@Composable
private fun MovementRecordsTab(
    baby: BabyProfile,
    records: List<MovementRecordEntity>,
    completedMilestones: Set<MovementMilestoneType>,
    completedTodayCount: Int,
    bottomInset: Dp,
    onAddForMilestone: (MovementMilestoneType?) -> Unit,
    onEdit: (MovementRecordEntity) -> Unit,
    onDeleteRequest: (MovementRecordEntity) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = bottomInset + 88.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ElevatedCard(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${baby.firstName} – Yazılı Gelişim Kayıtları",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${completedMilestones.size} / ${MovementMilestoneType.entries.size} basamak kaydedildi • Bugün $completedTodayCount oyun tamamlandı",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Bu bölümde yalnızca metin, gelişim basamağı ve tarih bilgileri saklanır; çevrimdışı eklediğiniz kayıtlar bağlantı sağlandığında otomatik buluta eşitlenir.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { onAddForMilestone(null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("add_movement_record_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Yeni Gelişim Basamağı Kaydet")
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "7 Temel Hareket Basamağı",
                subtitle = "Hızlı eklemek için bir basamağa dokunun"
            )
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MovementMilestoneType.entries.forEach { milestone ->
                    val done = milestone in completedMilestones
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (done) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onAddForMilestone(milestone) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = milestone.titleTr,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (done) FontWeight.SemiBold else FontWeight.Normal,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Kayıt ekle",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "Kaydedilen Gelişim Notları",
                subtitle = "${records.size} yazılı kayıt"
            )
        }

        if (records.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "Henüz yazılı gelişim kaydı yok",
                    description = "Bebeğinizin dört ayak duruşu, ilk emeklemesi veya ilk bağımsız adımı gibi unutulmaz anları tarih ve yazılı notunuzla kaydedebilirsiniz.",
                    icon = Icons.Rounded.Notes,
                    actionLabel = "İlk Kaydı Ekle",
                    onActionClick = { onAddForMilestone(null) }
                )
            }
        } else {
            items(records, key = { it.id }) { rec ->
                MovementRecordCard(
                    record = rec,
                    onEdit = { onEdit(rec) },
                    onDeleteRequest = { onDeleteRequest(rec) }
                )
            }
        }
    }
}
