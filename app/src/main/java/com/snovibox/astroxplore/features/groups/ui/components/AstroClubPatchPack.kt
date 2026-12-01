package com.snovibox.astroxplore.features.groups.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

data class ClubMissionPatch(
    val id: String,
    val name: String,
    val motto: String,
    val description: String,
    val primaryColor: Color,
    val rimColor: Color,
    val backgroundBrush: Brush,
    val drawType: String
)

object AstroClubPatchPack {
    val patches = listOf(
        ClubMissionPatch(
            id = "jwst_gold_hex",
            name = "JWST Gold Hex",
            motto = "Unfolding the Universe",
            description = "18 gold hexagonal beryllium mirror segments peering into the early cosmic dawn.",
            primaryColor = Color(0xFFFFD54F),
            rimColor = Color(0xFFFFB300),
            backgroundBrush = Brush.radialGradient(listOf(Color(0xFF0F264A), Color(0xFF030D1C))),
            drawType = "jwst_hex"
        ),
        ClubMissionPatch(
            id = "hubble_pillars",
            name = "Hubble Eagle Crest",
            motto = "Windows on Creation",
            description = "Towering stellar nurseries of gas and dust inside the Eagle Nebula.",
            primaryColor = Color(0xFF1D9BF0),
            rimColor = Color(0xFF71C9F8),
            backgroundBrush = Brush.radialGradient(listOf(Color(0xFF0A2E4C), Color(0xFF03101E))),
            drawType = "hubble_pillars"
        ),
        ClubMissionPatch(
            id = "event_horizon",
            name = "Event Horizon Ring",
            motto = "Beyond the Shadow",
            description = "Relativistic Doppler-boosted accretion disk orbiting a supermassive black hole.",
            primaryColor = Color(0xFF00E5FF),
            rimColor = Color(0xFF00ACC1),
            backgroundBrush = Brush.radialGradient(listOf(Color(0xFF07242B), Color(0xFF02090C))),
            drawType = "event_horizon"
        ),
        ClubMissionPatch(
            id = "voyager_disc",
            name = "Voyager Golden Disc",
            motto = "Sounds of Earth",
            description = "Pulsar coordinate timing map and fundamental cosmic frequencies.",
            primaryColor = Color(0xFFFFCA28),
            rimColor = Color(0xFFFFA000),
            backgroundBrush = Brush.radialGradient(listOf(Color(0xFF261C02), Color(0xFF0A0701))),
            drawType = "voyager_disc"
        ),
        ClubMissionPatch(
            id = "pulsar_beacon",
            name = "Pulsar Lighthouse",
            motto = "Cosmic Metronome",
            description = "Twin relativistic magnetic emission jets sweeping across space from a neutron star.",
            primaryColor = Color(0xFF7C4DFF),
            rimColor = Color(0xFFB388FF),
            backgroundBrush = Brush.radialGradient(listOf(Color(0xFF240D4A), Color(0xFF0C031A))),
            drawType = "pulsar_beacon"
        ),
        ClubMissionPatch(
            id = "artemis_gateway",
            name = "Artemis Gateway",
            motto = "Forward to the Moon",
            description = "Trans-lunar orbital trajectory connecting Earth to lunar deep space stations.",
            primaryColor = Color(0xFF40C4FF),
            rimColor = Color(0xFF0091EA),
            backgroundBrush = Brush.radialGradient(listOf(Color(0xFF0A1B36), Color(0xFF030711))),
            drawType = "artemis_gateway"
        ),
        ClubMissionPatch(
            id = "rubin_survey",
            name = "Rubin Sky Survey",
            motto = "Catching Cosmic Fleets",
            description = "Wide-field synoptic observatory surveying millions of transient cosmic events.",
            primaryColor = Color(0xFF26A69A),
            rimColor = Color(0xFF80CBC4),
            backgroundBrush = Brush.radialGradient(listOf(Color(0xFF082622), Color(0xFF020E0C))),
            drawType = "rubin_survey"
        ),
        ClubMissionPatch(
            id = "cosmic_dawn",
            name = "Cosmic Dawn CMB",
            motto = "First Light 380,000y",
            description = "Anisotropic fluctuations of the cosmic microwave background at the dawn of time.",
            primaryColor = Color(0xFFEC407A),
            rimColor = Color(0xFFF48FB1),
            backgroundBrush = Brush.radialGradient(listOf(Color(0xFF330B1C), Color(0xFF12030A))),
            drawType = "cosmic_dawn"
        )
    )

