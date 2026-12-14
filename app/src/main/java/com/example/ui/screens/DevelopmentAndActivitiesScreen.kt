package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.GrowthEntity
import com.example.data.local.MilestoneEntity
import com.example.domain.*
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TrDateFormat
import com.example.ui.components.WhoGrowthCanvasChart

@Composable
fun DevelopmentAndActivitiesScreen(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    selectedBaby: BabyProfile?,
    growths: List<GrowthEntity>,
    milestones: List<MilestoneEntity>,
    onAddGrowth: (Double, Double, Double, String?) -> Unit,
    onDeleteGrowth: (String) -> Unit = {},
    onToggleMilestone: (MilestoneEntity) -> Unit
) {
    val safeTab = selectedTab.coerceIn(0, 1)
    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = safeTab) {
            Tab(
                selected = safeTab == 0,
                onClick = { onSelectTab(0) },
                text = { Text("WHO Büyüme") },
                icon = { Icon(Icons.AutoMirrored.Rounded.ShowChart, contentDescription = null) },
                modifier = Modifier.testTag("dev_tab_growth")
            )
            Tab(
                selected = safeTab == 1,
                onClick = { onSelectTab(1) },
                text = { Text("Kilometre Taşı") },
                icon = { Icon(Icons.Rounded.CheckCircleOutline, contentDescription = null) },
                modifier = Modifier.testTag("dev_tab_milestones")
            )
        }

        if (selectedBaby == null) {
            Box(modifier = Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
                EmptyStateCard(
                    title = "Bebek profili bekleniyor",
                    description = "WHO büyüme grafikleri ve gelişim kilometre taşlarını görmek için önce bebek profili ekleyin."
                )
            }
            return
        }

        when (safeTab) {
            0 -> GrowthTrackingTab(selectedBaby, growths, onAddGrowth, onDeleteGrowth)
            else -> MilestonesTab(selectedBaby, milestones, onToggleMilestone)
        }
    }
}

@Composable
private fun GrowthTrackingTab(
    baby: BabyProfile,
    growths: List<GrowthEntity>,
    onAddGrowth: (Double, Double, Double, String?) -> Unit,
    onDeleteGrowth: (String) -> Unit
) {
    var selectedMetric by remember { mutableStateOf(GrowthMetric.WEIGHT) }
    var showAddDialog by remember { mutableStateOf(false) }
    var pendingDeleteGrowth by remember { mutableStateOf<GrowthEntity?>(null) }

    val latest = growths.lastOrNull()
    val ageMonths = baby.correctedMonthsExact()

    if (showAddDialog) {
        var weightText by remember { mutableStateOf((latest?.weightKg ?: (baby.birthWeightGrams / 1000.0)).toString()) }
        var heightText by remember { mutableStateOf((latest?.heightCm ?: baby.birthHeightCm).toString()) }
        var headText by remember { mutableStateOf((latest?.headCm ?: baby.birthHeadCm).toString()) }
        var notes by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Yeni Büyüme Ölçümü") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = weightText,
                        onValueChange = { weightText = it },
                        label = { Text("Kilo (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = heightText,
                        onValueChange = { heightText = it },
                        label = { Text("Boy (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = headText,
                        onValueChange = { headText = it },
                        label = { Text("Baş Çevresi (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Doktor / Ölçüm Notu") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val w = weightText.replace(',', '.').toDoubleOrNull() ?: 5.0
                        val h = heightText.replace(',', '.').toDoubleOrNull() ?: 60.0
                        val hc = headText.replace(',', '.').toDoubleOrNull() ?: 40.0
                        onAddGrowth(w, h, hc, notes.ifBlank { null })
                        showAddDialog = false
                    },
                    modifier = Modifier.testTag("confirm_growth_button")
                ) { Text("Kaydet") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("İptal") }
            }
        )
    }

    pendingDeleteGrowth?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteGrowth = null },
            title = { Text("WHO Ölçümünü Sil") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "${TrDateFormat.date(target.timestampMillis)} tarihli ölçüm kaydını silmek istiyor musunuz?",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        "${target.weightKg} kg  •  ${target.heightCm} cm  •  Baş: ${target.headCm} cm",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteGrowth(target.id)
                        pendingDeleteGrowth = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.testTag("confirm_delete_growth_button")
                ) {
                    Text("Sil")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteGrowth = null }) { Text("İptal") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("WHO Büyüme Eğrisi", style = MaterialTheme.typography.titleLarge)
                    Text(
                        if (baby.premature && baby.gestationalWeeks < 37L)
                            "Düzeltilmiş yaş esas alınmıştır (${baby.gestationalWeeks} hf doğum)"
                        else "Dünya Sağlık Örgütü (WHO) 0–24 Ay Referansı",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FilledTonalButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("add_growth_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Ölçüm")
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GrowthMetric.entries.forEach { metric ->
                    FilterChip(
                        selected = selectedMetric == metric,
                        onClick = { selectedMetric = metric },
                        label = { Text("${metric.labelTr} (${metric.unit})") }
                    )
                }
            }
        }

        item {
            ElevatedCard(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    WhoGrowthCanvasChart(baby = baby, growths = growths, metric = selectedMetric)
                    if (latest != null) {
                        val valNum = when (selectedMetric) {
                            GrowthMetric.WEIGHT -> latest.weightKg
                            GrowthMetric.HEIGHT -> latest.heightCm
                            GrowthMetric.HEAD -> latest.headCm
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = WhoGrowthStandards.evaluateValue(
                                    metric = selectedMetric,
                                    gender = BabyGender.fromRaw(baby.gender),
                                    monthExact = ageMonths,
                                    value = valNum
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(title = "Ölçüm Geçmişi", subtitle = "${growths.size} ölçüm")
        }

        items(growths.reversed(), key = { it.id }) { g ->
            ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            "${g.weightKg} kg  •  ${g.heightCm} cm  •  Baş: ${g.headCm} cm",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                TrDateFormat.date(g.timestampMillis),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (!g.notes.isNullOrBlank()) {
                                Text(
                                    "• ${g.notes}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = { pendingDeleteGrowth = g },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("delete_growth_${g.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "WHO ölçümünü sil",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MilestonesTab(
    baby: BabyProfile,
    milestones: List<MilestoneEntity>,
    onToggleMilestone: (MilestoneEntity) -> Unit
) {
    var selectedCategory by remember { mutableStateOf<MilestoneCategory?>(null) }
    val filtered = remember(milestones, selectedCategory) {
        if (selectedCategory == null) milestones else milestones.filter { it.category == selectedCategory?.name }
    }
    val completedCount = milestones.count { it.completed }
    val totalCount = milestones.size.coerceAtLeast(1)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ElevatedCard(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${baby.firstName} Gelişim Kilometre Taşları", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "$completedCount / ${milestones.size} gelişim adımı tamamlandı",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    LinearProgressIndicator(
                        progress = { completedCount.toFloat() / totalCount.toFloat() },
                        modifier = Modifier.fillMaxWidth().height(10.dp)
                    )
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("Tümü") }
                    )
                }
                items(MilestoneCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.labelTr) }
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { ms ->
            ElevatedCard(
                onClick = { onToggleMilestone(ms) },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Checkbox(
                        checked = ms.completed,
                        onCheckedChange = { onToggleMilestone(ms) }
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ms.title, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${MilestoneCategory.fromRaw(ms.category).labelTr} • Hedef: ~${ms.targetMonth}. ay",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
