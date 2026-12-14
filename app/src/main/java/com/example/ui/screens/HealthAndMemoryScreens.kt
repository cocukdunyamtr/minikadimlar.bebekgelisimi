package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.HealthEntity
import com.example.data.local.MemoryEntity
import com.example.domain.*
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SafetyNoticeBanner
import com.example.ui.components.SectionHeader
import com.example.ui.components.TrDateFormat

object VaccineListSorter {
    private val comparator = compareBy<HealthEntity>(
        { it.scheduledMillis },
        { it.title.lowercase() },
        { it.id }
    )

    fun extractVaccines(healths: List<HealthEntity>): List<HealthEntity> {
        return healths
            .filter { it.recordType == HealthRecordType.VACCINE.name }
            .sortedWith(comparator)
    }

    fun filterVaccines(vaccines: List<HealthEntity>, filterStatus: HealthStatus?): List<HealthEntity> {
        return if (filterStatus == null) vaccines else vaccines.filter { it.status == filterStatus.name }
    }
}

@Composable
fun HealthScreen(
    selectedBaby: BabyProfile?,
    healths: List<HealthEntity>,
    onAddHealthRecord: (HealthRecordType, String, String, String?, HealthStatus, Long, String?, String?, String?) -> Unit,
    onToggleHealthCompleted: (HealthEntity) -> Unit,
    onDeleteHealth: (String) -> Unit,
    onNavigateToReminders: () -> Unit
) {
    var filterStatus by remember { mutableStateOf<HealthStatus?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    if (selectedBaby == null) {
        Box(modifier = Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
            EmptyStateCard(
                title = "Bebek profili bekleniyor",
                description = "0–24 ay Ulusal Aşı Takvimi ve aşı kayıtlarını görmek için önce bebek profili oluşturun."
            )
        }
        return
    }

    if (showAddDialog) {
        AddVaccineDialog(
            onDismiss = { showAddDialog = false },
            onSave = { title, periodLabel, status, scheduled, notes ->
                onAddHealthRecord(
                    HealthRecordType.VACCINE,
                    title,
                    periodLabel,
                    null,
                    status,
                    scheduled,
                    null,
                    null,
                    notes
                )
                showAddDialog = false
            }
        )
    }

    val vaccineRecords = remember(healths) {
        VaccineListSorter.extractVaccines(healths)
    }
    val completedCount = remember(vaccineRecords) {
        vaccineRecords.count { it.status == HealthStatus.COMPLETED.name }
    }
    val plannedCount = remember(vaccineRecords) {
        vaccineRecords.count { it.status == HealthStatus.PLANNED.name }
    }
    val totalCount = vaccineRecords.size
    val filtered = remember(vaccineRecords, filterStatus) {
        VaccineListSorter.filterVaccines(vaccineRecords, filterStatus)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Aşı Takibi", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        NationalVaccineSchedule.SOURCE_ATTRIBUTION,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(onClick = onNavigateToReminders) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = "Aşı hatırlatıcıları")
                    }
                    FilledTonalButton(
                        onClick = { showAddDialog = true },
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("add_health_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Aşı Ekle")
                    }
                }
            }
        }

        item {
            SafetyNoticeBanner(
                text = "Bilgilendirme: Bu modül yalnızca T.C. Sağlık Bakanlığı 0–24 ay Ulusal Aşı Takvimi ve ebeveyn aşı takibi amaçlıdır; tıbbi teşhis yerine geçmez."
            )
        }

        if (totalCount > 0) {
            item(key = "vaccine_progress_summary") {
                val targetProgress = (completedCount.toFloat() / totalCount).coerceIn(0f, 1f)
                val animatedProgress by animateFloatAsState(
                    targetValue = targetProgress,
                    animationSpec = tween(durationMillis = 240),
                    label = "vaccine_progress"
                )
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vaccine_progress_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "0–24 Ay Aşı İlerlemesi",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Text(
                                    text = "$completedCount / $totalCount tamamlandı",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        LinearProgressIndicator(
                            progress = { animatedProgress },
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surface,
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(50))
                        )
                    }
                }
            }
        }

        item(key = "vaccine_filter_chips") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = filterStatus == null,
                        onClick = { filterStatus = null },
                        label = { Text("Tümü ($totalCount)") }
                    )
                }
                item {
                    FilterChip(
                        selected = filterStatus == HealthStatus.PLANNED,
                        onClick = { filterStatus = HealthStatus.PLANNED },
                        label = { Text("Planlandı ($plannedCount)") }
                    )
                }
                item {
                    FilterChip(
                        selected = filterStatus == HealthStatus.COMPLETED,
                        onClick = { filterStatus = HealthStatus.COMPLETED },
                        label = { Text("Tamamlandı ($completedCount)") }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item(key = "vaccine_empty_state") {
                EmptyStateCard(
                    title = "Aşı kaydı bulunamadı",
                    description = "Seçilen filtreye uygun aşı kaydı yok. Dilerseniz yeni bir aşı kaydı ekleyebilirsiniz.",
                    icon = Icons.Rounded.Vaccines,
                    actionLabel = "Yeni Aşı Kaydı",
                    onActionClick = { showAddDialog = true }
                )
            }
        } else {
            items(
                items = filtered,
                key = { it.id },
                contentType = { "vaccine_row" }
            ) { item ->
                val status = HealthStatus.fromRaw(item.status)
                val isCompleted = status == HealthStatus.COMPLETED
                val isCustomVaccine = item.sourceInfo != NationalVaccineSchedule.SOURCE_ATTRIBUTION
                ElevatedCard(
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Checkbox(
                            checked = isCompleted,
                            onCheckedChange = { onToggleHealthCompleted(item) },
                            modifier = Modifier.testTag("vaccine_checkbox_${item.id}")
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${item.subtitle.ifBlank { "Ulusal Takvim" }} • ${TrDateFormat.date(item.scheduledMillis)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!item.notes.isNullOrBlank()) {
                                Text(
                                    text = item.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isCompleted) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            modifier = Modifier.width(88.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = status.labelTr,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isCompleted) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                        if (isCustomVaccine) {
                            IconButton(
                                onClick = { onDeleteHealth(item.id) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Aşı kaydını sil")
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddVaccineDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, HealthStatus, Long, String?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var periodLabel by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var status by remember { mutableStateOf(HealthStatus.PLANNED) }
    var scheduledMillis by remember { mutableStateOf(System.currentTimeMillis() + 86400000L) }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val dateState = rememberDatePickerState(initialSelectedDateMillis = scheduledMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dateState.selectedDateMillis?.let { scheduledMillis = it }
                    showDatePicker = false
                }) { Text("Seç") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("İptal") } }
        ) { DatePicker(state = dateState) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Yeni Aşı Kaydı") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Aşı Adı (ör. Meningokok / Rotavirüs)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = periodLabel,
                    onValueChange = { periodLabel = it },
                    label = { Text("Dönem / Doz (ör. 18. Ay Sonu • 2. Doz)") },
                    singleLine = true
                )
                OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Tarih: ${TrDateFormat.date(scheduledMillis)}")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = status == HealthStatus.PLANNED,
                        onClick = { status = HealthStatus.PLANNED },
                        label = { Text("Planlandı") }
                    )
                    FilterChip(
                        selected = status == HealthStatus.COMPLETED,
                        onClick = { status = HealthStatus.COMPLETED },
                        label = { Text("Tamamlandı") }
                    )
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Not (opsiyonel)") },
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        title.trim(),
                        periodLabel.trim().ifBlank { "Ek Aşı" },
                        status,
                        scheduledMillis,
                        notes.trim().ifBlank { null }
                    )
                },
                enabled = title.isNotBlank()
            ) { Text("Kaydet") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("İptal") } }
    )
}