    fun getPatch(patchId: String?): ClubMissionPatch {
        if (patchId.isNullOrBlank()) return patches[0]
        return patches.find { it.id.equals(patchId, ignoreCase = true) } ?: patches[0]
    }

    fun extractPatchId(focusArea: String?): String {
        if (focusArea.isNullOrBlank()) return patches[0].id
        val match = Regex("""\[patch:([\w_]+)\]""").find(focusArea)
        return match?.groupValues?.get(1) ?: patches[0].id
    }

    fun injectPatchId(existingFocusArea: String?, patchId: String): String {
        val base = (existingFocusArea ?: "").replace(Regex("""\[patch:[\w_]+\]"""), "").trim()
        return "$base [patch:$patchId]".trim()
    }
}

@Composable
fun ClubMissionPatchImage(
    patchId: String?,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    onClick: (() -> Unit)? = null
) {
    val patch = AstroClubPatchPack.getPatch(patchId)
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
            .border(1.5.dp, patch.rimColor.copy(alpha = 0.7f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f

            // Background Deep Cosmic Radial
            drawCircle(brush = patch.backgroundBrush, radius = w / 2f, center = Offset(cx, cy))

            // Outer Embroidered Stitch Ring
            drawCircle(
                color = patch.rimColor.copy(alpha = 0.5f),
                radius = (w / 2f) - 2.dp.toPx(),
                center = Offset(cx, cy),
                style = Stroke(width = 1.dp.toPx())
            )

            when (patch.drawType) {
                "jwst_hex" -> {
                    // 7 Hexagonal Primary Mirror Segments
                    val hexRadius = w * 0.09f
                    fun drawHex(center: Offset, color: Color) {
                        val path = Path()
                        for (i in 0 until 6) {
                            val angle = Math.toRadians((60 * i - 30).toDouble())
                            val x = center.x + hexRadius * cos(angle).toFloat()
                            val y = center.y + hexRadius * sin(angle).toFloat()
                            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        path.close()
                        drawPath(path, color)
                        drawPath(path, Color(0xFFB78103), style = Stroke(width = 0.8.dp.toPx()))
                    }

                    // Center Hex
                    drawHex(Offset(cx, cy), Color(0xFFFFD54F))
                    // 6 Surrounding Hexes
                    val spacing = hexRadius * 1.732f
                    for (i in 0 until 6) {
                        val angle = Math.toRadians((60 * i).toDouble())
                        val px = cx + spacing * cos(angle).toFloat()
                        val py = cy + spacing * sin(angle).toFloat()
                        drawHex(Offset(px, py), Color(0xFFFFCA28))
                    }
                    // Star spike diffraction lines
                    drawLine(Color(0xFFFFF9C4), Offset(cx, cy - h * 0.42f), Offset(cx, cy + h * 0.42f), strokeWidth = 0.8.dp.toPx())
                    drawLine(Color(0xFFFFF9C4), Offset(cx - w * 0.42f, cy), Offset(cx + w * 0.42f, cy), strokeWidth = 0.8.dp.toPx())
                }
                "hubble_pillars" -> {
                    // Pillars of Creation Cosmic Silhouette
                    val pillarPath = Path().apply {
                        moveTo(cx - w * 0.28f, cy + h * 0.45f)
                        lineTo(cx - w * 0.22f, cy - h * 0.1f)
                        quadraticTo(cx - w * 0.18f, cy - h * 0.25f, cx - w * 0.12f, cy - h * 0.05f)
                        lineTo(cx - w * 0.06f, cy - h * 0.35f)
                        quadraticTo(cx, cy - h * 0.42f, cx + w * 0.06f, cy - h * 0.2f)
                        lineTo(cx + w * 0.15f, cy - h * 0.05f)
                        quadraticTo(cx + w * 0.22f, cy - h * 0.15f, cx + w * 0.26f, cy + h * 0.45f)
                        close()
                    }
                    drawPath(pillarPath, Color(0xFF0D47A1))
                    drawPath(pillarPath, Color(0xFF1D9BF0), style = Stroke(width = 1.2.dp.toPx()))
                    // Stellar nursery newborn stars
                    drawCircle(Color(0xFFE0F7FA), radius = w * 0.035f, center = Offset(cx, cy - h * 0.35f))
                    drawCircle(Color(0xFFE0F7FA), radius = w * 0.025f, center = Offset(cx - w * 0.15f, cy - h * 0.18f))
                    drawCircle(Color(0xFFE0F7FA), radius = w * 0.02f, center = Offset(cx + w * 0.18f, cy - h * 0.1f))
                }
                "event_horizon" -> {
                    // Supermassive Black Hole & Doppler Boost Accretion Ring
                    // Accretion disk
                    drawOval(
                        brush = Brush.radialGradient(listOf(Color(0xFF00E5FF), Color(0xFF005662))),
                        topLeft = Offset(cx - w * 0.42f, cy - h * 0.2f),
                        size = Size(w * 0.84f, h * 0.4f),
                        style = Stroke(width = 3.dp.toPx())
                    )
                    // Lensing top arc
                    drawArc(
                        color = Color(0xFF80DEEA),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(cx - w * 0.32f, cy - h * 0.32f),
                        size = Size(w * 0.64f, h * 0.45f),
                        style = Stroke(width = 2.dp.toPx())
                    )
                    // Black hole shadow
                    drawCircle(Color(0xFF000000), radius = w * 0.22f, center = Offset(cx, cy))
                    drawCircle(Color(0xFF00E5FF).copy(alpha = 0.6f), radius = w * 0.24f, center = Offset(cx, cy), style = Stroke(width = 1.5.dp.toPx()))
                }
                "voyager_disc" -> {
                    // Pulsar Timing Lines & Binary Cosmic Map
                    drawCircle(Color(0xFFFFB300), radius = w * 0.35f, center = Offset(cx, cy), style = Stroke(width = 1.5.dp.toPx()))
                    drawCircle(Color(0xFFFFD54F), radius = w * 0.08f, center = Offset(cx, cy))
                    // Radiating pulsar coordinate lines
                    for (i in 0 until 12) {
                        val angle = Math.toRadians((30 * i + 15).toDouble())
                        val length = if (i % 2 == 0) w * 0.32f else w * 0.22f
                        val ex = cx + length * cos(angle).toFloat()
                        val ey = cy + length * sin(angle).toFloat()
                        drawLine(Color(0xFFFFE082), Offset(cx, cy), Offset(ex, ey), strokeWidth = 1.dp.toPx())
                    }
                    // Binary tick mark
                    drawCircle(Color(0xFFFFFFFF), radius = w * 0.025f, center = Offset(cx + w * 0.25f, cy))
                }
                "pulsar_beacon" -> {
                    // Central Neutron Star with Relativistic Light Cones
                    val conePath1 = Path().apply {
                        moveTo(cx, cy)
                        lineTo(cx - w * 0.35f, cy - h * 0.4f)
                        lineTo(cx - w * 0.15f, cy - h * 0.42f)
                        close()
                    }
                    val conePath2 = Path().apply {
                        moveTo(cx, cy)
                        lineTo(cx + w * 0.35f, cy + h * 0.4f)
                        lineTo(cx + w * 0.15f, cy + h * 0.42f)
                        close()
                    }
                    drawPath(conePath1, Color(0xFFB388FF).copy(alpha = 0.5f))
                    drawPath(conePath2, Color(0xFFB388FF).copy(alpha = 0.5f))
                    // Orbital rings
                    drawOval(
                        color = Color(0xFF7C4DFF).copy(alpha = 0.7f),
                        topLeft = Offset(cx - w * 0.4f, cy - h * 0.15f),
                        size = Size(w * 0.8f, h * 0.3f),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                    // High-density neutron core
                    drawCircle(Color(0xFFEDE7F6), radius = w * 0.12f, center = Offset(cx, cy))
                    drawCircle(Color(0xFF7C4DFF), radius = w * 0.06f, center = Offset(cx, cy))
                }
                "artemis_gateway" -> {
                    // Trans-Lunar Orbital Swoop around Moon
                    // Moon Crescent
                    drawCircle(Color(0xFF90A4AE), radius = w * 0.22f, center = Offset(cx + w * 0.1f, cy - h * 0.08f))
                    drawCircle(Color(0xFF0A1B36), radius = w * 0.2f, center = Offset(cx + w * 0.18f, cy - h * 0.12f))
                    // Orbital Trajectory Ribbon
                    val trajectory = Path().apply {
                        moveTo(cx - w * 0.4f, cy + h * 0.35f)
                        cubicTo(cx - w * 0.2f, cy + h * 0.1f, cx - w * 0.05f, cy - h * 0.3f, cx + w * 0.12f, cy - h * 0.35f)
                        cubicTo(cx + w * 0.35f, cy - h * 0.38f, cx + w * 0.4f, cy - h * 0.05f, cx + w * 0.28f, cy + h * 0.18f)
                    }
                    drawPath(trajectory, Color(0xFF40C4FF), style = Stroke(width = 2.dp.toPx()))
                    // Artemis Arrowhead
                    drawCircle(Color(0xFFFFFFFF), radius = w * 0.04f, center = Offset(cx + w * 0.28f, cy + h * 0.18f))
                }
                "rubin_survey" -> {
                    // Telescope Dome Silhouette & Synoptic Milky Way Arc
                    // Starry arch
                    drawArc(
                        color = Color(0xFF80CBC4),
                        startAngle = 190f,
                        sweepAngle = 160f,
                        useCenter = false,
                        topLeft = Offset(cx - w * 0.38f, cy - h * 0.32f),
                        size = Size(w * 0.76f, h * 0.5f),
                        style = Stroke(width = 1.8.dp.toPx())
                    )
                    // Dome silhouette
                    drawArc(
                        color = Color(0xFF26A69A),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(cx - w * 0.22f, cy - h * 0.05f),
                        size = Size(w * 0.44f, h * 0.45f)
                    )
                    // Slit
                    drawRect(Color(0xFF020E0C), topLeft = Offset(cx - w * 0.04f, cy - h * 0.04f), size = Size(w * 0.08f, h * 0.25f))
                    // Mountain horizon
                    drawLine(Color(0xFF004D40), Offset(cx - w * 0.4f, cy + h * 0.22f), Offset(cx + w * 0.4f, cy + h * 0.22f), strokeWidth = 2.dp.toPx())
                }
                "cosmic_dawn" -> {
                    // WMAP/Planck Temperature Fluctuation CMB Oval
                    drawOval(
                        brush = Brush.radialGradient(listOf(Color(0xFFEC407A), Color(0xFF880E4F))),
                        topLeft = Offset(cx - w * 0.4f, cy - h * 0.26f),
                        size = Size(w * 0.8f, h * 0.52f)
                    )
                    drawOval(
                        color = Color(0xFFF48FB1),
                        topLeft = Offset(cx - w * 0.4f, cy - h * 0.26f),
                        size = Size(w * 0.8f, h * 0.52f),
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                    // Primordial density ripples
                    drawCircle(Color(0xFFFFEB3B).copy(alpha = 0.7f), radius = w * 0.06f, center = Offset(cx - w * 0.15f, cy))
                    drawCircle(Color(0xFF00E5FF).copy(alpha = 0.7f), radius = w * 0.07f, center = Offset(cx + w * 0.12f, cy - h * 0.05f))
                    drawCircle(Color(0xFFFFFFFF).copy(alpha = 0.8f), radius = w * 0.04f, center = Offset(cx + w * 0.02f, cy + h * 0.08f))
                }
            }
        }
    }
}
