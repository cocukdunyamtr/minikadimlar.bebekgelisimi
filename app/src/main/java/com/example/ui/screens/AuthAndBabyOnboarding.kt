package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.domain.BabyGender
import com.example.domain.BabyProfile
import com.example.firebase.attemptAutoSignIn
import com.example.firebase.checkPendingGoogleAuthResult
import com.example.firebase.onGoogleBrowserSignInClicked
import com.example.firebase.onGoogleSignInClicked
import com.example.firebase.unwrapActivity
import com.example.ui.components.TrDateFormat
import kotlinx.coroutines.Job
import java.util.Calendar

@Composable
fun AuthScreen(onAuthSuccess: () -> Unit) {
    val context = LocalContext.current
    val authContext = remember(context) { context.unwrapActivity() ?: context }
    val scope = rememberCoroutineScope()
    val credentialManager = remember(authContext) { CredentialManager.create(authContext) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }
    var showBrowserFallback by rememberSaveable { mutableStateOf(false) }
    var hasAttemptedAutoSignIn by rememberSaveable { mutableStateOf(false) }
    var autoSignInJob by remember { mutableStateOf<Job?>(null) }

    LaunchedEffect(Unit) {
        if (checkPendingGoogleAuthResult()) {
            onAuthSuccess()
            return@LaunchedEffect
        }
        if (!hasAttemptedAutoSignIn) {
            hasAttemptedAutoSignIn = true
            autoSignInJob = attemptAutoSignIn(
                context = authContext,
                credentialManager = credentialManager,
                onAuthSuccess = onAuthSuccess,
                onUnauthenticated = { },
                scope = scope
            )
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 500.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_auth_welcome),
                        contentDescription = "Minik Adımlar hoş geldiniz illüstrasyonu",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(176.dp),
                        contentScale = ContentScale.Crop
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "Sakin Bebek Takibi • 24s Yörünge",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                    Text(
                        text = "Minik Adımlar",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Beslenme, uyku, bez, WHO büyüme eğrileri, Ulusal Aşı Takvimi, anı defteri ve gelişim oyunları tek sakin alanda.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FeatureRow(Icons.Rounded.Schedule, "24 saatlik yörünge halkasıyla tek bakışta günlük ritim")
                        FeatureRow(Icons.Rounded.FamilyRestroom, "Anne ve baba için ortak bulut eşitleme")
                        FeatureRow(Icons.Rounded.Insights, "WHO persentil grafikleri ve düzeltilmiş yaş")
                        FeatureRow(Icons.Rounded.Vaccines, "T.C. Sağlık Bakanlığı Aşı Takvimi ve 250 oyun")
                    }
                }

                if (errorMessage != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                } else if (infoMessage != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = infoMessage ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        autoSignInJob?.cancel()
                        autoSignInJob = null
                        errorMessage = null
                        infoMessage = null
                        isLoading = true
                        onGoogleSignInClicked(
                            context = authContext,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                showBrowserFallback = true
                                errorMessage = msg
                            },
                            scope = scope,
                            onAuthCancelled = {
                                isLoading = false
                                showBrowserFallback = true
                                infoMessage = "Google giriş penceresi kapandı. Pencere açılmadıysa veya hesap seçilemediyse aşağıdaki 'Tarayıcı ile Google Girişini Dene' seçeneğini kullanabilirsiniz."
                            }
                        )
                    },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("google_sign_in_button"),
                    shape = RoundedCornerShape(50)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Icon(Icons.AutoMirrored.Rounded.Login, contentDescription = null)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Google ile Giriş Yap",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                if (showBrowserFallback) {
                    OutlinedButton(
                        onClick = {
                            autoSignInJob?.cancel()
                            autoSignInJob = null
                            errorMessage = null
                            infoMessage = null
                            isLoading = true
                            onGoogleBrowserSignInClicked(
                                context = authContext,
                                onAuthSuccess = {
                                    isLoading = false
                                    onAuthSuccess()
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    errorMessage = msg
                                },
                                scope = scope
                            )
                        },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("google_browser_sign_in_button"),
                        shape = RoundedCornerShape(50)
                    ) {
                        Icon(Icons.Rounded.Public, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Tarayıcı ile Google Girişini Dene",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                } else {
                    TextButton(
                        onClick = {
                            autoSignInJob?.cancel()
                            autoSignInJob = null
                            errorMessage = null
                            infoMessage = null
                            isLoading = true
                            onGoogleBrowserSignInClicked(
                                context = authContext,
                                onAuthSuccess = {
                                    isLoading = false
                                    onAuthSuccess()
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    showBrowserFallback = true
                                    errorMessage = msg
                                },
                                scope = scope
                            )
                        },
                        enabled = !isLoading,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("google_browser_sign_in_button")
                    ) {
                        Text(
                            text = "Sorun mu yaşıyorsunuz? Tarayıcı ile giriş yapın",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }

                Text(
                    text = "Verileriniz cihazınızda çevrimdışı saklanır ve Google hesabınızla güvenli biçimde bulutta yedeklenir.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun FeatureRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(18.dp)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BabyProfileFormDialog(
    initialBaby: BabyProfile? = null,
    onDismiss: () -> Unit,
    onSave: (
        firstName: String,
        lastName: String,
        gender: BabyGender,
        birthDateMillis: Long,
        birthTimeText: String,
        birthWeightGrams: Long,
        birthHeightCm: Double,
        birthHeadCm: Double,
        premature: Boolean,
        gestationalWeeks: Long,
        bloodType: String?,
        photoUri: String?,
        notes: String?
    ) -> Unit
) {
    var firstName by remember { mutableStateOf(initialBaby?.firstName ?: "") }
    var gender by remember { mutableStateOf(BabyGender.fromRaw(initialBaby?.gender)) }
    var birthDateMillis by remember { mutableStateOf(initialBaby?.birthDateMillis ?: System.currentTimeMillis() - 86400000L * 90L) }
    var birthTimeText by remember { mutableStateOf(initialBaby?.birthTimeText ?: "09:30") }
    var weightGramsText by remember { mutableStateOf((initialBaby?.birthWeightGrams ?: 3250L).toString()) }
    var heightCmText by remember { mutableStateOf((initialBaby?.birthHeightCm ?: 50.0).toString()) }
    var headCmText by remember { mutableStateOf((initialBaby?.birthHeadCm ?: 34.5).toString()) }
    var premature by remember { mutableStateOf(initialBaby?.premature ?: false) }
    var gestationalWeeks by remember { mutableFloatStateOf((initialBaby?.gestationalWeeks ?: 35L).toFloat()) }
    var bloodType by remember { mutableStateOf(initialBaby?.bloodType ?: "") }
    val photoUri = initialBaby?.photoUri
    var notes by remember { mutableStateOf(initialBaby?.notes ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val dateState = rememberDatePickerState(initialSelectedDateMillis = birthDateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dateState.selectedDateMillis?.let { birthDateMillis = it }
                    showDatePicker = false
                }) { Text("Seç") }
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
            Text(if (initialBaby == null) "Bebek Profili Oluştur" else "Bebek Profilini Düzenle")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = firstName,
                    onValueChange = { firstName = it },
                    label = { Text("Bebeğin Adı *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("baby_first_name_input")
                )

                Text("Cinsiyet", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BabyGender.entries.forEach { option ->
                        FilterChip(
                            selected = gender == option,
                            onClick = { gender = option },
                            label = { Text(option.labelTr) }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(TrDateFormat.date(birthDateMillis))
                    }
                    OutlinedTextField(
                        value = birthTimeText,
                        onValueChange = { birthTimeText = it },
                        label = { Text("Doğum Saati") },
                        singleLine = true,
                        modifier = Modifier.width(120.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = weightGramsText,
                        onValueChange = { weightGramsText = it.filter(Char::isDigit) },
                        label = { Text("Kilo (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = heightCmText,
                        onValueChange = { heightCmText = it },
                        label = { Text("Boy (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = headCmText,
                        onValueChange = { headCmText = it },
                        label = { Text("Baş (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Prematüre Doğum", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "37. haftadan önce doğduysa düzeltilmiş yaş hesaplanır.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = premature, onCheckedChange = { premature = it })
                }

                if (premature) {
                    Text(
                        "Doğum Haftası: ${gestationalWeeks.toInt()}. hafta",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Slider(
                        value = gestationalWeeks,
                        onValueChange = { gestationalWeeks = it },
                        valueRange = 24f..36f,
                        steps = 11
                    )
                }

                OutlinedTextField(
                    value = bloodType,
                    onValueChange = { bloodType = it },
                    label = { Text("Kan Grubu (opsiyonel)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notlar (opsiyonel)") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val w = weightGramsText.toLongOrNull() ?: 3250L
                    val h = heightCmText.replace(',', '.').toDoubleOrNull() ?: 50.0
                    val hc = headCmText.replace(',', '.').toDoubleOrNull() ?: 34.5
                    onSave(
                        firstName.trim().ifBlank { "Bebek" },
                        "",
                        gender,
                        birthDateMillis,
                        birthTimeText.ifBlank { "09:00" },
                        w,
                        h,
                        hc,
                        premature,
                        if (premature) gestationalWeeks.toLong() else 39L,
                        bloodType.ifBlank { null },
                        photoUri,
                        notes.ifBlank { null }
                    )
                },
                enabled = firstName.isNotBlank(),
                modifier = Modifier.testTag("save_baby_button")
            ) {
                Text("Kaydet")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("İptal") }
        }
    )
}