@Composable
fun MemoriesScreen(
    selectedBaby: BabyProfile?,
    memories: List<MemoryEntity>,
    outerPadding: PaddingValues = PaddingValues(0.dp),
    onAddMemory: (String, MemoryTag, MemoryMediaType, String?, String) -> Unit,
    onDeleteMemory: (String) -> Unit
) {
    val layoutDirection = LocalLayoutDirection.current
    var selectedTag by remember { mutableStateOf<MemoryTag?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    if (selectedBaby == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(outerPadding)
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            EmptyStateCard(
                title = "Bebek profili bekleniyor",
                description = "Dijital Anı Defteri oluşturmak için önce Ana Sayfa'dan bebek profili ekleyin."
            )
        }
        return
    }

    if (showAddDialog) {
        AddMemoryDialog(
            onDismiss = { showAddDialog = false },
            onSave = { title, tag, mediaType, uri, note ->
                onAddMemory(title, tag, mediaType, uri, note)
                showAddDialog = false
            }
        )
    }

    val filtered = remember(memories, selectedTag) {
        if (selectedTag == null) memories else memories.filter { it.milestoneTag == selectedTag?.name }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = outerPadding.calculateStartPadding(layoutDirection) + 16.dp,
            top = outerPadding.calculateTopPadding() + 16.dp,
            end = outerPadding.calculateEndPadding(layoutDirection) + 16.dp,
            bottom = outerPadding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ElevatedCard(shape = RoundedCornerShape(26.dp), modifier = Modifier.fillMaxWidth()) {
                Column {
                    Image(
                        painter = painterResource(id = R.drawable.img_milestone_memory),
                        contentDescription = "Dijital anı defteri kapak görseli",
                        modifier = Modifier.fillMaxWidth().height(145.dp),
                        contentScale = ContentScale.Crop
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${selectedBaby.firstName} Anı Defteri", style = MaterialTheme.typography.titleLarge)
                            Text("İlk gülüş, ilk kelime, ilk adım ve yazılı anılar", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Button(
                            onClick = { showAddDialog = true },
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("add_memory_button")
                        ) {
                            Icon(Icons.Rounded.EditNote, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Anı Ekle")
                        }
                    }
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedTag == null,
                        onClick = { selectedTag = null },
                        label = { Text("Tümü") }
                    )
                }
                items(MemoryTag.entries) { tag ->
                    FilterChip(
                        selected = selectedTag == tag,
                        onClick = { selectedTag = tag },
                        label = { Text(tag.labelTr) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "Anı defteri henüz boş",
                    description = "İlk gülüşünü, ilk dişini veya özel bir anısını yazılı olarak ekleyerek tarih sıralı anı günlüğü oluşturun.",
                    icon = Icons.Rounded.AutoStories,
                    actionLabel = "İlk Anıyı Ekle",
                    onActionClick = { showAddDialog = true }
                )
            }
        } else {
            items(filtered, key = { it.id }) { mem ->
                ElevatedCard(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(mem.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "${MemoryTag.fromRaw(mem.milestoneTag).labelTr} • ${TrDateFormat.date(mem.timestampMillis)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(onClick = { onDeleteMemory(mem.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Anıyı sil")
                            }
                        }
                        if (mem.note.isNotBlank()) {
                            Text(mem.note, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddMemoryDialog(
    onDismiss: () -> Unit,
    onSave: (String, MemoryTag, MemoryMediaType, String?, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var tag by remember { mutableStateOf(MemoryTag.FIRST_SMILE) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Yeni Yazılı Anı Ekle") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(MemoryTag.entries) { t ->
                        FilterChip(
                            selected = tag == t,
                            onClick = { tag = t },
                            label = { Text(t.labelTr, maxLines = 1) }
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Başlık (ör. İlk Sesli Gülüşü)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Anı Notu") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(title.ifBlank { tag.labelTr }, tag, MemoryMediaType.NOTE, null, note)
                },
                enabled = title.isNotBlank() || note.isNotBlank()
            ) { Text("Kaydet") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("İptal") } }
    )
}
