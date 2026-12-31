package com.example.billing

import android.app.Activity
import android.content.Context
import android.util.Log
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.android.billingclient.api.acknowledgePurchase
import com.android.billingclient.api.queryProductDetails
import com.android.billingclient.api.queryPurchasesAsync
import com.example.domain.PremiumPlan
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import kotlin.coroutines.resume

sealed interface PlayBillingEvent {
    data class PurchaseSucceeded(
        val plan: PremiumPlan,
        val productId: String,
        val purchaseToken: String,
        val restored: Boolean
    ) : PlayBillingEvent

    data object PurchasePending : PlayBillingEvent
    data object PurchaseCancelled : PlayBillingEvent
    data class Info(val message: String) : PlayBillingEvent
    data class Error(val message: String) : PlayBillingEvent
}

class PlayBillingManager(context: Context) {

    companion object {
        private const val TAG = "PlayBillingManager"
        const val PRODUCT_ID_MONTHLY = "minik_adimlar_premium_aylik"
        const val PRODUCT_ID_YEARLY = "minik_adimlar_premium_yillik"

        val ALL_PRODUCT_IDS: Set<String> = setOf(PRODUCT_ID_MONTHLY, PRODUCT_ID_YEARLY)

        fun productIdForPlan(plan: PremiumPlan): String = when (plan) {
            PremiumPlan.MONTHLY -> PRODUCT_ID_MONTHLY
            PremiumPlan.YEARLY -> PRODUCT_ID_YEARLY
        }

        fun planForProductId(productId: String): PremiumPlan? = when (productId) {
            PRODUCT_ID_MONTHLY -> PremiumPlan.MONTHLY
            PRODUCT_ID_YEARLY -> PremiumPlan.YEARLY
            else -> null
        }
    }

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val connectMutex = Mutex()

    private val _isBillingBusy = MutableStateFlow(false)
    val isBillingBusy: StateFlow<Boolean> = _isBillingBusy.asStateFlow()

    private val _formattedPrices = MutableStateFlow<Map<String, String>>(emptyMap())
    val formattedPrices: StateFlow<Map<String, String>> = _formattedPrices.asStateFlow()

    private val _events = MutableSharedFlow<PlayBillingEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<PlayBillingEvent> = _events.asSharedFlow()

