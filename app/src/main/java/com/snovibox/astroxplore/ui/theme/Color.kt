package com.snovibox.astroxplore.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.snovibox.astroxplore.core.database.AccentColorTheme

// Modern Twitter / X Blue Theme Palette (#1D9BF0)
val TwitterBlue = Color(0xFF1D9BF0)
val TwitterBlueDark = Color(0xFF1A8CD8)
val TwitterBlueLight = Color(0xFF71C9F8)

val AstroBlue = TwitterBlue
val AstroBlueDark = TwitterBlueDark
val AstroBlueLight = TwitterBlueLight

// Slate Palette Compatibility
val Slate50 = Color(0xFFF8FAFC)
val Slate100 = Color(0xFFF1F5F9)
val Slate200 = Color(0xFFE2E8F0)
val Slate300 = Color(0xFFCBD5E1)
val Slate400 = Color(0xFF94A3B8)
val Slate500 = Color(0xFF64748B)
val Slate600 = Color(0xFF475569)
val Slate800 = Color(0xFF1E293B)
val Slate900 = Color(0xFF0F172A)
val Slate950 = Color(0xFF020617)

// Material 3 Expressive Light Theme Tokens (Default Astro Blue)
val md_theme_light_primary = Color(0xFF1D9BF0)
val md_theme_light_onPrimary = Color(0xFFFFFFFF)
val md_theme_light_primaryContainer = Color(0xFFD6EDFF)
val md_theme_light_onPrimaryContainer = Color(0xFF001E32)
val md_theme_light_secondary = Color(0xFF0084D1)
val md_theme_light_onSecondary = Color(0xFFFFFFFF)
val md_theme_light_secondaryContainer = Color(0xFFE0F2FE)
val md_theme_light_onSecondaryContainer = Color(0xFF002842)
val md_theme_light_tertiary = Color(0xFF0284C7)
val md_theme_light_onTertiary = Color(0xFFFFFFFF)
val md_theme_light_tertiaryContainer = Color(0xFFBAE6FD)
val md_theme_light_onTertiaryContainer = Color(0xFF001F2B)
val md_theme_light_error = Color(0xFFBA1A1A)
val md_theme_light_onError = Color(0xFFFFFFFF)
val md_theme_light_errorContainer = Color(0xFFFFDAD6)
val md_theme_light_onErrorContainer = Color(0xFF410002)
val md_theme_light_background = Color(0xFFF6FAFD)
val md_theme_light_onBackground = Color(0xFF0F172A)
val md_theme_light_surface = Color(0xFFFFFFFF)
val md_theme_light_onSurface = Color(0xFF0F172A)
val md_theme_light_surfaceVariant = Color(0xFFE6EFF7)
val md_theme_light_onSurfaceVariant = Color(0xFF435364)
val md_theme_light_outline = Color(0xFFB8D3EB)
val md_theme_light_outlineVariant = Color(0xFFD3E4F4)
val md_theme_light_surfaceContainerLowest = Color(0xFFFFFFFF)
val md_theme_light_surfaceContainerLow = Color(0xFFF0F7FE)
val md_theme_light_surfaceContainer = Color(0xFFE5F1FC)
val md_theme_light_surfaceContainerHigh = Color(0xFFD8E9F9)
val md_theme_light_surfaceContainerHighest = Color(0xFFCBE0F5)

