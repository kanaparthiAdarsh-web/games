package com.mergevortex.game.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAdLoadCallback

class RewardedAdManager(private val baseContext: Context) {
    private val context = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
        baseContext.createAttributionContext("default_tag")
    } else {
        baseContext
    }
    private var rewardedAd: RewardedAd? = null
    private var isAdLoading = false
    private val adUnitId = "ca-app-pub-6866402252546267/4966481672"

    private var rewardedInterstitialAd: RewardedInterstitialAd? = null
    private var isIntLoading = false
    private val intAdUnitId = "ca-app-pub-6866402252546267/7185559850"

    fun loadAd() {
        if (rewardedAd == null && !isAdLoading) {
            isAdLoading = true
            val adRequest = AdRequest.Builder().build()
            RewardedAd.load(context, adUnitId, adRequest, object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    isAdLoading = false
                    setupCallbacks()
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedAd = null
                    isAdLoading = false
                    Log.e("RewardedAdManager", "Failed to load rewarded ad: ${error.message}")
                }
            })
        }

        if (rewardedInterstitialAd == null && !isIntLoading) {
            isIntLoading = true
            val adRequest = AdRequest.Builder().build()
            RewardedInterstitialAd.load(context, intAdUnitId, adRequest, object : RewardedInterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedInterstitialAd) {
                    rewardedInterstitialAd = ad
                    isIntLoading = false
                    setupIntCallbacks()
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedInterstitialAd = null
                    isIntLoading = false
                    Log.e("RewardedAdManager", "Failed to load rewarded int ad: ${error.message}")
                }
            })
        }
    }

    private fun setupCallbacks() {
        rewardedAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                loadAd()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                rewardedAd = null
                loadAd()
            }
        }
    }

    private fun setupIntCallbacks() {
        rewardedInterstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedInterstitialAd = null
                loadAd()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                rewardedInterstitialAd = null
                loadAd()
            }
        }
    }

    fun showAd(activity: Activity, onRewarded: () -> Unit, onFailed: () -> Unit) {
        if (rewardedAd != null) {
            rewardedAd?.show(activity) { rewardItem ->
                onRewarded()
            }
        } else {
            onFailed()
            loadAd()
        }
    }

    fun showInterstitialReward(activity: Activity, onRewarded: () -> Unit, onFailed: () -> Unit) {
        if (rewardedInterstitialAd != null) {
            rewardedInterstitialAd?.show(activity) { rewardItem ->
                onRewarded()
            }
        } else {
            onFailed()
            loadAd()
        }
    }
}
