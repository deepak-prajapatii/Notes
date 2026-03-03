package com.notes.presentation.settings

import com.notes.domain.usecase.GetThemeModeUseCase
import com.notes.domain.usecase.SetThemeModeUseCase
import com.notes.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val getThemeModeUseCase: GetThemeModeUseCase,
    private val setThemeModeUseCase: SetThemeModeUseCase
) : BaseViewModel<SettingsState, SettingsEvent, Nothing>(SettingsState()) {

    private val themeModeJob = JobHolder()

    init {
        collectFlow(
            flow = getThemeModeUseCase(),
            jobHolder = themeModeJob
        ) { themeMode -> copy(themeMode = themeMode) }
    }

    override fun onEvent(event: SettingsEvent) {
        when (event) {
            is SettingsEvent.ChangeTheme -> {
                launch { setThemeModeUseCase(event.themeMode) }
            }
        }
    }
}
