package me.shadow.eclipselauncher.ui.theme

import androidx.compose.ui.geometry.Offset
import kotlin.math.hypot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TerraformGeometryTest {
    @Test
    fun circleExpandsToFarthestCorner() {
        assertEquals(0.0f, terraformRevealRadius(1080.0f, 2400.0f, 0.0f))
        assertEquals(
            hypot(1080.0f, 2400.0f) / 2.0f,
            terraformRevealRadius(1080.0f, 2400.0f, 1.0f),
        )
        assertEquals(
            hypot(1080.0f, 2400.0f) / 4.0f,
            terraformRevealRadius(1080.0f, 2400.0f, 0.5f),
        )
    }

    @Test
    fun centerAndEdgeFadeArePureAndBounded() {
        assertEquals(Offset(540.0f, 1200.0f), terraformRevealCenter(1080.0f, 2400.0f))
        assertEquals(1.0f, terraformEdgeAlpha(0.0f))
        assertEquals(0.5f, terraformEdgeAlpha(0.5f))
        assertEquals(0.0f, terraformEdgeAlpha(1.0f))
        assertEquals(1.0f, terraformEdgeAlpha(-1.0f))
        assertEquals(0.0f, terraformEdgeAlpha(2.0f))
        assertEquals(0.0f, terraformTransformationAlpha(0.0f), 0.0001f)
        assertEquals(1.0f, terraformTransformationAlpha(0.5f), 0.0001f)
        assertEquals(0.0f, terraformTransformationAlpha(1.0f), 0.0001f)
    }

    @Test
    fun squareEdgeIsDeterministicAndBounded() {
        val squares = terraformEdgeSquares()
        assertEquals(squares, terraformEdgeSquares())
        assertNotEquals(squares, terraformEdgeSquares(seed = 42))
        assertTrue(squares.isNotEmpty())
        for (square in squares) {
            assertEquals(1.0f, hypot(square.directionX, square.directionY), 0.0001f)
            assertTrue(square.radialOffset in -0.035f..0.035f)
            assertTrue(square.sizeFraction in 0.006f..0.016f)
            assertTrue(square.alpha in 0.35f..0.80f)
        }
    }
}
