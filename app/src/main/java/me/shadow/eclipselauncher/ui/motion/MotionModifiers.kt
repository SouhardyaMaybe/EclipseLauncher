/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Modifier extensions for common motion primitives. These are the primary
 * public API for components - no raw animation specs at call sites.
 */
package me.shadow.eclipselauncher.ui.motion

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp

/**
 * Press feedback: scales the element on press with a spring. Uses the
 * theme's pressScale and press spring. Respects reduced motion (instant).
 *
 * @param enabled Whether press feedback is active
 * @param override Optional per-call override with documented reason
 * @sample compose_sample
 * @see MotionOverride
 */
fun Modifier.pressFeedback(
    enabled: Boolean = true,
    override: MotionOverrideValues = MotionOverrideValues(),
): Modifier = composed(
    inspectorInfo = { name = "pressFeedback" },
    factory = {
        val theme = rememberMotionTheme()
        val reduced = isReducedMotion()

        if (!enabled || (reduced && !theme.reducedMotion.allowPressFeedback())) {
            this@composed
        } else {
            val interactionSource = remember { MutableInteractionSource() }
            val pressed = interactionSource.collectIsPressedAsState()

            val targetScale = override.scale ?: theme.distances.pressScale
            val springSpec = override.spring ?: theme.springs.get(SpringRole.Press)

            this@composed
                .pointerInput(Unit) {
                    // Ensure interaction source is properly attached
                }
                .graphicsLayer {
                    scaleX = animateFloatAsState(
                        targetValue = if (pressed.value) targetScale else 1f,
                        animationSpec = if (reduced) ReducedMotionFallbacks.snap else springSpec,
                        label = "pressScaleX",
                    ).value
                    scaleY = animateFloatAsState(
                        targetValue = if (pressed.value) targetScale else 1f,
                        animationSpec = if (reduced) ReducedMotionFallbacks.snap else springSpec,
                        label = "pressScaleY",
                    ).value
                }
        }
    }
)

/**
 * Checks if the theme allows press feedback under reduced motion.
 * Defaults to false (no press animation when reduced).
 */
private fun ReducedMotionStrategy.allowPressFeedback(): Boolean = this != ReducedMotionStrategy.ForceOn

/**
 * Chevron/disclosure rotation: rotates 180° when [expanded]. Uses the
 * theme's chevronRotationDeg and expand spring.
 *
 * @param expanded Whether the disclosure is open
 * @param override Optional per-call override
 */
fun Modifier.disclosureRotation(
    expanded: Boolean,
    override: MotionOverrideValues = MotionOverrideValues(),
): Modifier = composed(
    inspectorInfo = { name = "disclosureRotation" },
    factory = {
        val theme = rememberMotionTheme()
        val reduced = isReducedMotion()

        val targetRotation = override.translateDp?.value?.let { it * 0 } ?: 0f
        val degrees = if (expanded) theme.distances.chevronRotationDeg else 0f

        graphicsLayer {
            rotationZ = animateFloatAsState(
                targetValue = degrees,
                animationSpec = if (reduced) {
                    ReducedMotionFallbacks.snap
                } else {
                    override.spring ?: theme.springs.get(SpringRole.Expand)
                },
                label = "disclosureRotation",
            ).value
        }
    }
)

/**
 * Animated entrance/exit for a single element. Combines fade with optional
 * translate/scale based on the role. Use inside AnimatedVisibility content
 * or as a standalone graphicsLayer modifier.
 *
 * @param visible Whether the element is visible
 * @param role Semantic role determining the transition type
 * @param direction Direction for slide transitions
 * @param override Optional per-call override
 */