// Material 3 Expressive Dark Theme Tokens (Default Astro Blue)
val md_theme_dark_primary = Color(0xFF1D9BF0)
val md_theme_dark_onPrimary = Color(0xFF00344F)
val md_theme_dark_primaryContainer = Color(0xFF0A3B5C)
val md_theme_dark_onPrimaryContainer = Color(0xFFCBE6FF)
val md_theme_dark_secondary = Color(0xFF53B5F5)
val md_theme_dark_onSecondary = Color(0xFF00334E)
val md_theme_dark_secondaryContainer = Color(0xFF0F4769)
val md_theme_dark_onSecondaryContainer = Color(0xFFD4ECFC)
val md_theme_dark_tertiary = Color(0xFF38BDF8)
val md_theme_dark_onTertiary = Color(0xFF003549)
val md_theme_dark_tertiaryContainer = Color(0xFF004D68)
val md_theme_dark_onTertiaryContainer = Color(0xFFBAE6FD)
val md_theme_dark_error = Color(0xFFFFB4AB)
val md_theme_dark_onError = Color(0xFF690005)
val md_theme_dark_errorContainer = Color(0xFF93000A)
val md_theme_dark_onErrorContainer = Color(0xFFFFDAD6)
val md_theme_dark_background = Color(0xFF060A0F)
val md_theme_dark_onBackground = Color(0xFFF1F6FB)
val md_theme_dark_surface = Color(0xFF0B1118)
val md_theme_dark_onSurface = Color(0xFFF1F6FB)
val md_theme_dark_surfaceVariant = Color(0xFF152230)
val md_theme_dark_onSurfaceVariant = Color(0xFF8B9FB3)
val md_theme_dark_outline = Color(0xFF283D52)
val md_theme_dark_outlineVariant = Color(0xFF192837)
val md_theme_dark_surfaceContainerLowest = Color(0xFF04070B)
val md_theme_dark_surfaceContainerLow = Color(0xFF0E1620)
val md_theme_dark_surfaceContainer = Color(0xFF131D2A)
val md_theme_dark_surfaceContainerHigh = Color(0xFF1A2737)
val md_theme_dark_surfaceContainerHighest = Color(0xFF223347)

// --- 1. Default Astro Blue Schemes ---
val AstroBlueLightColorScheme = lightColorScheme(
    primary = md_theme_light_primary,
    onPrimary = md_theme_light_onPrimary,
    primaryContainer = md_theme_light_primaryContainer,
    onPrimaryContainer = md_theme_light_onPrimaryContainer,
    secondary = md_theme_light_secondary,
    onSecondary = md_theme_light_onSecondary,
    secondaryContainer = md_theme_light_secondaryContainer,
    onSecondaryContainer = md_theme_light_onSecondaryContainer,
    tertiary = md_theme_light_tertiary,
    onTertiary = md_theme_light_onTertiary,
    tertiaryContainer = md_theme_light_tertiaryContainer,
    onTertiaryContainer = md_theme_light_onTertiaryContainer,
    error = md_theme_light_error,
    onError = md_theme_light_onError,
    errorContainer = md_theme_light_errorContainer,
    onErrorContainer = md_theme_light_onErrorContainer,
    background = md_theme_light_background,
    onBackground = md_theme_light_onBackground,
    surface = md_theme_light_surface,
    onSurface = md_theme_light_onSurface,
    surfaceVariant = md_theme_light_surfaceVariant,
    onSurfaceVariant = md_theme_light_onSurfaceVariant,
    surfaceContainerLowest = md_theme_light_surfaceContainerLowest,
    surfaceContainerLow = md_theme_light_surfaceContainerLow,
    surfaceContainer = md_theme_light_surfaceContainer,
    surfaceContainerHigh = md_theme_light_surfaceContainerHigh,
    surfaceContainerHighest = md_theme_light_surfaceContainerHighest,
    outline = md_theme_light_outline,
    outlineVariant = md_theme_light_outlineVariant
)

val AstroBlueDarkColorScheme = darkColorScheme(
    primary = md_theme_dark_primary,
    onPrimary = md_theme_dark_onPrimary,
    primaryContainer = md_theme_dark_primaryContainer,
    onPrimaryContainer = md_theme_dark_onPrimaryContainer,
    secondary = md_theme_dark_secondary,
    onSecondary = md_theme_dark_onSecondary,
    secondaryContainer = md_theme_dark_secondaryContainer,
    onSecondaryContainer = md_theme_dark_onSecondaryContainer,
    tertiary = md_theme_dark_tertiary,
    onTertiary = md_theme_dark_onTertiary,
    tertiaryContainer = md_theme_dark_tertiaryContainer,
    onTertiaryContainer = md_theme_dark_onTertiaryContainer,
    error = md_theme_dark_error,
    onError = md_theme_dark_onError,
    errorContainer = md_theme_dark_errorContainer,
    onErrorContainer = md_theme_dark_onErrorContainer,
    background = md_theme_dark_background,
    onBackground = md_theme_dark_onBackground,
    surface = md_theme_dark_surface,
    onSurface = md_theme_dark_onSurface,
    surfaceVariant = md_theme_dark_surfaceVariant,
    onSurfaceVariant = md_theme_dark_onSurfaceVariant,
    surfaceContainerLowest = md_theme_dark_surfaceContainerLowest,
    surfaceContainerLow = md_theme_dark_surfaceContainerLow,
    surfaceContainer = md_theme_dark_surfaceContainer,
    surfaceContainerHigh = md_theme_dark_surfaceContainerHigh,
    surfaceContainerHighest = md_theme_dark_surfaceContainerHighest,
    outline = md_theme_dark_outline,
    outlineVariant = md_theme_dark_outlineVariant
)

