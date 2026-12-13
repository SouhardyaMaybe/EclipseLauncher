/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 */
package me.shadow.eclipselauncher.ui.motion

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

internal const val MOTION_ICON_OUTGOING_TAG = "motion-icon-outgoing"
internal const val MOTION_ICON_TARGET_TAG = "motion-icon-target"
private val MotionIconBlurRadius = 3.dp

internal fun motionIconBlurEnabled(sdkInt: Int, reducedMotion: Boolean): Boolean =
    sdkInt >= 31 && !reducedMotion

/** Crossfades vector painters and sharpens into the target; no bitmap brand recoloring. */
@Composable
fun MotionIcon(
    painter: Painter,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    var current by remember { mutableStateOf(painter) }
    var previous by remember { mutableStateOf<Painter?>(null) }
    val progress = remember { Animatable(1.0f) }
    val spec = motionSpec<Float>(MotionRole.ICON_MORPH)
    val blurEnabled = motionIconBlurEnabled(Build.VERSION.SDK_INT, isReducedMotion())

    LaunchedEffect(painter, spec) {
        if (current != painter) {
            previous = current
            current = painter
            progress.snapTo(0.0f)
            progress.animateTo(1.0f, spec)
            previous = null
        }
    }

    Box(modifier = modifier) {
        previous?.let { outgoing ->
            val alpha = 1.0f - progress.value
            if (alpha > 0.0f) {
                MotionIconPainter(
                    painter = outgoing,
                    contentDescription = null,
                    tint = tint,
                    alpha = alpha,
                    blurRadius = if (blurEnabled) MotionIconBlurRadius * progress.value else 0.dp,
                    modifier = Modifier.testTag(MOTION_ICON_OUTGOING_TAG),
                )
            }
        }
        MotionIconPainter(
            painter = current,
            contentDescription = contentDescription,
            tint = tint,
            alpha = progress.value,
            blurRadius = if (blurEnabled) MotionIconBlurRadius * (1.0f - progress.value) else 0.dp,
            modifier = Modifier.testTag(MOTION_ICON_TARGET_TAG),
        )
    }
}

@Composable
private fun MotionIconPainter(
    painter: Painter,
    contentDescription: String?,
    tint: Color,
    alpha: Float,
    blurRadius: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
) {
    Icon(
        painter = painter,
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier
            .graphicsLayer { this.alpha = alpha }
            .then(if (blurRadius > 0.dp) Modifier.blur(blurRadius) else Modifier),
    )
}
