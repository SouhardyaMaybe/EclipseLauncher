package me.shadow.eclipselauncher.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DownloadToastTitleTest {
    @Test
    fun shortTitleIsUnchanged() {
        assertEquals("Create", downloadToastTitle("  Create  "))
    }

    @Test
    fun longTitleTruncatesAtWordBoundary() {
        val title = downloadToastTitle("A Very Long Modification Name With Many Words", maxChars = 25)
        assertTrue(title.endsWith("…"))
        assertTrue(title.length <= 25)
        assertEquals("A Very Long Modification…", title)
    }

    @Test
    fun longSingleWordTruncatesWithEllipsis() {
        assertEquals("ABCDEFGHIJ…", downloadToastTitle("ABCDEFGHIJKLMNO", maxChars = 11))
    }
}
