package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ads.AdMobManager
import com.example.data.preferences.UserPreferences
import com.example.data.repository.MinikRepository
import com.example.domain.BabyProfile
import com.example.domain.PhysioQuestionStatus
import com.example.domain.SleepType
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.firebase.ensureFirebaseInitialized
import com.example.firebase.signOut
import com.example.firebase.unwrapActivity
import com.example.notifications.LeapNotificationScheduler
import com.example.notifications.ReminderScheduler
import com.example.ui.components.AdMobBannerBar
import com.example.ui.components.OrbitClockMath
import com.example.ui.screens.*
import com.example.ui.theme.DayAuraLavender
import com.example.ui.theme.DayAuraPeach
import com.example.ui.theme.DayAuraSage
import com.example.ui.theme.MinikAdimlarTheme
import com.example.ui.viewmodel.MainViewModel
import java.util.Calendar
import kotlinx.coroutines.delay
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

private enum class PrimaryTab(
    val labelTr: String,
    val icon: ImageVector,
    val testTagName: String
) {
    HOME("Ana Sayfa", Icons.Rounded.Home, "nav_home"),
    GAMES("Oyunlar", Icons.Rounded.Toys, "nav_games"),
    CARE("Bakım", Icons.Rounded.ChildFriendly, "nav_care"),
    DEV("Gelişim", Icons.AutoMirrored.Rounded.ShowChart, "nav_dev"),
    HEALTH("Aşı Takibi", Icons.Rounded.Vaccines, "nav_health")
}

private enum class SecondaryRoute {
    NONE,
    FIRST_MOVES,
    MEMORIES,
    REPORTS,
    SETTINGS,
    PHYSIO_ASK,
    PREMIUM,
    LEAP_CALENDAR
}

class MainActivity : ComponentActivity() {
    private val pendingNavRoute = MutableStateFlow<String?>(null)
    private val pendingLeapBabyId = MutableStateFlow<String?>(null)
    private val pendingLeapStageId = MutableStateFlow<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        runCatching {
            ReminderScheduler.ensureChannel(this)
            LeapNotificationScheduler.ensureChannel(this)
        }
        extractNavExtras(intent)
        enableEdgeToEdge()