// --- 2. Nebula Violet Schemes (#7C4DFF) ---
val VioletLightColorScheme = lightColorScheme(
    primary = Color(0xFF6B3DF5),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE9DDFF),
    onPrimaryContainer = Color(0xFF22005D),
    secondary = Color(0xFF625B71),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEAE2F8),
    onSecondaryContainer = Color(0xFF1E192B),
    tertiary = Color(0xFF9C4170),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFD9E7),
    onTertiaryContainer = Color(0xFF3D0024),
    error = md_theme_light_error,
    onError = md_theme_light_onError,
    errorContainer = md_theme_light_errorContainer,
    onErrorContainer = md_theme_light_onErrorContainer,
    background = Color(0xFFFAF8FF),
    onBackground = Color(0xFF171422),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF171422),
    surfaceVariant = Color(0xFFE8E2F4),
    onSurfaceVariant = Color(0xFF494458),
    outline = Color(0xFFBFB6D6),
    outlineVariant = Color(0xFFD6CEE9),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF5F2FF),
    surfaceContainer = Color(0xFFEFEAFF),
    surfaceContainerHigh = Color(0xFFE6DFF9),
    surfaceContainerHighest = Color(0xFFDCD4F3)
)

val VioletDarkColorScheme = darkColorScheme(
    primary = Color(0xFFCBB6FF),
    onPrimary = Color(0xFF36128B),
    primaryContainer = Color(0xFF4D2EA8),
    onPrimaryContainer = Color(0xFFE9DDFF),
    secondary = Color(0xFFCBC2DB),
    onSecondary = Color(0xFF332D41),
    secondaryContainer = Color(0xFF4A4458),
    onSecondaryContainer = Color(0xFFE8DEF8),
    tertiary = Color(0xFFF4B6D0),
    onTertiary = Color(0xFF531D38),
    tertiaryContainer = Color(0xFF6F334E),
    onTertiaryContainer = Color(0xFFFFD8E4),
    error = md_theme_dark_error,
    onError = md_theme_dark_onError,
    errorContainer = md_theme_dark_errorContainer,
    onErrorContainer = md_theme_dark_onErrorContainer,
    background = Color(0xFF0A0812),
    onBackground = Color(0xFFF3EEFF),
    surface = Color(0xFF110D1C),
    onSurface = Color(0xFFF3EEFF),
    surfaceVariant = Color(0xFF211B33),
    onSurfaceVariant = Color(0xFFA79DC2),
    outline = Color(0xFF4B4068),
    outlineVariant = Color(0xFF2B2340),
    surfaceContainerLowest = Color(0xFF07050C),
    surfaceContainerLow = Color(0xFF171225),
    surfaceContainer = Color(0xFF1E182F),
    surfaceContainerHigh = Color(0xFF28203D),
    surfaceContainerHighest = Color(0xFF32294B)
)

