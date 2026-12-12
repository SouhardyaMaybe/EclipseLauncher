/*
 * Circular old/new theme reveal with a deterministic pixel-terrain edge.
 * One live composition is recorded into alternating display-list layers.
 */
package me.shadow.eclipselauncher.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random
import me.shadow.eclipselauncher.ui.motion.MotionRole
import me.shadow.eclipselauncher.ui.motion.motionSpec

@Stable
internal class ThemeTransitionState(initialScheme: ColorScheme) {
    var colorScheme by mutableStateOf(initialScheme)
        private set
    private var targetScheme = initialScheme

    val progress = Animatable(1.0f)
    var activeLayer = 0
        private set

    internal fun install(target: ColorScheme) {
        targetScheme = target
        activeLayer = 1 - activeLayer
        colorScheme = target
    }

    suspend fun animateTo(target: ColorScheme, spec: FiniteAnimationSpec<Float>) {
        if (target == targetScheme && progress.value == 1.0f) return
        install(target)
        progress.snapTo(0.0f)
        progress.animateTo(1.0f, spec)
    }
}

@Composable
internal fun rememberThemeTransition(target: ColorScheme): ThemeTransitionState {
    val state = remember { ThemeTransitionState(target) }
    val spec = motionSpec<Float>(MotionRole.THEME)
    LaunchedEffect(target, spec) {
        state.animateTo(target, spec)
    }
    return state
}

@Composable
internal fun TerraformThemeContent(
    state: ThemeTransitionState,
    content: @Composable () -> Unit,
) {
    val firstLayer = rememberGraphicsLayer()
    val secondLayer = rememberGraphicsLayer()
    val revealPath = remember { Path() }
    val edgeSquares = remember { terraformEdgeSquares() }
    val edgeColor = MaterialTheme.colorScheme.primary

    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawWithContent {
                if (size.width <= 0.0f || size.height <= 0.0f) {
                    drawContent()
                    return@drawWithContent
                }
                val active = state.activeLayer
                val currentLayer = if (active == 0) firstLayer else secondLayer
                val previousLayer = if (active == 0) secondLayer else firstLayer
                val progress = state.progress.value

                recordThemeContent(currentLayer)
                if (progress >= 1.0f) {
                    drawLayer(currentLayer)
                    return@drawWithContent
                }

                // New theme below; old theme only outside the advancing circle.
                drawLayer(currentLayer)
                revealPath.rewind()
                revealPath.addOval(
                    Rect(
                        center = terraformRevealCenter(size.width, size.height),
                        radius = terraformRevealRadius(size.width, size.height, progress),
                    ),
                )
                clipPath(revealPath, clipOp = ClipOp.Difference) {
                    drawLayer(previousLayer)
                }
                // These final overlays sit above all app content, without a system-window overlay.
                drawTerraformTransformationOverlays(progress, edgeColor)
                drawTerraformEdge(edgeSquares, progress, edgeColor)
            },
        content = { content() },
    )
}

private fun ContentDrawScope.recordThemeContent(layer: GraphicsLayer) {
    layer.record(
        size = IntSize(size.width.roundToInt(), size.height.roundToInt()),
    ) {
        this@recordThemeContent.drawContent()
    }
}

private fun DrawScope.drawTerraformTransformationOverlays(
    progress: Float,
    color: Color,
) {
    if (progress <= 0.0f || progress >= 1.0f) return
    val alpha = terraformTransformationAlpha(progress)
    val center = terraformRevealCenter(size.width, size.height)
    val radius = terraformRevealRadius(size.width, size.height, progress)

    drawRect(color = color, alpha = 0.05f * alpha)
    drawCircle(
        color = color,
        radius = radius,
        center = center,
        alpha = 0.20f * alpha,
        style = Stroke(width = 2.dp.toPx()),
    )
    drawCircle(
        color = color,
        radius = radius * 0.96f,
        center = center,
        alpha = 0.10f * alpha,
        style = Stroke(width = 1.dp.toPx()),
    )
}

private fun DrawScope.drawTerraformEdge(
    squares: List<TerraformSquare>,
    progress: Float,
    color: Color,
) {
    if (progress <= 0.0f || progress >= 1.0f) return
    val centerX = size.width / 2.0f
    val centerY = size.height / 2.0f
    val fullRadius = terraformRevealRadius(size.width, size.height, 1.0f)
    val radius = fullRadius * progress
    val smallestSide = min(size.width, size.height)
    val fade = terraformEdgeAlpha(progress)

    for (square in squares) {
        val squareRadius = radius + square.radialOffset * fullRadius
        val x = centerX + square.directionX * squareRadius
        val y = centerY + square.directionY * squareRadius
        val side = square.sizeFraction * smallestSide
        drawRect(
            color = color,
            topLeft = Offset(x - side / 2.0f, y - side / 2.0f),
            size = Size(side, side),
            alpha = square.alpha * fade,
        )
    }
}

internal data class TerraformSquare(
    val directionX: Float,
    val directionY: Float,
    val radialOffset: Float,
    val sizeFraction: Float,
    val alpha: Float,
)

internal fun terraformEdgeSquares(
    count: Int = 128,
    seed: Int = 0xEC11E,
): List<TerraformSquare> {
    require(count >= 0)
    val random = Random(seed)
    return List(count) {
        val angle = random.nextFloat() * (2.0f * Math.PI.toFloat())
        TerraformSquare(
            directionX = cos(angle),
            directionY = sin(angle),
            radialOffset = (random.nextFloat() - 0.5f) * 0.07f,
            sizeFraction = 0.006f + random.nextFloat() * 0.010f,
            alpha = 0.35f + random.nextFloat() * 0.45f,
        )
    }
}

internal fun terraformRevealCenter(width: Float, height: Float): Offset =
    Offset(width / 2.0f, height / 2.0f)

internal fun terraformRevealRadius(width: Float, height: Float, progress: Float): Float =
    hypot(width, height) * 0.5f * progress.coerceIn(0.0f, 1.0f)

internal fun terraformEdgeAlpha(progress: Float): Float =
    (1.0f - progress).coerceIn(0.0f, 1.0f)

internal fun terraformTransformationAlpha(progress: Float): Float =
    sin(progress.coerceIn(0.0f, 1.0f) * Math.PI.toFloat())
