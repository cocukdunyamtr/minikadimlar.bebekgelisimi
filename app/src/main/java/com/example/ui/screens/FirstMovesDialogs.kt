package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.MovementRecordEntity
import com.example.domain.FirstMovesCatalog
import com.example.domain.MovementMilestoneType
import com.example.ui.components.TrDateFormat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovementRecordEditorDialog(
    initialRecord: MovementRecordEntity?,
    preselectedMilestone: MovementMilestoneType?,
    onDismiss: () -> Unit,
    onSave: (milestoneType: MovementMilestoneType, achievedDateMillis: Long, parentNote: String) -> Unit
) {
    var selectedMilestone by remember(initialRecord, preselectedMilestone) {
        mutableStateOf(
            initialRecord?.let { MovementMilestoneType.fromRaw(it.milestoneType) }
                ?: preselectedMilestone
                ?: MovementMilestoneType.FOUR_POINT_STANCE
        )
    }
    var achievedDateMillis by remember(initialRecord) {
        mutableLongStateOf(initialRecord?.achievedDateMillis ?: System.currentTimeMillis())
    }
    var parentNote by remember(initialRecord) {
        mutableStateOf(initialRecord?.parentNote ?: "")
    }
    var showDatePicker by remember { mutableStateOf(false) }

    val autoCreatedDisplay = remember(initialRecord) {
        TrDateFormat.dateTime(initialRecord?.createdAtMillis ?: System.currentTimeMillis())
    }

    if (showDatePicker) {
        val dateState = rememberDatePickerState(initialSelectedDateMillis = achievedDateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        dateState.selectedDateMillis?.let { achievedDateMillis = it }
                        showDatePicker = false
                    }
                ) { Text("Seç") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("İptal") }
            }
        ) {
            DatePicker(state = dateState)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (initialRecord == null) "Yeni Gelişim Kaydı" else "Gelişim Kaydını Düzenle")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Yalnızca gelişim basamağı, gerçekleştiği tarih ve yazılı not kaydedilir.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text("Gelişim Basamağı", style = MaterialTheme.typography.labelLarge)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    MovementMilestoneType.entries.forEach { item ->
                        val isSelected = selectedMilestone == item
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { selectedMilestone = item }
                                .testTag("milestone_option_${item.name}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = item.titleTr,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                Text("Gerçekleştiği Tarih", style = MaterialTheme.typography.labelLarge)
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("movement_date_picker_button")
                ) {
                    Icon(Icons.Rounded.CalendarToday, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(TrDateFormat.date(achievedDateMillis))
                }

                OutlinedTextField(
                    value = parentNote,
                    onValueChange = { if (it.length <= 1000) parentNote = it },
                    label = { Text("Ebeveynin Yazılı Notu") },
                    placeholder = { Text("Örn. Oyun matı üzerinde ilk kez kollarıyla kendini öne taşıdı...") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("movement_parent_note_input")
                )

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Otomatik kayıt tarihi: $autoCreatedDisplay",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedMilestone, achievedDateMillis, parentNote) },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("save_movement_record_button")
            ) {
                Text(if (initialRecord == null) "Kaydet" else "Güncelle")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text("İptal")
            }
        }
    )
}

@Composable
fun MovementDeleteConfirmDialog(
    record: MovementRecordEntity,
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    val milestone = MovementMilestoneType.fromRaw(record.milestoneType)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Gelişim Kaydını Sil") },
        text = {
            Text("\"${milestone.titleTr}\" (${TrDateFormat.date(record.achievedDateMillis)}) kaydını silmek istediğinize emin misiniz?")
        },
        confirmButton = {
            Button(
                onClick = onConfirmDelete,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.testTag("confirm_delete_movement_record_button")
            ) {
                Text("Sil")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Vazgeç") }
        }
    )
}

@Composable
fun FirstMovesHealthSafetyDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.HealthAndSafety, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Sağlık ve Güvenlik Rehberi")
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FirstMovesCatalog.healthAndSafetyGuidelines.forEachIndexed { idx, line ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${idx + 1}. $line",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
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
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = FirstMovesCatalog.WALKING_NEVER_FORCE_NOTE,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Anladım") }
        }
    )
}
