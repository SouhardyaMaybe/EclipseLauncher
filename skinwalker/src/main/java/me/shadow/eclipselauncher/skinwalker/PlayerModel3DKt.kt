package me.shadow.eclipselauncher.skinwalker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas as NativeCanvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.os.PowerManager
import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import java.util.Arrays
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt

private const val MODEL_HEIGHT_UNITS = 32f
private const val MODEL_FRAME_FRACTION = 0.72f
private const val PERSPECTIVE_DISTANCE = 80f
private const val PERSPECTIVE_MIN = 0.5f
private const val PERSPECTIVE_MAX = 2.0f
private const val SHADOW_COLOR = -15069396
private const val GROUND_Y = 16.0f
private const val GROUND_TILT = 0.32f

/** Emote playback rate; motion springs use unscaled frame deltas. */
const val SKINWALKER_ANIMATION_SPEED = 1.5f

fun advanceSkinAnimationTime(timeSeconds: Float, deltaSeconds: Float): Float =
    timeSeconds + deltaSeconds * SKINWALKER_ANIMATION_SPEED

fun skinModelScale(canvasHeight: Float, modelHeightFraction: Float): Float =
    canvasHeight * modelHeightFraction / MODEL_HEIGHT_UNITS

private val ARM_PARTS = listOf("right_arm", "left_arm", "right_sleeve", "left_sleeve")

@Composable
fun SkinWalkerPlayer(
    bitmap: Bitmap,
    modifier: Modifier = Modifier,
    slim: Boolean = false,
    animation: Player3DAnimation = Player3DAnimation.IDLE,
    lookTarget: PlayerLookTarget? = null,
    isActive: Boolean = true,
    modelHeightFraction: Float = MODEL_FRAME_FRACTION,
    onCharacterTapped: () -> Unit = {},
    capeBitmap: Bitmap? = null,
) {
    val context = LocalContext.current
    val model = remember(slim) {
        Minecraft3DModelLoader.getPlayerModel(context, slim)
    }
    val motion = remember { PlayerMotion() }
    val bounds = remember { arrayOfNulls<Rect>(1) }
    val timeSeconds = remember { mutableFloatStateOf(0.0f) }
    val idleFps = rememberUpdatedState(backgroundFps(rememberPowerSaveMode()))

    LaunchedEffect(isActive) {
        if (!isActive) {
            return@LaunchedEffect
        }
        val framePacer = FramePacer()
        while (true) {
            // With no InfiniteAnimationPolicy (the production app), this uses the
            // plain frame clock. Compose's test policy can instead cancel this
            // intentionally unbounded loop so waitForIdle does not advance forever.
            withInfiniteAnimationFrameNanos { frameTimeNanos ->
                val lookPos = lookTarget?.rootPosition
                val fps = if (lookPos == null && !motion.isMoving()) {
                    idleFps.value
                } else {
                    FramePacer.FULL_RATE
                }
                val dt = framePacer.advance(frameTimeNanos, fps)
                if (dt >= 0.0f) {
                    motion.step(dt, lookPos, bounds[0])
                    timeSeconds.floatValue = advanceSkinAnimationTime(timeSeconds.floatValue, dt)
                }
            }
        }
    }

    val shadowBuffers = remember { ShadowBuffers() }
    val paint = remember(bitmap) { texturePaint(bitmap) }
    val capePaint = remember(capeBitmap) { capeBitmap?.let(::texturePaint) }

    Box(
        modifier = modifier
            .onGloballyPositioned { coordinates ->
                bounds[0] = coordinates.findRootCoordinates()
                    .localBoundingBoxOf(coordinates, true)
            }
            .pointerInput(Unit) {
                var dragStarted = false
                detectDragGestures(
                    onDragStart = { offset ->
                        dragStarted = offset.x >= 0.0f &&
                            offset.y >= 0.0f &&
                            offset.x <= size.width &&
                            offset.y <= size.height
                        if (dragStarted) {
                            motion.beginDrag()
                        }
                    },
                    onDragEnd = {
                        if (dragStarted) {
                            motion.endDrag()
                        }
                        dragStarted = false
                    },
                    onDragCancel = {
                        if (dragStarted) {
                            motion.endDrag()
                        }
                        dragStarted = false
                    },
                ) { change, dragAmount ->
                    if (dragStarted) {
                        change.consume()
                        val deltaMillis = max(1L, change.uptimeMillis - change.previousUptimeMillis)
                        motion.drag(dragAmount.x, deltaMillis.toFloat() / 1000.0f)
                    }
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = { motion.reset() },
                    onTap = { onCharacterTapped() },
                )
            }
            .drawWithContent {
                drawContent()
                val canvas = drawContext.canvas.nativeCanvas
                val width = size.width
                val height = size.height
                if (width <= 0.0f || height <= 0.0f) {
                    return@drawWithContent
                }

                val cx = width / 2.0f
                val cy = height / 2.0f
                val scale = skinModelScale(height, modelHeightFraction)

                val faces = projectModel(
                    root = model,
                    timeSeconds = timeSeconds.floatValue,
                    animation = animation,
                    cx = cx,
                    cy = cy,
                    scale = scale,
                    bodyYaw = Math.toRadians(motion.bodyYaw.toDouble()).toFloat(),
                    headYaw = Math.toRadians(motion.headYaw.toDouble()).toFloat(),
                    headPitch = Math.toRadians(motion.headPitch.toDouble()).toFloat(),
                    includeCape = capeBitmap != null,
                )
                drawSelfShadow(canvas, faces, shadowBuffers)
                if (faces.size > 1) {
                    faces.sortWith(compareByDescending { it.depth })
                }
                drawFaces(canvas, faces, bitmap, paint, capeBitmap, capePaint)
            },
    ) {}
}

