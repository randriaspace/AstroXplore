package com.snovibox.astroxplore.features.profile.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.snovibox.astroxplore.core.ui.animation.astroMotion
import com.snovibox.astroxplore.core.ui.animation.expressivePressScale
import com.snovibox.astroxplore.core.ui.animation.rememberExpressiveMorphRadius
import com.snovibox.astroxplore.core.ui.animation.rememberExpressiveSelectionShape
import com.snovibox.astroxplore.core.ui.avatars.UserpicAvatarImage
import com.snovibox.astroxplore.core.ui.avatars.UserpicsPickerSheet
import com.snovibox.astroxplore.core.ui.components.AstroLoadingSize
import com.snovibox.astroxplore.core.ui.components.AstroM3LoadingIndicator
import com.snovibox.astroxplore.ui.theme.ExpressiveLargeIncreasedShape
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditProfileScreen(
    onNavigateBack: () -> Unit,
    viewModel: EditProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val userAvatarId by viewModel.userAvatarId.collectAsState()
    val isOnline by viewModel.isOnline.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val motionScheme = MaterialTheme.astroMotion

    LaunchedEffect(viewModel) {
        viewModel.syncMessage.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    BackHandler(onBack = onNavigateBack)

    val primaryGlow = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
    val tertiaryGlow = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.16f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(primaryGlow, Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.06f),
                        radius = size.maxDimension * 0.55f
                    ),
                    center = Offset(size.width * 0.85f, size.height * 0.06f),
                    radius = size.maxDimension * 0.55f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(tertiaryGlow, Color.Transparent),
                        center = Offset(size.width * 0.10f, size.height * 0.85f),
                        radius = size.maxDimension * 0.45f
                    ),
                    center = Offset(size.width * 0.10f, size.height * 0.85f),
                    radius = size.maxDimension * 0.45f
                )
            }
    ) {
        when (val state = uiState) {
            is EditProfileUiState.Loading -> {
                Scaffold(
                    contentWindowInsets = WindowInsets(0.dp),
                    containerColor = Color.Transparent,
                    topBar = {
                        EditProfileTopBar(
                            isOnline = isOnline,
                            onNavigateBack = onNavigateBack
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        AstroM3LoadingIndicator(
                            size = AstroLoadingSize.LARGE,
                            label = "Loading profile..."
                        )
                    }
                }
            }

            is EditProfileUiState.Error -> {
                Scaffold(
                    contentWindowInsets = WindowInsets(0.dp),
                    containerColor = Color.Transparent,
                    topBar = {
                        EditProfileTopBar(
                            isOnline = isOnline,
                            onNavigateBack = onNavigateBack
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = ExpressiveLargeIncreasedShape,
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.25f))
                        ) {
                            Text(
                                text = "Error loading profile. Please try again.",
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                }
            }

            is EditProfileUiState.Success -> {
                val profile = state.profile

                var firstName by remember(profile.id) { mutableStateOf(profile.firstName ?: "") }
                var lastName by remember(profile.id) { mutableStateOf(profile.lastName ?: "") }
                var affiliationType by remember(profile.id) { mutableStateOf(profile.affiliationType ?: "Individual") }
                var affiliationName by remember(profile.id) { mutableStateOf(profile.affiliationName ?: profile.institution ?: "") }
                var country by remember(profile.id) { mutableStateOf(profile.country ?: "") }
                var educationLevel by remember(profile.id) { mutableStateOf(profile.educationLevel ?: "") }
                var orcidId by remember(profile.id) { mutableStateOf(profile.orcidId ?: "") }

                var hasUserEdited by remember { mutableStateOf(false) }

                LaunchedEffect(profile) {
                    if (!hasUserEdited) {
                        firstName = profile.firstName ?: ""
                        lastName = profile.lastName ?: ""
                        affiliationType = profile.affiliationType ?: "Individual"
                        affiliationName = profile.affiliationName ?: profile.institution ?: ""
                        country = profile.country ?: ""
                        educationLevel = profile.educationLevel ?: ""
                        orcidId = profile.orcidId ?: ""
                    }
                }

                // Debounced auto-save on field change to prevent data loss
                LaunchedEffect(firstName, lastName, affiliationType, affiliationName, country, educationLevel, orcidId) {
                    if (hasUserEdited) {
                        kotlinx.coroutines.delay(800L)
                        viewModel.updateProfile(
                            firstName = firstName,
                            lastName = lastName,
                            affiliationType = affiliationType,
                            affiliationName = affiliationName,
                            country = country,
                            educationLevel = educationLevel,
                            institution = affiliationName,
                            orcidId = orcidId
                        )
                    }
                }

                val saveAndExit: () -> Unit = {
                    viewModel.updateProfile(
                        firstName = firstName,
                        lastName = lastName,
                        affiliationType = affiliationType,
                        affiliationName = affiliationName,
                        country = country,
                        educationLevel = educationLevel,
                        institution = affiliationName,
                        orcidId = orcidId,
                        onSuccess = onNavigateBack
                    )
                }

                var showAvatarPicker by remember { mutableStateOf(false) }
                var showCountryPicker by remember { mutableStateOf(false) }
                var showEducationPicker by remember { mutableStateOf(false) }

                BackHandler {
                    when {
                        showAvatarPicker -> showAvatarPicker = false
                        showCountryPicker -> showCountryPicker = false
                        showEducationPicker -> showEducationPicker = false
                        else -> saveAndExit()
                    }
                }

                Scaffold(
                    contentWindowInsets = WindowInsets(0.dp),
                    containerColor = Color.Transparent,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        EditProfileTopBar(
                            isOnline = isOnline,
                            onNavigateBack = onNavigateBack
                        )
                    },
                    bottomBar = {
                        EditProfileBottomSaveBar(
                            onSave = saveAndExit
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 600.dp)
                                .imePadding()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            AnimatedVisibility(
                                visible = !isOnline,
                                enter = expandVertically(motionScheme.defaultSpatialSpec()) + fadeIn(motionScheme.fastEffectsSpec()),
                                exit = shrinkVertically(motionScheme.fastSpatialSpec()) + fadeOut(motionScheme.fastEffectsSpec())
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.85f),
                                    shape = RoundedCornerShape(20.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.25f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.CloudOff,
                                            contentDescription = "Offline mode",
                                            tint = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                        Text(
                                            text = "Offline mode — edits are saved locally and sync automatically when online.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                    }
                                }
                            }

                            // Immersive Live Identity Preview Hero Card
                            ScholarIdentityHeroCard(
                                avatarId = userAvatarId,
                                displayName = listOf(firstName, lastName)
                                    .filter { it.isNotBlank() }
                                    .joinToString(" ")
                                    .ifBlank { "Astrophysics Scholar" },
                                subtitle = buildList {
                                    if (affiliationType.isNotBlank()) add(affiliationType)
                                    if (affiliationType != "Individual" && affiliationName.isNotBlank()) add(affiliationName)
                                }.joinToString(" • ").ifBlank { "Researcher Profile" },
                                badgeText = educationLevel.ifBlank { country },
                                onChangeAvatar = { showAvatarPicker = true }
                            )

                            // Section 1: Public Identity
                            ProfileSectionCard(
                                icon = Icons.Outlined.Person,
                                title = "Public Identity",
                                subtitle = "Shown in journal clubs and shared discussions"
                            ) {
                                ExpressiveProfileTextField(
                                    value = firstName,
                                    onValueChange = {
                                        firstName = it
                                        hasUserEdited = true
                                    },
                                    label = "First Name",
                                    placeholder = "e.g. Elena",
                                    leadingIcon = Icons.Outlined.Person,
                                    fieldTestTag = "edit_profile_first_name"
                                )

                                ExpressiveProfileTextField(
                                    value = lastName,
                                    onValueChange = {
                                        lastName = it
                                        hasUserEdited = true
                                    },
                                    label = "Last Name",
                                    placeholder = "e.g. Vance",
                                    leadingIcon = Icons.Outlined.Person,
                                    fieldTestTag = "edit_profile_last_name"
                                )
                            }

                            // Section 2: Academic Background
                            ProfileSectionCard(
                                icon = Icons.Outlined.School,
                                title = "Academic Background",
                                subtitle = "Affiliation, country, and scholarly stage"
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "Affiliation Type",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        viewModel.affiliationTypes.forEach { typeOption ->
                                            val isSelected = affiliationType.equals(typeOption, ignoreCase = true)
                                            val chipInteraction = remember { MutableInteractionSource() }
                                            val chipShape = rememberExpressiveSelectionShape(
                                                selected = isSelected,
                                                unselectedRadius = 14.dp,
                                                selectedRadius = 24.dp
                                            )
                                            val chipBg by animateColorAsState(
                                                targetValue = if (isSelected) {
                                                    MaterialTheme.colorScheme.primaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.surfaceContainerLowest
                                                },
                                                animationSpec = motionScheme.defaultEffectsSpec(),
                                                label = "aff_chip_bg_$typeOption"
                                            )
                                            val chipBorder by animateColorAsState(
                                                targetValue = if (isSelected) {
                                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                                                } else {
                                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                                },
                                                animationSpec = motionScheme.defaultEffectsSpec(),
                                                label = "aff_chip_border_$typeOption"
                                            )

                                            Surface(
                                                onClick = {
                                                    affiliationType = typeOption
                                                    hasUserEdited = true
                                                },
                                                interactionSource = chipInteraction,
                                                shape = chipShape,
                                                color = chipBg,
                                                border = BorderStroke(1.dp, chipBorder),
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .expressivePressScale(chipInteraction, scaleDown = 0.95f)
                                                    .testTag("affiliation_chip_${typeOption.lowercase()}")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    if (isSelected) {
                                                        Icon(
                                                            imageVector = Icons.Default.Check,
                                                            contentDescription = null,
                                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                    Text(
                                                        text = typeOption,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                        color = if (isSelected) {
                                                            MaterialTheme.colorScheme.onPrimaryContainer
                                                        } else {
                                                            MaterialTheme.colorScheme.onSurface
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                AnimatedVisibility(
                                    visible = affiliationType != "Individual" && affiliationType.isNotEmpty(),
                                    enter = expandVertically(motionScheme.defaultSpatialSpec()) +
                                        fadeIn(motionScheme.fastEffectsSpec()),
                                    exit = shrinkVertically(motionScheme.fastSpatialSpec()) +
                                        fadeOut(motionScheme.fastEffectsSpec())
                                ) {
                                    ExpressiveProfileTextField(
                                        value = affiliationName,
                                        onValueChange = {
                                            affiliationName = it
                                            hasUserEdited = true
                                        },
                                        label = "Institution / Organization Name",
                                        placeholder = "e.g. Leiden Observatory",
                                        leadingIcon = Icons.Outlined.Business,
                                        fieldTestTag = "edit_profile_institution"
                                    )
                                }

                                ExpressivePickerTile(
                                    label = "Country",
                                    value = country,
                                    placeholder = "Select your country",
                                    icon = Icons.Outlined.Public,
                                    onClick = { showCountryPicker = true },
                                    testTag = "edit_profile_country_picker"
                                )

                                ExpressivePickerTile(
                                    label = "Education Level",
                                    value = educationLevel,
                                    placeholder = "Select academic stage",
                                    icon = Icons.Outlined.School,
                                    onClick = { showEducationPicker = true },
                                    testTag = "edit_profile_education_picker"
                                )
                            }

                            // Section 3: Research Credentials
                            ProfileSectionCard(
                                icon = Icons.Outlined.Verified,
                                title = "Research Credentials",
                                subtitle = "Optional researcher identifier"
                            ) {
                                ExpressiveProfileTextField(
                                    value = orcidId,
                                    onValueChange = {
                                        orcidId = it
                                        hasUserEdited = true
                                    },
                                    label = "ORCID iD",
                                    placeholder = "0000-0000-0000-0000",
                                    leadingIcon = Icons.Outlined.Badge,
                                    imeAction = ImeAction.Done,
                                    fieldTestTag = "edit_profile_orcid"
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }

                    if (showCountryPicker) {
                        PickerBottomSheet(
                            title = "Country",
                            options = viewModel.countries,
                            selectedOption = country,
                            showSearch = true,
                            onOptionSelected = {
                                country = it
                                hasUserEdited = true
                            },
                            onDismiss = { showCountryPicker = false }
                        )
                    }

                    if (showEducationPicker) {
                        PickerBottomSheet(
                            title = "Education Level",
                            options = viewModel.educationLevels,
                            selectedOption = educationLevel,
                            showSearch = false,
                            onOptionSelected = {
                                educationLevel = it
                                hasUserEdited = true
                            },
                            onDismiss = { showEducationPicker = false }
                        )
                    }

                    if (showAvatarPicker) {
                        UserpicsPickerSheet(
                            currentAvatarId = userAvatarId,
                            onDismiss = { showAvatarPicker = false },
                            onAvatarSelected = { newAvatarId ->
                                viewModel.updateUserAvatar(newAvatarId)
                                showAvatarPicker = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditProfileTopBar(
    isOnline: Boolean,
    onNavigateBack: () -> Unit
) {
    val motionScheme = MaterialTheme.astroMotion
    val backInteraction = remember { MutableInteractionSource() }
    val backCorner by rememberExpressiveMorphRadius(
        interactionSource = backInteraction,
        restingRadius = 24.dp,
        pressedRadius = 14.dp
    )

    TopAppBar(
        windowInsets = WindowInsets(0.dp),
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
        navigationIcon = {
            Surface(
                onClick = onNavigateBack,
                interactionSource = backInteraction,
                shape = RoundedCornerShape(backCorner),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                modifier = Modifier
                    .padding(start = 12.dp)
                    .size(48.dp)
                    .expressivePressScale(backInteraction, scaleDown = 0.92f)
                    .testTag("edit_profile_back_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        },
        title = {
            Text(
                text = "Edit Profile",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(start = 6.dp)
            )
        },
        actions = {
            AnimatedContent(
                targetState = isOnline,
                transitionSpec = {
                    fadeIn(motionScheme.fastEffectsSpec()) togetherWith
                        fadeOut(motionScheme.fastEffectsSpec())
                },
                label = "sync_status_pill"
            ) { online ->
                Surface(
                    shape = CircleShape,
                    color = if (online) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                    } else {
                        MaterialTheme.colorScheme.tertiaryContainer
                    },
                    modifier = Modifier.padding(end = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (online) Icons.Outlined.CloudDone else Icons.Outlined.CloudOff,
                            contentDescription = null,
                            tint = if (online) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            },
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (online) "Auto-sync" else "Offline",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (online) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            }
                        )
                    }
                }
            }
        }
    )
}

@Composable
private fun ScholarIdentityHeroCard(
    avatarId: String?,
    displayName: String,
    subtitle: String,
    badgeText: String,
    onChangeAvatar: () -> Unit
) {
    val avatarInteraction = remember { MutableInteractionSource() }
    val cardInteraction = remember { MutableInteractionSource() }
    val cardCorner by rememberExpressiveMorphRadius(
        interactionSource = cardInteraction,
        restingRadius = 30.dp,
        pressedRadius = 22.dp
    )

    Surface(
        onClick = onChangeAvatar,
        interactionSource = cardInteraction,
        shape = RoundedCornerShape(cardCorner),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.34f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
        modifier = Modifier
            .fillMaxWidth()
            .expressivePressScale(cardInteraction, scaleDown = 0.985f)
            .testTag("edit_profile_hero_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(86.dp),
                contentAlignment = Alignment.Center
            ) {
                UserpicAvatarImage(
                    avatarId = avatarId,
                    size = 82.dp,
                    borderWidth = 2.5.dp,
                    borderColor = MaterialTheme.colorScheme.primary,
                    onClick = onChangeAvatar
                )
                Surface(
                    modifier = Modifier
                        .size(30.dp)
                        .align(Alignment.BottomEnd),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.surface)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Change avatar",
                            modifier = Modifier.size(15.dp),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (badgeText.isNotBlank()) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                FilledTonalButton(
                    onClick = onChangeAvatar,
                    interactionSource = avatarInteraction,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .expressivePressScale(avatarInteraction, scaleDown = 0.96f)
                        .testTag("edit_profile_avatar_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Change Avatar",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileSectionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            content()
        }
    }
}

@Composable
private fun ExpressiveProfileTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    leadingIcon: ImageVector,
    imeAction: ImeAction = ImeAction.Next,
    fieldTestTag: String? = null
) {
    val motionScheme = MaterialTheme.astroMotion
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val containerColor by animateColorAsState(
        targetValue = if (isFocused) {
            MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        animationSpec = motionScheme.fastEffectsSpec(),
        label = "profile_field_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isFocused) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        },
        animationSpec = motionScheme.fastEffectsSpec(),
        label = "profile_field_border"
    )
    val cornerRadius by animateDpAsState(
        targetValue = if (isFocused) 20.dp else 16.dp,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "profile_field_corner"
    )

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = if (isFocused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Surface(
            shape = RoundedCornerShape(cornerRadius),
            color = containerColor,
            border = BorderStroke(if (isFocused) 1.5.dp else 1.dp, borderColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                interactionSource = interactionSource,
                singleLine = true,
                placeholder = {
                    Text(
                        text = placeholder,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null
                    )
                },
                keyboardOptions = KeyboardOptions(imeAction = imeAction),
                shape = RoundedCornerShape(cornerRadius),
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (fieldTestTag != null) Modifier.testTag(fieldTestTag) else Modifier),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
                    unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
private fun ExpressivePickerTile(
    label: String,
    value: String,
    placeholder: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    val interactionSource = remember { MutableInteractionSource() }
    val cornerRadius by rememberExpressiveMorphRadius(
        interactionSource = interactionSource,
        restingRadius = 18.dp,
        pressedRadius = 13.dp
    )

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Surface(
            onClick = onClick,
            interactionSource = interactionSource,
            shape = RoundedCornerShape(cornerRadius),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .expressivePressScale(interactionSource, scaleDown = 0.98f)
                .testTag(testTag)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = value.ifBlank { placeholder },
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (value.isNotBlank()) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Choose $label",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun EditProfileBottomSaveBar(
    onSave: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val cornerRadius by rememberExpressiveMorphRadius(
        interactionSource = interactionSource,
        restingRadius = 28.dp,
        pressedRadius = 16.dp
    )

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.95f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Button(
                onClick = onSave,
                interactionSource = interactionSource,
                shape = RoundedCornerShape(cornerRadius),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .height(56.dp)
                    .expressivePressScale(interactionSource, scaleDown = 0.97f)
                    .testTag("edit_profile_save_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Save,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Save & Sync Profile",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PickerBottomSheet(
    title: String,
    options: List<String>,
    selectedOption: String,
    showSearch: Boolean = false,
    onOptionSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredOptions = remember(searchQuery, options) {
        if (searchQuery.isBlank()) options
        else options.filter { it.contains(searchQuery, ignoreCase = true) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            if (showSearch) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search $title...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    )
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filteredOptions) { option ->
                    val isSelected = option == selectedOption
                    val itemInteraction = remember { MutableInteractionSource() }
                    val itemShape = rememberExpressiveSelectionShape(
                        selected = isSelected,
                        unselectedRadius = 16.dp,
                        selectedRadius = 22.dp
                    )

                    Surface(
                        onClick = {
                            onOptionSelected(option)
                            onDismiss()
                        },
                        interactionSource = itemInteraction,
                        shape = itemShape,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        border = if (isSelected) {
                            BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                        } else {
                            null
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .expressivePressScale(itemInteraction, scaleDown = 0.98f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                modifier = Modifier.weight(1f)
                            )
                            if (isSelected) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Selected",
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
