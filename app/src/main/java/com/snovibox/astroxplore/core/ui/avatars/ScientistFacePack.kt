package com.snovibox.astroxplore.core.ui.avatars

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class ScientistAvatar(
    val id: String,
    val name: String,
    val roleTitle: String,
    val specialty: String,
    val primaryColor: Color,
    val containerColor: Color,
    val drawType: String
)

object ScientistFacePack {
    val avatars = listOf(
        ScientistAvatar(
            id = "sagan",
            name = "Dr. Carl",
            roleTitle = "Planetary Cosmos",
            specialty = "Voyager & Exobiology",
            primaryColor = Color(0xFF1D9BF0),
            containerColor = Color(0xFF0D2538),
            drawType = "sagan"
        ),
        ScientistAvatar(
            id = "hypatia",
            name = "Hypatia",
            roleTitle = "Celestial Math",
            specialty = "Ancient Astrolabe",
            primaryColor = Color(0xFF7C4DFF),
            containerColor = Color(0xFF221345),
            drawType = "hypatia"
        ),
        ScientistAvatar(
            id = "rubin",
            name = "Dr. Vera",
            roleTitle = "Dark Matter Pioneer",
            specialty = "Galaxy Rotation",
            primaryColor = Color(0xFF00ACC1),
            containerColor = Color(0xFF07272C),
            drawType = "rubin"
        ),
        ScientistAvatar(
            id = "kepler",
            name = "Kepler 8-Bit",
            roleTitle = "Orbital Pioneer",
            specialty = "Planetary Ellipses",
            primaryColor = Color(0xFF5C6BC0),
            containerColor = Color(0xFF191D3C),
            drawType = "kepler"
        ),
        ScientistAvatar(
            id = "curie",
            name = "Curie Cosmic",
            roleTitle = "Atomic Astrophysics",
            specialty = "Radiation Physics",
            primaryColor = Color(0xFF26A69A),
            containerColor = Color(0xFF072722),
            drawType = "curie"
        ),
        ScientistAvatar(
            id = "galileo",
            name = "Galileo Retro",
            roleTitle = "Starry Messenger",
            specialty = "Observational Optics",
            primaryColor = Color(0xFF388E3C),
            containerColor = Color(0xFF0E270F),
            drawType = "galileo"
        ),
        ScientistAvatar(
            id = "chandra",
            name = "Chandra",
            roleTitle = "Relativistic Star",
            specialty = "White Dwarf Limit",
            primaryColor = Color(0xFFD81B60),
            containerColor = Color(0xFF350717),
            drawType = "chandra"
        ),
        ScientistAvatar(
            id = "burnell",
            name = "Dr. Jocelyn",
            roleTitle = "Pulsar Pioneer",
            specialty = "Radio Astronomy",
            primaryColor = Color(0xFF8E24AA),
            containerColor = Color(0xFF250A2E),
            drawType = "burnell"
        )
    )

    fun getAvatar(id: String?): ScientistAvatar {
        if (id.isNullOrBlank()) return avatars[0]
        return avatars.find { it.id.equals(id, ignoreCase = true) } ?: avatars[0]
    }
}

