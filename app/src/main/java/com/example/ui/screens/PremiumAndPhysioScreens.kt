package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.billing.PlayBillingManager
import com.example.data.local.PhysioQuestionEntity
import com.example.domain.*
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.TrDateFormat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumMembershipScreen(
    isPremium: Boolean,
    activePlan: PremiumPlan?,
    activatedAtMillis: Long,
    billingBusy: Boolean,
    formattedPrices: Map<String, String>,
    onBack: () -> Unit,
    onPurchasePlan: (PremiumPlan) -> Unit,
    onRestorePurchases: () -> Unit,
    onOpenPhysioAsk: () -> Unit
) {
    var selectedPlan by remember(activePlan) {
        mutableStateOf(activePlan ?: PremiumPlan.MONTHLY)
    }
    val uriHandler = LocalUriHandler.current

    val layoutDirection = LocalLayoutDirection.current

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("Minik Adımlar Premium", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("premium_back_button")
                    ) {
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
            item {
                ElevatedCard(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = if (isPremium) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WorkspacePremium,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isPremium) "Premium Üyeliğiniz Aktif" else "Minik Adımlar Premium",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isPremium) {
                                        val planLabel = activePlan?.labelTr ?: "Premium Plan"
                                        if (activatedAtMillis > 0L) {
                                            "$planLabel • Başlangıç: ${TrDateFormat.date(activatedAtMillis)}"
                                        } else {
                                            "$planLabel aktif"
                                        }
                                    } else {
                                        "Uzm. Fizyoterapist desteğiyle bebeğinizin hareket gelişimini güvenle takip edin."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (isPremium) {
                            Button(
                                onClick = onOpenPhysioAsk,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("premium_open_physio_button")
                            ) {
                                Icon(Icons.Rounded.QuestionAnswer, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Uzm. Fizyoterapiste Sor Ekranına Git")
                            }
                        }
                    }
                }
            }

            item {
                ElevatedCard(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Premium Ayrıcalıkları",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        val perks = listOf(
                            "Uzm. Fizyoterapiste Sor modülüne tam erişim ve soru gönderme",
                            "Emekleme, yürüme, duruş ve kas gelişimi hakkında bireysel danışma",
                            "Prematüre bebeklerde düzeltilmiş yaş odaklı Uzm. Fizyoterapist soruları",
                            "Aynı aile hesabındaki tüm bebek profilleri için geçerli üyelik"
                        )
                        perks.forEach { perk ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(text = perk, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = if (isPremium) "Üyelik Planınız" else "Plan Seçin",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            items(PremiumPlan.entries) { plan ->
                val isSelected = selectedPlan == plan
                val isCurrentActive = isPremium && activePlan == plan
                val productId = PlayBillingManager.productIdForPlan(plan)
                val displayPrice = formattedPrices[productId] ?: plan.priceLabelTr
                ElevatedCard(
                    onClick = { selectedPlan = plan },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("premium_plan_card_${plan.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = { selectedPlan = plan }
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(plan.labelTr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                if (plan.badgeTr != null) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.tertiaryContainer,
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = plan.badgeTr,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                if (isCurrentActive) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primary,
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = "Aktif",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = plan.descriptionTr,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = displayPrice,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = plan.periodLabelTr,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                val selectedProductId = PlayBillingManager.productIdForPlan(selectedPlan)
                val selectedPrice = formattedPrices[selectedProductId] ?: selectedPlan.priceLabelTr
                if (!isPremium || activePlan != selectedPlan) {
                    Button(
                        onClick = { onPurchasePlan(selectedPlan) },
                        enabled = !billingBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("activate_premium_button")
                    ) {
                        if (billingBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Google Play Bağlanıyor...")
                        } else {
                            Icon(Icons.Rounded.WorkspacePremium, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (isPremium) {
                                    "${selectedPlan.labelTr} Planına Geç ($selectedPrice)"
                                } else {
                                    "Premium Al ($selectedPrice ${selectedPlan.periodLabelTr})"
                                }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onRestorePurchases,
                    enabled = !billingBusy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("restore_purchases_button")
                ) {
                    Icon(Icons.Rounded.Restore, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Satın Alımları Geri Yükle")
                }
                if (isPremium) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                uriHandler.openUri(
                                    "https://play.google.com/store/account/subscriptions?sku=${PlayBillingManager.PRODUCT_ID_MONTHLY}&package=com.minikadimlar.bebekgelisimi"
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("manage_subscription_button")
                    ) {
                        Icon(Icons.Rounded.OpenInNew, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Google Play Aboneliklerini Yönet")
                    }
                }
            }
        }
    }
}

private enum class AdminQuestionFilter(val labelTr: String) {
    ALL("Tümü"),
    PENDING("Yanıt Bekleyenler"),
    ANSWERED("Yanıtlananlar")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhysioAskScreen(
    selectedBaby: BabyProfile?,
    isPremium: Boolean,
    isPhysioAdmin: Boolean,
    questions: List<PhysioQuestionEntity>,
    onBack: () -> Unit,
    onOpenPremium: () -> Unit,
    onSubmitQuestion: (PhysioTopic, String) -> Unit,
    onAnswerQuestion: (PhysioQuestionEntity, String) -> Unit,
    onDeleteQuestion: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedTopic by remember { mutableStateOf(PhysioTopic.CRAWLING) }
    var questionText by remember { mutableStateOf("") }
    var deletingQuestion by remember { mutableStateOf<PhysioQuestionEntity?>(null) }
    var replyingQuestion by remember { mutableStateOf<PhysioQuestionEntity?>(null) }
    var answerDraft by remember { mutableStateOf("") }
    var adminFilter by remember { mutableStateOf(AdminQuestionFilter.ALL) }
    var hasNotifPermission by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        )
    }
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
    }

    LaunchedEffect(isPhysioAdmin) {
        if (isPhysioAdmin &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !hasNotifPermission
        ) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val pendingCount = remember(questions) {
        questions.count { PhysioQuestionStatus.fromRaw(it.status) == PhysioQuestionStatus.PENDING }
    }
    val answeredCount = remember(questions) {
        questions.count { PhysioQuestionStatus.fromRaw(it.status) == PhysioQuestionStatus.ANSWERED }
    }
    val displayedQuestions = remember(questions, isPhysioAdmin, adminFilter) {
        if (!isPhysioAdmin) {
            questions
        } else {
            when (adminFilter) {
                AdminQuestionFilter.ALL -> questions
                AdminQuestionFilter.PENDING -> questions.filter {
                    PhysioQuestionStatus.fromRaw(it.status) == PhysioQuestionStatus.PENDING
                }
                AdminQuestionFilter.ANSWERED -> questions.filter {
                    PhysioQuestionStatus.fromRaw(it.status) == PhysioQuestionStatus.ANSWERED
                }
            }
        }
    }

    deletingQuestion?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingQuestion = null },
            title = { Text("Soruyu Sil") },
            text = { Text("Bu Uzm. Fizyoterapist danışma kaydını silmek istediğinize emin misiniz?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteQuestion(target.id)
                        deletingQuestion = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Sil") }
            },
            dismissButton = {
                TextButton(onClick = { deletingQuestion = null }) { Text("İptal") }
            }
        )
    }

    replyingQuestion?.let { target ->
        val trimmedLen = answerDraft.trim().length
        AlertDialog(
            onDismissRequest = { replyingQuestion = null },
            title = { Text("Uzm. Fizyoterapist Yanıtı Yaz") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val sender = target.parentName?.takeIf { it.isNotBlank() } ?: "Ebeveyn"
                    Text(
                        text = "$sender • ${target.babyName} (${target.babyAgeMonths}. ay)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = target.questionText,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    OutlinedTextField(
                        value = answerDraft,
                        onValueChange = { if (it.length <= 2000) answerDraft = it },
                        label = { Text("Yanıtınız") },
                        placeholder = { Text("Ebeveyne yönelik değerlendirme ve güvenli yönlendirmenizi yazın...") },
                        supportingText = {
                            Text(
                                if (trimmedLen < 5) "En az 5 karakter yazmalısınız ($trimmedLen / 2000)"
                                else "$trimmedLen / 2000 karakter"
                            )
                        },
                        minLines = 4,
                        maxLines = 8,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("physio_admin_reply_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAnswerQuestion(target, answerDraft.trim())
                        replyingQuestion = null
                        answerDraft = ""
                    },
                    enabled = trimmedLen >= 5,
                    modifier = Modifier.testTag("physio_admin_reply_submit_button")
                ) {
                    Text("Yanıtı Gönder")
                }
            },
            dismissButton = {
                TextButton(onClick = { replyingQuestion = null }) { Text("İptal") }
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
                    Text(
                        if (isPhysioAdmin) "Uzm. Fizyoterapist Admin Paneli" else "Uzm. Fizyoterapiste Sor",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("physio_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri")
                    }
                },
                actions = {
                    if (isPhysioAdmin) {
                        AssistChip(
                            onClick = {},
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("Yönetici") },
                            modifier = Modifier.padding(end = 8.dp).testTag("physio_admin_badge_chip")
                        )
                    } else {
                        AssistChip(
                            onClick = onOpenPremium,
                            leadingIcon = {
                                Icon(
                                    imageVector = if (isPremium) Icons.Rounded.WorkspacePremium else Icons.Rounded.Lock,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(if (isPremium) "Premium" else "Kilidi Aç") },
                            modifier = Modifier.padding(end = 8.dp).testTag("physio_premium_chip")
                        )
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.HealthAndSafety,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Text(
                            text = if (isPhysioAdmin) {
                                "Yazdığınız yanıtlar anında soru soran ebeveynin hesabında görüntülenir. Tıbbi acil durumlarda hekim değerlendirmesi önerin."
                            } else {
                                "Uzm. Fizyoterapist değerlendirmesi bilgilendirme amaçlıdır; acil durumlarda veya ani beceri kaybında mutlaka çocuk doktorunuza başvurun."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }

            if ((isPhysioAdmin || isPremium) &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                !hasNotifPermission
            ) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().testTag("physio_notif_permission_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (isPhysioAdmin) {
                                    "Yeni soru geldiğinde anında bildirim almak için bildirim izni verin."
                                } else {
                                    "Sorunuz yanıtlandığında bildirim alabilmek için bildirim izni verin."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            FilledTonalButton(
                                onClick = {
                                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text("Aç")
                            }
                        }
                    }
                }
            }

            if (isPhysioAdmin) {
                item {
                    ElevatedCard(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("physio_admin_summary_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.VerifiedUser,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = AdminConfig.PHYSIO_ADMIN_DISPLAY_NAME,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = AdminConfig.PHYSIO_ADMIN_EMAIL,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text("Yanıt Bekleyen", style = MaterialTheme.typography.labelSmall)
                                        Text(
                                            "$pendingCount soru",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                Surface(
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text("Yanıtlanan", style = MaterialTheme.typography.labelSmall)
                                        Text(
                                            "$answeredCount soru",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.tertiary
                                        )
                                    }
                                }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(AdminQuestionFilter.entries) { filter ->
                                    FilterChip(
                                        selected = adminFilter == filter,
                                        onClick = { adminFilter = filter },
                                        label = { Text(filter.labelTr, maxLines = 1) },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("physio_admin_filter_${filter.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (!isPhysioAdmin && !isPremium) {
                item {
                    ElevatedCard(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("physio_locked_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Premium gerekli",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Text(
                                text = "Uzm. Fizyoterapiste Soru Sormak İçin Premium Gerekli",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Emekleme pozisyonları, yürüme adımları, kas tonusu ve prematüre gelişimi hakkındaki sorularınızı Uzm. Fizyoterapiste iletmek için Premium üyeliğe geçin.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Örnek Danışma Konuları",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    PhysioTopic.entries.forEach { topic ->
                                        Text("• ${topic.labelTr}", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                            Button(
                                onClick = onOpenPremium,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("physio_upgrade_premium_button")
                            ) {
                                Icon(Icons.Rounded.WorkspacePremium, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Premium Üyelik Satın Al")
                            }
                        }
                    }
                }
            } else if (selectedBaby == null && !isPhysioAdmin) {
                item {
                    EmptyStateCard(
                        title = "Bebek Profili Seçilmedi",
                        description = "Uzm. Fizyoterapiste soru gönderebilmek için önce Ana Sayfadan bir bebek profili seçin veya ekleyin.",
                        icon = Icons.Rounded.ChildCare
                    )
                }
            } else if (selectedBaby != null) {
                item {
                    ElevatedCard(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth().testTag("physio_composer_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Uzm. Fizyoterapiste Yeni Soru Sor",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${selectedBaby.fullName} • ${selectedBaby.ageSummaryTr()}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "Premium Aktif",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Text("Konu Başlığı", style = MaterialTheme.typography.labelLarge)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(PhysioTopic.entries) { topic ->
                                    FilterChip(
                                        selected = selectedTopic == topic,
                                        onClick = { selectedTopic = topic },
                                        label = { Text(topic.labelTr, maxLines = 1) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = questionText,
                                onValueChange = { if (it.length <= 1000) questionText = it },
                                label = { Text("Uzm. Fizyoterapiste Sorunuz") },
                                placeholder = {
                                    Text("Örn. Bebeğim 8 aylık, yüzüstü oyunlarda ellerinin üzerine kalkıyor ancak henüz ileri doğru emeklemiyor...")
                                },
                                supportingText = {
                                    val len = questionText.trim().length
                                    Text(
                                        if (len < 10) "En az 10 karakter yazmalısınız ($len / 1000)"
                                        else "$len / 1000 karakter"
                                    )
                                },
                                minLines = 4,
                                maxLines = 7,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("physio_question_input")
                            )

                            Button(
                                onClick = {
                                    onSubmitQuestion(selectedTopic, questionText)
                                    questionText = ""
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPermission) {
                                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                },
                                enabled = questionText.trim().length >= 10,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("physio_submit_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Uzm. Fizyoterapiste Gönder")
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = if (isPhysioAdmin) {
                        "Gelen Ebeveyn Soruları (${displayedQuestions.size})"
                    } else {
                        "Gönderdiğiniz Sorular (${displayedQuestions.size})"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (displayedQuestions.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = if (isPhysioAdmin) "Bu filtrede soru bulunmuyor" else "Henüz gönderilmiş soru yok",
                        description = when {
                            isPhysioAdmin -> "Ebeveynler Uzm. Fizyoterapiste Sor bölümünden soru gönderdiğinde tüm sorular burada gerçek zamanlı olarak listelenir."
                            isPremium -> "Yukarıdaki formdan bebeğinizin hareket gelişimiyle ilgili ilk sorunuzu gönderebilirsiniz."
                            else -> "Premium üyeliğinizi aktifleştirdiğinizde gönderdiğiniz tüm Uzm. Fizyoterapist soruları burada listelenir."
                        },
                        icon = Icons.Rounded.QuestionAnswer
                    )
                }
            } else {
                items(displayedQuestions, key = { it.id }) { item ->
                    val status = PhysioQuestionStatus.fromRaw(item.status)
                    val topic = PhysioTopic.fromRaw(item.topic)
                    val hasAnswer = !item.answerText.isNullOrBlank()
                    ElevatedCard(
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth().testTag("physio_question_card_${item.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    if (isPhysioAdmin) {
                                        val senderLabel = item.parentName?.takeIf { it.isNotBlank() } ?: "Ebeveyn"
                                        Text(
                                            text = "$senderLabel • ${item.babyName} (${item.babyAgeMonths}. ay)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${topic.labelTr} • ${TrDateFormat.dateTime(item.createdAtMillis)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    } else {
                                        Text(
                                            text = "${item.babyName} (${item.babyAgeMonths}. ay) • ${topic.labelTr}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = TrDateFormat.dateTime(item.createdAtMillis),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Surface(
                                    color = if (status == PhysioQuestionStatus.ANSWERED) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    },
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = status.labelTr,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                if (!isPhysioAdmin) {
                                    IconButton(
                                        onClick = { deletingQuestion = item },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Soruyu sil")
                                    }
                                }
                            }

                            Text(text = item.questionText, style = MaterialTheme.typography.bodyMedium)

                            if (hasAnswer) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = item.answeredBy?.takeIf { it.isNotBlank() }
                                                    ?: AdminConfig.PHYSIO_ADMIN_DISPLAY_NAME,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (item.answeredAtMillis > 0L) {
                                                Text(
                                                    text = TrDateFormat.dateTime(item.answeredAtMillis),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Text(text = item.answerText.orEmpty(), style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }

                            if (isPhysioAdmin) {
                                FilledTonalButton(
                                    onClick = {
                                        answerDraft = item.answerText.orEmpty()
                                        replyingQuestion = item
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("physio_admin_reply_button_${item.id}")
                                ) {
                                    Icon(
                                        imageVector = if (hasAnswer) Icons.Rounded.Edit else Icons.Rounded.Reply,
                                        contentDescription = null
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(if (hasAnswer) "Yanıtı Güncelle" else "Yanıt Yaz")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
