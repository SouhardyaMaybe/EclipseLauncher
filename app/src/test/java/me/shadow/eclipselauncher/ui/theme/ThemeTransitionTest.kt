/* Controlled-clock tests for immediate, animated theme changes. */
package me.shadow.eclipselauncher.ui.theme

import android.app.Application
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import me.shadow.eclipselauncher.data.ThemeMode
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertSame
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class ThemeTransitionTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun themeChangeAnimatesWithoutRecreatingContent() {
        composeRule.mainClock.autoAdvance = false
        var mode by mutableStateOf(ThemeMode.URBAN)
        var background by mutableStateOf<Color?>(null)
        var token by mutableStateOf<Any?>(null)

        composeRule.setContent {
            EclipseTheme(themeMode = mode) {
                val rememberedToken = remember { Any() }
                val scheme = MaterialTheme.colorScheme
                SideEffect {
                    background = scheme.background
                    token = rememberedToken
                }
            }
        }
        composeRule.waitForIdle()
        val initialBackground = background
        val initialToken = token

        mode = ThemeMode.DYNAMIC
        composeRule.mainClock.advanceTimeBy(175)
        val intermediateBackground = background

        assertNotEquals(initialBackground, intermediateBackground)

        composeRule.mainClock.advanceTimeBy(175)
        val finalBackground = background

        assertNotEquals(intermediateBackground, finalBackground)
        assertNotEquals(initialBackground, finalBackground)
        assertSame("theme transition recreated the content", initialToken, token)
    }
}
