package com.example.ads

import android.app.Activity
import android.content.Context
import android.os.SystemClock
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Manages Google Mobile Ads SDK initialization and respectful, frequency-capped
 * interstitial ads for the free version of Yawmi.
 */
object AdMobManager {
    private const val TAG = "YawmiAdMob"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val initStarted = AtomicBoolean(false)

    private val _isInitialized = MutableStateFlow(false)
    val isInitialized: StateFlow<Boolean> = _isInitialized.asStateFlow()

    @Volatile
    private var interstitialAd: InterstitialAd? = null

    @Volatile
    private var isLoadingInterstitial = false

    @Volatile
    private var lastInterstitialShownMs: Long = 0L

    @Volatile
    private var completedActionCount: Int = 0

    fun initialize(context: Context) {
        if (!initStarted.compareAndSet(false, true)) return
        val appContext = context.applicationContext
        scope.launch {
            runCatching {
                MobileAds.initialize(appContext) {
                    _isInitialized.value = true
                    Log.d(
                        TAG,
                        "MobileAds initialized (testAds=${AdMobConfig.isUsingTestAds})"
                    )
                    scope.launch(Dispatchers.Main) {
                        preloadInterstitial(appContext)
                    }
                }
            }.onFailure { error ->
                initStarted.set(false)
                Log.w(TAG, "MobileAds initialization skipped: ${error.message}")
            }
        }
    }

    fun preloadInterstitial(context: Context) {
        if (!_isInitialized.value || interstitialAd != null || isLoadingInterstitial) return
        val appContext = context.applicationContext
        isLoadingInterstitial = true
        val request = AdRequest.Builder().build()
        runCatching {
            InterstitialAd.load(
                appContext,
                AdMobConfig.interstitialAdUnitId,
                request,
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        interstitialAd = ad
                        isLoadingInterstitial = false
                        Log.d(TAG, "Interstitial ad loaded")
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        interstitialAd = null
                        isLoadingInterstitial = false
                        Log.d(TAG, "Interstitial failed to load: ${error.message}")
                    }
                }
            )
        }.onFailure { error ->
            isLoadingInterstitial = false
            Log.w(TAG, "Interstitial load error: ${error.message}")
        }
    }

    /**
     * Records a user-completed milestone (such as saving a journal entry or clearing tasks)
     * and shows a respectful interstitial only if ready and outside the cooldown window.
     */
    fun onMilestoneCompleted(activity: Activity?, adsEnabled: Boolean) {
        if (!adsEnabled) return
        completedActionCount += 1
        if (activity == null || activity.isFinishing || activity.isDestroyed) return

        val now = SystemClock.elapsedRealtime()
        val canShow = AdMobConfig.canShowInterstitial(
            lastShownTimestampMs = lastInterstitialShownMs,
            nowTimestampMs = now,
            completedActionCount = completedActionCount
        )
        if (!canShow) return

        val ad = interstitialAd
        if (ad == null) {
            preloadInterstitial(activity.applicationContext)
            return
        }

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                lastInterstitialShownMs = SystemClock.elapsedRealtime()
                interstitialAd = null
            }

            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                preloadInterstitial(activity.applicationContext)
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                interstitialAd = null
                Log.d(TAG, "Interstitial failed to show: ${adError.message}")
                preloadInterstitial(activity.applicationContext)
            }
        }

        runCatching {
            ad.show(activity)
        }.onFailure { error ->
            interstitialAd = null
            Log.w(TAG, "Interstitial show error: ${error.message}")
        }
    }
}