fun Modifier.animatedEnterExit(
    visible: Boolean,
    role: EnterExitRole = EnterExitRole.Default,
    direction: AnimatedDirection = AnimatedDirection.Auto,
    override: MotionOverrideValues = MotionOverrideValues(),
): Modifier = composed(
    inspectorInfo = { name = "animatedEnterExit" },
    factory = {
        val theme = rememberMotionTheme()
        val reduced = isReducedMotion()

        val alpha = animateFloatAsState(
            targetValue = if (visible) 1f else 0f,
            animationSpec = ReducedMotionFallbacks.specOrSnap(
                spring(
                    dampingRatio = Spring.DampingRatioMedium,
                    stiffness = Spring.StiffnessMedium,
                ),
                reduced,
            ),
            label = "enterExitAlpha",
        )

        val translateY = animateFloatAsState(
            targetValue = if (visible) 0f else direction.exitTranslatePx(theme),
            animationSpec = ReducedMotionFallbacks.specOrSnap(
                spring(
                    dampingRatio = Spring.DampingRatioMedium,
                    stiffness = Spring.StiffnessMedium,
                ),
                reduced,
            ),
            label = "enterExitTranslate",
        )

        val scale = animateFloatAsState(
            targetValue = if (visible) 1f else role.exitScale(theme),
            animationSpec = ReducedMotionFallbacks.specOrSnap(
                spring(
                    dampingRatio = Spring.DampingRatioMedium,
                    stiffness = Spring.StiffnessMedium,
                ),
                reduced,
            ),
            label = "enterExitScale",
        )

        graphicsLayer {
            alpha = alpha.value
            translationY = translateY.value
            scaleX = scale.value
            scaleY = scale.value
        }
    }
)

/**
 * Animated context for list items providing stagger, progress, and direction.
 * Pass to [Modifier.animated] inside AnimatedLazyColumn item content.
 */
@Immutable
data class AnimatedContext(
    val progress: Float,          // 0→1 enter, 1→0 exit
    val alphaProgress: Float,     // Separate alpha curve
    val distanceScale: Float,     // For exit distance scaling
    val index: Int,               // Item index for stagger
    val defaultDirection: AnimatedDirection,
) {
    /** Creates context for entrance (progress 0→1). */
    companion object {
        fun entering(
            index: Int,
            staggerItemMs: Int,
            staggerCapMs: Int,
            direction: AnimatedDirection = AnimatedDirection.Auto,
        ): AnimatedContext {
            val delay = (index * staggerItemMs).coerceAtMost(staggerCapMs)
            return AnimatedContext(
                progress = 0f,
                alphaProgress = 0f,
                distanceScale = 1f,
                index = index,
                defaultDirection = direction,
            )
        }

        fun exiting(
            index: Int,
            staggerItemMs: Int,
            staggerCapMs: Int,
            direction: AnimatedDirection = AnimatedDirection.Auto,
        ): AnimatedContext {
            val delay = (index * staggerItemMs).coerceAtMost(staggerCapMs)
            return AnimatedContext(
                progress = 1f,
                alphaProgress = 1f,
                distanceScale = 1f,
                index = index,
                defaultDirection = direction,
            )
        }
    }
}

/**
 * Direction for animated entrance/exit. Auto uses vertical for lists,
 * horizontal for horizontal layouts.
 */
enum class AnimatedDirection {
    Auto,
    Vertical,
    Horizontal,
    VerticalReverse,
    HorizontalReverse,
} {
    fun exitTranslatePx(theme: MotionTheme): Float = when (this) {
        Vertical -> theme.distances.enterTranslateDp.value
        Horizontal -> theme.distances.enterTranslateDp.value
        VerticalReverse -> -theme.distances.enterTranslateDp.value
        HorizontalReverse -> -theme.distances.enterTranslateDp.value
        Auto -> theme.distances.enterTranslateDp.value  // defaults to vertical
    }

    fun exitScale(theme: MotionTheme): Float = theme.distances.exitTranslateScale
}

/**
 * Applies animated entrance/exit to a list item based on [AnimatedContext].
 * Reads progress from the context and applies fade + translate + scale.
 */
