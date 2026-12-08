/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * High-level motion primitives built on the token system. Components use
 * these instead of raw AnimatedVisibility, Crossfade, etc.
 */
package me.shadow.eclipselauncher.ui.motion

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.AnimatedItemPlacement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyColumnScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.ContentColor
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.shadow.eclipselauncher.ui.motion.AnimatedContext.entering
import me.shadow.eclipselauncher.ui.motion.AnimatedContext.exiting
import me.shadow.eclipselauncher.ui.motion.isReducedMotion
import me.shadow.eclipselauncher.ui.motion.rememberMotionTheme
import me.shadow.eclipselauncher.ui.motion.DurationRole
import me.shadow.eclipselauncher.ui.motion.ReducedMotionFallbacks

/**
 * AnimatedVisibility with semantic role-based transitions.
 */
@OptIn(ExperimentalAnimationApi::class)
@Composable
fun MotionAnimatedVisibility(
    visible: Boolean,
    role: EnterExitRole = EnterExitRole.Default,
    modifier: Modifier = Modifier,
    enter: EnterTransition = enterTransition(role),
    exit: ExitTransition = exitTransition(role),
    label: String = "",
    content: @Composable () -> Unit,
) {
    val theme = rememberMotionTheme()
    val reduced = isReducedMotion()

    val actualEnter = if (reduced) EnterTransition.None else enter
    val actualExit = if (reduced) ExitTransition.None else exit

    AnimatedVisibility(
        visible = visible,
        enter = actualEnter,
        exit = actualExit,
        modifier = modifier,
        label = label,
        content = content,
    )
}

/** Enter transition for the given role. */
@OptIn(ExperimentalAnimationApi::class)
private fun enterTransition(role: EnterExitRole): EnterTransition = when (role) {
    EnterExitRole.Default ->
        androidx.compose.animation.fadeIn(
            animationSpec = spring(dampingRatio = Spring.DampingRatioMedium, stiffness = Spring.StiffnessMedium)
        ) +
        androidx.compose.animation.slideInVertically(
            initialOffsetY = { 20.dp },
            animationSpec = spring(dampingRatio = Spring.DampingRatioMedium, stiffness = Spring.StiffnessMedium),
        )
    EnterExitRole.Dropdown ->
        androidx.compose.animation.fadeIn(
            animationSpec = tween(MotionDuration.DROPDOWN, easing = androidx.compose.animation.core.FastOutSlowInEasing)
        ) +
        androidx.compose.animation.slideInVertically(
            initialOffsetY = { -20.dp },
            animationSpec = tween(MotionDuration.DROPDOWN, easing = androidx.compose.animation.core.FastOutSlowInEasing),
        )
    EnterExitRole.Dialog ->
        androidx.compose.animation.fadeIn(
            animationSpec = spring(dampingRatio = Spring.DampingRatioMedium, stiffness = Spring.StiffnessMedium)
        ) +
        androidx.compose.animation.expandIn(
            animationSpec = spring(dampingRatio = Spring.DampingRatioMedium, stiffness = Spring.StiffnessMedium),
        )
    EnterExitRole.BottomSheet ->
        androidx.compose.animation.slideInVertically(
            initialOffsetY = { it.height },
            animationSpec = spring(dampingRatio = Spring.DampingRatioHighMedium, stiffness = Spring.StiffnessMedium),
        ) +
        androidx.compose.animation.fadeIn(
            animationSpec = spring(dampingRatio = Spring.DampingRatioMedium, stiffness = Spring.StiffnessMedium)
        )
    EnterExitRole.Tooltip ->
        androidx.compose.animation.fadeIn(
            animationSpec = tween(MotionDuration.TOOLTIP, easing = androidx.compose.animation.core.FastOutSlowInEasing)
        ) +
        androidx.compose.animation.slideInVertically(
            initialOffsetY = { -8.dp },
            animationSpec = tween(MotionDuration.TOOLTIP, easing = androidx.compose.animation.core.FastOutSlowInEasing),
        )
    EnterExitRole.Page ->
        androidx.compose.animation.fadeIn(
            animationSpec = tween(MotionDuration.PAGE_TRANSITION, easing = androidx.compose.animation.core.FastOutSlowInEasing)
        ) +
        androidx.compose.animation.slideInHorizontally(
            initialOffsetX = { it.width },
            animationSpec = tween(MotionDuration.PAGE_TRANSITION, easing = androidx.compose.animation.core.FastOutSlowInEasing),
        )
}

