package com.windybooktower.game

import android.app.Activity
import android.util.Log
import android.webkit.JavascriptInterface
import android.webkit.WebView
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

/** Exposes AndroidAds.showRewardedAd() to the Capacitor WebView. */
class RewardedAdsBridge(private val activity: Activity, private val webView: WebView) {
    companion object {
        private const val TAG = "WindyRewardedAds"
        // Official Google TEST rewarded unit ID. Replace only after successful testing.
        private const val AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"
    }

    @JavascriptInterface
    fun showRewardedAd() {
        activity.runOnUiThread { loadAndShow() }
    }

    private fun loadAndShow() {
        RewardedAd.load(activity, AD_UNIT_ID, AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.e(TAG, "Load failed: ${error.message}")
                    callJs("onRewardedAdFailed")
                }
                override fun onAdLoaded(ad: RewardedAd) {
                    ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdFailedToShowFullScreenContent(error: AdError) {
                            Log.e(TAG, "Show failed: ${error.message}")
                            callJs("onRewardedAdFailed")
                        }
                        override fun onAdDismissedFullScreenContent() {
                            // No extra reward callback here: only the earned callback grants continuation.
                        }
                    }
                    ad.show(activity) { reward ->
                        Log.d(TAG, "Reward earned: ${reward.amount} ${reward.type}")
                        callJs("onRewardedAdCompleted")
                    }
                }
            })
    }

    private fun callJs(name: String) {
        activity.runOnUiThread { webView.evaluateJavascript("window.$name && window.$name();", null) }
    }
}
