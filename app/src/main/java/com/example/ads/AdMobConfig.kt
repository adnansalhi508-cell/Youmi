package com.example.ads

import com.example.BuildConfig

/**
 * Centralizes public Google AdMob identifiers and frequency rules.
 * Defaults to Google's official test IDs so the app can be safely tested
 * before publishing on Google Play.
 */
object AdMobConfig {
    const val TEST_APP_ID = "ca-app-pub-3940256099942544~3347511713"
    const val TEST_BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/9214589741"
    const val TEST_INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"

    /** Minimum time between interstitial ads (5 minutes) to keep UX respectful and Play-compliant. */
    const val INTERSTITIAL_COOLDOWN_MS = 5 * 60 * 1000L

    /** Require at least 2 meaningful completed actions before the first interstitial. */
    const val MIN_ACTIONS_BEFORE_INTERSTITIAL = 2

    val appId: String
        get() = BuildConfig.ADMOB_APP_ID

    val bannerAdUnitId: String
        get() = BuildConfig.ADMOB_BANNER_AD_UNIT_ID

    val interstitialAdUnitId: String
        get() = BuildConfig.ADMOB_INTERSTITIAL_AD_UNIT_ID

    val isUsingTestAds: Boolean
        get() = BuildConfig.ADMOB_USING_TEST_ADS

    fun canShowInterstitial(
        lastShownTimestampMs: Long,
        nowTimestampMs: Long,
        completedActionCount: Int,
        cooldownMs: Long = INTERSTITIAL_COOLDOWN_MS,
        minActions: Int = MIN_ACTIONS_BEFORE_INTERSTITIAL
    ): Boolean {
        if (completedActionCount < minActions) return false
        if (lastShownTimestampMs <= 0L) return true
        return (nowTimestampMs - lastShownTimestampMs) >= cooldownMs
    }
}