// --- 3. Jade Emerald Schemes (#0D9488) ---
val EmeraldLightColorScheme = lightColorScheme(
    primary = Color(0xFF0D9488),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCCFBF1),
    onPrimaryContainer = Color(0xFF042F2E),
    secondary = Color(0xFF2E6A63),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD3EFEA),
    onSecondaryContainer = Color(0xFF0A2E2A),
    tertiary = Color(0xFF2563EB),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFDBEAFE),
    onTertiaryContainer = Color(0xFF172554),
    error = md_theme_light_error,
    onError = md_theme_light_onError,
    errorContainer = md_theme_light_errorContainer,
    onErrorContainer = md_theme_light_onErrorContainer,
    background = Color(0xFFF4FBF9),
    onBackground = Color(0xFF0C1A18),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0C1A18),
    surfaceVariant = Color(0xFFDCF0EC),
    onSurfaceVariant = Color(0xFF3B524E),
    outline = Color(0xFF9EC7C0),
    outlineVariant = Color(0xFFC3E0DA),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFECF8F5),
    surfaceContainer = Color(0xFFE1F3EF),
    surfaceContainerHigh = Color(0xFFD4ECE7),
    surfaceContainerHighest = Color(0xFFC7E4DE)
)

val EmeraldDarkColorScheme = darkColorScheme(
    primary = Color(0xFF2DD4BF),
    onPrimary = Color(0xFF003732),
    primaryContainer = Color(0xFF0F524C),
    onPrimaryContainer = Color(0xFF99F6E4),
    secondary = Color(0xFF80CBC4),
    onSecondary = Color(0xFF0B3530),
    secondaryContainer = Color(0xFF1C433E),
    onSecondaryContainer = Color(0xFFC2EFE9),
    tertiary = Color(0xFF93C5FD),
    onTertiary = Color(0xFF0D2859),
    tertiaryContainer = Color(0xFF1E3A8A),
    onTertiaryContainer = Color(0xFFDBEAFE),
    error = md_theme_dark_error,
    onError = md_theme_dark_onError,
    errorContainer = md_theme_dark_errorContainer,
    onErrorContainer = md_theme_dark_onErrorContainer,
    background = Color(0xFF050C0B),
    onBackground = Color(0xFFE9F7F5),
    surface = Color(0xFF0A1413),
    onSurface = Color(0xFFE9F7F5),
    surfaceVariant = Color(0xFF162826),
    onSurfaceVariant = Color(0xFF8DB3AD),
    outline = Color(0xFF365550),
    outlineVariant = Color(0xFF1E3330),
    surfaceContainerLowest = Color(0xFF030807),
    surfaceContainerLow = Color(0xFF0F1D1B),
    surfaceContainer = Color(0xFF142422),
    surfaceContainerHigh = Color(0xFF1B2E2C),
    surfaceContainerHighest = Color(0xFF233A37)
)

// --- 4. Solar Amber Gold Schemes (#D97706) ---
val AmberGoldLightColorScheme = lightColorScheme(
    primary = Color(0xFFC26500),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFEDD5),
    onPrimaryContainer = Color(0xFF331800),
    secondary = Color(0xFF7A5934),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFDE8CF),
    onSecondaryContainer = Color(0xFF2B1B07),
    tertiary = Color(0xFF2A6B54),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD1FAE5),
    onTertiaryContainer = Color(0xFF063022),
    error = md_theme_light_error,
    onError = md_theme_light_onError,
    errorContainer = md_theme_light_errorContainer,
    onErrorContainer = md_theme_light_onErrorContainer,
    background = Color(0xFFFFFBF6),
    onBackground = Color(0xFF1E150B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1E150B),
    surfaceVariant = Color(0xFFF4E6D4),
    onSurfaceVariant = Color(0xFF564635),
    outline = Color(0xFFD4BFA2),
    outlineVariant = Color(0xFFE7D8C3),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFDF5EB),
    surfaceContainer = Color(0xFFF8ECD9),
    surfaceContainerHigh = Color(0xFFF2E2CA),
    surfaceContainerHighest = Color(0xFFEAD6BA)
)

