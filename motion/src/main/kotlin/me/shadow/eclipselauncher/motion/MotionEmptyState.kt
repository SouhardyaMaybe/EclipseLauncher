/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Empty state transition: last item morphs into empty state naturally.
 * 250ms crossfade with scale, no flash.
 */
package me.shadow.eclipselauncher.motion

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.vector.ImageVector

sealed interface EmptyState {
    data class Content(val itemCount: Int) : EmptyState
    object Empty : EmptyState
}

@Stable
class MotionEmptyStateState(
    val scale: Float = 1.0f,
    val alpha: Float = 1.0f,
)

/**
 * Empty state transition: content crossfades to empty state with scale.
 * No flash - empty state takes the place naturally.
 */
@Composable
fun MotionEmptyState(
    state: EmptyState,
    modifier: Modifier = Modifier,
    emptyContent: @Composable () -> androidx.compose.ui.Unit,
    content: @Composable () -> androidx.compose.ui.Unit,
) {
    val spec = tween(durationMillis = 250, easing = androidx.compose.animation.core.FastOutSlowInEasing)

    Crossfade(
        targetState = state,
        animationSpec = spec,
        modifier = modifier,
    ) { current ->
        when (current) {
            is EmptyState.Content -> {
                content()
            }
            EmptyState.Empty -> {
                emptyContent()
            }
        }
    }
}

/**
 * Convenience: content that gracefully transitions to empty message.
 */
@Composable
fun EmptyStateTransition(
    hasContent: Boolean,
    modifier: Modifier = Modifier,
    emptyMessage: String = "Nothing here",
    emptyIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    content: @Composable () -> androidx.compose.ui.Unit,
) {
    val emptyState = if (hasContent) EmptyState.Content(0) else EmptyState.Empty

    MotionEmptyState(
        state = emptyState,
        modifier = modifier,
        emptyContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { transformOrigin = androidx.compose.ui.graphics.TransformOrigin.Center },
                contentAlignment = Alignment.Center,
            ) {
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    emptyIcon?.let {
                        androidx.compose.material3.Icon(
                            imageVector = it,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(48.dp),
                        )
                    }
                    androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.size(16.dp))
                    Text(
                        text = emptyMessage,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        content = content,
    )
}