package com.snovibox.astroxplore.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.snovibox.astroxplore.core.database.AccentColorTheme
import com.snovibox.astroxplore.core.ui.animation.AstroExpressiveMotionScheme
import com.snovibox.astroxplore.core.ui.animation.LocalAstroMotionScheme

@Composable
fun AstroXploreTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    accentTheme: AccentColorTheme = AccentColorTheme.ASTRO_BLUE,
    // Kept for backward compatibility in previews / tests
    dynamicColor: Boolean = (accentTheme == AccentColorTheme.SYSTEM_DYNAMIC),
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val resolvedAccent = if (dynamicColor && accentTheme == AccentColorTheme.ASTRO_BLUE) {
        AccentColorTheme.SYSTEM_DYNAMIC
    } else {
        accentTheme
    }

    val targetColorScheme = when {
        resolvedAccent == AccentColorTheme.SYSTEM_DYNAMIC && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> staticColorSchemeFor(resolvedAccent, darkTheme)
    }

    val effectsSpec: FiniteAnimationSpec<Color> = AstroExpressiveMotionScheme.defaultEffectsSpec()
    val animatedColorScheme = animateColorScheme(
        target = targetColorScheme,
        animationSpec = effectsSpec
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity
            if (activity != null) {
                val insetsController = WindowCompat.getInsetsController(activity.window, view)
                insetsController.isAppearanceLightStatusBars = !darkTheme
                insetsController.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalAstroMotionScheme provides AstroExpressiveMotionScheme) {
        MaterialTheme(
            colorScheme = animatedColorScheme,
            typography = Typography,
            shapes = ExpressiveShapes,
            content = content
        )
    }
}

@Composable
private fun animateColorScheme(
    target: ColorScheme,
    animationSpec: FiniteAnimationSpec<Color>
): ColorScheme {
    val primary by animateColorAsState(target.primary, animationSpec, label = "cs_primary")
    val onPrimary by animateColorAsState(target.onPrimary, animationSpec, label = "cs_onPrimary")
    val primaryContainer by animateColorAsState(target.primaryContainer, animationSpec, label = "cs_primaryContainer")
    val onPrimaryContainer by animateColorAsState(target.onPrimaryContainer, animationSpec, label = "cs_onPrimaryContainer")
    val secondary by animateColorAsState(target.secondary, animationSpec, label = "cs_secondary")
    val onSecondary by animateColorAsState(target.onSecondary, animationSpec, label = "cs_onSecondary")
    val secondaryContainer by animateColorAsState(target.secondaryContainer, animationSpec, label = "cs_secondaryContainer")
    val onSecondaryContainer by animateColorAsState(target.onSecondaryContainer, animationSpec, label = "cs_onSecondaryContainer")
    val tertiary by animateColorAsState(target.tertiary, animationSpec, label = "cs_tertiary")
    val onTertiary by animateColorAsState(target.onTertiary, animationSpec, label = "cs_onTertiary")
    val tertiaryContainer by animateColorAsState(target.tertiaryContainer, animationSpec, label = "cs_tertiaryContainer")
    val onTertiaryContainer by animateColorAsState(target.onTertiaryContainer, animationSpec, label = "cs_onTertiaryContainer")
    val background by animateColorAsState(target.background, animationSpec, label = "cs_background")
    val onBackground by animateColorAsState(target.onBackground, animationSpec, label = "cs_onBackground")
    val surface by animateColorAsState(target.surface, animationSpec, label = "cs_surface")
    val onSurface by animateColorAsState(target.onSurface, animationSpec, label = "cs_onSurface")
    val surfaceVariant by animateColorAsState(target.surfaceVariant, animationSpec, label = "cs_surfaceVariant")
    val onSurfaceVariant by animateColorAsState(target.onSurfaceVariant, animationSpec, label = "cs_onSurfaceVariant")
    val surfaceContainerLowest by animateColorAsState(target.surfaceContainerLowest, animationSpec, label = "cs_scLowest")
    val surfaceContainerLow by animateColorAsState(target.surfaceContainerLow, animationSpec, label = "cs_scLow")
    val surfaceContainer by animateColorAsState(target.surfaceContainer, animationSpec, label = "cs_sc")
    val surfaceContainerHigh by animateColorAsState(target.surfaceContainerHigh, animationSpec, label = "cs_scHigh")
    val surfaceContainerHighest by animateColorAsState(target.surfaceContainerHighest, animationSpec, label = "cs_scHighest")
    val outline by animateColorAsState(target.outline, animationSpec, label = "cs_outline")
    val outlineVariant by animateColorAsState(target.outlineVariant, animationSpec, label = "cs_outlineVariant")
    val error by animateColorAsState(target.error, animationSpec, label = "cs_error")
    val onError by animateColorAsState(target.onError, animationSpec, label = "cs_onError")
    val errorContainer by animateColorAsState(target.errorContainer, animationSpec, label = "cs_errorContainer")
    val onErrorContainer by animateColorAsState(target.onErrorContainer, animationSpec, label = "cs_onErrorContainer")

    return target.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        tertiary = tertiary,
        onTertiary = onTertiary,
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onTertiaryContainer,
        background = background,
        onBackground = onBackground,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceVariant,
        surfaceContainerLowest = surfaceContainerLowest,
        surfaceContainerLow = surfaceContainerLow,
        surfaceContainer = surfaceContainer,
        surfaceContainerHigh = surfaceContainerHigh,
        surfaceContainerHighest = surfaceContainerHighest,
        outline = outline,
        outlineVariant = outlineVariant,
        error = error,
        onError = onError,
        errorContainer = errorContainer,
        onErrorContainer = onErrorContainer
    )
}
