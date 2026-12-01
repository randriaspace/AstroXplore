package com.snovibox.astroxplore.features.auth.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.snovibox.astroxplore.core.ui.animation.astroMotion
import com.snovibox.astroxplore.core.ui.animation.expressivePressScale
import com.snovibox.astroxplore.core.ui.animation.rememberExpressiveSelectionShape
import com.snovibox.astroxplore.core.ui.components.DynamicIslandError
import com.snovibox.astroxplore.ui.theme.ExpressiveLargeIncreasedShape
import kotlinx.coroutines.flow.collectLatest

@Composable
fun SignupScreen(
    onSignupSuccess: () -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SignupViewModel = hiltViewModel()
) {
    val form by viewModel.formState.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showLegalNotice by remember { mutableStateOf(false) }
    val needsEmailConfirmation = (uiState as? SignupUiState.Success)?.needsEmailConfirmation == true
    val showSuccessSheet = uiState is SignupUiState.Success && !needsEmailConfirmation
    val motionScheme = MaterialTheme.astroMotion

    LaunchedEffect(viewModel) {
        viewModel.messages.collectLatest { snackbarHostState.showSnackbar(it) }
    }

    AuthImmersiveBackground(modifier = modifier) {
        Scaffold(
            contentWindowInsets = WindowInsets(0.dp),
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { insets ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(insets),
                contentAlignment = Alignment.TopCenter
            ) {
                if (needsEmailConfirmation) {
                    EmailConfirmationView(
                        email = form.email,
                        onNavigateToLogin = onNavigateToLogin,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 560.dp)
                            .navigationBarsPadding()
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 560.dp)
                            .imePadding()
                            .navigationBarsPadding()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 24.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        AuthHeader(
                            title = "Create your account",
                            subtitle = "Start reading arXiv astrophysics preprints, saving collections, and joining journal clubs.",
                            onBack = onNavigateBack,
                            badgeText = "NEW SCHOLAR"
                        )

                        Spacer(modifier = Modifier.height(24.dp))
                        SocialAuthRow()

                        Spacer(modifier = Modifier.height(16.dp))
                        AuthOrDivider()
                        Spacer(modifier = Modifier.height(18.dp))

                        // Sculpted M3 Expressive Form Container
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = ExpressiveLargeIncreasedShape,
                            color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.88f),
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.42f)
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                AstroAuthTextField(
                                    label = "Full Name",
                                    value = form.fullName,
                                    onValueChange = viewModel::updateFullName,
                                    placeholder = "Dr. Elena Vance",
                                    imeAction = ImeAction.Next,
                                    leadingIcon = {
                                        Icon(Icons.Outlined.Person, contentDescription = null)
                                    },
                                    fieldTestTag = "signup_full_name_input"
                                )

                                AstroAuthTextField(
                                    label = "Email Address",
                                    value = form.email,
                                    onValueChange = viewModel::updateEmail,
                                    placeholder = "name@observatory.edu",
                                    keyboardType = KeyboardType.Email,
                                    imeAction = ImeAction.Next,
                                    leadingIcon = {
                                        Icon(Icons.Outlined.Email, contentDescription = null)
                                    },
                                    fieldTestTag = "signup_email_input"
                                )

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    AstroAuthTextField(
                                        label = "Password",
                                        value = form.password,
                                        onValueChange = viewModel::updatePassword,
                                        placeholder = "At least 8 characters",
                                        keyboardType = KeyboardType.Password,
                                        imeAction = ImeAction.Done,
                                        keyboardActions = KeyboardActions(onDone = { }),
                                        visualTransformation = if (form.passwordVisible) {
                                            VisualTransformation.None
                                        } else {
                                            PasswordVisualTransformation()
                                        },
                                        leadingIcon = {
                                            Icon(Icons.Outlined.Lock, contentDescription = null)
                                        },
                                        trailingIcon = {
                                            IconButton(
                                                onClick = viewModel::togglePasswordVisibility,
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .testTag("signup_password_visibility_toggle")
                                            ) {
                                                Icon(
                                                    imageVector = if (form.passwordVisible) {
                                                        Icons.Default.VisibilityOff
                                                    } else {
                                                        Icons.Default.Visibility
                                                    },
                                                    contentDescription = if (form.passwordVisible) {
                                                        "Hide password"
                                                    } else {
                                                        "Show password"
                                                    }
                                                )
                                            }
                                        },
                                        fieldTestTag = "signup_password_input"
                                    )

                                    AnimatedVisibility(
                                        visible = form.password.isNotEmpty(),
                                        enter = expandVertically(motionScheme.defaultSpatialSpec()) +
                                            fadeIn(motionScheme.fastEffectsSpec()),
                                        exit = shrinkVertically(motionScheme.fastSpatialSpec()) +
                                            fadeOut(motionScheme.fastEffectsSpec())
                                    ) {
                                        PasswordStrengthMeter(password = form.password)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Interactive morphing Terms & Privacy card
                        TermsConsentCard(
                            checked = form.termsAccepted,
                            onToggle = { viewModel.setTermsAccepted(!form.termsAccepted) },
                            onOpenPolicy = { showLegalNotice = true }
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        PrimaryAuthButton(
                            text = "Create Account",
                            onClick = viewModel::signupFromForm,
                            enabled = form.termsAccepted &&
                                form.fullName.isNotBlank() &&
                                form.email.isNotBlank() &&
                                form.password.isNotBlank() &&
                                uiState !is SignupUiState.Loading,
                            loading = uiState is SignupUiState.Loading,
                            showTrailingArrow = true,
                            modifier = Modifier.testTag("signup_submit_button")
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Already have an account?",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextButton(
                                onClick = onNavigateToLogin,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("signup_signin_link")
                            ) {
                                Text(
                                    text = "Sign In",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }

                DynamicIslandError(
                    isVisible = uiState is SignupUiState.Error,
                    message = if (uiState is SignupUiState.Error) {
                        androidx.compose.ui.res.stringResource((uiState as SignupUiState.Error).messageResId)
                    } else {
                        ""
                    }
                )
            }
        }
    }

    if (showLegalNotice) {
        AuthLegalNoticeDialog(onDismiss = { showLegalNotice = false })
    }
    if (showSuccessSheet) {
        AuthSuccessBottomSheet(
            onBrowseHome = {
                viewModel.dismissResult()
                onSignupSuccess()
            },
            onDismiss = {
                viewModel.dismissResult()
                onSignupSuccess()
            }
        )
    }
}

@Composable
private fun PasswordStrengthMeter(
    password: String
) {
    val motionScheme = MaterialTheme.astroMotion
    val score = remember(password) {
        var s = 0
        if (password.length >= 6) s++
        if (password.length >= 8 && password.any { it.isDigit() || !it.isLetterOrDigit() }) s++
        if (password.length >= 10 && password.any { it.isUpperCase() } && password.any { it.isLowerCase() }) s++
        s.coerceIn(1, 3)
    }

    val (label, activeColor) = when (score) {
        1 -> "Weak • Try 8+ characters" to MaterialTheme.colorScheme.error
        2 -> "Good • Add uppercase & symbols" to MaterialTheme.colorScheme.tertiary
        else -> "Strong password" to MaterialTheme.colorScheme.primary
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (segment in 1..3) {
                val isFilled = segment <= score
                val segmentColor by animateColorAsState(
                    targetValue = if (isFilled) activeColor else MaterialTheme.colorScheme.surfaceContainerHighest,
                    animationSpec = motionScheme.defaultEffectsSpec(),
                    label = "pw_strength_seg_$segment"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(segmentColor)
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = activeColor,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun TermsConsentCard(
    checked: Boolean,
    onToggle: () -> Unit,
    onOpenPolicy: () -> Unit
) {
    val motionScheme = MaterialTheme.astroMotion
    val interactionSource = remember { MutableInteractionSource() }
    val shape = rememberExpressiveSelectionShape(
        selected = checked,
        unselectedRadius = 18.dp,
        selectedRadius = 24.dp
    )
    val containerColor by animateColorAsState(
        targetValue = if (checked) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        animationSpec = motionScheme.defaultEffectsSpec(),
        label = "terms_container"
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
        },
        animationSpec = motionScheme.defaultEffectsSpec(),
        label = "terms_border"
    )

    Surface(
        onClick = onToggle,
        interactionSource = interactionSource,
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .expressivePressScale(interactionSource, scaleDown = 0.98f)
            .testTag("signup_terms_checkbox")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (checked) MaterialTheme.colorScheme.primary else Color.Transparent,
                border = BorderStroke(
                    width = 1.8.dp,
                    color = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.size(22.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (checked) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Terms accepted",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "I agree to the Terms & Privacy Policy",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )

            TextButton(
                onClick = onOpenPolicy,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("signup_policy_button")
            ) {
                Text(
                    text = "Read",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun EmailConfirmationView(
    email: String,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(116.dp)
                .background(
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(82.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.MarkEmailRead,
                        contentDescription = "Email verification sent",
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Check your inbox",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "We sent an activation link to verify your scholar account:",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
        ) {
            Text(
                text = email,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        PrimaryAuthButton(
            text = "Back to Sign In",
            onClick = onNavigateToLogin,
            enabled = true,
            showTrailingArrow = true,
            modifier = Modifier.testTag("email_confirmation_login_button")
        )
    }
}
