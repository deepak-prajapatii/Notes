package com.notes.app.di

import android.app.Application
import com.google.firebase.analytics.FirebaseAnalytics
import com.notes.data.analytics.CompositeAnalyticsTracker
import com.notes.data.analytics.FirebaseAnalyticsTracker
import com.notes.domain.analytics.AnalyticsTracker
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for analytics. To add a new analytics provider:
 *
 * 1. Create a new implementation of [AnalyticsTracker] (e.g., MixpanelAnalyticsTracker)
 * 2. Provide it here as a singleton
 * 3. Add it to the list in [provideAnalyticsTracker]
 *
 * To replace Firebase entirely, remove FirebaseAnalyticsTracker from the list
 * and add the new provider. No ViewModel changes needed.
 */
@Module
@InstallIn(SingletonComponent::class)
object AnalyticsModule {

    @Provides
    @Singleton
    fun provideFirebaseAnalytics(app: Application): FirebaseAnalytics {
        return FirebaseAnalytics.getInstance(app)
    }

    @Provides
    @Singleton
    fun provideFirebaseAnalyticsTracker(
        firebaseAnalytics: FirebaseAnalytics
    ): FirebaseAnalyticsTracker {
        return FirebaseAnalyticsTracker(firebaseAnalytics)
    }

    @Provides
    @Singleton
    fun provideAnalyticsTracker(
        firebaseTracker: FirebaseAnalyticsTracker
        // To add more providers, add them as parameters here:
        // mixpanelTracker: MixpanelAnalyticsTracker
    ): AnalyticsTracker {
        return CompositeAnalyticsTracker(
            trackers = listOf(
                firebaseTracker
                // mixpanelTracker
            )
        )
    }
}
