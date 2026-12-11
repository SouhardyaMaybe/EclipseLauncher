/* Projection tests for the CPU player renderer. */
package me.shadow.eclipselauncher.ui.character

import android.app.Application
import me.shadow.eclipselauncher.skinwalker.Minecraft3DModelLoader
import me.shadow.eclipselauncher.skinwalker.Player3DAnimation
import me.shadow.eclipselauncher.skinwalker.projectModel
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class PlayerModelProjectionTest {

    @Test
    fun steveModel_projectsIntoVisibleCanvasBounds() = assertModelVisible(slim = false)

    @Test
    fun alexModel_projectsIntoVisibleCanvasBounds() = assertModelVisible(slim = true)

    @Test
    fun capeProjectionIsOptionalTaggedAndVisibleFromBehind() {
        val context = RuntimeEnvironment.getApplication()
        val model = Minecraft3DModelLoader.getPlayerModel(context, false)
        fun project(includeCape: Boolean) = projectModel(
            root = model,
            timeSeconds = 0f,
            animation = Player3DAnimation.IDLE,
            cx = 160f,
            cy = 210f,
            scale = 9f,
            bodyYaw = Math.PI.toFloat(),
            headYaw = 0f,
            headPitch = 0f,
            includeCape = includeCape,
        )

        assertTrue("cape rendered without a cape texture", project(false).none { it.isCape })
        val faces = project(true)
        val capeFaces = faces.filter { it.isCape }
        assertTrue("cape must project six tagged faces", capeFaces.size == 6)
        assertTrue("skin faces were mislabeled as cape", faces.count { !it.isCape } >= 18)
        val outside = capeFaces.single { face ->
            val u = (face.u0 + face.u1 + face.u2 + face.u3) / 4f
            val v = (face.v0 + face.v1 + face.v2 + face.v3) / 4f
            kotlin.math.abs(u - 6f / 64f) < 0.001f &&
                kotlin.math.abs(v - 9f / 32f) < 0.001f
        }
        assertTrue("cape outside face is culled from the back", outside.isFrontFacing)
    }

    private fun assertModelVisible(slim: Boolean) {
        val context = RuntimeEnvironment.getApplication()
        val model = Minecraft3DModelLoader.getPlayerModel(context, slim)
        val width = 320f
        val height = 420f
        val faces = projectModel(
            root = model,
            timeSeconds = 0f,
            animation = Player3DAnimation.IDLE,
            cx = width / 2f,
            cy = height / 2f,
            scale = (height * 0.72f) / 32f,
            bodyYaw = 0f,
            headYaw = 0f,
            headPitch = 0f,
        )

        assertTrue("model produced no visible faces", faces.size >= 18)
        assertTrue(
            "model texture coordinates are not normalized",
            faces.all { face ->
                listOf(
                    face.u0, face.u1, face.u2, face.u3,
                    face.v0, face.v1, face.v2, face.v3,
                ).all { it in 0.0f..1.0f }
            },
        )

        // The head's front face samples the standard head-front UV rectangle
        // (8..16, 8..16). If the winding test were inverted this face would be
        // culled and only the back of the head would render.
        val headFrontVisible = faces.any { face ->
            val u = (face.u0 + face.u1 + face.u2 + face.u3) / 4f
            val v = (face.v0 + face.v1 + face.v2 + face.v3) / 4f
            kotlin.math.abs(u - 12f / 64f) < 0.01f &&
                kotlin.math.abs(v - 12f / 64f) < 0.01f
        }
        assertTrue("head front face was culled", headFrontVisible)

        val xs = faces.flatMap { listOf(it.x0, it.x1, it.x2, it.x3) }
        val ys = faces.flatMap { listOf(it.y0, it.y1, it.y2, it.y3) }
        assertTrue("projected coordinates contain NaN", xs.none { it.isNaN() } && ys.none { it.isNaN() })
        val minX = requireNotNull(xs.minOrNull())
        val maxX = requireNotNull(xs.maxOrNull())
        val minY = requireNotNull(ys.minOrNull())
        val maxY = requireNotNull(ys.maxOrNull())
        assertTrue(
            "model is not centred horizontally: $minX..$maxX",
            minX < width * 0.4f && maxX > width * 0.6f,
        )
        assertTrue(
            "model is not centred vertically: $minY..$maxY",
            minY < height * 0.3f && maxY > height * 0.7f,
        )
        assertTrue(
            "model silhouette is too short: $minY..$maxY",
            maxY - minY > height * 0.6f,
        )
    }
}
