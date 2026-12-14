package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.local.*
import com.example.domain.*
import com.example.notifications.ReminderScheduler
import com.example.reports.PdfReportExporter
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import java.util.concurrent.TimeUnit

enum class ReportPeriod(val labelTr: String, val days: Long) {
    DAILY("Günlük", 1L),
    WEEKLY("Haftalık", 7L),
    MONTHLY("Aylık", 30L)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    selectedBaby: BabyProfile?,
    feedings: List<FeedingEntity>,
    sleeps: List<SleepEntity>,
    diapers: List<DiaperEntity>,
    growths: List<GrowthEntity>,
    healths: List<HealthEntity>,
    onBack: () -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    var period by remember { mutableStateOf(ReportPeriod.WEEKLY) }

    val layoutDirection = LocalLayoutDirection.current

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("Akıllı Raporlama") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri")
                    }
                }
            )
        }
    ) { padding ->
        if (selectedBaby == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .consumeWindowInsets(padding)
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateCard(
                    title = "Bebek profili seçilmedi",
                    description = "Rapor oluşturmak ve PDF dışa aktarmak için önce bir bebek profili oluşturun."
                )
            }
            return@Scaffold
        }

        val cutoff = remember(period) { System.currentTimeMillis() - TimeUnit.DAYS.toMillis(period.days) }
        val pFeeds = remember(feedings, cutoff) { feedings.filter { it.timestampMillis >= cutoff } }
        val pSleeps = remember(sleeps, cutoff) { sleeps.filter { !it.active && it.startMillis >= cutoff } }
        val pDiapers = remember(diapers, cutoff) { diapers.filter { it.timestampMillis >= cutoff } }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(padding),
            contentPadding = PaddingValues(
                start = padding.calculateStartPadding(layoutDirection) + 16.dp,
                top = padding.calculateTopPadding() + 16.dp,
                end = padding.calculateEndPadding(layoutDirection) + 16.dp,
                bottom = padding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReportPeriod.entries.forEach { p ->
                        FilterChip(
                            selected = period == p,
                            onClick = { period = p },
                            label = { Text(p.labelTr) }
                        )
                    }
                }
            }

            item {
                ElevatedCard(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("${selectedBaby.fullName} — ${period.labelTr} Özet", style = MaterialTheme.typography.titleLarge)
                        Text("Beslenme: ${pFeeds.size} öğün • Anne sütü ${pFeeds.sumOf { it.leftMinutes + it.rightMinutes }} dk • Biberon ${pFeeds.sumOf { it.amountMl }} ml", style = MaterialTheme.typography.bodyMedium)
                        val totalSleepMin = pSleeps.sumOf { it.durationMinutes }
                        Text("Uyku: ${pSleeps.size} kayıt • Toplam ${totalSleepMin / 60} sa ${totalSleepMin % 60} dk", style = MaterialTheme.typography.bodyMedium)
                        Text("Bez Değişimi: ${pDiapers.size} kez • Islak: ${pDiapers.count { it.diaperType == DiaperType.WET.name || it.diaperType == DiaperType.BOTH.name }}", style = MaterialTheme.typography.bodyMedium)
                        val latestGrowth = growths.lastOrNull()
                        if (latestGrowth != null) {
                            Text("Son Büyüme: ${latestGrowth.weightKg} kg • ${latestGrowth.heightCm} cm • Baş ${latestGrowth.headCm} cm", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        val res = PdfReportExporter.generateAndSharePdf(
                            context = context,
                            baby = selectedBaby,
                            periodLabel = period.labelTr,
                            feedings = pFeeds,
                            sleeps = pSleeps,
                            diapers = pDiapers,
                            growths = growths,
                            healths = healths
                        )
                        if (res.isFailure) {
                            onFeedback("PDF oluşturulamadı: ${res.exceptionOrNull()?.localizedMessage ?: "Hata"}")
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("export_pdf_button")
                ) {
                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("PDF Dışa Aktar ve Paylaş")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsAndRemindersScreen(
    userProfile: UserProfile?,
    userEmail: String,
    selectedBaby: BabyProfile?,
    reminders: List<ReminderEntity>,
    followSystemTheme: Boolean,
    darkModeEnabled: Boolean,
    autoWhisperMode: Boolean = false,
    isSyncing: Boolean,
    isDeletingAccount: Boolean = false,
    isPremium: Boolean,
    isPhysioAdmin: Boolean,
    activePremiumPlan: PremiumPlan?,
    onBack: () -> Unit,
    onOpenPremium: () -> Unit,
    onOpenPhysioAsk: () -> Unit,
    onUpdateUserProfile: (String, RelationRole) -> Unit,
    onUpdateTheme: (Boolean, Boolean) -> Unit,
    onToggleAutoWhisper: (Boolean) -> Unit = {},
    onCreateInvite: (BabyProfile, String?) -> Unit,
    onJoinWithInvite: (String) -> Unit,
    onSaveReminder: (ReminderCategory, String, String, Int, Int, Boolean, Boolean) -> Unit,
    onToggleReminder: (ReminderEntity) -> Unit,
    onDeleteReminder: (String) -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit = {},
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    var displayName by remember(userProfile?.displayName) { mutableStateOf(userProfile?.displayName ?: "") }
    var role by remember(userProfile?.relationRole) { mutableStateOf(RelationRole.fromRaw(userProfile?.relationRole)) }
    var inviteEmail by remember { mutableStateOf("") }
    var joinCodeInput by remember { mutableStateOf("") }
    var showAddReminderDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            ReminderScheduler.sendTestNotification(
                context,
                "Minik Adımlar Bildirimleri Aktif",
                "Beslenme, uyku ve aşı hatırlatmalarınız zamanında ulaşacak."
            )
            onFeedback("Bildirim izni verildi.")
        } else {
            onFeedback("Bildirim izni reddedildi; hatırlatıcılar sesli bildirim gösteremeyebilir.")
        }
    }

    if (showAddReminderDialog) {
        AddReminderDialog(
            onDismiss = { showAddReminderDialog = false },
            onSave = { cat, title, msg, hr, min, repeat ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                ) {
                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                onSaveReminder(cat, title, msg, hr, min, repeat, true)
                showAddReminderDialog = false
            }
        )
    }

    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = { if (!isDeletingAccount) showDeleteAccountDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text("Hesabı ve Tüm Verileri Sil") },
            text = {
                Text(
                    "Bu işlem geri alınamaz. Size ait tüm bebek profilleri, beslenme, uyku, bez, gelişim, aşı, anı ve hatırlatıcı kayıtlarınız ile Uzm. Fizyoterapist sorularınız buluttan ve cihazdan kalıcı olarak silinecektir. Ortak aile profillerinden ise yalnızca sizin üyeliğiniz kaldırılır.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteAccountDialog = false
                        onDeleteAccount()
                    },
                    enabled = !isDeletingAccount,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("confirm_delete_account_button")
                ) {
                    Text("Kalıcı Olarak Sil")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteAccountDialog = false },
                    enabled = !isDeletingAccount,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("cancel_delete_account_button")
                ) {
                    Text("Vazgeç")
                }
            }
        )
    }

    val layoutDirection = LocalLayoutDirection.current

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("Ayarlar, Aile ve Bildirimler") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(padding),
            contentPadding = PaddingValues(
                start = padding.calculateStartPadding(layoutDirection) + 16.dp,
                top = padding.calculateTopPadding() + 16.dp,
                end = padding.calculateEndPadding(layoutDirection) + 16.dp,
                bottom = padding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Ebeveyn Profili
            item {
                ElevatedCard(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Ebeveyn Profili", style = MaterialTheme.typography.titleLarge)
                        Text(userEmail.ifBlank { "Google Hesabı" }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { displayName = it },
                            label = { Text("Ad Soyad") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(RelationRole.entries) { r ->
                                FilterChip(selected = role == r, onClick = { role = r }, label = { Text(r.labelTr) })
                            }
                        }
                        Button(
                            onClick = { onUpdateUserProfile(displayName, role) },
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                        ) {
                            Text("Ebeveyn Profilini Kaydet")
                        }
                    }
                }
            }

            // 1b. Minik Adımlar Premium & Uzm. Fizyoterapist Desteği
            item {
                ElevatedCard(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = if (isPhysioAdmin || isPremium) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (isPhysioAdmin) Icons.Rounded.VerifiedUser else Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when {
                                        isPhysioAdmin -> "Yönetici Uzm. Fizyoterapist Hesabı Aktif"
                                        isPremium -> "Premium Üyelik Aktif"
                                        else -> "Minik Adımlar Premium"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = when {
                                        isPhysioAdmin -> "${userEmail.ifBlank { AdminConfig.PHYSIO_ADMIN_EMAIL }} ile tüm özellikler açık ve gelen ebeveyn sorularını yanıtlayabilirsiniz."
                                        isPremium -> "${activePremiumPlan?.labelTr ?: "Premium"} ile Uzm. Fizyoterapiste Sor erişiminiz açık."
                                        else -> "Uzm. Fizyoterapiste soru sorabilmek için Premium üyeliğe geçin."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (isPhysioAdmin) {
                            Button(
                                onClick = onOpenPhysioAsk,
                                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                            ) {
                                Text("Gelen Soruları Yanıtla")
                            }
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = onOpenPremium,
                                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                                ) {
                                    Text(if (isPremium) "Planı Yönet" else "Premium'a Geç")
                                }
                                FilledTonalButton(
                                    onClick = onOpenPhysioAsk,
                                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = "Uzm. Fizyoterapiste Sor",
                                        textAlign = TextAlign.Center,
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Anne & Baba Ortak Kullanım / Aile Daveti
            item {
                ElevatedCard(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Aile Paylaşımı (Anne ve Baba Ortak Kullanım)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (selectedBaby != null) {
                            Text(
                                "Aktif bebek (${selectedBaby.firstName}) Davet Kodu: ${selectedBaby.inviteCode}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                "Paylaşılan aile üyesi sayısı: ${selectedBaby.memberUids.size}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedTextField(
                                value = inviteEmail,
                                onValueChange = { inviteEmail = it },
                                label = { Text("Davet edilecek e-posta (opsiyonel)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            FilledTonalButton(
                                onClick = { onCreateInvite(selectedBaby, inviteEmail.ifBlank { null }) },
                                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Davet Kodunu Aktifleştir")
                            }
                        }
                        HorizontalDivider()
                        Text("Başka Bir Bebek Profiline Katıl", style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = joinCodeInput,
                                onValueChange = { joinCodeInput = it.uppercase() },
                                label = { Text("Davet Kodu") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    onJoinWithInvite(joinCodeInput)
                                    joinCodeInput = ""
                                },
                                enabled = joinCodeInput.trim().length >= 6,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) { Text("Katıl") }
                        }
                    }
                }
            }

            // 3. Kişiselleştirilebilir Bildirimler
            item {
                ElevatedCard(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Bildirimler ve Hatırlatıcılar", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            FilledTonalButton(
                                onClick = { showAddReminderDialog = true },
                                enabled = selectedBaby != null
                            ) {
                                Icon(Icons.Rounded.AddAlert, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Ekle")
                            }
                        }
                        if (reminders.isEmpty()) {
                            Text("Aktif hatırlatıcı yok.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            reminders.forEach { rem ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(rem.title, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "${ReminderCategory.fromRaw(rem.category).labelTr} • ${"%02d:%02d".format(rem.hourOfDay, rem.minuteOfHour)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = rem.enabled,
                                        onCheckedChange = {
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                            ) {
                                                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            }
                                            onToggleReminder(rem)
                                        }
                                    )
                                    IconButton(onClick = { onDeleteReminder(rem.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hatırlatıcıyı sil")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Tema ve Senkronizasyon
            item {
                ElevatedCard(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Görünüm, Fısıltı Modu ve Bulut", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = followSystemTheme,
                                onClick = { onUpdateTheme(true, darkModeEnabled) },
                                label = { Text("Sistem") }
                            )
                            FilterChip(
                                selected = !followSystemTheme && !darkModeEnabled,
                                onClick = { onUpdateTheme(false, false) },
                                label = { Text("Gündüz") }
                            )
                            FilterChip(
                                selected = !followSystemTheme && darkModeEnabled,
                                onClick = { onUpdateTheme(false, true) },
                                label = { Text("Fısıltı (Gece)") }
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Otomatik Gece Fısıltı Modu",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "22:00 – 06:00 arasında düşük ışıklı gece temasını otomatik açar.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = autoWhisperMode,
                                onCheckedChange = onToggleAutoWhisper,
                                modifier = Modifier.testTag("auto_whisper_switch")
                            )
                        }
                        FilledTonalButton(
                            onClick = onSyncNow,
                            enabled = !isSyncing,
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Rounded.CloudSync, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (isSyncing) "Eşitleniyor..." else "Çevrimdışı Kayıtları Buluta Eşitle")
                        }
                        OutlinedButton(
                            onClick = onSignOut,
                            enabled = !isDeletingAccount,
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("sign_out_button"),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Güvenli Çıkış Yap")
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Button(
                            onClick = { showDeleteAccountDialog = true },
                            enabled = !isDeletingAccount,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("delete_account_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                contentColor = MaterialTheme.colorScheme.onErrorContainer
                            )
                        ) {
                            if (isDeletingAccount) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Hesap ve Veriler Siliniyor...")
                            } else {
                                Icon(Icons.Rounded.DeleteForever, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Hesabımı ve Verilerimi Sil")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddReminderDialog(
    onDismiss: () -> Unit,
    onSave: (ReminderCategory, String, String, Int, Int, Boolean) -> Unit
) {
    var category by remember { mutableStateOf(ReminderCategory.FEEDING) }
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var hourText by remember { mutableStateOf("09") }
    var minuteText by remember { mutableStateOf("00") }
    var repeatDaily by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Yeni Hatırlatıcı") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ReminderCategory.entries) { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat.labelTr) })
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Başlık") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Bildirim Metni") },
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = hourText,
                        onValueChange = { hourText = it.filter(Char::isDigit).take(2) },
                        label = { Text("Saat (0-23)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minuteText,
                        onValueChange = { minuteText = it.filter(Char::isDigit).take(2) },
                        label = { Text("Dakika (0-59)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Her gün tekrarla")
                    Switch(checked = repeatDaily, onCheckedChange = { repeatDaily = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val hr = (hourText.toIntOrNull() ?: 9).coerceIn(0, 23)
                    val min = (minuteText.toIntOrNull() ?: 0).coerceIn(0, 59)
                    onSave(
                        category,
                        title.ifBlank { "${category.labelTr} Hatırlatması" },
                        message.ifBlank { "Planlı kontrol zamanı." },
                        hr,
                        min,
                        repeatDaily
                    )
                }
            ) { Text("Kaydet") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("İptal") } }
    )
}
