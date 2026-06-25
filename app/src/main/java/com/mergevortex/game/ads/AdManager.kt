package com.mergevortex.game.ads

import android.app.Activity
import android.content.Context
import android.os.SystemClock
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

class AdManager(private val baseContext: Context) {
    private val context = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
        baseContext.createAttributionContext("default_tag")
    } else {
        baseContext
    }
    
    private var interstitialAd: InterstitialAd? = null
    private var lastAdTime = 0L
    private val adUnitId = "ca-app-pub-6866402252546267/2531890026"
    private val cooldownMs = 3 * 60 * 1000L // 3 minutes

    private var onClosedCallback: (() -> Unit)? = null

    fun loadInterstitial() {
        val adRequest = AdRequest.Builder().build()
        InterstitialAd.load(context, adUnitId, adRequest, object : InterstitialAdLoadCallback() {
            override fun onAdLoaded(ad: InterstitialAd) {
                interstitialAd = ad
                setupCallbacks()
            }

            override fun onAdFailedToLoad(error: LoadAdError) {
                interstitialAd = null
                Log.e("AdManager", "Failed to load interstitial ad: ${error.message}")
            }
        })
    }

    private fun setupCallbacks() {
        interstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                onClosedCallback?.invoke()
                onClosedCallback = null
                loadInterstitial()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                interstitialAd = null
                onClosedCallback?.invoke()
                onClosedCallback = null
                loadInterstitial()
            }

            override fun onAdShowedFullScreenContent() {
                lastAdTime = SystemClock.elapsedRealtime()
            }
        }
    }

    fun showInterstitial(activity: Activity, onClosed: () -> Unit = {}) {
        val now = SystemClock.elapsedRealtime()
        if (now - lastAdTime >= cooldownMs && interstitialAd != null) {
            onClosedCallback = onClosed
            interstitialAd?.show(activity)
        } else {
            onClosed()
        }
    }
}