    private val purchasesUpdatedListener = PurchasesUpdatedListener { billingResult, purchases ->
        scope.launch {
            handlePurchasesUpdated(billingResult, purchases)
        }
    }

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(purchasesUpdatedListener)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build()
        )
        .enableAutoServiceReconnection()
        .build()

    fun warmUpAndSync() {
        scope.launch {
            if (ensureConnected()) {
                loadSubscriptionPricesInternal()
                restorePurchasesInternal(userInitiated = false)
            }
        }
    }

    fun restorePurchases(userInitiated: Boolean = true) {
        scope.launch {
            _isBillingBusy.value = true
            try {
                if (!ensureConnected()) {
                    if (userInitiated) {
                        _events.emit(PlayBillingEvent.Error("Google Play faturalandırma servisine bağlanılamadı."))
                    }
                    return@launch
                }
                restorePurchasesInternal(userInitiated = userInitiated)
            } finally {
                _isBillingBusy.value = false
            }
        }
    }

    fun launchPurchase(
        activity: Activity?,
        plan: PremiumPlan,
        firebaseUid: String
    ) {
        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            _events.tryEmit(PlayBillingEvent.Error("Ödeme penceresi açılamadı. Lütfen tekrar deneyin."))
            return
        }

        scope.launch {
            _isBillingBusy.value = true
            try {
                if (!ensureConnected()) {
                    _events.emit(
                        PlayBillingEvent.Error(
                            "Google Play Store faturalandırma servisi şu anda kullanılamıyor."
                        )
                    )
                    return@launch
                }

                val targetProductId = productIdForPlan(plan)
                val queryResult = queryProductWithSubsThenInApp(targetProductId)
                val details = queryResult?.first
                val isSubscription = queryResult?.second ?: true

                if (details == null) {
                    val message = if (plan == PremiumPlan.YEARLY) {
                        "Yıllık plan henüz Google Play'de tanımlı değil. Aylık Premium ($PRODUCT_ID_MONTHLY) ile devam edebilirsiniz."
                    } else {
                        "Google Play'de abonelik ürünü ($targetProductId) bulunamadı. Play Console ürün kimliğini ve uygulamanın Play mağaza durumunu kontrol edin."
                    }
                    _events.emit(PlayBillingEvent.Error(message))
                    return@launch
                }

                val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
                    .setProductDetails(details)

                if (isSubscription) {
                    val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
                    if (offerToken.isNullOrBlank()) {
                        _events.emit(
                            PlayBillingEvent.Error("Abonelik teklif bilgisi alınamadı ($targetProductId).")
                        )
                        return@launch
                    }
                    productParamsBuilder.setOfferToken(offerToken)
                } else {
                    val oneTimeOfferToken = details.oneTimePurchaseOfferDetailsList
                        ?.firstOrNull()
                        ?.offerToken
                    if (!oneTimeOfferToken.isNullOrBlank()) {
                        productParamsBuilder.setOfferToken(oneTimeOfferToken)
                    }
                }

                val flowParams = BillingFlowParams.newBuilder()
                    .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
                    .apply {
                        if (firebaseUid.isNotBlank()) {
                            setObfuscatedAccountId(hashUidForPlay(firebaseUid))
                        }
                    }
                    .build()

                val launchResult = billingClient.launchBillingFlow(activity, flowParams)
                if (launchResult.responseCode != BillingClient.BillingResponseCode.OK) {
                    Log.w(TAG, "launchBillingFlow failed (${launchResult.responseCode}): ${launchResult.debugMessage}")
                    _events.emit(
                        PlayBillingEvent.Error(
                            formatBillingError(launchResult, "Ödeme penceresi açılamadı.")
                        )
                    )
                }
            } finally {
                _isBillingBusy.value = false
            }
        }
    }

    fun release() {
        runCatching {
            if (billingClient.isReady) {
                billingClient.endConnection()
            }
        }
    }

    private suspend fun ensureConnected(): Boolean = connectMutex.withLock {
        if (billingClient.isReady) return true
        return suspendCancellableCoroutine { cont ->
            billingClient.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    if (cont.isActive) {
                        cont.resume(billingResult.responseCode == BillingClient.BillingResponseCode.OK)
                    }
                }

                override fun onBillingServiceDisconnected() {
                    if (cont.isActive) {
                        cont.resume(false)
                    }
                }
            })
        }
    }

    private suspend fun loadSubscriptionPricesInternal() {
        val subsProducts = ALL_PRODUCT_IDS.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(subsProducts)
            .build()
        val result = withContext(Dispatchers.IO) {
            billingClient.queryProductDetails(params)
        }
        if (result.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
            val map = buildMap {
                result.productDetailsList.orEmpty().forEach { pd ->
                    val price = pd.subscriptionOfferDetails
                        ?.firstOrNull()
                        ?.pricingPhases
                        ?.pricingPhaseList
                        ?.firstOrNull()
                        ?.formattedPrice
                    if (!price.isNullOrBlank()) {
                        put(pd.productId, price)
                    }
                }
            }
            if (map.isNotEmpty()) {
                _formattedPrices.value = _formattedPrices.value + map
            }
        }
    }

    private suspend fun queryProductWithSubsThenInApp(productId: String): Pair<ProductDetails, Boolean>? {
        val subsParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(productId)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build()
                )
            )
            .build()

        val subsResult = withContext(Dispatchers.IO) {
            billingClient.queryProductDetails(subsParams)
        }
        if (subsResult.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
            val found = subsResult.productDetailsList?.firstOrNull { it.productId == productId }
            if (found != null) {
                return found to true
            }
        }

        // Fallback if the product was configured as a one-time in-app item in Play Console
        val inAppParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(productId)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build()
                )
            )
            .build()
        val inAppResult = withContext(Dispatchers.IO) {
            billingClient.queryProductDetails(inAppParams)
        }
        if (inAppResult.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
            val foundInApp = inAppResult.productDetailsList?.firstOrNull { it.productId == productId }
            if (foundInApp != null) {
                return foundInApp to false
            }
        }
        return null
    }

    private suspend fun restorePurchasesInternal(userInitiated: Boolean) {
        val subsResult = withContext(Dispatchers.IO) {
            billingClient.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder()
                    .setProductType(BillingClient.ProductType.SUBS)
                    .build()
            )
        }
        val inAppResult = withContext(Dispatchers.IO) {
            billingClient.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder()
                    .setProductType(BillingClient.ProductType.INAPP)
                    .build()
            )
        }

        val allPurchases = buildList {
            if (subsResult.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                addAll(subsResult.purchasesList)
            }
            if (inAppResult.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                addAll(inAppResult.purchasesList)
            }
        }

        var granted = false
        for (purchase in allPurchases) {
            if (processSinglePurchase(purchase, restored = true)) {
                granted = true
            }
        }

        if (userInitiated && !granted) {
            val ok = subsResult.billingResult.responseCode == BillingClient.BillingResponseCode.OK ||
                inAppResult.billingResult.responseCode == BillingClient.BillingResponseCode.OK
            if (ok) {
                _events.emit(PlayBillingEvent.Info("Aktif bir Google Play Premium aboneliği bulunamadı."))
            } else {
                _events.emit(
                    PlayBillingEvent.Error(
                        formatBillingError(subsResult.billingResult, "Abonelikler kontrol edilemedi.")
                    )
                )
            }
        }
    }

    private suspend fun handlePurchasesUpdated(
        billingResult: BillingResult,
        purchases: List<Purchase>?
    ) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (purchases.isNullOrEmpty()) return
                for (purchase in purchases) {
                    processSinglePurchase(purchase, restored = false)
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _events.emit(PlayBillingEvent.PurchaseCancelled)
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                restorePurchasesInternal(userInitiated = true)
            }
            else -> {
                Log.w(TAG, "onPurchasesUpdated error (${billingResult.responseCode}): ${billingResult.debugMessage}")
                _events.emit(
                    PlayBillingEvent.Error(
                        formatBillingError(billingResult, "Satın alma işlemi tamamlanamadı.")
                    )
                )
            }
        }
    }

    private suspend fun processSinglePurchase(purchase: Purchase, restored: Boolean): Boolean {
        val matchedProductId = purchase.productsList
            .map { it.productId }
            .firstOrNull { it in ALL_PRODUCT_IDS }
            ?: return false

        when (purchase.purchaseState) {
            Purchase.PurchaseState.PENDING -> {
                if (!restored) {
                    _events.emit(PlayBillingEvent.PurchasePending)
                }
                return false
            }
            Purchase.PurchaseState.PURCHASED -> {
                if (!purchase.isAcknowledged) {
                    val ackParams = AcknowledgePurchaseParams.newBuilder()
                        .setPurchaseToken(purchase.purchaseToken)
                        .build()
                    val ackResult = withContext(Dispatchers.IO) {
                        billingClient.acknowledgePurchase(ackParams)
                    }
                    if (ackResult.responseCode != BillingClient.BillingResponseCode.OK) {
                        Log.w(TAG, "acknowledgePurchase failed (${ackResult.responseCode}): ${ackResult.debugMessage}")
                        _events.emit(
                            PlayBillingEvent.Error(
                                formatBillingError(ackResult, "Satın alma onaylanamadı.")
                            )
                        )
                        return false
                    }
                }
                val plan = planForProductId(matchedProductId) ?: PremiumPlan.MONTHLY
                _events.emit(
                    PlayBillingEvent.PurchaseSucceeded(
                        plan = plan,
                        productId = matchedProductId,
                        purchaseToken = purchase.purchaseToken,
                        restored = restored
                    )
                )
                return true
            }
            else -> return false
        }
    }

    private fun hashUidForPlay(uid: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(uid.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }.take(64)
    }

    private fun formatBillingError(result: BillingResult, fallback: String): String =
        when (result.responseCode) {
            BillingClient.BillingResponseCode.BILLING_UNAVAILABLE,
            BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE ->
                "Google Play faturalandırma servisi kullanılamıyor. Lütfen Play Store hesabınızı ve internet bağlantınızı kontrol edin."
            BillingClient.BillingResponseCode.ITEM_UNAVAILABLE ->
                "Seçilen abonelik ürünü şu anda Google Play'de satışa açık değil."
            BillingClient.BillingResponseCode.NETWORK_ERROR ->
                "Ağ bağlantısı hatası nedeniyle Google Play ile iletişim kurulamadı."
            else -> fallback
        }
}