        setContent {
            val context = LocalContext.current.applicationContext
            val prefs = remember { UserPreferences(context) }
            val followSystemTheme by prefs.followSystemTheme.collectAsStateWithLifecycle(initialValue = true)
            val darkModeEnabled by prefs.darkModeEnabled.collectAsStateWithLifecycle(initialValue = false)
            val autoWhisperMode by prefs.autoWhisperMode.collectAsStateWithLifecycle(initialValue = false)
            var currentHour by remember { mutableIntStateOf(Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) }
            LaunchedEffect(autoWhisperMode) {
                if (autoWhisperMode) {
                    while (true) {
                        currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                        delay(60_000L)
                    }
                }
            }
            val useDarkTheme = when {
                autoWhisperMode && OrbitClockMath.isWhisperHoursNow(currentHour) -> true
                followSystemTheme -> isSystemInDarkTheme()
                else -> darkModeEnabled
            }
            val requestedRoute by pendingNavRoute.collectAsStateWithLifecycle()
            val requestedLeapBabyId by pendingLeapBabyId.collectAsStateWithLifecycle()
            val requestedLeapStageId by pendingLeapStageId.collectAsStateWithLifecycle()
            val isFirebaseReady = remember(context) { ensureFirebaseInitialized(context) }

            DisposableEffect(useDarkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        lightScrim = android.graphics.Color.TRANSPARENT,
                        darkScrim = android.graphics.Color.TRANSPARENT,
                        detectDarkMode = { useDarkTheme }
                    ),
                    navigationBarStyle = SystemBarStyle.auto(
                        lightScrim = android.graphics.Color.argb(0xe6, 0xFF, 0xFF, 0xFF),
                        darkScrim = android.graphics.Color.argb(0x80, 0x1b, 0x1b, 0x1b),
                        detectDarkMode = { useDarkTheme }
                    )
                )
                onDispose { }
            }

            MinikAdimlarTheme(darkTheme = useDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (!isFirebaseReady) {
                        FirebaseConfigMissingScreen()
                    } else {
                        AuthenticatedAppRoot(
                            context = context,
                            prefs = prefs,
                            followSystemTheme = followSystemTheme,
                            darkModeEnabled = darkModeEnabled,
                            autoWhisperMode = autoWhisperMode,
                            isDarkTheme = useDarkTheme,
                            requestedRoute = requestedRoute,
                            requestedLeapBabyId = requestedLeapBabyId,
                            requestedLeapStageId = requestedLeapStageId,
                            onConsumeRequestedRoute = {
                                pendingNavRoute.value = null
                                pendingLeapBabyId.value = null
                                pendingLeapStageId.value = null
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractNavExtras(intent)
    }

    private fun extractNavExtras(intent: Intent?) {
        val route = intent?.getStringExtra(ReminderScheduler.EXTRA_OPEN_ROUTE)
        if (!route.isNullOrBlank()) {
            pendingNavRoute.value = route
            pendingLeapBabyId.value = intent.getStringExtra(LeapNotificationScheduler.EXTRA_OPEN_BABY_ID)
            pendingLeapStageId.value = intent.getStringExtra(LeapNotificationScheduler.EXTRA_OPEN_LEAP_STAGE_ID)
        }
    }
}

@Composable
private fun AuthenticatedAppRoot(
    context: android.content.Context,
    prefs: UserPreferences,
    followSystemTheme: Boolean,
    darkModeEnabled: Boolean,
    autoWhisperMode: Boolean,
    isDarkTheme: Boolean,
    requestedRoute: String?,
    requestedLeapBabyId: String?,
    requestedLeapStageId: String?,
    onConsumeRequestedRoute: () -> Unit
) {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        currentUser = Firebase.auth.currentUser
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
        }
    }
    var activeTab by remember { mutableStateOf(PrimaryTab.HOME) }
    var secondaryRoute by remember { mutableStateOf(SecondaryRoute.NONE) }

    LaunchedEffect(currentUser?.uid) {
        activeTab = PrimaryTab.HOME
        secondaryRoute = SecondaryRoute.NONE
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = {
                currentUser = Firebase.auth.currentUser
            }
        )
    } else {
        key(user.uid) {
            val repository = remember { MinikRepository(context) }
            val vm: MainViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        MainViewModel(
                            appContext = context,
                            repository = repository,
                            prefs = prefs,
                            currentUserId = user.uid,
                            initialDisplayName = user.displayName.orEmpty().ifBlank { "Ebeveyn" },
                            initialEmail = user.email.orEmpty(),
                            initialPhotoUrl = user.photoUrl?.toString()
                        )
                    }
                }
            )
            MinikAdimlarAppScaffold(
                viewModel = vm,
                prefs = prefs,
                userEmail = user.email.orEmpty(),
                followSystemTheme = followSystemTheme,
                darkModeEnabled = darkModeEnabled,
                autoWhisperMode = autoWhisperMode,
                isDarkTheme = isDarkTheme,
                activeTab = activeTab,
                onSelectPrimaryTab = { activeTab = it },
                secondaryRoute = secondaryRoute,
                onSelectSecondaryRoute = { secondaryRoute = it },
                requestedRoute = requestedRoute,
                requestedLeapBabyId = requestedLeapBabyId,
                requestedLeapStageId = requestedLeapStageId,
                onConsumeRequestedRoute = onConsumeRequestedRoute
            )
        }
    }
}

