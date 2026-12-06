/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Ported from dev.obsidianreborn.android.ui.PlayPageKt.EmotePoseIcon.
 */
package me.shadow.eclipselauncher.ui.character

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color

/** A rectangle in the reference icon's 24 x 24 pixel coordinate space. */
internal data class EmotePixelRect(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
)

internal data class EmotePixelCircle(
    val centerX: Float,
    val centerY: Float,
    val radius: Float,
)

internal val DANCE_CIRCLE = EmotePixelCircle(centerX = 19f, centerY = 5f, radius = 1.5f)
private const val DANCE_CIRCLE_RECT_INDEX = 6

private fun rects(vararg values: Float): List<EmotePixelRect> {
    require(values.size % 4 == 0)
    return values.toList().chunked(4).map { (x, y, width, height) ->
        EmotePixelRect(x, y, width, height)
    }
}

/** Exact reference rectangle geometry, keyed by emote rather than enum ordinal. */
internal val EMOTE_POSE_RECTS: Map<Player3DAnimation, List<EmotePixelRect>> = mapOf(
    Player3DAnimation.WAVE to rects(
        10f, 2f, 4f, 4f,
        9f, 7f, 6f, 7f,
        6f, 7f, 2f, 7f,
        16f, 4f, 2f, 5f,
        18f, 2f, 3f, 3f,
        9f, 15f, 2f, 7f,
        13f, 15f, 2f, 7f,
    ),
    Player3DAnimation.CLAP to rects(
        10f, 2f, 4f, 4f,
        9f, 7f, 6f, 7f,
        6f, 8f, 4f, 2f,
        14f, 8f, 4f, 2f,
        10f, 7f, 4f, 3f,
        9f, 15f, 2f, 7f,
        13f, 15f, 2f, 7f,
    ),
    Player3DAnimation.CHEER to rects(
        10f, 3f, 4f, 4f,
        9f, 8f, 6f, 6f,
        5f, 3f, 2f, 6f,
        4f, 2f, 2f, 2f,
        17f, 3f, 2f, 6f,
        18f, 2f, 2f, 2f,
        8f, 15f, 2f, 6f,
        14f, 15f, 2f, 6f,
    ),
    Player3DAnimation.DANCE to rects(
        11f, 2f, 4f, 4f,
        9f, 7f, 6f, 7f,
        5f, 5f, 2f, 5f,
        16f, 9f, 2f, 5f,
        8f, 15f, 2f, 6f,
        14f, 14f, 2f, 7f,
        // The reference draws its music-note circle before these two rects.
        19.5f, 2f, 1f, 3f,
        20.5f, 2f, 2f, 1f,
    ),
    Player3DAnimation.ZOMBIE to rects(
        10f, 2f, 4f, 4f,
        9f, 7f, 6f, 7f,
        6f, 8f, 12f, 2.5f,
        9f, 15f, 2f, 7f,
        13f, 15f, 2f, 7f,
    ),
    Player3DAnimation.SNEAK to rects(
        10f, 6f, 4f, 4f,
        8f, 11f, 7f, 4f,
        6f, 11f, 2f, 4f,
        15f, 11f, 2f, 4f,
        8f, 16f, 3f, 4f,
        13f, 16f, 3f, 4f,
    ),
    Player3DAnimation.WALK to rects(
        10f, 2f, 4f, 4f,
        9f, 7f, 6f, 7f,
        6f, 6f, 2f, 6f,
        16f, 9f, 2f, 6f,
        7f, 15f, 2.5f, 6f,
        14f, 15f, 2.5f, 6f,
    ),
    Player3DAnimation.IDLE to rects(
        10f, 2f, 4f, 4f,
        9f, 7f, 6f, 7f,
        6f, 7f, 2f, 7f,
        16f, 7f, 2f, 7f,
        9f, 15f, 2f, 7f,
        13f, 15f, 2f, 7f,
    ),
)

/** Draws one of the reference's eight 24 x 24 pixel figures in [color]. */
@Composable
fun EmotePoseIcon(
    animation: Player3DAnimation,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val scaleX = size.width / 24f
        val scaleY = size.height / 24f
        EMOTE_POSE_RECTS.getValue(animation).forEachIndexed { index, rect ->
            if (animation == Player3DAnimation.DANCE && index == DANCE_CIRCLE_RECT_INDEX) {
                drawCircle(
                    color = color,
                    radius = DANCE_CIRCLE.radius * scaleX,
                    center = Offset(DANCE_CIRCLE.centerX * scaleX, DANCE_CIRCLE.centerY * scaleY),
                )
            }
            drawRect(
                color = color,
                topLeft = Offset(rect.x * scaleX, rect.y * scaleY),
                size = Size(rect.width * scaleX, rect.height * scaleY),
            )
        }
    }
}
