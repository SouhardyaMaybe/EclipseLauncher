/* Geometry and UV tests for the player model asset. */
package me.shadow.eclipselauncher.ui.character

import android.app.Application
import me.shadow.eclipselauncher.skinwalker.Minecraft3DModelLoader
import me.shadow.eclipselauncher.skinwalker.ModelPart3D
import me.shadow.eclipselauncher.skinwalker.Quad3D
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class PlayerModelGeometryTest {

    private val context = RuntimeEnvironment.getApplication()

    @Test
    fun assetUsesNormalizedUvs() {
        for (slim in listOf(false, true)) {
            val model = model(slim)
            for (part in model.allParts()) {
                for ((index, quad) in part.quads.withIndex()) {
                    for (vertex in quad.vertices()) {
                        assertTrue(
                            "${part.name} face $index u must be normalized",
                            vertex.u in 0.0f..1.0f,
                        )
                        assertTrue(
                            "${part.name} face $index v must be normalized",
                            vertex.v in 0.0f..1.0f,
                        )
                    }
                }
            }
        }
    }

    @Test
    fun headFrontFaceUsesStandardSkinRect() {
        val head = part(model(slim = false), "head")
        // Face 3 is the -Z face; the model asset maps it to 8..16 x 8..16.
        assertFaceRect(head.quads[3], 8f, 8f, 16f, 16f)
    }

    @Test
    fun slimArmsAndSleevesUseThreePixelFaceRects() {
        val model = model(slim = true)
        assertFaceRects(
            part(model, "right_arm"),
            rect(44, 16, 47, 20),
            rect(47, 16, 50, 20),
            rect(40, 20, 44, 32),
            rect(44, 20, 47, 32),
            rect(47, 20, 51, 32),
            rect(51, 20, 54, 32),
        )
        assertFaceRects(
            part(model, "right_sleeve"),
            rect(44, 32, 47, 36),
            rect(47, 32, 50, 36),
            rect(40, 36, 44, 48),
            rect(44, 36, 47, 48),
            rect(47, 36, 51, 48),
            rect(51, 36, 54, 48),
        )
        assertFaceRects(
            part(model, "left_arm"),
            rect(36, 48, 39, 52),
            rect(39, 48, 42, 52),
            rect(32, 52, 36, 64),
            rect(36, 52, 39, 64),
            rect(39, 52, 43, 64),
            rect(43, 52, 46, 64),
        )
        assertFaceRects(
            part(model, "left_sleeve"),
            rect(52, 48, 55, 52),
            rect(55, 48, 58, 52),
            rect(48, 52, 52, 64),
            rect(52, 52, 55, 64),
            rect(55, 52, 59, 64),
            rect(59, 52, 62, 64),
        )
    }

    @Test
    fun classicArmsUseFourPixelFaceRects() {
        val model = model(slim = false)
        assertFaceRects(
            part(model, "right_arm"),
            rect(44, 16, 48, 20),
            rect(48, 16, 52, 20),
            rect(40, 20, 44, 32),
            rect(44, 20, 48, 32),
            rect(48, 20, 52, 32),
            rect(52, 20, 56, 32),
        )
        assertFaceRects(
            part(model, "right_sleeve"),
            rect(44, 32, 48, 36),
            rect(48, 32, 52, 36),
            rect(40, 36, 44, 48),
            rect(44, 36, 48, 48),
            rect(48, 36, 52, 48),
            rect(52, 36, 56, 48),
        )
        assertFaceRects(
            part(model, "left_arm"),
            rect(36, 48, 40, 52),
            rect(40, 48, 44, 52),
            rect(32, 52, 36, 64),
            rect(36, 52, 40, 64),
            rect(40, 52, 44, 64),
            rect(44, 52, 48, 64),
        )
        assertFaceRects(
            part(model, "left_sleeve"),
            rect(52, 48, 56, 52),
            rect(56, 48, 60, 52),
            rect(48, 52, 52, 64),
            rect(52, 52, 56, 64),
            rect(56, 52, 60, 64),
            rect(60, 52, 64, 64),
        )
    }

    @Test
    fun capeUsesVanillaBoxGeometryAndUvLayout() {
        val expectedSlope = Math.tan(Math.toRadians(6.0)) * 16.0
        for (slim in listOf(false, true)) {
            val cape = part(model(slim), "cape")
            assertCapeFaceRects(
                cape,
                rect(1, 0, 11, 1),
                rect(11, 0, 21, 1),
                rect(0, 1, 1, 17),
                rect(12, 1, 22, 17),
                rect(11, 1, 12, 17),
                rect(1, 1, 11, 17),
            )
            val vertices = cape.quads.flatMap { it.vertices() }
            assertEquals(-5.0, vertices.minOf { it.x }.toDouble(), 0.0001)
            assertEquals(5.0, vertices.maxOf { it.x }.toDouble(), 0.0001)
            assertEquals(0.0, vertices.minOf { it.y }.toDouble(), 0.0001)
            assertEquals(16.0, vertices.maxOf { it.y }.toDouble(), 0.0001)
            assertEquals(0.0, cape.quads[3].vertices().minOf { it.z }.toDouble(), 0.0001)
            assertEquals(expectedSlope, cape.quads[3].vertices().maxOf { it.z }.toDouble(), 0.0001)
            assertEquals(1.0, cape.quads[5].vertices().minOf { it.z }.toDouble(), 0.0001)
            assertEquals(expectedSlope + 1.0, cape.quads[5].vertices().maxOf { it.z }.toDouble(), 0.0001)
            assertTrue("cape must clear the jacket back", cape.pivotZ > 2.25f)
        }
    }

    @Test
    fun torsoBottomEdgeMatchesLegTopEdge() {
        for (slim in listOf(false, true)) {
            val variant = if (slim) "slim" else "classic"
            val model = model(slim)
            val body = part(model, "body")
            val bodyBottom = body.quads[1]

            assertTrue(
                "$variant body bottom face must be flat at y=12",
                bodyBottom.vertices().all { it.y == 12.0f },
            )
            val bodyBottomZ = bodyBottom.vertices().map { it.z }
            assertEquals("$variant body bottom min z", -2.0, bodyBottomZ.min().toDouble(), 0.0001)
            assertEquals("$variant body bottom max z", 2.0, bodyBottomZ.max().toDouble(), 0.0001)

            for (legName in listOf("right_leg", "left_leg")) {
                val leg = part(model, legName)
                val legTop = leg.quads[0]
                assertTrue(
                    "$variant $legName top face must be flat at y=0",
                    legTop.vertices().all { it.y == 0.0f },
                )
                assertEquals(
                    "$variant $legName top edge must meet the torso bottom",
                    bodyBottom.vertices().first().y.toDouble(),
                    (leg.pivotY + legTop.vertices().first().y).toDouble(),
                    0.0001,
                )
                val legTopZ = legTop.vertices().map { it.z }
                assertEquals("$variant $legName top min z", -2.0, legTopZ.min().toDouble(), 0.0001)
                assertEquals("$variant $legName top max z", 2.0, legTopZ.max().toDouble(), 0.0001)
            }
        }
    }

    @Test
    fun pivotsAndOverlayFlagsMatchTheModelAsset() {
        val expectedPivots = mapOf(
            "root" to Triple(0.0f, 0.0f, 0.0f),
            "head" to Triple(0.0f, 0.0f, 0.0f),
            "hat" to Triple(0.0f, 0.0f, 0.0f),
            "body" to Triple(0.0f, 0.0f, 0.0f),
            "cape" to Triple(0.0f, 0.0f, 2.5f),
            "jacket" to Triple(0.0f, 0.0f, 0.0f),
            "right_arm" to Triple(-5.0f, 2.0f, 0.0f),
            "left_arm" to Triple(5.0f, 2.0f, 0.0f),
            "right_sleeve" to Triple(0.0f, 0.0f, 0.0f),
            "left_sleeve" to Triple(0.0f, 0.0f, 0.0f),
            "right_leg" to Triple(-1.9f, 12.0f, 0.0f),
            "left_leg" to Triple(1.9f, 12.0f, 0.0f),
            "right_pants" to Triple(0.0f, 0.0f, 0.0f),
            "left_pants" to Triple(0.0f, 0.0f, 0.0f),
        )
        val overlayParts = setOf(
            "hat",
            "jacket",
            "right_sleeve",
            "left_sleeve",
            "right_pants",
            "left_pants",
        )

        for (slim in listOf(false, true)) {
            val model = model(slim)
            val parts = model.allParts().associateBy { it.name }
            assertEquals("part names", expectedPivots.keys, parts.keys)
            for ((name, pivot) in expectedPivots) {
                val part = parts.getValue(name)
                assertEquals("$name pivotX", pivot.first.toDouble(), part.pivotX.toDouble(), 0.0001)
                assertEquals("$name pivotY", pivot.second.toDouble(), part.pivotY.toDouble(), 0.0001)
                assertEquals("$name pivotZ", pivot.third.toDouble(), part.pivotZ.toDouble(), 0.0001)
                assertEquals(
                    "$name overlay flag",
                    name in overlayParts,
                    part.isOverlay,
                )
            }
        }
    }

    @Test
    fun everyPartHasSixDistinctNonDegenerateFaces() {
        for (slim in listOf(false, true)) {
            for (part in model(slim).allParts()) {
                if (part.quads.isEmpty()) {
                    assertEquals("only the root may have no faces", "root", part.name)
                    continue
                }
                assertEquals("${part.name} face count", 6, part.quads.size)
                for ((index, quad) in part.quads.withIndex()) {
                    val us = quad.vertices().map { it.u }.distinct()
                    val vs = quad.vertices().map { it.v }.distinct()
                    assertTrue("${part.name} face $index is UV-degenerate", us.size > 1 && vs.size > 1)
                }
            }
        }
    }

    private fun model(slim: Boolean): ModelPart3D =
        Minecraft3DModelLoader.getPlayerModel(context, slim)

    private fun part(model: ModelPart3D, name: String): ModelPart3D =
        model.allParts().single { it.name == name }

    private fun Quad3D.vertices() = listOf(v0, v1, v2, v3)

    private fun assertFaceRects(part: ModelPart3D, vararg expected: FloatArray) {
        assertEquals("${part.name} must contain all six box faces", 6, part.quads.size)
        part.quads.forEachIndexed { index, quad ->
            assertFaceRect(quad, expected[index][0], expected[index][1], expected[index][2], expected[index][3])
        }
    }

    private fun assertCapeFaceRects(part: ModelPart3D, vararg expected: FloatArray) {
        assertEquals("cape must contain all six box faces", 6, part.quads.size)
        part.quads.forEachIndexed { index, quad ->
            val us = quad.vertices().map { it.u * 64f }
            val vs = quad.vertices().map { it.v * 32f }
            assertEquals("cape face $index min u", expected[index][0].toDouble(), us.min().toDouble(), 0.001)
            assertEquals("cape face $index max u", expected[index][2].toDouble(), us.max().toDouble(), 0.001)
            assertEquals("cape face $index min v", expected[index][1].toDouble(), vs.min().toDouble(), 0.001)
            assertEquals("cape face $index max v", expected[index][3].toDouble(), vs.max().toDouble(), 0.001)
        }
    }

    private fun assertFaceRect(quad: Quad3D, u0: Float, v0: Float, u1: Float, v1: Float) {
        val us = quad.vertices().map { it.u * 64f }
        val vs = quad.vertices().map { it.v * 64f }
        assertEquals("face min u", u0.toDouble(), us.min().toDouble(), 0.001)
        assertEquals("face max u", u1.toDouble(), us.max().toDouble(), 0.001)
        assertEquals("face min v", v0.toDouble(), vs.min().toDouble(), 0.001)
        assertEquals("face max v", v1.toDouble(), vs.max().toDouble(), 0.001)
    }

    private fun rect(u0: Int, v0: Int, u1: Int, v1: Int): FloatArray =
        floatArrayOf(u0.toFloat(), v0.toFloat(), u1.toFloat(), v1.toFloat())
}
