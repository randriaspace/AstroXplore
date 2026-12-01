package com.snovibox.astroxplore.features.profile.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.snovibox.astroxplore.core.database.SettingsRepository
import com.snovibox.astroxplore.features.auth.data.AuthRepository
import com.snovibox.astroxplore.features.profile.data.ProfileRepository
import com.snovibox.astroxplore.features.profile.model.ProfileModel
import com.snovibox.astroxplore.core.network.NetworkConnectivityObserver
import com.snovibox.astroxplore.core.database.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.json.jsonPrimitive
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val authRepository: AuthRepository,
    private val settingsRepository: SettingsRepository,
    private val networkConnectivityObserver: NetworkConnectivityObserver,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val userAvatarId: StateFlow<String> = userPreferencesRepository.userAvatarId
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "userpic_astro_001.svg"
        )

    fun updateUserAvatar(avatarId: String) {
        viewModelScope.launch {
            userPreferencesRepository.setUserAvatarId(avatarId)
            val user = authRepository.currentUser
            if (user != null) {
                profileRepository.updateAvatar(user.id, avatarId)
            }
        }
    }

    private val _uiState = MutableStateFlow<EditProfileUiState>(EditProfileUiState.Loading)
    val uiState = _uiState.asStateFlow()

    private val _syncMessage = MutableSharedFlow<String>()
    val syncMessage = _syncMessage.asSharedFlow()

    val isOnline: StateFlow<Boolean> = networkConnectivityObserver.isConnected
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true
        )

    val countries = Locale.getISOCountries().map {
        val locale = Locale.Builder().setRegion(it).build()
        locale.displayCountry
    }.sorted()

    val educationLevels = listOf(
        "High School",
        "Undergraduate - 1st Year",
        "Undergraduate - 2nd Year",
        "Undergraduate - 3rd Year",
        "Undergraduate - 4th Year",
        "Master's Degree",
        "PhD Candidate",
        "Postdoctoral Researcher",
        "Professor / Professional Researcher"
    )

    val affiliationTypes = listOf(
        "University",
        "Organization",
        "Company",
        "Institution",
        "Individual"
    )

    init {
        loadProfile()
    }

    private fun loadProfile() {
        val user = authRepository.currentUser
        val userId = user?.id ?: run {
            _uiState.value = EditProfileUiState.Success(
                ProfileModel(
                    id = "local_user",
                    email = "",
                    fullName = "Scholar",
                    isOnboarded = false
                )
            )
            return
        }

        viewModelScope.launch {
            // First check local Room cache so we display user's real saved profile immediately
            val localProfile = profileRepository.getLocalProfile(userId).firstOrNull()
            if (localProfile != null) {
                _uiState.value = EditProfileUiState.Success(localProfile)
            } else {
                val metadata = user.userMetadata
                val metadataMap = metadata?.entries?.associate { it.key to it.value.jsonPrimitive.content }
                val firstNameFromAuth = metadataMap?.get("first_name") ?: ""
                val lastNameFromAuth = metadataMap?.get("last_name") ?: ""
                val fullNameFromAuth = metadataMap?.get("full_name")
                    ?: listOf(firstNameFromAuth, lastNameFromAuth).filter { it.isNotBlank() }.joinToString(" ").ifBlank { "Scholar" }

                val fallback = ProfileModel(
                    id = userId,
                    email = user.email ?: "",
                    firstName = firstNameFromAuth,
                    lastName = lastNameFromAuth,
                    fullName = fullNameFromAuth,
                    affiliationType = "Individual",
                    institution = "Independent Researcher",
                    isOnboarded = false
                )
                _uiState.value = EditProfileUiState.Success(fallback)
            }

            // Then observe local profile changes (Room)
            launch {
                profileRepository.getLocalProfile(userId).collectLatest { profile ->
                    if (profile != null) {
                        _uiState.value = EditProfileUiState.Success(profile)
                    }
                }
            }

            // Sync from remote Supabase without wiping out local cache on error
            launch {
                try {
                    val remote = profileRepository.getProfile(userId)
                    if (remote != null) {
                        _uiState.value = EditProfileUiState.Success(remote)
                    }
                } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    // Retain local Room data on failure
                }
            }
        }
    }

    fun updateProfile(
        firstName: String,
        lastName: String,
        affiliationType: String,
        affiliationName: String?,
        country: String,
        educationLevel: String,
        institution: String?,
        orcidId: String?,
        onSuccess: (() -> Unit)? = null
    ) {
        val user = authRepository.currentUser
        val userEmail = user?.email ?: (uiState.value as? EditProfileUiState.Success)?.profile?.email ?: ""
        val currentProfile = (uiState.value as? EditProfileUiState.Success)?.profile
            ?: ProfileModel(
                id = user?.id ?: "local_user",
                email = userEmail
            )

        val updatedProfile = currentProfile.copy(
            email = if (currentProfile.email.isNotBlank()) currentProfile.email else userEmail,
            firstName = firstName,
            lastName = lastName,
            fullName = listOf(firstName, lastName).filter { it.isNotBlank() }.joinToString(" ").ifBlank { currentProfile.fullName ?: "Scholar" },
            avatarId = userAvatarId.value,
            affiliationType = affiliationType,
            affiliationName = affiliationName,
            country = country,
            educationLevel = educationLevel,
            institution = institution ?: affiliationName,
            orcidId = orcidId,
            isOnboarded = true
        )

        _uiState.value = EditProfileUiState.Success(updatedProfile)

        viewModelScope.launch {
            try {
                profileRepository.updateProfile(updatedProfile)
                settingsRepository.setOnboardingComplete(true)
                _syncMessage.emit("Profile saved & synced to cloud")
                onSuccess?.invoke()
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                _syncMessage.emit("Saved locally. Changes will sync when online.")
                onSuccess?.invoke()
            }
        }
    }
}

sealed interface EditProfileUiState {
    data object Loading : EditProfileUiState
    data class Success(val profile: ProfileModel) : EditProfileUiState
    data class Error(val message: String) : EditProfileUiState
}
