package com.notes.data.analytics

import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.notes.domain.analytics.AnalyticsTracker

/** Firebase Analytics implementation of [AnalyticsTracker]. Converts [Map] params to [Bundle]. */
class FirebaseAnalyticsTracker(
    private val firebaseAnalytics: FirebaseAnalytics,
) : AnalyticsTracker {
    override fun trackEvent(
        eventName: String,
        params: Map<String, Any?>,
    ) {
        val bundle = params.toBundle()
        firebaseAnalytics.logEvent(eventName, bundle)
    }

    override fun trackScreen(screenName: String) {
        val bundle =
            Bundle().apply {
                putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
            }
        firebaseAnalytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle)
    }

    override fun setUserProperty(
        key: String,
        value: String,
    ) {
        firebaseAnalytics.setUserProperty(key, value)
    }

    override fun setUserId(userId: String?) {
        firebaseAnalytics.setUserId(userId)
    }

    private fun Map<String, Any?>.toBundle(): Bundle =
        Bundle().apply {
            for ((key, value) in this@toBundle) {
                when (value) {
                    is String -> putString(key, value)
                    is Int -> putInt(key, value)
                    is Long -> putLong(key, value)
                    is Double -> putDouble(key, value)
                    is Float -> putFloat(key, value)
                    is Boolean -> putBoolean(key, value)
                    null -> putString(key, null)
                }
            }
        }
}
