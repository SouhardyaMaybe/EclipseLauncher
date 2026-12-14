/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Shared segmented selection control. The selected surface has two independent
 * positions: the selected segment (animated) and the direct drag delta. They
 * are never combined as `new selected index + stale drag offset`.
 */
@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package me.shadow.eclipselauncher.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import androidx.compose.material3.ExperimentalMaterial3Api
import kotlin.OptIn

@Stable
class MotionSegmentedIndicatorState internal constructor(
    internal val animatable: Animatable<Float, AnimationVector1D>,
) {
    val position: Float get() = animatable.value
    val isRunning: Boolean get() = animatable.isRunning
}

@Composable
fun rememberMotionSegmentedIndicatorState(initialIndex: Int = 0): MotionSegmentedIndicatorState {
    val animatable = remember { Animatable(initialIndex.toFloat()) }
    return remember(animatable) { MotionSegmentedIndicatorState(animatable) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MotionSegmentedControl(
    selectedIndex: Int,
    labels: List<String>,
    onTabSelected: (Int) -> Unit,
    dragState: MotionSwipeState = rememberMotionSwipeState(),
    modifier: Modifier = Modifier,
    indicatorModifier: Modifier = Modifier,
    indicatorState: MotionSegmentedIndicatorState = rememberMotionSegmentedIndicatorState(selectedIndex),
) {
    require(labels.size == 2) { "MotionSegmentedControl currently supports two segments" }
    val interactionSource = remember { MutableInteractionSource() }
    val motionTheme = rememberMotionTheme()
    val settleSpec = motionSpec<Float>(MotionRole.GESTURE_RELEASE)

    LaunchedEffect(selectedIndex) {
        indicatorState.animatable.animateTo(selectedIndex.toFloat(), settleSpec)
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .background(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f),
            ),
    ) {
        val segmentWidth = constraints.maxWidth.toFloat() / labels.size
        LaunchedEffect(segmentWidth) {
            if (segmentWidth > 0.0f) dragState.updateBounds(-segmentWidth, segmentWidth)
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .motionHorizontalDrag(dragState) { offset, velocity ->
                    val threshold = segmentWidth * 0.25f
                    when {
                        selectedIndex == 0 &&
                            (offset > threshold || velocity > motionTheme.gestures.dragVelocityThreshold) ->
                            onTabSelected(1)
                        selectedIndex == 1 &&
                            (offset < -threshold || velocity < -motionTheme.gestures.dragVelocityThreshold) ->
                            onTabSelected(0)
                    }
                    0.0f
                },
        ) {
            // Selected position and direct drag are independent. On release, the
            // selected position animates to the new tab while drag returns to zero.
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (indicatorState.position * segmentWidth + dragState.offset).roundToInt(),
                            0,
                        )
                    }
                    // Semantics and bounds must observe the moved surface.
                    .then(indicatorModifier)
                    .fillMaxWidth(0.5f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer),
            )
            Row(modifier = Modifier.fillMaxWidth()) {
                labels.forEachIndexed { index, label ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clickable(
                                interactionSource = interactionSource,
                                onClick = { onTabSelected(index) },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selectedIndex == index) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
            }
        }
    }
}
