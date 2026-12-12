package com.example.firebase

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.MutableContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import android.os.SystemClock
import android.util.Log
import java.security.MessageDigest
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialCustomException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialInterruptedException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(exception: Throwable, operationType: OperationType, path: String?): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val currentUser = runCatching { Firebase.auth.currentUser }.getOrNull()

    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

internal tailrec fun Context.unwrapActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.unwrapActivity()
    else -> null
}

fun ensureFirebaseInitialized(context: Context): Boolean {
    val appContext = context.applicationContext
    return try {
        if (FirebaseApp.getApps(appContext).isNotEmpty()) {
            true
        } else {
            FirebaseApp.initializeApp(appContext) != null
        }
    } catch (e: Exception) {
        Log.e("FirebaseInit", "FirebaseApp initialization failed", e)
        false
    }
}

private fun resolveWebClientId(context: Context): String? {
    return try {
        val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        if (resId != 0) {
            context.getString(resId).takeIf { it.isNotBlank() }
        } else {
            null
        }
    } catch (_: Exception) {
        null
    }
}

private fun buildGoogleOAuthProvider(): OAuthProvider =
    OAuthProvider.newBuilder("google.com")
        .addCustomParameter("prompt", "select_account")
        .build()

internal object GoogleAuthDiagnostics {
    private const val INSTANT_CANCEL_THRESHOLD_MS = 450L

    fun hasTechnicalErrorMessage(rawMessage: String?): Boolean {
        val msg = rawMessage.orEmpty().lowercase()
        return msg.contains("28444") ||
            msg.contains("developer") ||
            msg.contains("caller") ||
            msg.contains("blocked") ||
            msg.contains("cool") ||
            msg.contains("sha") ||
            msg.contains("config") ||
            msg.contains("reauth") ||
            msg.contains("network")
    }

    fun isLikelyTechnicalCancellation(rawMessage: String?, elapsedMs: Long): Boolean {
        if (elapsedMs in 0L until INSTANT_CANCEL_THRESHOLD_MS) return true
        return hasTechnicalErrorMessage(rawMessage)
    }

    @Suppress("DEPRECATION")
    internal fun getRuntimeSigningSha1(context: Context?): String? {
        if (context == null) return null
        return try {
            val pm = context.packageManager
            val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val info = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
                val signingInfo = info.signingInfo ?: return null
                if (signingInfo.hasMultipleSigners()) signingInfo.apkContentsSigners else signingInfo.signingCertificateHistory
            } else {
                val info = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES)
                info.signatures
            }
            val certBytes = signatures?.firstOrNull()?.toByteArray() ?: return null
            val digest = MessageDigest.getInstance("SHA-1").digest(certBytes)
            digest.joinToString(":") { "%02X".format(it) }
        } catch (_: Exception) {
            null
        }
    }

    fun formatAuthErrorMessage(error: Throwable, context: Context? = null): String {
        val raw = error.message.orEmpty()
        val lower = raw.lowercase()
        val runtimeSha1 = getRuntimeSigningSha1(context)
        return when (error) {
            is NoCredentialException ->
                "Bu cihazda kullanılabilecek bir Google hesabı bulunamadı veya Google ile Oturum Açma istemleri kapalı. Aşağıdaki tarayıcı ile giriş seçeneğini kullanabilirsiniz."
            is GetCredentialProviderConfigurationException ->
                "Google Kimlik Sağlayıcı yapılandırması eksik veya Google Play Hizmetleri güncel değil. Tarayıcı ile giriş seçeneğini deneyebilirsiniz."
            is GetCredentialUnsupportedException ->
                "Bu cihaz veya Google Play Hizmetleri sürümü Kimlik Bilgisi Yöneticisi'ni desteklemiyor. Tarayıcı ile giriş seçeneğini kullanabilirsiniz."
            is GetCredentialInterruptedException ->
                "Giriş işlemi sistem tarafından kesintiye uğradı. Lütfen tekrar deneyin."
            is GetCredentialCustomException ->
                "Google Play Hizmetleri giriş isteğini reddetti (${error.type}). Tarayıcı ile giriş seçeneğini deneyebilirsiniz."
            is GoogleIdTokenParsingException ->
                "Google kimlik doğrulama belirteci okunamadı. Lütfen tekrar deneyin."
            is FirebaseNetworkException ->
                "İnternet bağlantısı kurulamadı. Bağlantınızı kontrol edip tekrar deneyin."
            is FirebaseAuthException -> formatFirebaseAuthErrorCode(error.errorCode, runtimeSha1)
            is GetCredentialException -> {
                if (lower.contains("28444") || lower.contains("developer") || lower.contains("10")) {
                    val shaHint = if (runtimeSha1 != null) " (Cihaz SHA-1: $runtimeSha1)" else ""
                    "Google Play Hizmetleri bu uygulamanın imzasını (SHA-1/SHA-256) veya OAuth yapılandırmasını doğrulayamadı$shaHint. Tarayıcı ile giriş seçeneğini deneyebilirsiniz."
                } else {
                    "Google ile giriş başlatılamadı (${error.type}): ${error.localizedMessage ?: raw.ifBlank { "Bilinmeyen hata" }}"
                }
            }
            else -> error.localizedMessage ?: "Google ile giriş başarısız oldu."
        }
    }

    internal fun formatFirebaseAuthErrorCode(errorCode: String, runtimeSha1: String? = null): String {
        val shaSuffix = if (runtimeSha1 != null) " Cihazdaki imza SHA-1: $runtimeSha1" else ""
        return when (errorCode) {
            "ERROR_OPERATION_NOT_ALLOWED" ->
                "Firebase Console üzerinde Google ile Giriş sağlayıcısı etkinleştirilmemiş."
            "ERROR_USER_DISABLED" ->
                "Bu Google hesabı devre dışı bırakılmış."
            "ERROR_INVALID_CREDENTIAL" ->
                "Google oturum kimlik bilgisi geçersiz veya süresi dolmuş. Lütfen tekrar deneyin."
            "ERROR_INVALID_CERT_HASH" ->
                "Cihazdaki uygulamanın imza sertifikası (SHA-1) Firebase Console'da kayıtlı değil.$shaSuffix"
            "ERROR_APP_NOT_AUTHORIZED" ->
                "Uygulama paketi veya imza sertifikası Firebase Console'da yetkilendirilmemiş.$shaSuffix"
            "ERROR_WEB_CONTEXT_CANCELED" ->
                "Tarayıcı üzerinden Google girişi iptal edildi. Lütfen tekrar deneyin."
            "ERROR_WEB_CONTEXT_ALREADY_PRESENTED" ->
                "Başka bir Google giriş penceresi zaten açık."
            else ->
                "Firebase oturumu açılamadı ($errorCode)."
        }
    }
}

