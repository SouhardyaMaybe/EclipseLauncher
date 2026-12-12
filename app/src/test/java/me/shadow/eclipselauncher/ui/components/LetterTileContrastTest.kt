package me.shadow.eclipselauncher.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LetterTileContrastTest {
    @Test
    fun everyTileHasReadableInitials() {
        tilePalette.forEach { background ->
            val foreground = tileTextColor(background)
            val lighter = maxOf(background.luminance(), foreground.luminance())
            val darker = minOf(background.luminance(), foreground.luminance())
            val ratio = (lighter + 0.05f) / (darker + 0.05f)
            assertTrue("tile $background with $foreground was $ratio:1", ratio >= 4.5f)
        }
    }

    @Test
    fun lightGreenUsesDarkInitials() {
        assertEquals(Color.Black, tileTextColor(Color(0xFF5AAE43)))
    }
}
