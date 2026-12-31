package com.example.ads

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.BuildConfig
import com.google.ads.mediation.admob.AdMobAdapter
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean

object InterstitialAdCounterPolicy {
    const val ACTIONS_PER_AD = 6

    fun shouldShowInterstitialOnSave(newSavedCount: Int, isPremium: Boolean): Boolean {
        if (isPremium || newSavedCount <= 0) return false
        return newSavedCount % ACTIONS_PER_AD == 0
    }
}

object AdMobManager {
    private const val TAG = "AdMobManager"
    private const val MAX_INTERSTITIAL_RETRIES = 3

    private val isMobileAdsInitialized = AtomicBoolean(false)
    private val isConsentFlowRunning = AtomicBoolean(false)
    private val mainHandler = Handler(Looper.getMainLooper())

    private val _canRequestAds = MutableStateFlow(false)
    val canRequestAds: StateFlow<Boolean> = _canRequestAds.asStateFlow()

    @Volatile
    private var useNonPersonalizedFallback: Boolean = false

    @Volatile
    private var interstitialAd: InterstitialAd? = null

    @Volatile
    private var isLoadingInterstitial: Boolean = false

    @Volatile
    private var interstitialRetryCount: Int = 0

    @Volatile
    private var isInterstitialRetryScheduled: Boolean = false

    fun buildAdRequest(): AdRequest {
        val builder = AdRequest.Builder()
        if (useNonPersonalizedFallback) {
            val extras = Bundle().apply {
                putString("npa", "1")
            }
            builder.addNetworkExtrasBundle(AdMobAdapter::class.java, extras)
        }
        return builder.build()
    }

    fun initializeAndRequestConsent(activity: Activity, isPremium: Boolean) {
        if (isPremium) {
            clearLoadedAds()
            return
        }

        val appContext = activity.applicationContext

        // Debug builds use Google's sample AdMob App ID, which has no UMP publisher form.
        // Initialize MobileAds directly so test banner & interstitial ads always load.
        if (BuildConfig.DEBUG) {
            useNonPersonalizedFallback = false
            onConsentReady(appContext)
            return
        }

        val consentInformation = UserMessagingPlatform.getConsentInformation(appContext)
        if (consentInformation.canRequestAds()) {
            useNonPersonalizedFallback = false
            onConsentReady(appContext)
        }

        if (!isConsentFlowRunning.compareAndSet(false, true)) {
            return
        }

        val params = ConsentRequestParameters.Builder()
            .setTagForUnderAgeOfConsent(false)
            .build()

        consentInformation.requestConsentInfoUpdate(
            activity,
            params,
            {
                if (activity.isFinishing || activity.isDestroyed) {
                    isConsentFlowRunning.set(false)
                    return@requestConsentInfoUpdate
                }
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { loadAndShowError ->
                    isConsentFlowRunning.set(false)
                    if (loadAndShowError != null) {
                        Log.w(TAG, "UMP consent form warning: ${loadAndShowError.message}")
                    }
                    when {
                        consentInformation.canRequestAds() -> {
                            useNonPersonalizedFallback = false
                            onConsentReady(appContext)
                        }
                        consentInformation.consentStatus == ConsentInformation.ConsentStatus.UNKNOWN -> {
                            // No UMP consent form available/configured yet; request non-personalized ads
                            // instead of leaving the ad pipeline permanently deadlocked.
                            useNonPersonalizedFallback = true
                            onConsentReady(appContext)
                        }
                    }
                }
            },
            { requestConsentError ->
                isConsentFlowRunning.set(false)
                Log.w(TAG, "UMP consent update warning: ${requestConsentError.message}")
                when {
                    consentInformation.canRequestAds() -> {
                        useNonPersonalizedFallback = false
                        onConsentReady(appContext)
                    }
                    consentInformation.consentStatus == ConsentInformation.ConsentStatus.UNKNOWN -> {
                        useNonPersonalizedFallback = true
                        onConsentReady(appContext)
                    }
                }
            }
        )
    }

    private fun onConsentReady(appContext: Context) {
        if (isMobileAdsInitialized.compareAndSet(false, true)) {
            MobileAds.initialize(appContext) {
                _canRequestAds.value = true
                preloadInterstitial(appContext)
            }
        } else {
            _canRequestAds.value = true
            preloadInterstitial(appContext)
        }
    }

    fun preloadInterstitial(appContext: Context) {
        if (!_canRequestAds.value || interstitialAd != null || isLoadingInterstitial) return
        val unitId = BuildConfig.ADMOB_INTERSTITIAL_ID
        if (unitId.isBlank()) return

        isLoadingInterstitial = true
        InterstitialAd.load(
            appContext,
            unitId,
            buildAdRequest(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    isLoadingInterstitial = false
                    interstitialRetryCount = 0
                }

                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    Log.w(TAG, "Interstitial failed to load (${loadAdError.code}): ${loadAdError.message}")
                    interstitialAd = null
                    isLoadingInterstitial = false
                    scheduleInterstitialRetry(appContext)
                }
            }
        )
    }

    private fun scheduleInterstitialRetry(appContext: Context) {
        if (!_canRequestAds.value || interstitialRetryCount >= MAX_INTERSTITIAL_RETRIES || isInterstitialRetryScheduled) {
            return
        }
        val delayMs = when (interstitialRetryCount) {
            0 -> 5_000L
            1 -> 15_000L
            else -> 30_000L
        }
        interstitialRetryCount += 1
        isInterstitialRetryScheduled = true
        mainHandler.postDelayed({
            isInterstitialRetryScheduled = false
            preloadInterstitial(appContext)
        }, delayMs)
    }

    fun showInterstitialIfReady(activity: Activity?, isPremium: Boolean) {
        if (isPremium) {
            clearLoadedAds()
            return
        }
        if (activity == null || activity.isFinishing || activity.isDestroyed) return
        if (!_canRequestAds.value) return

        val appContext = activity.applicationContext
        val ad = interstitialAd
        if (ad == null) {
            interstitialRetryCount = 0
            preloadInterstitial(appContext)
            return
        }

        interstitialAd = null
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialRetryCount = 0
                preloadInterstitial(appContext)
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                Log.w(TAG, "Interstitial failed to show: ${adError.message}")
                preloadInterstitial(appContext)
            }
        }
        ad.show(activity)
    }

    fun clearLoadedAds() {
        _canRequestAds.value = false
        interstitialAd = null
        isLoadingInterstitial = false
        interstitialRetryCount = 0
        isInterstitialRetryScheduled = false
        mainHandler.removeCallbacksAndMessages(null)
    }
}