private fun texturePaint(bitmap: Bitmap): Paint = Paint().apply {
    color = -1
    shader = BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
    isFilterBitmap = false
    isAntiAlias = false
    isDither = false
}

fun projectModel(
    root: ModelPart3D,
    timeSeconds: Float,
    animation: Player3DAnimation,
    cx: Float,
    cy: Float,
    scale: Float,
    bodyYaw: Float,
    headYaw: Float,
    headPitch: Float,
    includeCape: Boolean = false,
): MutableList<ProjectedQuad> {
    val faces = ArrayList<ProjectedQuad>()
    val mat = Mat4()
    mat.rotateEulerZYX(0.0f, bodyYaw, 0.0f)
    renderPartRecursive(
        part = root,
        parentMat = mat,
        timeSeconds = timeSeconds,
        animation = animation,
        scale = scale,
        cx = cx,
        cy = cy,
        faces = faces,
        headYaw = headYaw,
        headPitch = headPitch,
        includeCape = includeCape,
    )
    return faces
}

/** Legacy 22x17 capes contain only the unwrap, not the full 64x32 canvas. */
fun capeTextureUvDimensions(width: Int, height: Int): Pair<Float, Float> =
    if (width == 22 && height == 17) 64.0f to 32.0f else width.toFloat() to height.toFloat()

