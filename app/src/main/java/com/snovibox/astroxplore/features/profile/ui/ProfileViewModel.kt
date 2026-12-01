package com.snovibox.astroxplore.features.profile.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.snovibox.astroxplore.core.database.AccentColorTheme
import com.snovibox.astroxplore.core.database.ThemeMode
import com.snovibox.astroxplore.core.database.UserPreferencesRepository
import com.snovibox.astroxplore.features.auth.data.AuthRepository
import com.snovibox.astroxplore.features.library.data.LibraryRepository
import com.snovibox.astroxplore.features.profile.data.ProfileRepository
import com.snovibox.astroxplore.features.profile.data.remote.dto.UserProfileDto
import com.snovibox.astroxplore.features.profile.data.remote.dto.toDto
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Locale
import kotlinx.serialization.json.jsonPrimitive
import javax.inject.Inject

data class ProfileUiState(
    val isLoading: Boolean = false,
    val userProfile: UserProfileDto? = null,
    val savedPapersCount: Int = 0,
    val activeClubsCount: Int = 0,
    val citationsTracked: Int = 0,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accentColorTheme: AccentColorTheme = AccentColorTheme.ASTRO_BLUE,
    val isDynamicColorEnabled: Boolean = false,
    val dynamicColorEnabled: Boolean = isDynamicColorEnabled,
    val adsApiKey: String? = null,
    val cacheSizeMb: String = "0 MB",
    val showLogoutDialog: Boolean = false,
    val showApiKeyModal: Boolean = false
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val authRepository: AuthRepository,
    private val libraryRepository: LibraryRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _userProfile = MutableStateFlow<UserProfileDto?>(null)
    private val _isLoading = MutableStateFlow(true)
    private val _cacheSize = MutableStateFlow("0 MB")
    
    private val _showLogoutDialog = MutableStateFlow(false)
    private val _showApiKeyModal = MutableStateFlow(false)

    val uiState: StateFlow<ProfileUiState> = combine(
        combine(
            _isLoading,
            _userProfile,
            profileRepository.getSavedPapersCount(),
            profileRepository.getActiveClubsCount(),
            profileRepository.getCitationsTrackedCount()
        ) { loading, profile, savedCount, clubsCount, citations ->
            Tuple5(loading, profile, savedCount, clubsCount, citations)
        },
        combine(
            userPreferencesRepository.themeMode,
            userPreferencesRepository.accentColorTheme,
            userPreferencesRepository.isDynamicColorEnabled,
            userPreferencesRepository.adsApiKey,
            _cacheSize
        ) { themeMode, accentTheme, dynamicColor, adsKey, cacheSize ->
            Tuple5(themeMode, accentTheme, dynamicColor, adsKey, cacheSize)
        },
        combine(
            _showLogoutDialog,
            _showApiKeyModal
        ) { logout, apiKey ->
            Pair(logout, apiKey)
        }
    ) { (loading, profile, savedCount, clubsCount, citations), (themeMode, accentTheme, dynamicColor, adsKey, cacheSize), (logout, apiKey) ->
        ProfileUiState(
            isLoading = loading,
            userProfile = profile,
            savedPapersCount = savedCount,
            activeClubsCount = clubsCount,
            citationsTracked = citations,
            themeMode = themeMode,
            accentColorTheme = accentTheme,
            isDynamicColorEnabled = dynamicColor,
            dynamicColorEnabled = dynamicColor,
            adsApiKey = adsKey,
            cacheSizeMb = cacheSize,
            showLogoutDialog = logout,
            showApiKeyModal = apiKey
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProfileUiState(isLoading = true)
    )

    val userAvatarId: StateFlow<String> = userPreferencesRepository.userAvatarId
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "userpic_astro_001.svg"
        )

    init {
        loadData()
    }

    fun loadData() {
        val user = authRepository.currentUser
        val userId = user?.id ?: run {
            _isLoading.value = false
            return
        }

        // Build immediate fallback from user metadata so profile card displays instantly
        val metadata = user.userMetadata
        val metadataMap = metadata?.entries?.associate { it.key to it.value.jsonPrimitive.content }
        val firstNameFromAuth = metadataMap?.get("first_name") ?: ""
        val lastNameFromAuth = metadataMap?.get("last_name") ?: ""
        val fullNameFromAuth = metadataMap?.get("full_name")
            ?: listOf(firstNameFromAuth, lastNameFromAuth).filter { it.isNotBlank() }.joinToString(" ").ifBlank { "Scholar" }

        if (_userProfile.value == null) {
            val fallbackDto = UserProfileDto(
                id = userId,
                fullName = fullNameFromAuth,
                institution = "Independent Researcher",
                orcidId = null,
                selectedTopics = emptyList()
            )
            _userProfile.value = fallbackDto
            _isLoading.value = true
        }

        viewModelScope.launch {
            try {
                val remoteDto = profileRepository.getUserProfileDto(userId)
                if (remoteDto != null) {
                    _userProfile.value = remoteDto
                }
                updateCacheSize()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }

        viewModelScope.launch {
            try {
                combine(
                    profileRepository.getLocalProfile(userId),
                    profileRepository.getLocalUserPreferences()
                ) { localProfile, topics ->
                    if (localProfile != null) {
                        localProfile.toDto(selectedTopics = topics)
                    } else {
                        _userProfile.value?.copy(selectedTopics = topics)
                    }
                }.collect { combinedDto ->
                    if (combinedDto != null) {
                        _userProfile.value = combinedDto
                    }
                }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                e.printStackTrace()
            }
        }
    }

    fun updateSelectedTopics(topics: List<String>) {
        val userId = authRepository.currentUser?.id ?: return
        viewModelScope.launch {
            val current = _userProfile.value
            if (current != null) {
                _userProfile.value = current.copy(selectedTopics = topics)
            }
            profileRepository.updateSelectedTopics(userId, topics)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            userPreferencesRepository.setThemeMode(mode)
        }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.setDynamicColor(enabled)
        }
    }

    fun setAccentColorTheme(theme: AccentColorTheme) {
        viewModelScope.launch {
            userPreferencesRepository.setAccentColorTheme(theme)
        }
    }

    fun setAdsApiKey(apiKey: String?) {
        viewModelScope.launch {
            userPreferencesRepository.setAdsApiKey(apiKey)
        }
    }

    fun clearCache() {
        viewModelScope.launch {
            userPreferencesRepository.clearOfflineCache()
            libraryRepository.clearLocalPdfCache(context)
            updateCacheSize()
        }
    }

    private suspend fun updateCacheSize() {
        val prefsSize = userPreferencesRepository.getCacheSizeBytes()
        val pdfSize = libraryRepository.getLocalPdfCacheSizeBytes(context)
        val totalBytes = prefsSize + pdfSize
        val formatted = if (totalBytes < 1024 * 1024) {
            "${totalBytes / 1024} KB"
        } else {
            String.format(Locale.US, "%.1f MB", totalBytes.toFloat() / (1024 * 1024))
        }
        _cacheSize.value = formatted
    }

    fun setShowLogoutDialog(show: Boolean) {
        _showLogoutDialog.value = show
    }

    fun setShowApiKeyModal(show: Boolean) {
        _showApiKeyModal.value = show
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }
}

private data class Tuple5<A, B, C, D, E>(val first: A, val second: B, val third: C, val fourth: D, val fifth: E)
private data class Tuple4<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