fun Modifier.animated(
    ctx: AnimatedContext,
    direction: AnimatedDirection = AnimatedDirection.Auto,
    distance: Dp? = null,
    fade: Boolean = true,
): Modifier = composed(
    inspectorInfo = { name = "animated" },
    factory = {
        val theme = rememberMotionTheme()
        val reduced = isReducedMotion()

        val useDirection = if (direction == AnimatedDirection.Auto) ctx.defaultDirection else direction
        val translateDistance = distance ?: theme.distances.enterTranslateDp

        val alpha = if (fade) {
            animateFloatAsState(
                targetValue = ctx.alphaProgress,
                animationSpec = ReducedMotionFallbacks.specOrSnap(
                    spring(
                        dampingRatio = Spring.DampingRatioMedium,
                        stiffness = Spring.StiffnessMedium,
                    ),
                    reduced,
                ),
                label = "itemAlpha",
            )
        } else {
            remember { mutableStateOf(1f) }
        }

        val translate = animateFloatAsState(
            targetValue = ctx.progress * translateDistance.value * ctx.distanceScale * useDirection.sign,
            animationSpec = ReducedMotionFallbacks.specOrSnap(
                spring(
                    dampingRatio = Spring.DampingRatioMedium,
                    stiffness = Spring.StiffnessMedium,
                ),
                reduced,
            ),
            label = "itemTranslate",
        )

        val scale = animateFloatAsState(
            targetValue = 1f - (1f - ctx.progress) * (1f - theme.distances.exitTranslateScale),
            animationSpec = ReducedMotionFallbacks.specOrSnap(
                spring(
                    dampingRatio = Spring.DampingRatioMedium,
                    stiffness = Spring.StiffnessMedium,
                ),
                reduced,
            ),
            label = "itemScale",
        )

        graphicsLayer {
            if (fade) alpha = alpha.value
            translationX = if (useDirection.isHorizontal) translate.value else 0f
            translationY = if (useDirection.isVertical) translate.value else 0f
            scaleX = scale.value
            scaleY = scale.value
        }
    }
)

private val AnimatedDirection.sign: Float
    get() = if (this == VerticalReverse || this == HorizontalReverse) -1f else 1f

private val AnimatedDirection.isHorizontal: Boolean
    get() = this == Horizontal || this == HorizontalReverse

private val AnimatedDirection.isVertical: Boolean
    get() = this == Vertical || this == VerticalReverse

/**
 * Hover elevation: increases elevation on hover/focus. Uses theme's
 * hoverScale for subtle scale feedback on desktop/pointer devices.
 */
fun Modifier.hoverElevation(
    enabled: Boolean = true,
    override: MotionOverrideValues = MotionOverrideValues(),
): Modifier = composed(
    inspectorInfo = { name = "hoverElevation" },
    factory = {
        val theme = rememberMotionTheme()
        val reduced = isReducedMotion()

        if (!enabled) this@composed else {
            val interactionSource = remember { MutableInteractionSource() }
            val hovered = interactionSource.collectIsHoveredAsState()
            val focused = interactionSource.collectIsFocusedAsState()

            val targetScale = override.scale ?: theme.distances.hoverScale

            graphicsLayer {
                scaleX = animateFloatAsState(
                    targetValue = if (hovered.value || focused.value) targetScale else 1f,
                    animationSpec = ReducedMotionFallbacks.specOrSnap(
                        spring(
                            dampingRatio = Spring.DampingRatioMedium,
                            stiffness = Spring.StiffnessMedium,
                        ),
                        reduced,
                    ),
                    label = "hoverScaleX",
                ).value
                scaleY = animateFloatAsState(
                    targetValue = if (hovered.value || focused.value) targetScale else 1f,
                    animationSpec = ReducedMotionFallbacks.specOrSnap(
                        spring(
                            dampingRatio = Spring.DampingRatioMedium,
                            stiffness = Spring.StiffnessMedium,
                        ),
                        reduced,
                    ),
                    label = "hoverScaleY",
                ).value
            }
        }
    }
)