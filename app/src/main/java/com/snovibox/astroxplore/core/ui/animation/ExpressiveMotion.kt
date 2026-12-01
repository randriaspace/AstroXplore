package com.snovibox.astroxplore.core.ui.animation

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Material 3 Expressive MotionScheme for AstroXplore.
 * Configures spatial springs (organic overshoot for movement, bounds, and shape morphing)
 * and effects springs (critically damped, smooth color and opacity transitions).
 * Reference: https://m3.material.io/styles/motion/overview
 */
interface AstroMotionScheme {
    fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T>
    fun <T> fastSpatialSpec(): FiniteAnimationSpec<T>
    fun <T> slowSpatialSpec(): FiniteAnimationSpec<T>
    fun <T> defaultEffectsSpec(): FiniteAnimationSpec<T>
    fun <T> fastEffectsSpec(): FiniteAnimationSpec<T>
    fun <T> slowEffectsSpec(): FiniteAnimationSpec<T>
}

@Immutable
object AstroExpressiveMotionScheme : AstroMotionScheme {
    override fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> = spring(
        dampingRatio = 0.72f,
        stiffness = 380f
    )

    override fun <T> fastSpatialSpec(): FiniteAnimationSpec<T> = spring(
        dampingRatio = 0.62f,
        stiffness = 800f
    )

    override fun <T> slowSpatialSpec(): FiniteAnimationSpec<T> = spring(
        dampingRatio = 0.80f,
        stiffness = 200f
    )

    override fun <T> defaultEffectsSpec(): FiniteAnimationSpec<T> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 1600f
    )

    override fun <T> fastEffectsSpec(): FiniteAnimationSpec<T> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 3800f
    )

    override fun <T> slowEffectsSpec(): FiniteAnimationSpec<T> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 800f
    )
}

val LocalAstroMotionScheme = staticCompositionLocalOf<AstroMotionScheme> {
    AstroExpressiveMotionScheme
}

val MaterialTheme.astroMotion: AstroMotionScheme
    @Composable
    @ReadOnlyComposable
    get() = LocalAstroMotionScheme.current

/**
 * Material 3 Expressive Spring Motion Physics.
 * Provides organic bounce and responsive tactile feedback on interactive elements.
 * Reference: https://m3.material.io/blog/building-with-m3-expressive
 */
object ExpressiveMotion {
    val BouncySpring: AnimationSpec<Float> = spring(
        dampingRatio = 0.62f,
        stiffness = 650f
    )

    val SmoothSpring: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessLow
    )

    val FluidSpring: AnimationSpec<Float> = spring(
        dampingRatio = 0.72f,
        stiffness = 380f
    )
}

/**
 * Animates a card or container's corner radius between resting and pressed states using
 * the active Material 3 Expressive fastSpatialSpec().
 */
@Composable
fun rememberExpressiveMorphRadius(
    interactionSource: MutableInteractionSource,
    restingRadius: Dp = 26.dp,
    pressedRadius: Dp = 18.dp
): State<Dp> {
    val isPressed by interactionSource.collectIsPressedAsState()
    return animateDpAsState(
        targetValue = if (isPressed) pressedRadius else restingRadius,
        animationSpec = MaterialTheme.astroMotion.fastSpatialSpec(),
        label = "expressive_corner_morph"
    )
}

/**
 * Animates a chip/pill corner radius when selected vs unselected using M3 Expressive spatial physics.
 */
@Composable
fun rememberExpressiveSelectionShape(
    selected: Boolean,
    unselectedRadius: Dp = 14.dp,
    selectedRadius: Dp = 24.dp
): RoundedCornerShape {
    val radius by animateDpAsState(
        targetValue = if (selected) selectedRadius else unselectedRadius,
        animationSpec = MaterialTheme.astroMotion.fastSpatialSpec(),
        label = "expressive_selection_shape"
    )
    return RoundedCornerShape(radius)
}

/**
 * Pairs cleanly with Material 3 Card/Surface `interactionSource` without swallowing ripples.
 */
fun Modifier.expressivePressScale(
    interactionSource: MutableInteractionSource,
    scaleDown: Float = 0.97f
): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) scaleDown else 1f,
        animationSpec = MaterialTheme.astroMotion.fastSpatialSpec(),
        label = "expressive_press_scale"
    )
    this.graphicsLayer(
        scaleX = scale,
        scaleY = scale
    )
}

/**
 * Adds an expressive spring-based tactile press feedback to any component.
 * Scales down smoothly on press and springs back organically on release.
 */
fun Modifier.expressiveBounce(
    scaleDown: Float = 0.965f,
    onClick: (() -> Unit)? = null
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) scaleDown else 1f,
        animationSpec = MaterialTheme.astroMotion.fastSpatialSpec(),
        label = "expressive_bounce_scale"
    )

    this
        .graphicsLayer(
            scaleX = scale,
            scaleY = scale
        )
        .then(
            if (onClick != null) {
                Modifier.clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
            } else {
                Modifier
            }
        )
}
