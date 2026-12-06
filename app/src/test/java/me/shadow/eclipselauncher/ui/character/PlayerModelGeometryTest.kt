/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * Geometry/UV regressions for the JSON-backed Minecraft player models.
 */
package me.shadow.eclipselauncher.ui.character

import android.app.Application
import me.shadow.eclipselauncher.skinwalker.Minecraft3DModelLoader
import me.shadow.eclipselauncher.skinwalker.ModelPart3D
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
    fun slimArms_allBaseAndSleeveFacesUseThreePixelSkinLayout() {
        val model = model(slim = true)
        assertPartUvs(
            model,
            "right_arm",
            uv(44, 20, 47, 32),
            uv(51, 20, 54, 32),
            uv(40, 20, 44, 32),
            uv(47, 20, 51, 32),
            uv(44, 16, 47, 20),
            uv(47, 16, 50, 20),
        )
        assertPartUvs(
            model,
            "right_sleeve",
            uv(44, 36, 47, 48),
            uv(51, 36, 54, 48),
            uv(40, 36, 44, 48),
            uv(47, 36, 51, 48),
            uv(44, 32, 47, 36),
            uv(47, 32, 50, 36),
        )
        assertPartUvs(
            model,
            "left_arm",
            uv(36, 52, 39, 64),
            uv(43, 52, 46, 64),
            uv(32, 52, 36, 64),
            uv(39, 52, 43, 64),
            uv(36, 48, 39, 52),
            uv(39, 48, 42, 52),
        )
        assertPartUvs(
            model,
            "left_sleeve",
            uv(52, 52, 55, 64),
            uv(59, 52, 62, 64),
            uv(48, 52, 52, 64),
            uv(55, 52, 59, 64),
            uv(52, 48, 55, 52),
            uv(55, 48, 58, 52),
        )
    }

    @Test
    fun classicArms_uvLayoutIsUnchanged() {
        val model = model(slim = false)
        assertPartUvs(
            model,
            "right_arm",
            uv(44, 20, 48, 32),
            uv(52, 20, 56, 32),
            uv(40, 20, 44, 32),
            uv(48, 20, 52, 32),
            uv(44, 16, 48, 20),
            uv(48, 16, 52, 20),
        )
        assertPartUvs(
            model,
            "right_sleeve",
            uv(44, 36, 48, 48),
            uv(52, 36, 56, 48),
            uv(40, 36, 44, 48),
            uv(48, 36, 52, 48),
            uv(44, 32, 48, 36),
            uv(48, 32, 52, 36),
        )
        assertPartUvs(
            model,
            "left_arm",
            uv(36, 52, 40, 64),
            uv(44, 52, 48, 64),
            uv(32, 52, 36, 64),
            uv(40, 52, 44, 64),
            uv(36, 48, 40, 52),
            uv(40, 48, 44, 52),
        )
        assertPartUvs(
            model,
            "left_sleeve",
            uv(52, 52, 56, 64),
            uv(60, 52, 64, 64),
            uv(48, 52, 52, 64),
            uv(56, 52, 60, 64),
            uv(52, 48, 56, 52),
            uv(56, 48, 60, 52),
        )
    }

    @Test
    fun torsoFrontBottom_touchesBothLegsRearTop_notTheirFrontTop() {
        for (slim in listOf(false, true)) {
            val variant = if (slim) "slim" else "classic"
            val model = model(slim)
            val body = part(model, "body")

            // Body face 0 is the front: v1/v2 are its bottom edge.
            val bodyBottom = listOf(body.quads[0].v1, body.quads[0].v2).map { vertex ->
                (body.pivotY + vertex.y) to (body.pivotZ + vertex.z)
            }
            assertTrue("$variant body front-bottom must be horizontal", bodyBottom[0] == bodyBottom[1])

            for (legName in listOf("right_leg", "left_leg")) {
                val leg = part(model, legName)
                // Leg face 1 is the rear: v0/v3 are its top edge.
                val legRearTop = listOf(leg.quads[1].v0, leg.quads[1].v3).map { vertex ->
                    (leg.pivotY + vertex.y) to (leg.pivotZ + vertex.z)
                }
                assertTrue("$variant $legName rear-top must be horizontal", legRearTop[0] == legRearTop[1])
                assertEquals("$variant torso must touch $legName rear-top", bodyBottom[0], legRearTop[0])

                val legFrontTopZ = leg.pivotZ + leg.quads[0].v0.z
                assertTrue(
                    "$variant torso must no longer touch $legName front-top",
                    bodyBottom[0].second != legFrontTopZ,
                )
            }
        }
    }

    private fun model(slim: Boolean): ModelPart3D =
        Minecraft3DModelLoader.getPlayerModel(context, slim)

    private fun part(model: ModelPart3D, name: String): ModelPart3D =
        model.allParts().single { it.name == name }

    private fun assertPartUvs(model: ModelPart3D, name: String, vararg faces: List<Pair<Float, Float>>) {
        val part = part(model, name)
        assertEquals("$name must contain all six box faces", 6, part.quads.size)
        part.quads.forEachIndexed { index, quad ->
            val actual = listOf(quad.v0, quad.v1, quad.v2, quad.v3).map { it.u to it.v }
            assertEquals("$name face $index UV rectangle", faces[index], actual)
            assertTrue(
                "$name face $index must not be UV-degenerate",
                actual.map { it.first }.distinct().size > 1 && actual.map { it.second }.distinct().size > 1,
            )
        }
    }

    private fun uv(u0: Int, v0: Int, u1: Int, v1: Int): List<Pair<Float, Float>> = listOf(
        u0.toFloat() to v0.toFloat(),
        u0.toFloat() to v1.toFloat(),
        u1.toFloat() to v1.toFloat(),
        u1.toFloat() to v0.toFloat(),
    )
}
