/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Skeleton → content transition: shimmer placeholders crossfade to real content.
 * 200ms crossfade, shimmer stops on content ready.
 */
package me.shadow.eclipselauncher.motion

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

sealed interface SkeletonState {
    data class Loading(val shimmerProgress: Float) : SkeletonState
    object Content : SkeletonState
}

/**
 * Skeleton placeholder that crossfades to content.
 * Shimmer animation runs while loading; stops when content arrives.
 */
@Composable
fun MotionSkeleton(
    state: SkeletonState,
    modifier: Modifier = Modifier,
    skeletonContent: @Composable () -> androidx.compose.ui.Unit,
    content: @Composable () -> androidx.compose.ui.Unit,
) {
    val spec = tween(durationMillis = 200, easing = androidx.compose.animation.core.FastOutSlowInEasing)

    Crossfade(
        targetState = state,
        animationSpec = spec,
        modifier = modifier,
    ) { current ->
        when (current) {
            is SkeletonState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    skeletonContent()
                }
            }
            SkeletonState.Content -> {
                content()
            }
        }
    }
}

/**
 * Shimmer effect for skeleton placeholders.
 * Runs while loading, stops when content arrives.
 */
@Composable
fun ShimmerSkeleton(
    modifier: Modifier = Modifier,
    baseColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    highlightColor: Color = MaterialTheme.colorScheme.surface,
) {
    val shimmerProgress = rememberShimmerProgress()
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(
                color = baseColor,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
            ),
    ) {
        val progress = shimmerProgress
        val startX = -1f + 2f * progress
        val rectWidth = size.width * 0.5f
        drawRect(
            color = highlightColor.copy(alpha = 0.1f),
            topLeft = androidx.compose.ui.geometry.Offset(startX * size.width, 0f),
            size = androidx.compose.ui.geometry.Size(rectWidth, size.height),
        )
    }
}

@Composable
fun rememberShimmerProgress(): Float {
    val animatable = androidx.compose.animation.core.Animatable(0f)
    val spec = androidx.compose.animation.core.infiniteRepeatable(
        animation = androidx.compose.animation.core.tween(
            durationMillis = 1200,
            easing = androidx.compose.animation.core.LinearEasing,
        ),
        repeatMode = androidx.compose.animation.core.RepeatMode.Restart,
    )
    androidx.compose.runtime.LaunchedEffect(androidx.compose.runtime.Unit) {
        animatable.animateTo(1f, spec)
    }
    return animatable.value
}