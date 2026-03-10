package com.notes.presentation.settings

import android.content.Context
import com.notes.domain.analytics.AnalyticsEvents
import com.notes.domain.analytics.AnalyticsTracker
import com.notes.domain.usecase.GetThemeModeUseCase
import com.notes.domain.usecase.SetThemeModeUseCase
import com.notes.presentation.base.BaseViewModel
import com.notes.presentation.util.ErrorMapper
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** ViewModel for the settings screen. Manages theme mode selection and persistence. */
@HiltViewModel
class SettingsViewModel
    @Inject
    constructor(
        private val getThemeModeUseCase: GetThemeModeUseCase,
        private val setThemeModeUseCase: SetThemeModeUseCase,
        private val analyticsTracker: AnalyticsTracker,
        @ApplicationContext private val context: Context,
    ) : BaseViewModel<SettingsState, SettingsEvent, Nothing>(SettingsState()) {
        private val themeModeJob = JobHolder()

        init {
            collectFlow(
                flow = getThemeModeUseCase(),
                jobHolder = themeModeJob,
                onError = { throwable ->
                    copy(isLoading = false, error = ErrorMapper.mapToMessage(throwable, context))
                },
            ) { themeMode -> copy(themeMode = themeMode, isLoading = false) }
        }

        override fun onEvent(event: SettingsEvent) {
            when (event) {
                is SettingsEvent.ChangeTheme -> {
                    launch {
                        try {
                            setThemeModeUseCase(event.themeMode)
                            analyticsTracker.trackEvent(
                                AnalyticsEvents.THEME_CHANGED,
                                mapOf(AnalyticsEvents.Param.THEME_MODE to event.themeMode.name),
                            )
                        } catch (e: Exception) {
                            updateState { copy(error = ErrorMapper.mapToMessage(e, context)) }
                        }
                    }
                }
            }
        }
    }
