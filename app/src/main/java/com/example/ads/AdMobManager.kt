package com.example.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.example.BuildConfig
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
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

    private val isMobileAdsInitialized = AtomicBoolean(false)
    private val isConsentFlowRunning = AtomicBoolean(false)

    private val _canRequestAds = MutableStateFlow(false)
    val canRequestAds: StateFlow<Boolean> = _canRequestAds.asStateFlow()

    @Volatile
    private var interstitialAd: InterstitialAd? = null

    @Volatile
    private var isLoadingInterstitial: Boolean = false

    fun initializeAndRequestConsent(activity: Activity, isPremium: Boolean) {
        if (isPremium) {
            clearLoadedAds()
            return
        }

        val appContext = activity.applicationContext
        val consentInformation = UserMessagingPlatform.getConsentInformation(appContext)
        if (consentInformation.canRequestAds()) {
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
                    if (consentInformation.canRequestAds()) {
                        onConsentReady(appContext)
                    }
                }
            },
            { requestConsentError ->
                isConsentFlowRunning.set(false)
                Log.w(TAG, "UMP consent update warning: ${requestConsentError.message}")
                if (consentInformation.canRequestAds()) {
                    onConsentReady(appContext)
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
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    isLoadingInterstitial = false
                }

                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    Log.w(TAG, "Interstitial failed to load: ${loadAdError.message}")
                    interstitialAd = null
                    isLoadingInterstitial = false
                }
            }
        )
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
            preloadInterstitial(appContext)
            return
        }

        interstitialAd = null
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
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
    }
}
