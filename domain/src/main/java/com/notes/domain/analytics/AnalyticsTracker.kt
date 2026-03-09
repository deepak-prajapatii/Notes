package com.notes.domain.analytics

/**
 * Abstraction for analytics tracking. Implementations can wrap Firebase, Mixpanel,
 * Amplitude, or any other analytics SDK.
 *
 * To add a new provider:
 * 1. Create a class implementing this interface in the data layer
 * 2. Add it to the CompositeAnalyticsTracker list in AnalyticsModule
 *
 * To replace a provider:
 * 1. Swap the implementation in AnalyticsModule
 */
interface AnalyticsTracker {
    fun trackEvent(
        eventName: String,
        params: Map<String, Any?> = emptyMap(),
    )

    fun trackScreen(screenName: String)

    fun setUserProperty(
        key: String,
        value: String,
    )

    fun setUserId(userId: String?)
}