val AmberGoldDarkColorScheme = darkColorScheme(
    primary = Color(0xFFFFB866),
    onPrimary = Color(0xFF482400),
    primaryContainer = Color(0xFF6A3900),
    onPrimaryContainer = Color(0xFFFFDDB7),
    secondary = Color(0xFFE6C29B),
    onSecondary = Color(0xFF3E2911),
    secondaryContainer = Color(0xFF543F24),
    onSecondaryContainer = Color(0xFFFFE3C3),
    tertiary = Color(0xFF6EE7B7),
    onTertiary = Color(0xFF033827),
    tertiaryContainer = Color(0xFF064E3B),
    onTertiaryContainer = Color(0xFFD1FAE5),
    error = md_theme_dark_error,
    onError = md_theme_dark_onError,
    errorContainer = md_theme_dark_errorContainer,
    onErrorContainer = md_theme_dark_onErrorContainer,
    background = Color(0xFF0E0905),
    onBackground = Color(0xFFFAF1E7),
    surface = Color(0xFF150F09),
    onSurface = Color(0xFFFAF1E7),
    surfaceVariant = Color(0xFF281E13),
    onSurfaceVariant = Color(0xFFBFA98E),
    outline = Color(0xFF5B4732),
    outlineVariant = Color(0xFF382B1E),
    surfaceContainerLowest = Color(0xFF090603),
    surfaceContainerLow = Color(0xFF1D150D),
    surfaceContainer = Color(0xFF241A10),
    surfaceContainerHigh = Color(0xFF2F2316),
    surfaceContainerHighest = Color(0xFF3B2D1E)
)

// --- 5. Supernova Coral Rose Schemes (#E11D48) ---
val CoralRoseLightColorScheme = lightColorScheme(
    primary = Color(0xFFD81B4B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFE0E6),
    onPrimaryContainer = Color(0xFF3F0012),
    secondary = Color(0xFF7D515A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFCE3E8),
    onSecondaryContainer = Color(0xFF301319),
    tertiary = Color(0xFF7C3AED),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFEDE9FE),
    onTertiaryContainer = Color(0xFF2E1065),
    error = Color(0xFFB91C1C),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF450A0A),
    background = Color(0xFFFFF8F9),
    onBackground = Color(0xFF211116),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF211116),
    surfaceVariant = Color(0xFFF6DFE4),
    onSurfaceVariant = Color(0xFF594146),
    outline = Color(0xFFD8B2BA),
    outlineVariant = Color(0xFFE9CFD4),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFF0F2),
    surfaceContainer = Color(0xFFFCE5E9),
    surfaceContainerHigh = Color(0xFFF7D7DE),
    surfaceContainerHighest = Color(0xFFF0C9D1)
)

val CoralRoseDarkColorScheme = darkColorScheme(
    primary = Color(0xFFFF859D),
    onPrimary = Color(0xFF5E001C),
    primaryContainer = Color(0xFF870D30),
    onPrimaryContainer = Color(0xFFFFD9DF),
    secondary = Color(0xFFE5B7C0),
    onSecondary = Color(0xFF422129),
    secondaryContainer = Color(0xFF58363E),
    onSecondaryContainer = Color(0xFFFFD9E1),
    tertiary = Color(0xFFC4B5FD),
    onTertiary = Color(0xFF33116B),
    tertiaryContainer = Color(0xFF4C1D95),
    onTertiaryContainer = Color(0xFFEDE9FE),
    error = md_theme_dark_error,
    onError = md_theme_dark_onError,
    errorContainer = md_theme_dark_errorContainer,
    onErrorContainer = md_theme_dark_onErrorContainer,
    background = Color(0xFF10070A),
    onBackground = Color(0xFFFBEEF1),
    surface = Color(0xFF180B0F),
    onSurface = Color(0xFFFBEEF1),
    surfaceVariant = Color(0xFF2D1920),
    onSurfaceVariant = Color(0xFFC4A1AA),
    outline = Color(0xFF613D47),
    outlineVariant = Color(0xFF3A2229),
    surfaceContainerLowest = Color(0xFF0A0406),
    surfaceContainerLow = Color(0xFF201015),
    surfaceContainer = Color(0xFF28151B),
    surfaceContainerHigh = Color(0xFF331C23),
    surfaceContainerHighest = Color(0xFF3F242C)
)

