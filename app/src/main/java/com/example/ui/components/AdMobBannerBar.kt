package com.example.ui.components

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ads.AdMobManager
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import kotlinx.coroutines.delay

@Composable
fun AdMobBannerBar(
    adUnitId: String,
    canRequestAds: Boolean,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier
) {
    if (!canRequestAds || adUnitId.isBlank()) return

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var isLoaded by remember(adUnitId) { mutableStateOf(false) }
    var isLoading by remember(adUnitId) { mutableStateOf(false) }
    var retryAttempt by remember(adUnitId) { mutableIntStateOf(0) }
    var reloadNonce by remember(adUnitId) { mutableIntStateOf(0) }
    var lastHandledResumeNonce by remember(adUnitId) { mutableIntStateOf(0) }

    val adView = remember(context, adUnitId) {
        AdView(context).apply {
            setAdSize(AdSize.BANNER)
            this.adUnitId = adUnitId
            adListener = object : AdListener() {
                override fun onAdLoaded() {
                    isLoaded = true
                    isLoading = false
                    retryAttempt = 0
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.w("AdMobBannerBar", "Banner ad failed to load (${error.code}): ${error.message}")
                    isLoaded = false
                    isLoading = false
                    if (retryAttempt < 3) {
                        retryAttempt += 1
                    }
                }
            }
        }
    }

    LaunchedEffect(adView, canRequestAds, reloadNonce, retryAttempt) {
        if (!canRequestAds || isLoaded || isLoading) return@LaunchedEffect
        val isResumeTrigger = reloadNonce != lastHandledResumeNonce
        lastHandledResumeNonce = reloadNonce
        if (!isResumeTrigger && retryAttempt > 0) {
            val waitMs = when (retryAttempt) {
                1 -> 4_000L
                2 -> 12_000L
                else -> 25_000L
            }
            delay(waitMs)
        }
        if (!isLoaded && !isLoading) {
            isLoading = true
            adView.loadAd(AdMobManager.buildAdRequest())
        }
    }

    DisposableEffect(lifecycleOwner, adView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    adView.resume()
                    if (!isLoaded && !isLoading) {
                        reloadNonce += 1
                    }
                }
                Lifecycle.Event.ON_PAUSE -> adView.pause()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            adView.destroy()
        }
    }

    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = if (isDarkTheme) 0.96f else 0.98f),
        border = BorderStroke(
            width = 0.5.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = if (isDarkTheme) 0.4f else 0.55f)
        ),
        tonalElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .testTag("admob_bottom_banner")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 50.dp),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                factory = { adView },
                modifier = Modifier.wrapContentSize()
            )
        }
    }
}
