package me.shadow.eclipselauncher.ui.components

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InstanceIconFallbackTest {
    @Test
    fun loaderBrandReplacesLetterFallbackWithoutRemovingBitmapPath() {
        val source = File("src/main/java/me/shadow/eclipselauncher/ui/components/Ui.kt").readText()
        assertTrue(source.contains("LoaderIcon(loader = instance.loader"))
        assertFalse(source.contains("LetterTile(label = instance.name"))
        assertTrue(source.contains("BitmapFactory.decodeFile"))
    }
}