@Composable
private fun FirebaseConfigMissingScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        ElevatedCard(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .testTag("firebase_config_missing_card")
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = "Yapılandırma eksik",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(44.dp)
                )
                Text(
                    text = "Uygulama Yapılandırması Eksik",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Bu derleme paketinde Firebase yapılandırma dosyası (google-services.json) eksik olduğu için oturum ve bulut servisleri başlatılamadı. Lütfen app/google-services.json dosyasını GitHub deposuna ekleyip yeni bir sürüm derleyin.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MinikAdimlarAppScaffold(
    viewModel: MainViewModel,
    prefs: UserPreferences,
    userEmail: String,
    followSystemTheme: Boolean,
    darkModeEnabled: Boolean,
    autoWhisperMode: Boolean,
    isDarkTheme: Boolean,
    activeTab: PrimaryTab,
    onSelectPrimaryTab: (PrimaryTab) -> Unit,
    secondaryRoute: SecondaryRoute,
    onSelectSecondaryRoute: (SecondaryRoute) -> Unit,
    requestedRoute: String?,
    requestedLeapBabyId: String?,
    requestedLeapStageId: String?,
    onConsumeRequestedRoute: () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.unwrapActivity() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    var careTabIndex by remember { mutableIntStateOf(0) }
    var devTabIndex by remember { mutableIntStateOf(0) }
    var deepLinkLeapStageId by remember { mutableStateOf<String?>(null) }

    var showAddBabyDialog by remember { mutableStateOf(false) }
    var editingBaby by remember { mutableStateOf<BabyProfile?>(null) }
    var showJoinFamilyDialog by remember { mutableStateOf(false) }
    var adminNotifPrompted by rememberSaveable(viewModel.currentUserId) { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner, activity) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshLeapCalendarDay()
                viewModel.warmUpBilling()
                if (viewModel.isPremiumResolved.value == false && !AdMobManager.canRequestAds.value && activity != null) {
                    AdMobManager.initializeAndRequestConsent(activity, isPremium = false)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val adminNotifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(viewModel.isPhysioAdmin) {
        if (viewModel.isPhysioAdmin &&
            !adminNotifPrompted &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            adminNotifPrompted = true
            adminNotifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(requestedRoute, requestedLeapBabyId, requestedLeapStageId) {
        when (requestedRoute) {
            ReminderScheduler.ROUTE_PHYSIO_ASK -> {
                onSelectSecondaryRoute(SecondaryRoute.PHYSIO_ASK)
                onConsumeRequestedRoute()
            }
            LeapNotificationScheduler.ROUTE_LEAP_CALENDAR -> {
                if (!requestedLeapBabyId.isNullOrBlank()) {
                    viewModel.selectBaby(requestedLeapBabyId)
                }
                deepLinkLeapStageId = requestedLeapStageId
                onSelectSecondaryRoute(SecondaryRoute.LEAP_CALENDAR)
                onConsumeRequestedRoute()
            }
        }
    }

    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val babies by viewModel.babies.collectAsStateWithLifecycle()
    val selectedBaby by viewModel.selectedBaby.collectAsStateWithLifecycle()
    val feedings by viewModel.feedings.collectAsStateWithLifecycle()
    val sleeps by viewModel.sleeps.collectAsStateWithLifecycle()
    val diapers by viewModel.diapers.collectAsStateWithLifecycle()
    val growths by viewModel.growths.collectAsStateWithLifecycle()
    val milestones by viewModel.milestones.collectAsStateWithLifecycle()
    val healths by viewModel.healths.collectAsStateWithLifecycle()
    val memories by viewModel.memories.collectAsStateWithLifecycle()
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()
    val movementRecords by viewModel.movementRecords.collectAsStateWithLifecycle()
    val movementCompletions by viewModel.movementCompletions.collectAsStateWithLifecycle()
    val leapSettings by viewModel.leapSettings.collectAsStateWithLifecycle()
    val leapSnapshot by viewModel.leapCalendarSnapshot.collectAsStateWithLifecycle()
    val isPremium by viewModel.isPremium.collectAsStateWithLifecycle()
    val isPremiumResolved by viewModel.isPremiumResolved.collectAsStateWithLifecycle()
    val canRequestAds by AdMobManager.canRequestAds.collectAsStateWithLifecycle()
    val activePremiumPlan by viewModel.activePremiumPlan.collectAsStateWithLifecycle()
    val billingBusy by viewModel.billingBusy.collectAsStateWithLifecycle()
    val billingPrices by viewModel.billingPrices.collectAsStateWithLifecycle()
    val physioQuestions by viewModel.physioQuestions.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()
    val isDeletingAccount by viewModel.isDeletingAccount.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.warmUpBilling()
    }

    LaunchedEffect(isPremiumResolved, activity) {
        when (isPremiumResolved) {
            false -> if (activity != null) {
                AdMobManager.initializeAndRequestConsent(activity, isPremium = false)
            }
            true -> AdMobManager.clearLoadedAds()
            null -> {}
        }
    }

    LaunchedEffect(viewModel, activity) {
        viewModel.interstitialTrigger.collect {
            AdMobManager.showInterstitialIfReady(activity, viewModel.isPremium.value)
        }
    }

    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    BackHandler(enabled = secondaryRoute != SecondaryRoute.NONE || activeTab != PrimaryTab.HOME) {
        if (secondaryRoute != SecondaryRoute.NONE) {
            onSelectSecondaryRoute(SecondaryRoute.NONE)
        } else {
            onSelectPrimaryTab(PrimaryTab.HOME)
        }
    }

    if (showAddBabyDialog || editingBaby != null) {
        val targetBaby = editingBaby
        BabyProfileFormDialog(
            initialBaby = targetBaby,
            onDismiss = {
                showAddBabyDialog = false
                editingBaby = null
            },
            onSave = { first, last, gender, birthDate, birthTime, weightGrams, heightCm, headCm, premature, gestWeeks, bloodType, photoUri, notes ->
                if (targetBaby == null) {
                    viewModel.createBaby(
                        firstName = first,
                        lastName = last,
                        gender = gender,
                        birthDateMillis = birthDate,
                        birthTimeText = birthTime,
                        birthWeightGrams = weightGrams,
                        birthHeightCm = heightCm,
                        birthHeadCm = headCm,
                        premature = premature,
                        gestationalWeeks = gestWeeks,
                        bloodType = bloodType,
                        photoUri = photoUri,
                        notes = notes
                    )
                } else {
                    viewModel.updateBaby(
                        targetBaby.copy(
                            firstName = first,
                            lastName = last,
                            gender = gender.name,
                            birthDateMillis = birthDate,
                            birthTimeText = birthTime,
                            birthWeightGrams = weightGrams,
                            birthHeightCm = heightCm,
                            birthHeadCm = headCm,
                            premature = premature,
                            gestationalWeeks = gestWeeks,
                            bloodType = bloodType,
                            photoUri = photoUri,
                            notes = notes
                        )
                    )
                }
                showAddBabyDialog = false
                editingBaby = null
            }
        )
    }

    if (showJoinFamilyDialog) {
        JoinFamilyDialog(
            onDismiss = { showJoinFamilyDialog = false },
            onJoin = { code ->
                viewModel.joinWithInviteCode(code)
                showJoinFamilyDialog = false
            }
        )
    }

    val canvasBackgroundColor = MaterialTheme.colorScheme.background
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(color = canvasBackgroundColor)
                if (!isDarkTheme) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(DayAuraPeach.copy(alpha = 0.65f), Color.Transparent),
                            center = Offset(size.width * 0.12f, size.height * 0.08f),
                            radius = size.maxDimension * 0.46f
                        ),
                        radius = size.maxDimension * 0.46f,
                        center = Offset(size.width * 0.12f, size.height * 0.08f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(DayAuraSage.copy(alpha = 0.58f), Color.Transparent),
                            center = Offset(size.width * 0.92f, size.height * 0.42f),
                            radius = size.maxDimension * 0.48f
                        ),
                        radius = size.maxDimension * 0.48f,
                        center = Offset(size.width * 0.92f, size.height * 0.42f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(DayAuraLavender.copy(alpha = 0.52f), Color.Transparent),
                            center = Offset(size.width * 0.22f, size.height * 0.88f),
                            radius = size.maxDimension * 0.44f
                        ),
                        radius = size.maxDimension * 0.44f,
                        center = Offset(size.width * 0.22f, size.height * 0.88f)
                    )
                }
            }
    ) {
        val isWideScreen = maxWidth >= 840.dp
        val showBottomBanner = (isPremiumResolved == false) && canRequestAds

        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = {
                val snackbarInsetsModifier = if (secondaryRoute == SecondaryRoute.NONE || showBottomBanner) {
                    Modifier
                } else {
                    Modifier.windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
                    )
                }
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = snackbarInsetsModifier
                )
            },
            contentWindowInsets = when {
                secondaryRoute == SecondaryRoute.NONE -> WindowInsets.safeDrawing
                showBottomBanner -> WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
                else -> WindowInsets(0, 0, 0, 0)
            },
            bottomBar = {
                val showOvalBar = !isWideScreen && secondaryRoute == SecondaryRoute.NONE
                if (showOvalBar || showBottomBanner) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(
                                WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (showOvalBar) {
                            FloatingOvalBottomBar(
                                activeTab = activeTab,
                                isDarkTheme = isDarkTheme,
                                hasBottomBannerBelow = showBottomBanner,
                                onSelectTab = onSelectPrimaryTab
                            )
                        }
                        if (showBottomBanner) {
                            AdMobBannerBar(
                                adUnitId = BuildConfig.ADMOB_BANNER_ID,
                                canRequestAds = canRequestAds,
                                isDarkTheme = isDarkTheme
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
            ) {
                if (isWideScreen && secondaryRoute == SecondaryRoute.NONE) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets(0, 0, 0, 0),
                        modifier = Modifier.fillMaxHeight(),
                        header = {
                            Icon(
                                imageVector = Icons.Rounded.ChildCare,
                                contentDescription = "Minik Adımlar",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        }
                    ) {
                        PrimaryTab.entries.forEach { tab ->
                            NavigationRailItem(
                                selected = activeTab == tab,
                                onClick = { onSelectPrimaryTab(tab) },
                                icon = { Icon(tab.icon, contentDescription = tab.labelTr) },
                                label = { Text(tab.labelTr) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(tab.testTagName)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .widthIn(max = 900.dp)
                            .fillMaxWidth()
                    ) {
                        when (secondaryRoute) {
                            SecondaryRoute.FIRST_MOVES -> {
                                FirstMovesScreen(
                                    selectedBaby = selectedBaby,
                                    movementRecords = movementRecords,
                                    movementCompletions = movementCompletions,
                                    onBack = { onSelectSecondaryRoute(SecondaryRoute.NONE) },
                                    onAddRecord = { milestone, dateMs, note ->
                                        viewModel.addMovementRecord(milestone, dateMs, note)
                                    },
                                    onUpdateRecord = viewModel::updateMovementRecord,
                                    onDeleteRecord = viewModel::deleteMovementRecord,
                                    onToggleActivityCompleted = viewModel::toggleMovementActivityCompleted
                                )
                            }

                            SecondaryRoute.MEMORIES -> {
                                Scaffold(
                                    containerColor = Color.Transparent,
                                    contentWindowInsets = WindowInsets.safeDrawing,
                                    topBar = {
                                        TopAppBar(
                                            title = { Text("Dijital Anı Defteri") },
                                            navigationIcon = {
                                                IconButton(onClick = { onSelectSecondaryRoute(SecondaryRoute.NONE) }) {
                                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri")
                                                }
                                            }
                                        )
                                    }
                                ) { memPadding ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .consumeWindowInsets(memPadding)
                                    ) {
                                        MemoriesScreen(
                                            selectedBaby = selectedBaby,
                                            memories = memories,
                                            outerPadding = memPadding,
                                            onAddMemory = viewModel::addMemory,
                                            onDeleteMemory = viewModel::deleteMemory
                                        )
                                    }
                                }
                            }

                            SecondaryRoute.REPORTS -> {
                                ReportsScreen(
                                    selectedBaby = selectedBaby,
                                    feedings = feedings,
                                    sleeps = sleeps,
                                    diapers = diapers,
                                    growths = growths,
                                    healths = healths,
                                    onBack = { onSelectSecondaryRoute(SecondaryRoute.NONE) },
                                    onFeedback = viewModel::postMessage
                                )
                            }

                            SecondaryRoute.SETTINGS -> {
                                SettingsAndRemindersScreen(
                                    userProfile = userProfile,
                                    userEmail = userEmail,
                                    selectedBaby = selectedBaby,
                                    reminders = reminders,
                                    followSystemTheme = followSystemTheme,
                                    darkModeEnabled = darkModeEnabled,
                                    autoWhisperMode = autoWhisperMode,
                                    isSyncing = isSyncing,
                                    isDeletingAccount = isDeletingAccount,
                                    isPremium = isPremium,
                                    isPhysioAdmin = viewModel.isPhysioAdmin,
                                    activePremiumPlan = activePremiumPlan,
                                    onBack = { onSelectSecondaryRoute(SecondaryRoute.NONE) },
                                    onOpenPremium = { onSelectSecondaryRoute(SecondaryRoute.PREMIUM) },
                                    onOpenPhysioAsk = { onSelectSecondaryRoute(SecondaryRoute.PHYSIO_ASK) },
                                    onUpdateUserProfile = viewModel::updateUserProfile,
                                    onUpdateTheme = { followSys, dark ->
                                        scope.launch {
                                            prefs.setThemePreference(followSys, dark)
                                        }
                                        viewModel.postMessage(
                                            when {
                                                followSys -> "Sistem teması etkinleştirildi."
                                                dark -> "Fısıltı (gece) modu seçildi."
                                                else -> "Gündüz teması seçildi."
                                            }
                                        )
                                    },
                                    onToggleAutoWhisper = { enabled ->
                                        scope.launch {
                                            prefs.setAutoWhisperMode(enabled)
                                        }
                                        viewModel.postMessage(
                                            if (enabled) "Otomatik Gece Fısıltı Modu (22:00–06:00) açıldı."
                                            else "Otomatik Gece Fısıltı Modu kapatıldı."
                                        )
                                    },
                                    onCreateInvite = viewModel::createFamilyInvite,
                                    onJoinWithInvite = viewModel::joinWithInviteCode,
                                    onSaveReminder = { cat, title, msg, hr, min, repeat, enabled ->
                                        viewModel.saveReminder(context, cat, title, msg, hr, min, repeat, enabled)
                                    },
                                    onToggleReminder = { rem ->
                                        viewModel.toggleReminder(context, rem)
                                    },
                                    onDeleteReminder = { remId ->
                                        viewModel.deleteReminder(context, remId)
                                    },
                                    onSyncNow = viewModel::syncNow,
                                    onSignOut = {
                                        viewModel.prepareSignOut()
                                        signOut(
                                            credentialManager = credentialManager,
                                            scope = scope
                                        )
                                    },
                                    onDeleteAccount = {
                                        viewModel.deleteAccount(activity, credentialManager)
                                    },
                                    onFeedback = viewModel::postMessage
                                )
                            }

                            SecondaryRoute.PHYSIO_ASK -> {
                                PhysioAskScreen(
                                    selectedBaby = selectedBaby,
                                    isPremium = isPremium,
                                    isPhysioAdmin = viewModel.isPhysioAdmin,
                                    questions = physioQuestions,
                                    onBack = { onSelectSecondaryRoute(SecondaryRoute.NONE) },
                                    onOpenPremium = { onSelectSecondaryRoute(SecondaryRoute.PREMIUM) },
                                    onSubmitQuestion = viewModel::submitPhysioQuestion,
                                    onAnswerQuestion = viewModel::answerPhysioQuestion,
                                    onDeleteQuestion = viewModel::deletePhysioQuestion
                                )
                            }

                            SecondaryRoute.PREMIUM -> {
                                PremiumMembershipScreen(
                                    isPremium = isPremium,
                                    activePlan = activePremiumPlan,
                                    activatedAtMillis = userProfile?.premiumActivatedAtMillis ?: 0L,
                                    billingBusy = billingBusy,
                                    formattedPrices = billingPrices,
                                    onBack = { onSelectSecondaryRoute(SecondaryRoute.NONE) },
                                    onPurchasePlan = { plan -> viewModel.launchPremiumPurchase(activity, plan) },
                                    onRestorePurchases = viewModel::restorePremiumPurchases,
                                    onOpenPhysioAsk = { onSelectSecondaryRoute(SecondaryRoute.PHYSIO_ASK) }
                                )
                            }

                            SecondaryRoute.LEAP_CALENDAR -> {
                                LeapCalendarScreen(
                                    babies = babies,
                                    selectedBaby = selectedBaby,
                                    snapshot = leapSnapshot,
                                    leapSettings = leapSettings,
                                    isDarkTheme = isDarkTheme,
                                    initialStageId = deepLinkLeapStageId,
                                    onConsumeInitialStageId = { deepLinkLeapStageId = null },
                                    onSelectBaby = viewModel::selectBaby,
                                    onUpdateSettings = viewModel::updateLeapSettings,
                                    onFeedback = viewModel::postMessage,
                                    onBack = { onSelectSecondaryRoute(SecondaryRoute.NONE) }
                                )
                            }

                            SecondaryRoute.NONE -> {
                                when (activeTab) {
                                    PrimaryTab.HOME -> HomeDashboardScreen(
                                        babies = babies,
                                        selectedBaby = selectedBaby,
                                        feedings = feedings,
                                        sleeps = sleeps,
                                        diapers = diapers,
                                        growths = growths,
                                        healths = healths,
                                        movementRecords = movementRecords,
                                        leapSnapshot = leapSnapshot,
                                        isPremium = isPremium,
                                        isPhysioAdmin = viewModel.isPhysioAdmin,
                                        physioQuestionCount = physioQuestions.size,
                                        pendingPhysioCount = physioQuestions.count {
                                            PhysioQuestionStatus.fromRaw(it.status) == PhysioQuestionStatus.PENDING
                                        },
                                        isSyncing = isSyncing,
                                        isDarkTheme = isDarkTheme,
                                        onToggleTheme = {
                                            val nextDark = !isDarkTheme
                                            scope.launch {
                                                if (!nextDark && autoWhisperMode) {
                                                    prefs.setAutoWhisperMode(false)
                                                }
                                                prefs.setThemePreference(followSystem = false, darkEnabled = nextDark)
                                            }
                                            viewModel.postMessage(
                                                if (nextDark) "Fısıltı (gece) modu etkinleştirildi." else "Gündüz teması etkinleştirildi."
                                            )
                                        },
                                        onSelectBaby = viewModel::selectBaby,
                                        onAddBabyClick = { showAddBabyDialog = true },
                                        onEditBabyClick = { baby -> editingBaby = baby },
                                        onJoinInviteClick = { showJoinFamilyDialog = true },
                                        onSyncNow = viewModel::syncNow,
                                        onNavigateToCare = { tab ->
                                            careTabIndex = tab
                                            onSelectPrimaryTab(PrimaryTab.CARE)
                                        },
                                        onNavigateToGrowth = {
                                            devTabIndex = 0
                                            onSelectPrimaryTab(PrimaryTab.DEV)
                                        },
                                        onNavigateToHealth = { onSelectPrimaryTab(PrimaryTab.HEALTH) },
                                        onNavigateToActivities = { onSelectPrimaryTab(PrimaryTab.GAMES) },
                                        onNavigateToFirstMoves = { onSelectSecondaryRoute(SecondaryRoute.FIRST_MOVES) },
                                        onNavigateToMemories = { onSelectSecondaryRoute(SecondaryRoute.MEMORIES) },
                                        onNavigateToReports = { onSelectSecondaryRoute(SecondaryRoute.REPORTS) },
                                        onNavigateToSettings = { onSelectSecondaryRoute(SecondaryRoute.SETTINGS) },
                                        onNavigateToPhysioAsk = { onSelectSecondaryRoute(SecondaryRoute.PHYSIO_ASK) },
                                        onNavigateToPremium = { onSelectSecondaryRoute(SecondaryRoute.PREMIUM) },
                                        onNavigateToLeapCalendar = {
                                            viewModel.refreshLeapCalendarDay()
                                            onSelectSecondaryRoute(SecondaryRoute.LEAP_CALENDAR)
                                        },
                                        onQuickStartSleep = {
                                            viewModel.startSleep(SleepType.DAY_NAP)
                                        },
                                        onQuickStopSleep = { activeSleep ->
                                            viewModel.finishActiveSleep(
                                                activeSleep,
                                                com.example.domain.SleepQuality.PEACEFUL,
                                                null
                                            )
                                        },
                                        onQuickRepeatLastFeed = {
                                            if (!viewModel.repeatLastFeeding()) {
                                                careTabIndex = 0
                                                onSelectPrimaryTab(PrimaryTab.CARE)
                                            }
                                        }
                                    )

                                    PrimaryTab.CARE -> CareTrackingScreen(
                                        selectedTab = careTabIndex,
                                        onSelectTab = { careTabIndex = it },
                                        selectedBaby = selectedBaby,
                                        feedings = feedings,
                                        sleeps = sleeps,
                                        diapers = diapers,
                                        onAddFeeding = { type, side, lMin, rMin, ml, formulaType, foodName, allergy, reactionNotes, notes ->
                                            viewModel.addFeeding(
                                                type, side, lMin, rMin, ml, formulaType, foodName, allergy, reactionNotes, notes
                                            )
                                        },
                                        onDeleteFeeding = viewModel::deleteFeeding,
                                        onStartSleep = { sleepType ->
                                            viewModel.startSleep(sleepType)
                                        },
                                        onLogCompletedSleep = { sleepType, durationMin, quality, notes ->
                                            viewModel.logCompletedSleep(sleepType, durationMin, quality, notes)
                                        },
                                        onFinishActiveSleep = viewModel::finishActiveSleep,
                                        onDeleteSleep = viewModel::deleteSleep,
                                        onAddDiaper = { diaperType, color, consistency, rash, notes ->
                                            viewModel.addDiaper(diaperType, color, consistency, rash, notes)
                                        },
                                        onDeleteDiaper = viewModel::deleteDiaper,
                                        onNavigateToReminders = { onSelectSecondaryRoute(SecondaryRoute.SETTINGS) }
                                    )

                                    PrimaryTab.DEV -> DevelopmentAndActivitiesScreen(
                                        selectedTab = devTabIndex,
                                        onSelectTab = { devTabIndex = it },
                                        selectedBaby = selectedBaby,
                                        growths = growths,
                                        milestones = milestones,
                                        onAddGrowth = { w, h, hc, notes ->
                                            viewModel.addGrowth(w, h, hc, notes)
                                        },
                                        onDeleteGrowth = viewModel::deleteGrowth,
                                        onToggleMilestone = viewModel::toggleMilestone
                                    )

                                    PrimaryTab.HEALTH -> HealthScreen(
                                        selectedBaby = selectedBaby,
                                        healths = healths,
                                        onAddHealthRecord = { recordType, title, subtitle, doseOrDetail, status, scheduledMillis, doctorName, clinicName, notes ->
                                            viewModel.addHealthRecord(
                                                recordType, title, subtitle, doseOrDetail, status, scheduledMillis, doctorName, clinicName, notes
                                            )
                                        },
                                        onToggleHealthCompleted = viewModel::toggleHealthCompleted,
                                        onDeleteHealth = viewModel::deleteHealth,
                                        onNavigateToReminders = { onSelectSecondaryRoute(SecondaryRoute.SETTINGS) }
                                    )

                                    PrimaryTab.GAMES -> GamesScreen(
                                        selectedBaby = selectedBaby,
                                        movementRecords = movementRecords,
                                        onAddMovementRecord = { milestone, dateMs, note ->
                                            viewModel.addMovementRecord(milestone, dateMs, note)
                                        },
                                        onInspectGame = {}
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingOvalBottomBar(
    activeTab: PrimaryTab,
    isDarkTheme: Boolean,
    hasBottomBannerBelow: Boolean = false,
    onSelectTab: (PrimaryTab) -> Unit
) {
    val outlineColor = MaterialTheme.colorScheme.outline.copy(alpha = if (isDarkTheme) 0.55f else 0.90f)
    val dockSurfaceColor = if (isDarkTheme) {
        MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
    } else {
        MaterialTheme.colorScheme.surface.copy(alpha = 0.98f)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = 14.dp,
                end = 14.dp,
                top = if (hasBottomBannerBelow) 6.dp else 10.dp,
                bottom = if (hasBottomBannerBelow) 6.dp else 10.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = dockSurfaceColor,
            shadowElevation = if (isDarkTheme) 10.dp else 8.dp,
            tonalElevation = 0.dp,
            border = BorderStroke(1.dp, outlineColor),
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .testTag("floating_oval_bottom_bar")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PrimaryTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    val itemBg by animateColorAsState(
                        targetValue = when {
                            selected && isDarkTheme -> MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                            selected -> MaterialTheme.colorScheme.primaryContainer
                            else -> Color.Transparent
                        },
                        animationSpec = tween(durationMillis = 220),
                        label = "nav_item_bg"
                    )
                    val itemContentColor by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = tween(durationMillis = 220),
                        label = "nav_item_tint"
                    )

                    Surface(
                        onClick = { onSelectTab(tab) },
                        shape = RoundedCornerShape(50),
                        color = itemBg,
                        border = if (selected) {
                            BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.primary.copy(alpha = if (isDarkTheme) 0.35f else 0.25f)
                            )
                        } else null,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .minimumInteractiveComponentSize()
                            .testTag(tab.testTagName)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 2.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.labelTr,
                                tint = itemContentColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = tab.labelTr,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    lineHeight = 12.sp
                                ),
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = itemContentColor,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun JoinFamilyDialog(
    onDismiss: () -> Unit,
    onJoin: (String) -> Unit
) {
    var code by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Aile Davet Kodu ile Katıl") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Eşinizin veya aile üyenizin paylaştığı davet kodunu girerek bebeğin tüm kayıtlarını ortak görüntüleyebilirsiniz.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it.uppercase().trim() },
                    label = { Text("Davet Kodu (ör. MA8K2P9Q)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("join_family_code_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onJoin(code) },
                enabled = code.length >= 6,
                modifier = Modifier.testTag("join_family_confirm_button")
            ) {
                Text("Katıl")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("İptal") }
        }
    )
}