private fun drawFaces(
    canvas: NativeCanvas,
    faces: List<ProjectedQuad>,
    bitmap: Bitmap,
    paint: Paint,
    capeBitmap: Bitmap?,
    capePaint: Paint?,
) {
    val skinWidth = bitmap.width.toFloat()
    val skinHeight = bitmap.height.toFloat()
    val capeSize = capeBitmap?.let { capeTextureUvDimensions(it.width, it.height) }
    val capeWidth = capeSize?.first ?: 0.0f
    val capeHeight = capeSize?.second ?: 0.0f
    val indices = shortArrayOf(0, 1, 2, 0, 2, 3)
    val verts = FloatArray(8)
    val texs = FloatArray(8)
    val colors = IntArray(4)

    for (face in faces) {
        if (!face.isFrontFacing || (face.isCape && (capeSize == null || capePaint == null))) {
            continue
        }
        val textureWidth = if (face.isCape) capeWidth else skinWidth
        val textureHeight = if (face.isCape) capeHeight else skinHeight
        verts[0] = face.x0
        verts[1] = face.y0
        verts[2] = face.x1
        verts[3] = face.y1
        verts[4] = face.x2
        verts[5] = face.y2
        verts[6] = face.x3
        verts[7] = face.y3
        texs[0] = face.u0 * textureWidth
        texs[1] = face.v0 * textureHeight
        texs[2] = face.u1 * textureWidth
        texs[3] = face.v1 * textureHeight
        texs[4] = face.u2 * textureWidth
        texs[5] = face.v2 * textureHeight
        texs[6] = face.u3 * textureWidth
        texs[7] = face.v3 * textureHeight
        colors.fill(face.lightingColor)
        canvas.drawVertices(
            NativeCanvas.VertexMode.TRIANGLES,
            8,
            verts,
            0,
            texs,
            0,
            colors,
            0,
            indices,
            0,
            6,
            if (face.isCape) requireNotNull(capePaint) else paint,
        )
    }
}

private fun drawSelfShadow(
    canvas: NativeCanvas,
    faces: List<ProjectedQuad>,
    shadowBuffers: ShadowBuffers,
) {
    var shadowQuadCount = 0
    for (face in faces) {
        if (face.shadow != null) {
            shadowQuadCount++
        }
    }
    if (shadowQuadCount == 0) {
        return
    }

    val colorCount = shadowQuadCount * 6
    if (shadowBuffers.colors.size < colorCount) {
        shadowBuffers.verts = FloatArray(shadowQuadCount * 12)
        shadowBuffers.colors = IntArray(colorCount)
    }

    var minX = Float.MAX_VALUE
    var minY = Float.MAX_VALUE
    var maxX = -Float.MAX_VALUE
    var maxY = -Float.MAX_VALUE
    var vertexIndex = 0

    for (face in faces) {
        val shadow = face.shadow ?: continue
        for (i in 0 until 6) {
            val sourceIndex = shortArrayOf(0, 1, 2, 0, 2, 3)[i] * 2
            val x = shadow[sourceIndex]
            val y = shadow[sourceIndex + 1]
            shadowBuffers.verts[vertexIndex] = x
            shadowBuffers.verts[vertexIndex + 1] = y
            if (x < minX) {
                minX = x
            }
            if (x > maxX) {
                maxX = x
            }
            if (y < minY) {
                minY = y
            }
            if (y > maxY) {
                maxY = y
            }
            vertexIndex += 2
        }
    }

    Arrays.fill(shadowBuffers.colors, 0, colorCount, SHADOW_COLOR)

    if (maxX - minX >= 1.0f && maxY - minY >= 0.5f) {
        val left = minX - 2.0f
        val top = minY - 2.0f
        val right = maxX + 2.0f
        val bottom = maxY + 2.0f

        val save = canvas.saveLayer(left, top, right, bottom, shadowBuffers.layerPaint)
        canvas.drawVertices(
            NativeCanvas.VertexMode.TRIANGLES,
            shadowQuadCount * 12,
            shadowBuffers.verts,
            0,
            null,
            0,
            shadowBuffers.colors,
            0,
            null,
            0,
            0,
            shadowBuffers.vertexPaint,
        )

        val fadePaint = shadowBuffers.fadePaint
        fadePaint.shader = LinearGradient(
            left,
            top,
            right,
            bottom,
            intArrayOf(-16777216, -1728053248, 0x22000000),
            floatArrayOf(0.0f, 0.45f, 1.0f),
            Shader.TileMode.CLAMP,
        )
        canvas.drawRect(left, top, right, bottom, fadePaint)
        canvas.restoreToCount(save)
    }
}