// --- 6. Deep Cosmic Indigo Schemes (#4F46E5) ---
val IndigoLightColorScheme = lightColorScheme(
    primary = Color(0xFF463EE0),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE0E2FF),
    onPrimaryContainer = Color(0xFF110D59),
    secondary = Color(0xFF595D7E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE3E6F8),
    onSecondaryContainer = Color(0xFF171B37),
    tertiary = Color(0xFF0EA5E9),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE0F2FE),
    onTertiaryContainer = Color(0xFF002840),
    error = md_theme_light_error,
    onError = md_theme_light_onError,
    errorContainer = md_theme_light_errorContainer,
    onErrorContainer = md_theme_light_onErrorContainer,
    background = Color(0xFFF7F8FF),
    onBackground = Color(0xFF111324),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF111324),
    surfaceVariant = Color(0xFFE4E7F8),
    onSurfaceVariant = Color(0xFF444863),
    outline = Color(0xFFB8BEDE),
    outlineVariant = Color(0xFFD3D7EC),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF0F2FE),
    surfaceContainer = Color(0xFFE6E9FC),
    surfaceContainerHigh = Color(0xFFDCE0F8),
    surfaceContainerHighest = Color(0xFFD0D5F3)
)

val IndigoDarkColorScheme = darkColorScheme(
    primary = Color(0xFFBCC2FF),
    onPrimary = Color(0xFF1C1778),
    primaryContainer = Color(0xFF322CA8),
    onPrimaryContainer = Color(0xFFE0E2FF),
    secondary = Color(0xFFC2C6E8),
    onSecondary = Color(0xFF292E4A),
    secondaryContainer = Color(0xFF3D4262),
    onSecondaryContainer = Color(0xFFE1E4FA),
    tertiary = Color(0xFF7DD3FC),
    onTertiary = Color(0xFF00344F),
    tertiaryContainer = Color(0xFF0C4A6E),
    onTertiaryContainer = Color(0xFFE0F2FE),
    error = md_theme_dark_error,
    onError = md_theme_dark_onError,
    errorContainer = md_theme_dark_errorContainer,
    onErrorContainer = md_theme_dark_onErrorContainer,
    background = Color(0xFF060711),
    onBackground = Color(0xFFEEF0FF),
    surface = Color(0xFF0D0F1B),
    onSurface = Color(0xFFEEF0FF),
    surfaceVariant = Color(0xFF1B1F35),
    onSurfaceVariant = Color(0xFF9EA4C7),
    outline = Color(0xFF444B73),
    outlineVariant = Color(0xFF282D49),
    surfaceContainerLowest = Color(0xFF04050A),
    surfaceContainerLow = Color(0xFF131628),
    surfaceContainer = Color(0xFF191D32),
    surfaceContainerHigh = Color(0xFF21263F),
    surfaceContainerHighest = Color(0xFF2A304E)
)

/**
 * Helper to retrieve the static Light or Dark ColorScheme for any [AccentColorTheme].
 * Note: [AccentColorTheme.SYSTEM_DYNAMIC] resolves dynamic wallpaper colors in [AstroXploreTheme]
 * on Android 12+, and falls back to [AstroBlueLightColorScheme]/[AstroBlueDarkColorScheme] here.
 */
fun staticColorSchemeFor(accentTheme: AccentColorTheme, darkTheme: Boolean): ColorScheme {
    return when (accentTheme) {
        AccentColorTheme.ASTRO_BLUE, AccentColorTheme.SYSTEM_DYNAMIC ->
            if (darkTheme) AstroBlueDarkColorScheme else AstroBlueLightColorScheme
        AccentColorTheme.VIOLET ->
            if (darkTheme) VioletDarkColorScheme else VioletLightColorScheme
        AccentColorTheme.EMERALD ->
            if (darkTheme) EmeraldDarkColorScheme else EmeraldLightColorScheme
        AccentColorTheme.AMBER_GOLD ->
            if (darkTheme) AmberGoldDarkColorScheme else AmberGoldLightColorScheme
        AccentColorTheme.CORAL_ROSE ->
            if (darkTheme) CoralRoseDarkColorScheme else CoralRoseLightColorScheme
        AccentColorTheme.INDIGO ->
            if (darkTheme) IndigoDarkColorScheme else IndigoLightColorScheme
    }
}