/** Exit transition for the given role. */
@OptIn(ExperimentalAnimationApi::class)
private fun exitTransition(role: EnterExitRole): ExitTransition = when (role) {
    EnterExitRole.Default ->
        androidx.compose.animation.fadeOut(
            animationSpec = spring(dampingRatio = Spring.DampingRatioMedium, stiffness = Spring.StiffnessMedium)
        ) +
        androidx.compose.animation.slideOutVertically(
            targetOffsetY = { 20.dp },
            animationSpec = spring(dampingRatio = Spring.DampingRatioMedium, stiffness = Spring.StiffnessMedium),
        )
    EnterExitRole.Dropdown ->
        androidx.compose.animation.fadeOut(
            animationSpec = tween(MotionDuration.DROPDOWN, easing = androidx.compose.animation.core.FastOutSlowInEasing)
        ) +
        androidx.compose.animation.slideOutVertically(
            targetOffsetY = { -20.dp },
            animationSpec = tween(MotionDuration.DROPDOWN, easing = androidx.compose.animation.core.FastOutSlowInEasing),
        )
    EnterExitRole.Dialog ->
        androidx.compose.animation.fadeOut(
            animationSpec = spring(dampingRatio = Spring.DampingRatioMedium, stiffness = Spring.StiffnessMedium)
        ) +
        androidx.compose.animation.shrinkOut(
            animationSpec = spring(dampingRatio = Spring.DampingRatioMedium, stiffness = Spring.StiffnessMedium),
        )
    EnterExitRole.BottomSheet ->
        androidx.compose.animation.slideOutVertically(
            targetOffsetY = { it.height },
            animationSpec = spring(dampingRatio = Spring.DampingRatioHighMedium, stiffness = Spring.StiffnessMedium),
        ) +
        androidx.compose.animation.fadeOut(
            animationSpec = spring(dampingRatio = Spring.DampingRatioMedium, stiffness = Spring.StiffnessMedium)
        )
    EnterExitRole.Tooltip ->
        androidx.compose.animation.fadeOut(
            animationSpec = tween(MotionDuration.TOOLTIP, easing = androidx.compose.animation.core.FastOutSlowInEasing)
        ) +
        androidx.compose.animation.slideOutVertically(
            targetOffsetY = { -8.dp },
            animationSpec = tween(MotionDuration.TOOLTIP, easing = androidx.compose.animation.core.FastOutSlowInEasing),
        )
    EnterExitRole.Page ->
        androidx.compose.animation.fadeOut(
            animationSpec = tween(MotionDuration.PAGE_TRANSITION, easing = androidx.compose.animation.core.FastOutSlowInEasing)
        ) +
        androidx.compose.animation.slideOutHorizontally(
            targetOffsetX = { -it.width },
            animationSpec = tween(MotionDuration.PAGE_TRANSITION, easing = androidx.compose.animation.core.FastOutSlowInEasing),
        )
}

/**
 * AnimatedLazyColumn with stagger entrance and animated item placement.
 */
@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MotionAnimatedLazyColumn<T>(
    items: List<T>,
    modifier: Modifier = Modifier,
    stagger: Boolean = true,
    role: ListRole = ListRole.Default,
    direction: AnimatedDirection = AnimatedDirection.Auto,
    content: @Composable (index: Int, item: T, ctx: AnimatedContext) -> Unit,
) {
    val theme = rememberMotionTheme()
    val reduced = isReducedMotion()

    val staggerItemMs = if (stagger && !reduced) theme.durations.get(DurationRole.StaggerItem) else 0
    val staggerCapMs = if (stagger && !reduced) theme.durations.get(DurationRole.StaggerCap) else 0

    LazyColumn(
        modifier = modifier,
        itemAnimator = if (reduced) null else AnimatedItemPlacement(),
    ) {
        itemsIndexed(items, key = { _, item -> item.toString() }) { index, item ->
            val ctx = if (!reduced && stagger) {
                entering(index, staggerItemMs, staggerCapMs, direction)
            } else {
                entering(index, 0, 0, direction)
            }
            content(index, item, ctx)
        }
    }
}

/**
 * AnimatedContentSwap for crossfading between states (tabs, content swap).
 */
@Composable
fun MotionAnimatedContentSwap<T>(
    targetState: T,
    role: SwapRole = SwapRole.Default,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit,
) {
    val theme = rememberMotionTheme()
    val reduced = isReducedMotion()

    androidx.compose.animation.Crossfade(
        targetState = targetState,
        animationSpec = if (reduced) {
            androidx.compose.animation.core.snap()
        } else {
            tween(
                durationMillis = theme.durations.get(
                    when (role) {
                        SwapRole.Default -> DurationRole.PageTransition
                        SwapRole.Tab -> DurationRole.PageTransition
                        SwapRole.Page -> DurationRole.PageTransition
                    }
                ),
                easing = androidx.compose.animation.core.FastOutSlowInEasing,
            )
        },
        modifier = modifier,
        label = "contentSwap",
    ) { state ->
        content(state)
    }
}

/**
 * Expandable/collapsible section with animated height and fade.
 */