private fun renderPartRecursive(
    part: ModelPart3D,
    parentMat: Mat4,
    timeSeconds: Float,
    animation: Player3DAnimation,
    scale: Float,
    cx: Float,
    cy: Float,
    faces: MutableList<ProjectedQuad>,
    headYaw: Float,
    headPitch: Float,
    includeCape: Boolean,
) {
    if (part.name == "cape" && !includeCape) return

    val mat = parentMat.clone()
    val transform = getPartAnimationTransform(part.name, timeSeconds, animation)
    val pivotY = if (part.name == "root") -8.0f else part.pivotY

    mat.translate(
        transform.tx + part.pivotX,
        transform.ty + pivotY,
        transform.tz + part.pivotZ,
    )

    val isArm = ARM_PARTS.contains(part.name)
    val isHead = part.name == "head"
    val rx = transform.rx + if (isHead) headPitch else 0.0f
    val ry = transform.ry + if (isHead) headYaw else 0.0f

    if (rx != 0.0f || ry != 0.0f || transform.rz != 0.0f) {
        if (isArm) {
            mat.translate(0.0f, -2.0f, 0.0f)
            mat.rotateEulerZYX(transform.rz, ry, rx)
            mat.translate(0.0f, 2.0f, 0.0f)
        } else {
            mat.rotateEulerZYX(transform.rz, ry, rx)
        }
    }

    val p0 = FloatArray(3)
    val p1 = FloatArray(3)
    val p2 = FloatArray(3)
    val p3 = FloatArray(3)

    for (quad in part.quads) {
        mat.transformPoint(quad.v0.x, quad.v0.y, quad.v0.z, p0)
        mat.transformPoint(quad.v1.x, quad.v1.y, quad.v1.z, p1)
        mat.transformPoint(quad.v2.x, quad.v2.y, quad.v2.z, p2)
        mat.transformPoint(quad.v3.x, quad.v3.y, quad.v3.z, p3)

        val ax = p1[0] - p0[0]
        val ay = p1[1] - p0[1]
        val az = p1[2] - p0[2]
        val bx = p2[0] - p0[0]
        val by = p2[1] - p0[1]
        val bz = p2[2] - p0[2]

        var nx = ay * bz - az * by
        var ny = az * bx - ax * bz
        var nz = ax * by - ay * bx
        val length = sqrt(nx * nx + ny * ny + nz * nz)
        if (length > 1.0E-4f) {
            nx /= length
            ny /= length
            nz /= length
        }

        val sun = max(0.0f, 0.69f * nz + (-0.38f * ny + -0.62f * nx))
        val sky = max(0.0f, nx * 0.18f - ny * 0.55f - nz * 0.82f) * 0.45f + 0.25f
        val red = (1.2f * sun * 0.8f + (0.62f * sky + 0.35f)).coerceIn(0.0f, 1.0f)
        val green = (0.75f * sun * 0.8f + (0.58f * sky + 0.28f)).coerceIn(0.0f, 1.0f)
        val blue = (sun * 0.38f * 0.8f + (sky * 0.92f + 0.2f)).coerceIn(0.0f, 1.0f)
        val lightingColor = ((red * 255.0f).toInt() shl 16) or
            0xFF000000.toInt() or
            ((green * 255.0f).toInt() shl 8) or
            (blue * 255.0f).toInt()

        val perspective0 = (PERSPECTIVE_DISTANCE / (p0[2] + PERSPECTIVE_DISTANCE))
            .coerceIn(PERSPECTIVE_MIN, PERSPECTIVE_MAX)
        val perspective1 = (PERSPECTIVE_DISTANCE / (p1[2] + PERSPECTIVE_DISTANCE))
            .coerceIn(PERSPECTIVE_MIN, PERSPECTIVE_MAX)
        val perspective2 = (PERSPECTIVE_DISTANCE / (p2[2] + PERSPECTIVE_DISTANCE))
            .coerceIn(PERSPECTIVE_MIN, PERSPECTIVE_MAX)
        val perspective3 = (PERSPECTIVE_DISTANCE / (p3[2] + PERSPECTIVE_DISTANCE))
            .coerceIn(PERSPECTIVE_MIN, PERSPECTIVE_MAX)

        val x0 = p0[0] * scale * perspective0 + cx
        val y0 = p0[1] * scale * perspective0 + cy
        val x1 = p1[0] * scale * perspective1 + cx
        val y1 = p1[1] * scale * perspective1 + cy
        val x2 = p2[0] * scale * perspective2 + cx
        val y2 = p2[1] * scale * perspective2 + cy
        val x3 = p3[0] * scale * perspective3 + cx
        val y3 = p3[1] * scale * perspective3 + cy

        val isFrontFacing = (y2 - y0) * (x1 - x0) - (x2 - x0) * (y1 - y0) < 0.0f

        val shadow = if (quad.isOverlay) {
            null
        } else {
            val points = arrayOf(p0, p1, p2, p3)
            FloatArray(8).also { result ->
                for (i in 0 until 4) {
                    val point = points[i]
                    var t = (GROUND_Y - point[1]) / 0.6f
                    if (t < 0.0f) {
                        t = 0.0f
                    }
                    result[i * 2] = (t * 0.45f + point[0]) * scale + cx
                    result[i * 2 + 1] =
                        scale * GROUND_Y + cy - (t * -0.66f + point[2]) * scale * GROUND_TILT
                }
            }
        }

        var depth = (p0[2] + p1[2] + p2[2] + p3[2]) / 4.0f
        if (quad.isOverlay) {
            depth -= 0.08f
        }

        faces.add(
            ProjectedQuad(
                x0, y0,
                x1, y1,
                x2, y2,
                x3, y3,
                quad.v0.u, quad.v0.v,
                quad.v1.u, quad.v1.v,
                quad.v2.u, quad.v2.v,
                quad.v3.u, quad.v3.v,
                depth,
                isFrontFacing,
                quad.isOverlay,
                lightingColor,
                shadow,
                part.name == "cape",
            ),
        )
    }

    for (child in part.children) {
        renderPartRecursive(
            part = child,
            parentMat = mat,
            timeSeconds = timeSeconds,
            animation = animation,
            scale = scale,
            cx = cx,
            cy = cy,
            faces = faces,
            headYaw = headYaw,
            headPitch = headPitch,
            includeCape = includeCape,
        )
    }
}

