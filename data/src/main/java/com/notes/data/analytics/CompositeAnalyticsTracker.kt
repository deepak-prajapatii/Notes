package com.notes.data.analytics

import com.notes.domain.analytics.AnalyticsTracker

/**
 * Delegates all tracking calls to multiple [AnalyticsTracker] implementations.
 *
 * To add a new analytics provider (e.g., Mixpanel):
 * 1. Create `MixpanelAnalyticsTracker` implementing [AnalyticsTracker]
 * 2. Add it to the [trackers] list via AnalyticsModule in the app layer
 */
class CompositeAnalyticsTracker(
    private val trackers: List<AnalyticsTracker>,
) : AnalyticsTracker {
    override fun trackEvent(
        eventName: String,
        params: Map<String, Any?>,
    ) {
        trackers.forEach { it.trackEvent(eventName, params) }
    }

    override fun trackScreen(screenName: String) {
        trackers.forEach { it.trackScreen(screenName) }
    }

    override fun setUserProperty(
        key: String,
        value: String,
    ) {
        trackers.forEach { it.setUserProperty(key, value) }
    }

    override fun setUserId(userId: String?) {
        trackers.forEach { it.setUserId(userId) }
    }
}
