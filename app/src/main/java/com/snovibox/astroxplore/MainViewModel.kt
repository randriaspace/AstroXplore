package com.snovibox.astroxplore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.snovibox.astroxplore.core.database.SettingsRepository
import com.snovibox.astroxplore.core.util.NavigationSignal
import com.snovibox.astroxplore.features.auth.data.AuthRepository
import com.snovibox.astroxplore.features.profile.data.ProfileRepository
import com.snovibox.astroxplore.core.network.NetworkConnectivityObserver
import com.snovibox.astroxplore.features.library.data.LibraryRepository
import com.snovibox.astroxplore.features.groups.data.GroupRepository
import com.snovibox.astroxplore.core.database.AccentColorTheme
import com.snovibox.astroxplore.core.database.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository,
    private val settingsRepository: SettingsRepository,
    private val libraryRepository: LibraryRepository,
    private val groupRepository: GroupRepository,
    private val navigationSignal: NavigationSignal,
    private val networkConnectivityObserver: NetworkConnectivityObserver
) : ViewModel() {
    val sessionStatus: StateFlow<SessionStatus> = authRepository.sessionStatus
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SessionStatus.Initializing
        )

    val isOnline: StateFlow<Boolean> = networkConnectivityObserver.isConnected
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true
        )

    private val _isInitTimeout = MutableStateFlow(false)
    val isInitTimeout: StateFlow<Boolean> = _isInitTimeout.asStateFlow()

    val themeMode: StateFlow<ThemeMode> = settingsRepository.themeMode
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ThemeMode.SYSTEM
        )

    val dynamicColorEnabled: StateFlow<Boolean> = settingsRepository.dynamicColorEnabled
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    val accentColorTheme: StateFlow<AccentColorTheme> = settingsRepository.accentColorTheme
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AccentColorTheme.ASTRO_BLUE
        )

    val isAppTourComplete: StateFlow<Boolean?> = settingsRepository.appTourComplete
        .map<Boolean, Boolean?> { it }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = null
        )

    private val _isOnboarded = MutableStateFlow<Boolean?>(null)
    val isOnboarded: StateFlow<Boolean?> = _isOnboarded.asStateFlow()

    val scrollToTopEvent = navigationSignal.scrollToTop

    fun completeAppTour() {
        viewModelScope.launch {
            settingsRepository.setAppTourComplete(true)
        }
    }

    init {
        // Enforce 2-second timeout for offline launch resilience.
        // If Supabase session status stays Initializing after 2000ms, unlock the app.
        viewModelScope.launch {
            kotlinx.coroutines.delay(2000L)
            if (sessionStatus.value == SessionStatus.Initializing) {
                _isInitTimeout.value = true
            }
        }
        viewModelScope.launch {
            authRepository.sessionStatus.collect { status ->
                if (status is SessionStatus.Authenticated) {
                    val userId = authRepository.currentUser?.id ?: ""
                    if (userId.isNotBlank()) {
                        launch {
                            profileRepository.getLocalProfile(userId).collect { localProf ->
                                if (localProf != null) {
                                    val isComplete = localProf.isOnboarded &&
                                            !localProf.affiliationType.isNullOrBlank() &&
                                            !localProf.country.isNullOrBlank() &&
                                            !localProf.educationLevel.isNullOrBlank()
                                    if (isComplete) {
                                        _isOnboarded.value = true
                                    }
                                }
                            }
                        }

                        try {
                            val profile = kotlinx.coroutines.withTimeoutOrNull(4000L) {
                                profileRepository.getProfile(userId)
                            } ?: profileRepository.getLocalProfile(userId).firstOrNull()

                            val remoteOnboarded = profile?.let {
                                it.isOnboarded && !it.affiliationType.isNullOrBlank() && !it.country.isNullOrBlank() && !it.educationLevel.isNullOrBlank()
                            } == true
                            _isOnboarded.value = remoteOnboarded
                            if (remoteOnboarded && isOnline.value) {
                                syncAll(userId)
                            }
                        } catch (e: Exception) {
                            if (e is kotlinx.coroutines.CancellationException) throw e
                            val local = profileRepository.getLocalProfile(userId).firstOrNull()
                            val localOnboarded = local?.let {
                                it.isOnboarded && !it.affiliationType.isNullOrBlank() && !it.country.isNullOrBlank() && !it.educationLevel.isNullOrBlank()
                            } == true
                            _isOnboarded.value = localOnboarded
                        }
                    } else {
                        _isOnboarded.value = false
                    }
                } else {
                    _isOnboarded.value = null
                }
            }
        }
        
        // Also watch for connectivity changes to trigger sync
        viewModelScope.launch {
            isOnline.collect { online ->
                if (online && sessionStatus.value is SessionStatus.Authenticated) {
                    val userId = authRepository.currentUser?.id ?: ""
                    syncAll(userId)
                }
            }
        }
    }

    private fun syncAll(userId: String) {
        viewModelScope.launch {
            launch { profileRepository.syncProfile(userId) }
            launch { libraryRepository.syncLibrary() }
            launch { groupRepository.syncGroups() }
            launch { profileRepository.syncAvailableKeywords() }
        }
    }

    fun triggerScrollToTop() {
        navigationSignal.onScrollToTop()
    }
}