private fun getPartAnimationTransform(
    partName: String,
    t: Float,
    animation: Player3DAnimation,
): PoseTransform {
    return when (animation) {
        Player3DAnimation.IDLE -> when (partName) {
            "right_arm" -> PoseTransform(
                rx = sin(1.34f * t) * 0.04f,
                rz = cos(t * 1.8f) * 0.04f + 0.06f,
            )
            "head" -> PoseTransform(
                rx = 0.03f * cos(t * 0.8f),
                ry = 0.05f * sin(0.45f * t),
            )
            "body" -> PoseTransform(rx = sin(t * 1.6f) * 0.015f)
            "left_arm" -> PoseTransform(
                rx = -sin(1.34f * t) * 0.04f,
                rz = -cos(t * 1.8f) * 0.04f - 0.06f,
            )
            else -> PoseTransform()
        }

        Player3DAnimation.WAVE -> when (partName) {
            "left_arm" -> PoseTransform(
                rx = 0.03f * sin(1.2f * t),
                rz = -0.06f,
            )
            "head" -> PoseTransform(rx = -0.04f, rz = -0.08f)
            "right_arm" -> PoseTransform(
                rx = -1.95f,
                ry = -0.22f,
                rz = sin(5.5f * t) * 0.32f - 0.45f,
            )
            else -> PoseTransform()
        }

        Player3DAnimation.CLAP -> {
            val f = abs(sin(6.5f * t)) * 0.22f
            when (partName) {
                "left_arm" -> PoseTransform(
                    rx = -1.15f,
                    ry = 0.45f - f,
                    rz = 0.12f,
                )
                "head" -> PoseTransform(rx = 0.08f)
                "right_arm" -> PoseTransform(
                    rx = -1.15f,
                    ry = f - 0.45f,
                    rz = -0.12f,
                )
                else -> PoseTransform()
            }
        }

        Player3DAnimation.CHEER -> {
            val f = -abs(sin(6.0f * t))
            when (partName) {
                "left_arm" -> PoseTransform(
                    rx = -2.5f,
                    rz = 0.32f - sin(6.0f * t) * 0.14f,
                )
                "head" -> PoseTransform(rx = -0.2f)
                "root" -> PoseTransform(ty = f * 1.8f)
                "right_arm" -> PoseTransform(
                    rx = -2.5f,
                    rz = sin(6.0f * t) * 0.14f - 0.32f,
                )
                else -> PoseTransform()
            }
        }

        Player3DAnimation.DANCE -> {
            val d = 4.8f * t
            val f2 = sin(d) * 0.12f
            val f3 = sin(d) * 0.18f
            when (partName) {
                "left_leg" -> PoseTransform(rx = -f3)
                "left_arm" -> PoseTransform(
                    rx = -cos(d) * 0.35f,
                    rz = -0.35f - sin(d) * 0.18f,
                )
                "root" -> PoseTransform(rz = f2 * 0.8f, tx = f2 * 1.4f)
                "head" -> PoseTransform(
                    rx = abs(sin(d)) * 0.06f,
                    ry = sin(2.4f * t) * 0.14f,
                )
                "right_leg" -> PoseTransform(rx = f3)
                "right_arm" -> PoseTransform(
                    rx = cos(d) * 0.35f,
                    rz = sin(d) * 0.18f + 0.35f,
                )
                else -> PoseTransform()
            }
        }

        Player3DAnimation.ZOMBIE -> when (partName) {
            "left_arm" -> PoseTransform(
                rx = sin(t * 1.6f) * 0.04f - 1.57f,
                ry = 0.08f,
            )
            "head" -> PoseTransform(rx = 0.12f)
            "right_arm" -> PoseTransform(
                rx = sin(t * 1.6f) * 0.04f - 1.57f,
                ry = -0.08f,
            )
            else -> PoseTransform()
        }

        Player3DAnimation.SNEAK -> when (partName) {
            "left_leg" -> PoseTransform(rx = -0.05f, tz = 2.5f)
            "left_arm" -> PoseTransform(rx = 0.4f, ty = 2.0f)
            "head" -> PoseTransform(ty = 2.6f)
            "body" -> PoseTransform(rx = 0.5f, ty = 2.0f)
            "right_leg" -> PoseTransform(rx = -0.05f, tz = 2.5f)
            "right_arm" -> PoseTransform(rx = 0.4f, ty = 2.0f)
            else -> PoseTransform()
        }

        Player3DAnimation.WALK -> {
            val f = 4.8f * t
            when (partName) {
                "left_leg" -> PoseTransform(rx = cos(f) * 0.7f)
                "left_arm" -> PoseTransform(rx = -cos(f) * 0.65f)
                "root" -> PoseTransform(ty = abs(sin(f)) * 0.35f)
                "head" -> PoseTransform(ry = sin(f * 0.5f) * 0.04f)
                "right_leg" -> PoseTransform(rx = -cos(f) * 0.7f)
                "right_arm" -> PoseTransform(rx = cos(f) * 0.65f)
                else -> PoseTransform()
            }
        }
    }
}

private fun backgroundFps(powerSaveMode: Boolean): Int = if (powerSaveMode) 30 else 60

@Composable
private fun rememberPowerSaveMode(): Boolean {
    val context = LocalContext.current.applicationContext
    val powerManager = remember(context) {
        context.getSystemService(Context.POWER_SERVICE) as? PowerManager
    }
    var powerSaveMode by remember {
        mutableStateOf(powerManager?.isPowerSaveMode == true)
    }

    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                powerSaveMode = powerManager?.isPowerSaveMode == true
            }
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        onDispose {
            context.unregisterReceiver(receiver)
        }
    }

    return powerSaveMode
}
