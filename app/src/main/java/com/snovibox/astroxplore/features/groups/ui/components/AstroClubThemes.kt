package com.snovibox.astroxplore.features.groups.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.snovibox.astroxplore.features.groups.model.GroupModel

data class AstroClubTheme(
    val id: String,
    val name: String,
    val primaryColor: Color,
    val containerColor: Color,
    val onContainerColor: Color,
    val icon: ImageVector,
    val iconName: String,
    val tagLine: String
)

object AstroClubThemes {
    val availableIcons = mapOf(
        "Rocket" to Icons.Default.RocketLaunch,
        "Science" to Icons.Default.Science,
        "Galaxy" to Icons.Default.AutoAwesome,
        "Telescope" to Icons.Default.Explore,
        "Hub" to Icons.Default.Hub,
        "Book" to Icons.AutoMirrored.Filled.MenuBook,
        "Radar" to Icons.Default.Radar,
        "Flare" to Icons.Default.Flare,
        "Satellite" to Icons.Default.Satellite,
        "Atom" to Icons.Default.Psychology,
        "Star" to Icons.Default.Star,
        "Waves" to Icons.Default.Waves
    )

    val availableColors = listOf(
        Triple("Astro Blue", Color(0xFF1D9BF0), Color(0xFF00344F)),
        Triple("Royal Violet", Color(0xFF7C4DFF), Color(0xFF381E72)),
        Triple("Deep Indigo", Color(0xFF3F51B5), Color(0xFF1A237E)),
        Triple("Emerald Teal", Color(0xFF00897B), Color(0xFF004D40)),
        Triple("Celestial Cyan", Color(0xFF00ACC1), Color(0xFF00363A)),
        Triple("Cosmic Rose", Color(0xFFD81B60), Color(0xFF4C0020))
    )

    val options = listOf(
        AstroClubTheme(
            id = "deep_space",
            name = "Astro Blue",
            primaryColor = Color(0xFF1D9BF0),
            containerColor = Color(0xFF1D9BF0).copy(alpha = 0.16f),
            onContainerColor = Color(0xFF1D9BF0),
            icon = Icons.Default.Explore,
            iconName = "Telescope",
            tagLine = "Observational Astrophysics & JWST"
        ),
        AstroClubTheme(
            id = "nebula",
            name = "Royal Violet",
            primaryColor = Color(0xFF7C4DFF),
            containerColor = Color(0xFF7C4DFF).copy(alpha = 0.16f),
            onContainerColor = Color(0xFF9E77FF),
            icon = Icons.Default.AutoAwesome,
            iconName = "Galaxy",
            tagLine = "Galaxies & Interstellar Medium"
        ),
        AstroClubTheme(
            id = "cosmic_indigo",
            name = "Deep Indigo",
            primaryColor = Color(0xFF5C6BC0),
            containerColor = Color(0xFF5C6BC0).copy(alpha = 0.16f),
            onContainerColor = Color(0xFF7986CB),
            icon = Icons.Default.Hub,
            iconName = "Network",
            tagLine = "Theoretical Physics & Simulation"
        ),
        AstroClubTheme(
            id = "aurora",
            name = "Emerald Teal",
            primaryColor = Color(0xFF00897B),
            containerColor = Color(0xFF00897B).copy(alpha = 0.16f),
            onContainerColor = Color(0xFF26A69A),
            icon = Icons.Default.SettingsInputAntenna,
            iconName = "Observatory",
            tagLine = "Radio Astronomy & Observatories"
        ),
        AstroClubTheme(
            id = "pulsar",
            name = "Cosmic Rose",
            primaryColor = Color(0xFFD81B60),
            containerColor = Color(0xFFD81B60).copy(alpha = 0.16f),
            onContainerColor = Color(0xFFF06292),
            icon = Icons.Default.HowToVote,
            iconName = "Consensus",
            tagLine = "Gravitational Waves & Cosmology"
        ),
        AstroClubTheme(
            id = "celestial",
            name = "Celestial Cyan",
            primaryColor = Color(0xFF00ACC1),
            containerColor = Color(0xFF00ACC1).copy(alpha = 0.16f),
            onContainerColor = Color(0xFF26C6DA),
            icon = Icons.Default.Bookmark,
            iconName = "Archive",
            tagLine = "Exoplanetary Atmospheres"
        )
    )

    fun getTheme(themeId: String?): AstroClubTheme {
        return options.find { it.id == themeId } ?: options[0]
    }

    fun getThemeForGroup(group: GroupModel): AstroClubTheme {
        val focus = group.focusArea.orEmpty()
        val themeMatch = Regex("""\[theme:(\w+)\]""").find(focus)
        val iconMatch = Regex("""\[icon:([\w\s]+)\]""").find(focus)
        val colorMatch = Regex("""\[color:([#\w]+)\]""").find(focus)

        val baseTheme = if (themeMatch != null) {
            options.find { it.id == themeMatch.groupValues[1] } ?: options[0]
        } else {
            val seed = if (group.id.isNotBlank()) group.id else group.name
            val index = (seed.hashCode() % options.size + options.size) % options.size
            options[index]
        }

        val customIconName = iconMatch?.groupValues?.get(1)
        val customIcon = customIconName?.let { availableIcons[it] } ?: baseTheme.icon

        val customColorHex = colorMatch?.groupValues?.get(1)
        val customColor = customColorHex?.let { hex ->
            try {
                Color(android.graphics.Color.parseColor(hex))
            } catch (e: Exception) {
                baseTheme.primaryColor
            }
        } ?: baseTheme.primaryColor

        val containerColor = customColor.copy(alpha = 0.14f)
        val onContainerColor = customColor

        return baseTheme.copy(
            primaryColor = customColor,
            containerColor = containerColor,
            onContainerColor = onContainerColor,
            icon = customIcon,
            iconName = customIconName ?: baseTheme.iconName
        )
    }

    fun cleanFocusArea(raw: String?): String {
        return com.snovibox.astroxplore.features.groups.model.AstroClubIconRepository.cleanFocusArea(raw)
    }

    fun formatMeetingBadge(schedule: String): String {
        if (schedule.isBlank()) return "Active Circle"
        return when {
            schedule.contains("Weekly", ignoreCase = true) -> {
                val cleaned = schedule.replace("Weekly on ", "").replace("Weekly ", "")
                "Weekly • $cleaned"
            }
            schedule.contains("Monthly", ignoreCase = true) -> {
                val cleaned = schedule.replace("Monthly on ", "").replace("Monthly ", "")
                "Monthly • $cleaned"
            }
            else -> schedule
        }
    }
}
