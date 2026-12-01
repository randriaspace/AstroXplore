package com.snovibox.astroxplore.features.groups.model

import android.content.Context
import androidx.compose.ui.graphics.Color

/**
 * Represents a Journal Club's visual avatar identity:
 * An astronomy SVG icon filename paired with a cosmic accent background color.
 */
data class AstroClubAvatar(
    val iconFilename: String = "telescope.svg",
    val bgHex: String = "#1D9BF0"
) {
    val assetUrl: String
        get() = "file:///android_asset/astro_icons/$iconFilename"

    val parsedColor: Color
        get() = try {
            Color(android.graphics.Color.parseColor(bgHex))
        } catch (_: Exception) {
            Color(0xFF1D9BF0)
        }

    val displayName: String
        get() = iconFilename
            .removeSuffix(".svg")
            .replace("-", " ")
            .split(" ")
            .joinToString(" ") { word -> word.replaceFirstChar { it.uppercase() } }
}

object AstroClubIconRepository {

    val COSMIC_ACCENT_COLORS = listOf(
        "#1D9BF0" to "Astro Blue",
        "#7C4DFF" to "Royal Violet",
        "#00ACC1" to "Celestial Cyan",
        "#00897B" to "Emerald Teal",
        "#D81B60" to "Cosmic Rose",
        "#FF6D00" to "Solar Flare",
        "#FFB300" to "Supernova Gold",
        "#3F51B5" to "Deep Orbit",
        "#1E2638" to "Cosmic Obsidian"
    )

    private val DEFAULT_ICONS = listOf(
        "telescope.svg",
        "galaxy.svg",
        "galaxy-alt.svg",
        "galaxy-planet.svg",
        "galaxy-star.svg",
        "satellite.svg",
        "rocket-launch.svg",
        "rocket-planet.svg",
        "planet-moon.svg",
        "solar-system.svg",
        "space-station-moon-alt.svg",
        "meteor.svg",
        "constellation.svg",
        "star-shooting.svg",
        "starfighter.svg",
        "ufo-beam.svg",
        "world.svg",
        "model-cube-space.svg"
    )

    /**
     * Dynamically lists all SVG icons located in app/src/main/assets/astro_icons
     */
    fun getAvailableIcons(context: Context): List<String> {
        return try {
            val list = context.assets.list("astro_icons")
                ?.filter { it.endsWith(".svg", ignoreCase = true) }
                ?.sorted()
            if (!list.isNullOrEmpty()) list else DEFAULT_ICONS
        } catch (_: Exception) {
            DEFAULT_ICONS
        }
    }

    fun getColorName(hex: String): String {
        return COSMIC_ACCENT_COLORS.find { it.first.equals(hex, ignoreCase = true) }?.second ?: "Cosmic Tone"
    }

    /**
     * Parses the AstroClubAvatar from a group's focusArea string.
     * Supports formats:
     * - "[astro_icon:galaxy.svg] [astro_bg:#7C4DFF]"
     * - Legacy "[patch:jwst_gold_hex]"
     * - Legacy "[color:#1D9BF0]"
     */
    fun parseClubAvatar(focusArea: String?): AstroClubAvatar {
        if (focusArea.isNullOrBlank()) return AstroClubAvatar()

        val iconMatch = Regex("""\[astro_icon:([^\]]+)\]""").find(focusArea)?.groupValues?.get(1)?.trim()
        val bgMatch = Regex("""\[astro_bg:([^\]]+)\]""").find(focusArea)?.groupValues?.get(1)?.trim()

        val legacyColorMatch = Regex("""\[color:([^\]]+)\]""").find(focusArea)?.groupValues?.get(1)?.trim()

        val iconFilename = if (!iconMatch.isNullOrBlank()) {
            if (iconMatch.endsWith(".svg")) iconMatch else "$iconMatch.svg"
        } else {
            // Check legacy patch mapping
            val legacyPatch = Regex("""\[patch:([^\]]+)\]""").find(focusArea)?.groupValues?.get(1)
            when (legacyPatch) {
                "jwst_gold_hex" -> "galaxy-star.svg"
                "hubble_pillars" -> "telescope.svg"
                "event_horizon" -> "galaxy.svg"
                "exoplanet_transit" -> "planet-moon.svg"
                "pulsar_beam" -> "star-shooting.svg"
                "deep_space_voyager" -> "satellite.svg"
                "cosmic_dawn" -> "constellation.svg"
                "gravitational_wave" -> "solar-system.svg"
                else -> "telescope.svg"
            }
        }

        val bgHex = if (!bgMatch.isNullOrBlank()) {
            bgMatch
        } else if (!legacyColorMatch.isNullOrBlank()) {
            legacyColorMatch
        } else {
            "#1D9BF0"
        }

        return AstroClubAvatar(iconFilename = iconFilename, bgHex = bgHex)
    }

    /**
     * Injects or updates [astro_icon:...] and [astro_bg:...] tags inside focusArea while
     * preserving existing research topic text.
     */
    fun injectClubAvatar(existingFocusArea: String?, avatar: AstroClubAvatar): String {
        val base = (existingFocusArea ?: "")
            .replace(Regex("""\[astro_icon:[^\]]+\]"""), "")
            .replace(Regex("""\[astro_bg:[^\]]+\]"""), "")
            .replace(Regex("""\[patch:[^\]]+\]"""), "")
            .replace(Regex("""\[icon:[^\]]+\]"""), "")
            .replace(Regex("""\[color:[^\]]+\]"""), "")
            .trim()
        val tag = "[astro_icon:${avatar.iconFilename}] [astro_bg:${avatar.bgHex}]"
        return if (base.isBlank()) tag else "$base $tag"
    }

    /**
     * Cleans all metadata tags from focusArea to return only the user's research topic.
     */
    fun cleanFocusArea(raw: String?): String {
        if (raw.isNullOrBlank()) return "Astrophysics"
        val cleaned = raw
            .replace(Regex("""\[astro_icon:[^\]]+\]"""), "")
            .replace(Regex("""\[astro_bg:[^\]]+\]"""), "")
            .replace(Regex("""\[patch:[^\]]+\]"""), "")
            .replace(Regex("""\[theme:[^\]]+\]"""), "")
            .replace(Regex("""\[icon:[^\]]+\]"""), "")
            .replace(Regex("""\[color:[^\]]+\]"""), "")
            .trim()
        return cleaned.ifBlank { "Astrophysics" }
    }
}