@Composable
fun ScientistAvatarImage(
    avatarId: String?,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    showBorder: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    val avatar = ScientistFacePack.getAvatar(avatarId)
    val clickableModifier = if (onClick != null) {
        modifier
            .size(size)
            .clip(CircleShape)
            .clickable(onClick = onClick)
    } else {
        modifier
            .size(size)
            .clip(CircleShape)
    }

    Box(
        modifier = clickableModifier
            .background(avatar.containerColor)
            .then(
                if (showBorder) {
                    Modifier.border(1.5.dp, avatar.primaryColor.copy(alpha = 0.6f), CircleShape)
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f

            when (avatar.drawType) {
                "sagan" -> {
                    // Retro Turtleneck & Star Glasses Persona
                    // Skin
                    drawCircle(color = Color(0xFFFFD5B8), radius = w * 0.32f, center = Offset(cx, cy + h * 0.04f))
                    // Brown feathered hair
                    drawArc(
                        color = Color(0xFF4E342E),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(cx - w * 0.34f, cy - h * 0.34f),
                        size = Size(w * 0.68f, h * 0.64f)
                    )
                    // Turtleneck collar
                    drawRoundRect(
                        color = Color(0xFF1D9BF0),
                        topLeft = Offset(cx - w * 0.26f, cy + h * 0.28f),
                        size = Size(w * 0.52f, h * 0.3f),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                    // Retro Wireframe Glasses
                    val glassRadius = w * 0.11f
                    drawCircle(color = Color(0xFF0A1929), radius = glassRadius, center = Offset(cx - w * 0.14f, cy + h * 0.05f))
                    drawCircle(color = Color(0xFF0A1929), radius = glassRadius, center = Offset(cx + w * 0.14f, cy + h * 0.05f))
                    drawCircle(color = Color(0xFFB0E0FF), radius = glassRadius * 0.8f, center = Offset(cx - w * 0.14f, cy + h * 0.05f))
                    drawCircle(color = Color(0xFFB0E0FF), radius = glassRadius * 0.8f, center = Offset(cx + w * 0.14f, cy + h * 0.05f))
                    // Bridge
                    drawLine(color = Color(0xFF0A1929), start = Offset(cx - w * 0.04f, cy + h * 0.05f), end = Offset(cx + w * 0.04f, cy + h * 0.05f), strokeWidth = 2.dp.toPx())
                    // Smile
                    drawArc(
                        color = Color(0xFFD84315),
                        startAngle = 20f,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = Offset(cx - w * 0.08f, cy + h * 0.14f),
                        size = Size(w * 0.16f, h * 0.1f),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }
                "hypatia" -> {
                    // Alexandrian Astrolabe Diadem & Starlight
                    drawCircle(color = Color(0xFFFFE0B2), radius = w * 0.32f, center = Offset(cx, cy + h * 0.05f))
                    // Purple Scholar Robe
                    drawRoundRect(
                        color = Color(0xFF7C4DFF),
                        topLeft = Offset(cx - w * 0.28f, cy + h * 0.3f),
                        size = Size(w * 0.56f, h * 0.3f),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                    // Flowing dark hair
                    drawArc(
                        color = Color(0xFF263238),
                        startAngle = 160f,
                        sweepAngle = 220f,
                        useCenter = true,
                        topLeft = Offset(cx - w * 0.35f, cy - h * 0.36f),
                        size = Size(w * 0.7f, h * 0.7f)
                    )
                    // Gold Astrolabe Circlet
                    drawLine(color = Color(0xFFFFD54F), start = Offset(cx - w * 0.28f, cy - h * 0.1f), end = Offset(cx + w * 0.28f, cy - h * 0.1f), strokeWidth = 2.5.dp.toPx())
                    drawCircle(color = Color(0xFFFFD54F), radius = w * 0.05f, center = Offset(cx, cy - h * 0.1f))
                    // Pixel Eyes
                    drawRect(color = Color(0xFF212121), topLeft = Offset(cx - w * 0.15f, cy + h * 0.05f), size = Size(w * 0.06f, h * 0.06f))
                    drawRect(color = Color(0xFF212121), topLeft = Offset(cx + w * 0.09f, cy + h * 0.05f), size = Size(w * 0.06f, h * 0.06f))
                }
                "rubin" -> {
                    // Galactic Spiral Orbit & Observational Spectacles
                    // Spiral Galaxy Glow Behind
                    drawCircle(color = Color(0xFF00ACC1).copy(alpha = 0.35f), radius = w * 0.42f, center = Offset(cx, cy))
                    drawCircle(color = Color(0xFFFFE082), radius = w * 0.3f, center = Offset(cx, cy + h * 0.04f))
                    // Silver Curly Hair
                    drawCircle(color = Color(0xFF90A4AE), radius = w * 0.15f, center = Offset(cx - w * 0.22f, cy - h * 0.15f))
                    drawCircle(color = Color(0xFF90A4AE), radius = w * 0.16f, center = Offset(cx, cy - h * 0.24f))
                    drawCircle(color = Color(0xFF90A4AE), radius = w * 0.15f, center = Offset(cx + w * 0.22f, cy - h * 0.15f))
                    // Teal Lab Coat
                    drawRoundRect(
                        color = Color(0xFF00838F),
                        topLeft = Offset(cx - w * 0.26f, cy + h * 0.28f),
                        size = Size(w * 0.52f, h * 0.3f),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                    // Cat-eye style spectacles
                    drawRoundRect(
                        color = Color(0xFF00ACC1),
                        topLeft = Offset(cx - w * 0.24f, cy),
                        size = Size(w * 0.2f, h * 0.12f),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                        style = Stroke(width = 1.8.dp.toPx())
                    )
                    drawRoundRect(
                        color = Color(0xFF00ACC1),
                        topLeft = Offset(cx + w * 0.04f, cy),
                        size = Size(w * 0.2f, h * 0.12f),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                        style = Stroke(width = 1.8.dp.toPx())
                    )
                    // Eyes
                    drawCircle(color = Color(0xFF263238), radius = w * 0.03f, center = Offset(cx - w * 0.14f, cy + h * 0.06f))
                    drawCircle(color = Color(0xFF263238), radius = w * 0.03f, center = Offset(cx + w * 0.14f, cy + h * 0.06f))
                }
                "kepler" -> {
                    // 8-bit Pixel Pioneer with Star Map & Ruff Collar
                    drawCircle(color = Color(0xFFFFCCBC), radius = w * 0.3f, center = Offset(cx, cy + h * 0.02f))
                    // Brown pixel cap
                    drawRect(color = Color(0xFF3E2723), topLeft = Offset(cx - w * 0.25f, cy - h * 0.32f), size = Size(w * 0.5f, h * 0.2f))
                    // Renaissance collar
                    drawCircle(color = Color(0xFFFFFFFF), radius = w * 0.22f, center = Offset(cx, cy + h * 0.34f))
                    // Indigo doublet
                    drawRect(color = Color(0xFF3949AB), topLeft = Offset(cx - w * 0.22f, cy + h * 0.32f), size = Size(w * 0.44f, h * 0.2f))
                    // Mustache pixel block
                    drawRect(color = Color(0xFF4E342E), topLeft = Offset(cx - w * 0.12f, cy + h * 0.14f), size = Size(w * 0.24f, h * 0.05f))
                    // Eyes
                    drawRect(color = Color(0xFF212121), topLeft = Offset(cx - w * 0.14f, cy + h * 0.04f), size = Size(w * 0.06f, h * 0.06f))
                    drawRect(color = Color(0xFF212121), topLeft = Offset(cx + w * 0.08f, cy + h * 0.04f), size = Size(w * 0.06f, h * 0.06f))
                }
                "curie" -> {
                    // Atomic Orbit & High-Collar Black Lab Dress
                    drawCircle(color = Color(0xFFFFE0B2), radius = w * 0.3f, center = Offset(cx, cy + h * 0.04f))
                    // Updo hair bun
                    drawCircle(color = Color(0xFF5D4037), radius = w * 0.18f, center = Offset(cx, cy - h * 0.22f))
                    drawArc(
                        color = Color(0xFF5D4037),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(cx - w * 0.32f, cy - h * 0.24f),
                        size = Size(w * 0.64f, h * 0.45f)
                    )
                    // High-collar black lab gown
                    drawRoundRect(
                        color = Color(0xFF1E293B),
                        topLeft = Offset(cx - w * 0.26f, cy + h * 0.28f),
                        size = Size(w * 0.52f, h * 0.3f),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                    // Glowing Atomic Orbit Brooch
                    drawCircle(color = Color(0xFF26A69A), radius = w * 0.05f, center = Offset(cx, cy + h * 0.28f))
                    // Focused eyes
                    drawCircle(color = Color(0xFF212121), radius = w * 0.035f, center = Offset(cx - w * 0.12f, cy + h * 0.06f))
                    drawCircle(color = Color(0xFF212121), radius = w * 0.035f, center = Offset(cx + w * 0.12f, cy + h * 0.06f))
                }
                "galileo" -> {
                    // Vintage Stargazer with Long Silver Beard & Spyglass Glow
                    drawCircle(color = Color(0xFFFFD5B8), radius = w * 0.3f, center = Offset(cx, cy + h * 0.02f))
                    // Silver hair & long full beard
                    drawArc(
                        color = Color(0xFFCFD8DC),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(cx - w * 0.32f, cy - h * 0.28f),
                        size = Size(w * 0.64f, h * 0.5f)
                    )
                    // Beard
                    val beardPath = Path().apply {
                        moveTo(cx - w * 0.24f, cy + h * 0.1f)
                        quadraticTo(cx, cy + h * 0.45f, cx + w * 0.24f, cy + h * 0.1f)
                        close()
                    }
                    drawPath(beardPath, color = Color(0xFFECEFF1))
                    // Green tunic
                    drawRect(color = Color(0xFF2E7D32), topLeft = Offset(cx - w * 0.25f, cy + h * 0.3f), size = Size(w * 0.5f, h * 0.2f))
                    // Kind eyes
                    drawCircle(color = Color(0xFF263238), radius = w * 0.035f, center = Offset(cx - w * 0.12f, cy + h * 0.04f))
                    drawCircle(color = Color(0xFF263238), radius = w * 0.035f, center = Offset(cx + w * 0.12f, cy + h * 0.04f))
                }
                "chandra" -> {
                    // Relativistic Starlight & Sleek Intellectual Glasses
                    drawCircle(color = Color(0xFFD7CCC8), radius = w * 0.3f, center = Offset(cx, cy + h * 0.04f))
                    // Neat dark hair
                    drawArc(
                        color = Color(0xFF212121),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(cx - w * 0.32f, cy - h * 0.3f),
                        size = Size(w * 0.64f, h * 0.55f)
                    )
                    // Crimson blazer
                    drawRoundRect(
                        color = Color(0xFFC2185B),
                        topLeft = Offset(cx - w * 0.26f, cy + h * 0.28f),
                        size = Size(w * 0.52f, h * 0.3f),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                    // Round frames
                    val r = w * 0.09f
                    drawCircle(color = Color(0xFF212121), radius = r, center = Offset(cx - w * 0.13f, cy + h * 0.06f), style = Stroke(width = 1.6.dp.toPx()))
                    drawCircle(color = Color(0xFF212121), radius = r, center = Offset(cx + w * 0.13f, cy + h * 0.06f), style = Stroke(width = 1.6.dp.toPx()))
                    drawLine(color = Color(0xFF212121), start = Offset(cx - w * 0.04f, cy + h * 0.06f), end = Offset(cx + w * 0.04f, cy + h * 0.06f), strokeWidth = 1.5.dp.toPx())
                    // Pupils
                    drawCircle(color = Color(0xFF212121), radius = w * 0.03f, center = Offset(cx - w * 0.13f, cy + h * 0.06f))
                    drawCircle(color = Color(0xFF212121), radius = w * 0.03f, center = Offset(cx + w * 0.13f, cy + h * 0.06f))
                }
                "burnell" -> {
                    // Radio Signal Headphones & Cosmic Waveform Aura
                    drawCircle(color = Color(0xFFFFE0B2), radius = w * 0.3f, center = Offset(cx, cy + h * 0.04f))
                    // Bob haircut
                    drawArc(
                        color = Color(0xFF4E342E),
                        startAngle = 170f,
                        sweepAngle = 200f,
                        useCenter = true,
                        topLeft = Offset(cx - w * 0.34f, cy - h * 0.3f),
                        size = Size(w * 0.68f, h * 0.62f)
                    )
                    // Purple jumper
                    drawRoundRect(
                        color = Color(0xFF7B1FA2),
                        topLeft = Offset(cx - w * 0.26f, cy + h * 0.28f),
                        size = Size(w * 0.52f, h * 0.3f),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                    // Radio headphones
                    drawArc(
                        color = Color(0xFFBA68C8),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(cx - w * 0.36f, cy - h * 0.28f),
                        size = Size(w * 0.72f, h * 0.5f),
                        style = Stroke(width = 2.5.dp.toPx())
                    )
                    drawRoundRect(color = Color(0xFFBA68C8), topLeft = Offset(cx - w * 0.42f, cy - h * 0.04f), size = Size(w * 0.1f, h * 0.2f), cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()))
                    drawRoundRect(color = Color(0xFFBA68C8), topLeft = Offset(cx + w * 0.32f, cy - h * 0.04f), size = Size(w * 0.1f, h * 0.2f), cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()))
                    // Sparkly eyes
                    drawCircle(color = Color(0xFF212121), radius = w * 0.035f, center = Offset(cx - w * 0.13f, cy + h * 0.06f))
                    drawCircle(color = Color(0xFF212121), radius = w * 0.035f, center = Offset(cx + w * 0.13f, cy + h * 0.06f))
                }
            }
        }
    }
}
