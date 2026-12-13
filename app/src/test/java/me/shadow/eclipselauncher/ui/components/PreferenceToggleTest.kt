package me.shadow.eclipselauncher.ui.components

import android.app.Application
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import java.io.File
import me.shadow.eclipselauncher.ui.screens.LoaderRadioRow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class PreferenceToggleTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun switchRowFlipsOnceAndExposesSwitchRole() {
        var checked by mutableStateOf(false)
        var calls = 0
        composeRule.setContent {
            MaterialTheme {
                PreferenceSwitch(
                    title = "Test switch",
                    summary = "Whole row",
                    checked = checked,
                    onCheckedChange = {
                        checked = it
                        calls++
                    },
                )
            }
        }

        val node = composeRule.onNodeWithText("Test switch")
        assertEquals(Role.Switch, node.fetchSemanticsNode().config[SemanticsProperties.Role])
        node.performClick()
        assertEquals(true, checked)
        assertEquals(1, calls)
    }

    @Test
    fun loaderRadioRowSelectsOnceAndExposesRadioRole() {
        var selected by mutableStateOf(false)
        var calls = 0
        composeRule.setContent {
            MaterialTheme {
                LoaderRadioRow(
                    label = "Fabric",
                    selected = selected,
                    onClick = {
                        selected = true
                        calls++
                    },
                )
            }
        }

        val node = composeRule.onNodeWithText("Fabric")
        assertEquals(Role.RadioButton, node.fetchSemanticsNode().config[SemanticsProperties.Role])
        node.performClick()
        assertEquals(true, selected)
        assertEquals(1, calls)
    }

    @Test
    fun allConfirmedRowsUseTheirM3Roles() {
        fun source(path: String) = File(path).readText()
        val preferences = source("src/main/java/me/shadow/eclipselauncher/ui/components/Preferences.kt")
        val editor = source("src/main/java/me/shadow/eclipselauncher/ui/screens/InstanceEditorScreen.kt")
        val content = source("src/main/java/me/shadow/eclipselauncher/ui/screens/ContentManagerScreen.kt")
        val modpack = source("src/main/java/me/shadow/eclipselauncher/ui/screens/ModpackBrowserScreen.kt")
        val accounts = source("src/main/java/me/shadow/eclipselauncher/ui/components/AccountSwitcherDialog.kt")
        val loader = source("src/main/java/me/shadow/eclipselauncher/ui/screens/LoaderPickerScreen.kt")

        listOf(preferences, editor, content).forEach { source ->
            assertTrue("Switch role missing", source.contains("Role.Switch"))
        }
        assertTrue(content.contains("Role.Checkbox"))
        listOf(modpack, accounts, loader).forEach { source ->
            assertTrue("RadioButton selectable role missing", source.contains("selectable") && source.contains("Role.RadioButton"))
        }
        assertTrue(preferences.contains("onCheckedChange = null"))
        assertTrue(loader.contains("onClick = null"))
    }
}
