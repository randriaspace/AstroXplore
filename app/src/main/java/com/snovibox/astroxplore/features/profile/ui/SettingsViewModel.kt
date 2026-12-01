package com.snovibox.astroxplore.features.profile.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.snovibox.astroxplore.core.database.SettingsRepository
import com.snovibox.astroxplore.core.database.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val uiState: StateFlow<ProfileUiState> = combine(
        settingsRepository.themeMode,
        settingsRepository.accentColorTheme,
        settingsRepository.dynamicColorEnabled
    ) { themeMode, accentTheme, dynamicColor ->
        ProfileUiState(
            themeMode = themeMode,
            accentColorTheme = accentTheme,
            isDynamicColorEnabled = dynamicColor,
            dynamicColorEnabled = dynamicColor
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProfileUiState()
    )
}