private suspend fun signInWithGoogleBrowserOAuth(activityContext: Activity) {
    val pending = Firebase.auth.pendingAuthResult
    val result = if (pending != null) {
        pending.await()
    } else {
        Firebase.auth.startActivityForSignInWithProvider(
            activityContext,
            buildGoogleOAuthProvider()
        ).await()
    }
    if (result.user == null && Firebase.auth.currentUser == null) {
        throw IllegalStateException("Google oturumu tamamlanamadı.")
    }
}

suspend fun checkPendingGoogleAuthResult(): Boolean {
    if (Firebase.auth.currentUser != null) return true
    val pending = Firebase.auth.pendingAuthResult ?: return false
    return try {
        val result = pending.await()
        result.user != null || Firebase.auth.currentUser != null
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w("Auth", "Pending Google OAuth result failed: ${e.message}", e)
        false
    }
}

private suspend fun exchangeGoogleCredentialForFirebase(
    credentialManager: CredentialManager,
    activityContext: Activity,
    clientId: String
) {
    val wrappedContext = MutableContextWrapper(activityContext)
    val primaryOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val primaryRequest = GetCredentialRequest.Builder()
        .addCredentialOption(primaryOption)
        .build()

    val result = try {
        credentialManager.getCredential(wrappedContext, primaryRequest)
    } catch (e: NoCredentialException) {
        Log.w("Auth", "GetSignInWithGoogleOption returned NoCredentialException; trying GetGoogleIdOption fallback", e)
        val fallbackOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(clientId)
            .build()
        val fallbackRequest = GetCredentialRequest.Builder()
            .addCredentialOption(fallbackOption)
            .build()
        try {
            credentialManager.getCredential(wrappedContext, fallbackRequest)
        } catch (fallbackErr: NoCredentialException) {
            Log.w("Auth", "GetGoogleIdOption fallback also returned NoCredentialException; falling back to browser OAuth", fallbackErr)
            signInWithGoogleBrowserOAuth(activityContext)
            return
        }
    } catch (e: GetCredentialCancellationException) {
        if (GoogleAuthDiagnostics.hasTechnicalErrorMessage(e.message)) {
            Log.w("Auth", "GetSignInWithGoogleOption technical cancellation (${e.message}); falling back to browser OAuth", e)
            signInWithGoogleBrowserOAuth(activityContext)
            return
        }
        throw e
    } catch (e: GetCredentialUnsupportedException) {
        Log.w("Auth", "CredentialManager unsupported on device; falling back to browser OAuth", e)
        signInWithGoogleBrowserOAuth(activityContext)
        return
    } catch (e: GetCredentialProviderConfigurationException) {
        Log.w("Auth", "CredentialManager provider missing; falling back to browser OAuth", e)
        signInWithGoogleBrowserOAuth(activityContext)
        return
    }

    val cred = result.credential
    if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
        val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
        Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
    } else {
        throw IllegalStateException("Beklenmeyen kimlik bilgisi türü: ${cred.type}")
    }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
): Job? {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return null
    }
    val clientId = resolveWebClientId(context)
    if (clientId == null) {
        onUnauthenticated()
        return null
    }
    val activityContext = context.unwrapActivity()
    if (activityContext == null) {
        onUnauthenticated()
        return null
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()
    return scope.launch {
        try {
            if (checkPendingGoogleAuthResult()) {
                onAuthSuccess()
                return@launch
            }
            val cred = credentialManager.getCredential(MutableContextWrapper(activityContext), request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.d("Auth", "Silent auto sign-in unavailable: ${e::class.java.simpleName}: ${e.message}")
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
): Job {
    val clientId = resolveWebClientId(context)
    if (clientId == null) {
        onAuthError("Google ile Giriş yapılandırması bulunamadı (default_web_client_id).")
        return Job().apply { complete() }
    }
    return scope.launch {
        val startedAtMs = SystemClock.elapsedRealtime()
        try {
            val activityContext = context.unwrapActivity()
                ?: throw IllegalStateException("Giriş işlemi için geçerli bir ekran bağlamı gerekiyor.")
            exchangeGoogleCredentialForFirebase(
                credentialManager = credentialManager,
                activityContext = activityContext,
                clientId = clientId
            )
            onAuthSuccess()
        } catch (e: CancellationException) {
            throw e
        } catch (e: GetCredentialCancellationException) {
            val elapsedMs = SystemClock.elapsedRealtime() - startedAtMs
            Log.w("Auth", "Google Sign-In cancelled or dismissed after ${elapsedMs}ms: ${e.message}", e)
            if (GoogleAuthDiagnostics.isLikelyTechnicalCancellation(e.message, elapsedMs)) {
                val detail = e.message?.trim()?.takeIf { it.isNotBlank() }
                val detailSuffix = if (detail != null) " ($detail)" else ""
                onAuthError(
                    "Google giriş penceresi açılamadı veya Play Hizmetleri tarafından reddedildi$detailSuffix. " +
                        "Aşağıdaki 'Tarayıcı ile Google Girişini Dene' seçeneğini kullanabilirsiniz."
                )
            } else {
                onAuthCancelled()
            }
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed (${e::class.java.simpleName})", e)
            onAuthError(GoogleAuthDiagnostics.formatAuthErrorMessage(e, context))
        }
    }
}

fun onGoogleBrowserSignInClicked(
    context: Context,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope
): Job {
    return scope.launch {
        try {
            val activityContext = context.unwrapActivity()
                ?: throw IllegalStateException("Giriş işlemi için geçerli bir ekran bağlamı gerekiyor.")
            signInWithGoogleBrowserOAuth(activityContext)
            onAuthSuccess()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Google Browser OAuth Sign-In failed (${e::class.java.simpleName})", e)
            onAuthError(GoogleAuthDiagnostics.formatAuthErrorMessage(e, context))
        }
    }
}

fun signOut(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onBeforeAuthSignOut: suspend () -> Unit = {},
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                onBeforeAuthSignOut()
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}

suspend fun reauthenticateWithGoogle(
    activity: Activity,
    credentialManager: CredentialManager
): Result<Unit> {
    val user = Firebase.auth.currentUser
        ?: return Result.failure(IllegalStateException("Aktif oturum bulunamadı."))
    val clientId = resolveWebClientId(activity)
        ?: return Result.failure(IllegalStateException("Google yapılandırması bulunamadı."))
    val wrappedContext = MutableContextWrapper(activity)
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()
    return try {
        val result = try {
            credentialManager.getCredential(wrappedContext, request)
        } catch (e: NoCredentialException) {
            Log.w("Auth", "Re-auth GetSignInWithGoogleOption returned NoCredentialException; trying fallback", e)
            val fallbackOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(clientId)
                .build()
            val fallbackRequest = GetCredentialRequest.Builder()
                .addCredentialOption(fallbackOption)
                .build()
            credentialManager.getCredential(wrappedContext, fallbackRequest)
        }
        val cred = result.credential
        if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
            user.reauthenticate(GoogleAuthProvider.getCredential(token, null)).await()
            Result.success(Unit)
        } else {
            Result.failure(IllegalStateException("Beklenmeyen kimlik bilgisi türü."))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: GetCredentialCancellationException) {
        Log.w("Auth", "Google re-authentication cancelled: ${e.message}")
        Result.failure(IllegalStateException("Güvenlik doğrulaması iptal edildi. Hesap silinmedi."))
    } catch (e: Exception) {
        Log.e("Auth", "Google re-authentication failed", e)
        Result.failure(IllegalStateException(GoogleAuthDiagnostics.formatAuthErrorMessage(e, activity), e))
    }
}
