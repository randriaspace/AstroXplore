package com.snovibox.astroxplore.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Material 3 Expressive Shapes System.
 * Emphasizes sculpted, organic geometry with 24dp-32dp containers, largeIncreased sheets,
 * and morphable corner radii.
 * Reference: https://m3.material.io/styles/shape/overview
 */
val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

val ExpressivePillShape = CircleShape
val ExpressiveCardShape = RoundedCornerShape(26.dp)
val ExpressiveCardPressedShape = RoundedCornerShape(18.dp)
val ExpressiveLargeIncreasedShape = RoundedCornerShape(28.dp)
val ExpressiveDockShape = RoundedCornerShape(32.dp)
val ExpressiveButtonShape = RoundedCornerShape(18.dp)
val ExpressiveChipShape = RoundedCornerShape(14.dp)
val ExpressiveChipSelectedShape = CircleShape

val ExpressiveCardRestingRadius = 26.dp
val ExpressiveCardPressedRadius = 18.dp
val ExpressiveChipRestingRadius = 14.dp
val ExpressiveChipSelectedRadius = 22.dp
