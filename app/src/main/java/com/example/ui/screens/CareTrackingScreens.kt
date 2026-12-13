package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.DiaperEntity
import com.example.data.local.FeedingEntity
import com.example.data.local.SleepEntity
import com.example.domain.*
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TrDateFormat
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.concurrent.TimeUnit

@Composable
fun CareTrackingScreen(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    selectedBaby: BabyProfile?,
    feedings: List<FeedingEntity>,
    sleeps: List<SleepEntity>,
    diapers: List<DiaperEntity>,
    onAddFeeding: (FeedingType, BreastSide, Long, Long, Long, String, String, String, String?, String?) -> Unit,
    onDeleteFeeding: (String) -> Unit,
    onStartSleep: (SleepType) -> Unit,
    onLogCompletedSleep: (SleepType, Long, SleepQuality, String?) -> Unit,
    onFinishActiveSleep: (SleepEntity, SleepQuality, String?) -> Unit,
    onDeleteSleep: (String) -> Unit,
    onAddDiaper: (DiaperType, String, String, Boolean, String?) -> Unit,
    onDeleteDiaper: (String) -> Unit,
    onNavigateToReminders: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { onSelectTab(0) },
                text = { Text("Beslenme") },
                icon = { Icon(Icons.Rounded.LocalDrink, contentDescription = null) },
                modifier = Modifier.testTag("care_tab_feeding")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { onSelectTab(1) },
                text = { Text("Uyku") },
                icon = { Icon(Icons.Rounded.Bedtime, contentDescription = null) },
                modifier = Modifier.testTag("care_tab_sleep")
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { onSelectTab(2) },
                text = { Text("Bez & Hijyen") },
                icon = { Icon(Icons.Rounded.BabyChangingStation, contentDescription = null) },
                modifier = Modifier.testTag("care_tab_diaper")
            )
        }

        if (selectedBaby == null) {
            Box(modifier = Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
                EmptyStateCard(
                    title = "Bebek profili seçilmedi",
                    description = "Beslenme, uyku ve bez takibi yapabilmek için önce Ana Sayfa'dan bebek profili oluşturun."
                )
            }
            return
        }

        when (selectedTab) {
            0 -> FeedingTab(feedings, onAddFeeding, onDeleteFeeding)
            1 -> SleepTab(sleeps, onStartSleep, onLogCompletedSleep, onFinishActiveSleep, onDeleteSleep, onNavigateToReminders)
            else -> DiaperTab(diapers, onAddDiaper, onDeleteDiaper)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FeedingTab(
    feedings: List<FeedingEntity>,
    onAddFeeding: (FeedingType, BreastSide, Long, Long, Long, String, String, String, String?, String?) -> Unit,
    onDeleteFeeding: (String) -> Unit
) {
    var type by remember { mutableStateOf(FeedingType.BREAST) }
    var activeTimerSide by remember { mutableStateOf<BreastSide?>(null) }
    var leftSeconds by remember { mutableLongStateOf(0L) }
    var rightSeconds by remember { mutableLongStateOf(0L) }

    var leftMinInput by remember { mutableStateOf("10") }
    var rightMinInput by remember { mutableStateOf("10") }
    var amountMlInput by remember { mutableStateOf("120") }
    var formulaType by remember { mutableStateOf("Anne Sütü") }
    var foodName by remember { mutableStateOf("") }
    var allergyReaction by remember { mutableStateOf("Reaksiyon Yok") }
    var reactionNotes by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    LaunchedEffect(activeTimerSide) {
        while (activeTimerSide != null) {
            delay(1000L)
            when (activeTimerSide) {
                BreastSide.LEFT -> {
                    leftSeconds++
                    leftMinInput = ((leftSeconds + 59) / 60).coerceAtLeast(1L).toString()
                }
                BreastSide.RIGHT -> {
                    rightSeconds++
                    rightMinInput = ((rightSeconds + 59) / 60).coerceAtLeast(1L).toString()
                }
                else -> {}
            }
        }
    }

    val weekAgo = remember { System.currentTimeMillis() - TimeUnit.DAYS.toMillis(7) }
    val todayStart = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val todayFeeds = feedings.filter { it.timestampMillis >= todayStart }
    val weekFeeds = feedings.filter { it.timestampMillis >= weekAgo }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ElevatedCard(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Yeni Beslenme Kaydı", style = MaterialTheme.typography.titleLarge)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FeedingType.entries.forEach { t ->
                            FilterChip(
                                selected = type == t,
                                onClick = { type = t },
                                label = { Text(t.labelTr, maxLines = 1) }
                            )
                        }
                    }

                    when (type) {
                        FeedingType.BREAST -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedCard(modifier = Modifier.weight(1f)) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text("Sol Meme", style = MaterialTheme.typography.labelLarge)
                                        Text(
                                            "%02d:%02d".format(leftSeconds / 60, leftSeconds % 60),
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        FilledTonalButton(
                                            onClick = {
                                                activeTimerSide = if (activeTimerSide == BreastSide.LEFT) null else BreastSide.LEFT
                                            },
                                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                                        ) {
                                            Text(if (activeTimerSide == BreastSide.LEFT) "Durdur" else "Başlat")
                                        }
                                    }
                                }
                                OutlinedCard(modifier = Modifier.weight(1f)) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text("Sağ Meme", style = MaterialTheme.typography.labelLarge)
                                        Text(
                                            "%02d:%02d".format(rightSeconds / 60, rightSeconds % 60),
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        FilledTonalButton(
                                            onClick = {
                                                activeTimerSide = if (activeTimerSide == BreastSide.RIGHT) null else BreastSide.RIGHT
                                            },
                                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                                        ) {
                                            Text(if (activeTimerSide == BreastSide.RIGHT) "Durdur" else "Başlat")
                                        }
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = leftMinInput,
                                    onValueChange = { leftMinInput = it.filter(Char::isDigit) },
                                    label = { Text("Sol (dk)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = rightMinInput,
                                    onValueChange = { rightMinInput = it.filter(Char::isDigit) },
                                    label = { Text("Sağ (dk)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        FeedingType.BOTTLE -> {
                            Text(
                                text = "Hazır Miktar (cc / ml)",
                                style = MaterialTheme.typography.labelLarge
                            )
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(30, 60, 90, 120, 150, 180, 210, 240).forEach { cc ->
                                    val ccStr = cc.toString()
                                    FilterChip(
                                        selected = amountMlInput == ccStr,
                                        onClick = { amountMlInput = ccStr },
                                        label = {
                                            Text(
                                                text = "$cc cc",
                                                fontWeight = if (amountMlInput == ccStr) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1
                                            )
                                        },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("bottle_preset_cc_$cc")
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = amountMlInput,
                                onValueChange = { amountMlInput = it.filter(Char::isDigit) },
                                label = { Text("Miktar (cc / ml)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf("Anne Sütü", "Devam Sütü", "Karışık").forEach { option ->
                                    FilterChip(
                                        selected = formulaType == option,
                                        onClick = { formulaType = option },
                                        label = { Text(option, maxLines = 1) }
                                    )
                                }
                            }
                        }

                        FeedingType.SOLID -> {
                            OutlinedTextField(
                                value = foodName,
                                onValueChange = { foodName = it },
                                label = { Text("Yiyecek Adı (ör. Kabak püresi)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text("Alerji / Reaksiyon Gözlemi", style = MaterialTheme.typography.labelLarge)
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf("Reaksiyon Yok", "Hafif Kızarıklık", "Gaz/Huzursuzluk", "Alerji Şüphesi").forEach { r ->
                                    FilterChip(
                                        selected = allergyReaction == r,
                                        onClick = { allergyReaction = r },
                                        label = { Text(r, maxLines = 1) }
                                    )
                                }
                            }
                            if (allergyReaction != "Reaksiyon Yok") {
                                OutlinedTextField(
                                    value = reactionNotes,
                                    onValueChange = { reactionNotes = it },
                                    label = { Text("Reaksiyon detayı") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Not (opsiyonel)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            activeTimerSide = null
                            val lMin = leftMinInput.toLongOrNull() ?: 0L
                            val rMin = rightMinInput.toLongOrNull() ?: 0L
                            val ml = amountMlInput.toLongOrNull() ?: 0L
                            val side = when {
                                type != FeedingType.BREAST -> BreastSide.NONE
                                lMin > 0 && rMin > 0 -> BreastSide.BOTH
                                lMin > 0 -> BreastSide.LEFT
                                rMin > 0 -> BreastSide.RIGHT
                                else -> BreastSide.NONE
                            }
                            onAddFeeding(
                                type,
                                side,
                                if (type == FeedingType.BREAST) lMin else 0L,
                                if (type == FeedingType.BREAST) rMin else 0L,
                                if (type == FeedingType.BOTTLE) ml else 0L,
                                if (type == FeedingType.BOTTLE) formulaType else "",
                                if (type == FeedingType.SOLID) foodName else "",
                                if (type == FeedingType.SOLID) allergyReaction else "YOK",
                                if (type == FeedingType.SOLID) reactionNotes else null,
                                notes.ifBlank { null }
                            )
                            leftSeconds = 0L
                            rightSeconds = 0L
                            foodName = ""
                            reactionNotes = ""
                            notes = ""
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_feeding_button")
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Beslenme Kaydını Kaydet")
                    }
                }
            }
        }

        // Daily & Weekly Stats
        item {
            ElevatedCard(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    StatColumn("Bugün", "${todayFeeds.size} öğün")
                    StatColumn("Bugün Biberon", "${todayFeeds.sumOf { it.amountMl }} ml")
                    StatColumn("Son 7 Gün", "${weekFeeds.size} öğün")
                }
            }
        }

        item {
            SectionHeader(title = "Beslenme Geçmişi", subtitle = "${feedings.size} kayıt")
        }

        if (feedings.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "Henüz beslenme kaydı yok",
                    description = "Anne sütü, biberon veya ek gıda kayıtlarınız burada kronolojik olarak listelenir.",
                    icon = Icons.Rounded.LocalDrink
                )
            }
        } else {
            items(feedings, key = { it.id }) { item ->
                val fType = FeedingType.fromRaw(item.feedingType)
                ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(fType.labelTr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            val desc = when (fType) {
                                FeedingType.BREAST -> "Sol: ${item.leftMinutes} dk • Sağ: ${item.rightMinutes} dk"
                                FeedingType.BOTTLE -> "${item.amountMl} ml (${item.formulaType})"
                                FeedingType.SOLID -> "${item.foodName} • ${item.allergyReaction}"
                            }
                            Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (!item.notes.isNullOrBlank()) {
                                Text(item.notes, style = MaterialTheme.typography.bodySmall)
                            }
                            Text(TrDateFormat.dateTime(item.timestampMillis), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { onDeleteFeeding(item.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Kaydı sil")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SleepTab(
    sleeps: List<SleepEntity>,
    onStartSleep: (SleepType) -> Unit,
    onLogCompletedSleep: (SleepType, Long, SleepQuality, String?) -> Unit,
    onFinishActiveSleep: (SleepEntity, SleepQuality, String?) -> Unit,
    onDeleteSleep: (String) -> Unit,
    onNavigateToReminders: () -> Unit
) {
    val activeSleep = sleeps.firstOrNull { it.active }
    var elapsedSec by remember { mutableLongStateOf(0L) }
    var selectedType by remember { mutableStateOf(SleepType.DAY_NAP) }
    var selectedQuality by remember { mutableStateOf(SleepQuality.PEACEFUL) }
    var manualMinutes by remember { mutableStateOf("45") }
    var notes by remember { mutableStateOf("") }

    LaunchedEffect(activeSleep?.id) {
        while (activeSleep != null) {
            elapsedSec = ((System.currentTimeMillis() - activeSleep.startMillis) / 1000L).coerceAtLeast(0L)
            delay(1000L)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ElevatedCard(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = if (activeSleep != null) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (activeSleep != null) {
                        Text("Uyku Devam Ediyor", style = MaterialTheme.typography.titleLarge)
                        val hrs = elapsedSec / 3600
                        val mins = (elapsedSec % 3600) / 60
                        val secs = elapsedSec % 60
                        Text(
                            text = "%02d:%02d:%02d".format(hrs, mins, secs),
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text("Uyku kalitesi seçerek uyanmayı kaydedin:", style = MaterialTheme.typography.bodySmall)
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            SleepQuality.entries.forEach { q ->
                                FilterChip(
                                    selected = selectedQuality == q,
                                    onClick = { selectedQuality = q },
                                    label = { Text(q.labelTr, maxLines = 1) }
                                )
                            }
                        }
                        Button(
                            onClick = { onFinishActiveSleep(activeSleep, selectedQuality, notes.ifBlank { null }) },
                            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("finish_sleep_button")
                        ) {
                            Icon(Icons.Rounded.WbSunny, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Uyanmayı Kaydet")
                        }
                    } else {
                        Text("Uyku Takibi", style = MaterialTheme.typography.titleLarge)
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            SleepType.entries.forEach { t ->
                                FilterChip(
                                    selected = selectedType == t,
                                    onClick = { selectedType = t },
                                    label = { Text(t.labelTr, maxLines = 1) }
                                )
                            }
                        }
                        Button(
                            onClick = { onStartSleep(selectedType) },
                            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("start_sleep_button")
                        ) {
                            Icon(Icons.Rounded.Bedtime, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Uyku Başlat (Canlı Sayaç)")
                        }
                        HorizontalDivider()
                        Text("Geçmiş Uyku Ekle", style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = manualMinutes,
                                onValueChange = { manualMinutes = it.filter(Char::isDigit) },
                                label = { Text("Süre (dk)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.width(120.dp)
                            )
                            OutlinedTextField(
                                value = notes,
                                onValueChange = { notes = it },
                                label = { Text("Not") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            SleepQuality.entries.forEach { q ->
                                FilterChip(
                                    selected = selectedQuality == q,
                                    onClick = { selectedQuality = q },
                                    label = { Text(q.labelTr, maxLines = 1) }
                                )
                            }
                        }
                        FilledTonalButton(
                            onClick = {
                                val min = manualMinutes.toLongOrNull() ?: 45L
                                onLogCompletedSleep(selectedType, min, selectedQuality, notes.ifBlank { null })
                                notes = ""
                            },
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                        ) {
                            Text("Tamamlanmış Uyku Ekle")
                        }
                    }
                }
            }
        }

        // 7-Day Sleep Pattern Bar Chart
        item {
            ElevatedCard(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Son 7 Gün Uyku Düzeni", style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = onNavigateToReminders) {
                            Text("Hatırlatıcı")
                        }
                    }
                    SevenDaySleepBarChart(sleeps = sleeps)
                }
            }
        }

        item {
            SectionHeader(title = "Uyku Geçmişi", subtitle = "${sleeps.size} kayıt")
        }

        if (sleeps.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "Henüz uyku kaydı yok",
                    description = "Canlı uyku başlatabilir veya önceki uykuları dakikaya göre ekleyebilirsiniz.",
                    icon = Icons.Rounded.Bedtime
                )
            }
        } else {
            items(sleeps, key = { it.id }) { s ->
                ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                "${SleepType.fromRaw(s.sleepType).labelTr} • ${SleepQuality.fromRaw(s.quality).labelTr}",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                if (s.active) "Devam ediyor (${TrDateFormat.time(s.startMillis)})"
                                else "${s.durationMinutes / 60} sa ${s.durationMinutes % 60} dk • ${TrDateFormat.dateTime(s.startMillis)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteSleep(s.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Uyku kaydını sil")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SevenDaySleepBarChart(sleeps: List<SleepEntity>) {
    val barColor = MaterialTheme.colorScheme.secondary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val days = remember(sleeps) {
        val cal = Calendar.getInstance()
        (6 downTo 0).map { offset ->
            val dayStart = (cal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, -offset)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            val dayEnd = dayStart + 86400000L
            val totalHours = sleeps.filter { !it.active && it.startMillis in dayStart until dayEnd }
                .sumOf { it.durationMinutes } / 60f
            TrDateFormat.dayShort(dayStart) to totalHours
        }
    }
    val maxHours = (days.maxOfOrNull { it.second } ?: 12f).coerceAtLeast(12f)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(modifier = Modifier.fillMaxWidth().height(110.dp)) {
            val slotW = size.width / days.size
            val barW = slotW * 0.52f
            days.forEachIndexed { idx, (_, hrs) ->
                val x = idx * slotW + (slotW - barW) / 2f
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(x, 0f),
                    size = Size(barW, size.height),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                val barH = ((hrs / maxHours) * size.height).coerceIn(0f, size.height)
                if (barH > 0f) {
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(x, size.height - barH),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            days.forEach { (label, hrs) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${hrs.toInt()}s", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DiaperTab(
    diapers: List<DiaperEntity>,
    onAddDiaper: (DiaperType, String, String, Boolean, String?) -> Unit,
    onDeleteDiaper: (String) -> Unit
) {
    var diaperType by remember { mutableStateOf(DiaperType.WET) }
    var stoolColor by remember { mutableStateOf("Sarı") }
    var stoolConsistency by remember { mutableStateOf("Normal") }
    var rashObserved by remember { mutableStateOf(false) }
    var notes by remember { mutableStateOf("") }

    val todayStart = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val todayDiapers = diapers.filter { it.timestampMillis >= todayStart }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ElevatedCard(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Bez Değişimi Kaydet", style = MaterialTheme.typography.titleLarge)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        DiaperType.entries.forEach { t ->
                            FilterChip(
                                selected = diaperType == t,
                                onClick = { diaperType = t },
                                label = { Text(t.labelTr, maxLines = 1) }
                            )
                        }
                    }

                    if (diaperType == DiaperType.DIRTY || diaperType == DiaperType.BOTH) {
                        Text("Dışkı Gözlemi", style = MaterialTheme.typography.labelLarge)
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf("Sarı", "Yeşilimsi", "Kahverengi", "Koyu").forEach { c ->
                                FilterChip(selected = stoolColor == c, onClick = { stoolColor = c }, label = { Text(c, maxLines = 1) })
                            }
                        }
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf("Normal", "Yumuşak", "Sulu", "Sert").forEach { k ->
                                FilterChip(selected = stoolConsistency == k, onClick = { stoolConsistency = k }, label = { Text(k, maxLines = 1) })
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Pişik / Kızarıklık Gözlemlendi", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = rashObserved, onCheckedChange = { rashObserved = it })
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Hijyen / Bakım Notu (opsiyonel)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            onAddDiaper(
                                diaperType,
                                if (diaperType == DiaperType.DIRTY || diaperType == DiaperType.BOTH) stoolColor else "Yok",
                                if (diaperType == DiaperType.DIRTY || diaperType == DiaperType.BOTH) stoolConsistency else "Yok",
                                rashObserved,
                                notes.ifBlank { null }
                            )
                            notes = ""
                            rashObserved = false
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_diaper_button")
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Bez Değişimini Kaydet")
                    }
                }
            }
        }

        item {
            ElevatedCard(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    StatColumn("Bugün Toplam", "${todayDiapers.size}")
                    StatColumn("Islak", "${todayDiapers.count { it.diaperType == DiaperType.WET.name || it.diaperType == DiaperType.BOTH.name }}")
                    StatColumn("Kirli", "${todayDiapers.count { it.diaperType == DiaperType.DIRTY.name || it.diaperType == DiaperType.BOTH.name }}")
                }
            }
        }

        item {
            SectionHeader(title = "Bez Geçmişi", subtitle = "${diapers.size} kayıt")
        }

        if (diapers.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "Henüz bez değişimi kaydı yok",
                    description = "Islak ve kirli bez takibi, bebeğinizin günlük sıvı alımı hakkında önemli ipuçları sunar.",
                    icon = Icons.Rounded.BabyChangingStation
                )
            }
        } else {
            items(diapers, key = { it.id }) { d ->
                ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(DiaperType.fromRaw(d.diaperType).labelTr, style = MaterialTheme.typography.titleSmall)
                            if (d.diaperType == DiaperType.DIRTY.name || d.diaperType == DiaperType.BOTH.name) {
                                Text("Renk: ${d.stoolColor} • Kıvam: ${d.stoolConsistency}", style = MaterialTheme.typography.bodySmall)
                            }
                            if (d.rashObserved) {
                                Text("Pişik gözlemi işaretlendi", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                            }
                            Text(TrDateFormat.dateTime(d.timestampMillis), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { onDeleteDiaper(d.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Bez kaydını sil")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatColumn(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
