package me.shadow.eclipselauncher.ui.screens

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AutoMirroredIconContractTest {
    @Test
    fun confirmedDirectionalIconsUseAutoMirroredVariants() {
        val paths = listOf(
            "src/main/java/me/shadow/eclipselauncher/ui/screens/ModpackBrowserScreen.kt",
            "src/main/java/me/shadow/eclipselauncher/ui/screens/ContentManagerScreen.kt",
            "src/main/java/me/shadow/eclipselauncher/ui/screens/HomeScreen.kt",
            "src/main/java/me/shadow/eclipselauncher/ui/screens/SettingsScreen.kt",
            "src/main/java/me/shadow/eclipselauncher/ui/screens/UtilsScreen.kt",
        )
        paths.forEach { path ->
            val source = File(path).readText()
            assertTrue("AutoMirrored icon missing in $path", source.contains("AutoMirrored"))
            assertFalse("deprecated ArrowBack remains in $path", source.contains("Icons.Filled.ArrowBack"))
            assertFalse("deprecated ListAlt remains in $path", source.contains("Icons.Filled.ListAlt"))
            assertFalse("deprecated Article remains in $path", source.contains("Icons.Filled.Article"))
            assertFalse("deprecated RotateRight remains in $path", source.contains("Icons.Filled.RotateRight"))
            assertFalse("deprecated Outlined.Article remains in $path", source.contains("Icons.Outlined.Article"))
        }
    }
}