@Composable
fun MotionAnimatedExpansion(
    expanded: Boolean,
    role: ExpandRole = ExpandRole.Default,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val theme = rememberMotionTheme()
    val reduced = isReducedMotion()

    MotionAnimatedVisibility(
        visible = expanded,
        role = when (role) {
            ExpandRole.Default -> EnterExitRole.Default
            ExpandRole.Accordion -> EnterExitRole.Default
            ExpandRole.Dropdown -> EnterExitRole.Dropdown
            ExpandRole.BottomSheet -> EnterExitRole.BottomSheet
            ExpandRole.Dialog -> EnterExitRole.Dialog
        },
        modifier = modifier,
        content = content,
    )
}

/**
 * State morph: idle → loading → success/error with animated transitions.
 */
@Composable
fun MotionStateMorph(
    state: StateType,
    role: StateRole = StateRole.Default,
    modifier: Modifier = Modifier,
    content: @Composable (StateType) -> Unit,
) {
    val theme = rememberMotionTheme()
    val reduced = isReducedMotion()

    androidx.compose.animation.Crossfade(
        targetState = state,
        animationSpec = if (reduced) {
            androidx.compose.animation.core.snap()
        } else {
            tween(
                durationMillis = theme.durations.get(DurationRole.ICON_MORPH),
                easing = androidx.compose.animation.core.FastOutSlowInEasing,
            )
        },
        modifier = modifier,
        label = "stateMorph",
    ) { s ->
        content(s)
    }
}

enum class StateType {
    Idle, Loading, Success, Error
}

/**
 * Skeleton loading placeholder with optional shimmer/pulse animation.
 */
@Composable
fun MotionSkeleton(
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(4.dp),
    animation: SkeletonAnimation = SkeletonAnimation.Shimmer,
) {
    val reduced = isReducedMotion()

    if (reduced || animation == SkeletonAnimation.None) {
        Card(
            modifier = modifier
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
            shape = shape,
        ) { }
    } else {
        Box(
            modifier = modifier
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
            contentAlignment = Alignment.Center,
        ) { }
    }
}

enum class SkeletonAnimation {
    None, Pulse, Shimmer, Wave
}

/**
 * Page transition for Navigation 3 / AnimatedContent.
 */
@OptIn(ExperimentalAnimationApi::class)
@Composable
fun rememberPageTransition(): androidx.compose.animation.AnimatedContentTransitionScope<*>.() -> androidx.compose.animation.ContentTransform = {
    val theme = rememberMotionTheme()
    val reduced = isReducedMotion()

    if (reduced) {
        { androidx.compose.animation.fadeIn(androidx.compose.animation.core.snap()) togetherWith androidx.compose.animation.fadeOut(androidx.compose.animation.core.snap()) }
    } else {
        {
            androidx.compose.animation.fadeIn(tween(theme.durations.get(DurationRole.PageTransition), easing = androidx.compose.animation.core.FastOutSlowInEasing))
                togetherWith androidx.compose.animation.slideInHorizontally(tween(theme.durations.get(DurationRole.PageTransition), easing = androidx.compose.animation.core.FastOutSlowInEasing))
        } with {
            androidx.compose.animation.fadeOut(tween(theme.durations.get(DurationRole.PageTransition), easing = androidx.compose.animation.core.FastOutSlowInEasing))
                togetherWith androidx.compose.animation.slideOutHorizontally(tween(theme.durations.get(DurationRole.PageTransition), easing = androidx.compose.animation.core.FastOutSlowInEasing))
        }
    }
}

/**
 * Switch toggle animation wrapper.
 */
@Composable
fun MotionSwitchAnimated(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    androidx.compose.material3.Switch(
        checked = checked,
        onCheckedChange = if (enabled) onCheckedChange else null,
        modifier = modifier,
        enabled = enabled,
        colors = androidx.compose.material3.SwitchDefaults.colors(
            checkedThumbColor = MaterialTheme.colorScheme.primary,
            checkedTrackColor = MaterialTheme.colorScheme.primaryContainer,
            uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
            uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    )
}

/**
 * Checkbox animation wrapper.
 */
@Composable
fun MotionCheckboxAnimated(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    androidx.compose.material3.Checkbox(
        checked = checked,
        onCheckedChange = if (enabled) onCheckedChange else null,
        modifier = modifier,
        enabled = enabled,
        colors = androidx.compose.material3.CheckboxDefaults.colors(
            checkedColor = MaterialTheme.colorScheme.primary,
            uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
    )
}

/**
 * Radio button animation wrapper.
 */
@Composable
fun MotionRadioButtonAnimated(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    androidx.compose.material3.RadioButton(
        selected = selected,
        onClick = if (enabled) onClick else null,
        modifier = modifier,
        enabled = enabled,
        colors = androidx.compose.material3.RadioButtonDefaults.colors(
            selectedColor = MaterialTheme.colorScheme.primary,
            unselectedColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
    )
}