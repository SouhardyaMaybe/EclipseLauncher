/* Controlled-clock tests for immediate, animated theme changes. */
package me.shadow.eclipselauncher.ui.theme

import android.app.Application
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import me.shadow.eclipselauncher.data.ThemeMode
import me.shadow.eclipselauncher.ui.motion.MotionDuration
import me.shadow.eclipselauncher.ui.motion.MotionTheme
import me.shadow.eclipselauncher.ui.motion.ReducedMotionStrategy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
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
        // Commit the new target, then let its LaunchedEffect start before timing.
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeBy(375)
        val intermediateBackground = background

        assertNotEquals(initialBackground, intermediateBackground)

        composeRule.mainClock.advanceTimeBy(375)
        val finalBackground = background

        assertEquals("the live theme must be the selected theme throughout the reveal", intermediateBackground, finalBackground)
        assertNotEquals(initialBackground, finalBackground)
        assertSame("theme transition recreated the content", initialToken, token)
    }

    @Test
    fun revealUses750MillisecondsAndRestsAtTarget() {
        composeRule.mainClock.autoAdvance = false
        val initial = lightColorScheme()
        val selected = darkColorScheme()
        var target by mutableStateOf(initial)
        lateinit var transition: ThemeTransitionState
        composeRule.setContent {
            MotionTheme {
                transition = rememberThemeTransition(target)
            }
        }
        composeRule.waitForIdle()
        assertEquals(750, MotionDuration.THEME_SWITCH)
        assertEquals(1.0f, transition.progress.value, 0.0f)

        target = selected
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 1_000) {
            transition.activeLayer == 1 && transition.colorScheme === selected
        }
        composeRule.mainClock.advanceTimeBy(375)
        assertTrue(transition.progress.value > 0.0f && transition.progress.value < 1.0f)
        assertSame(selected, transition.colorScheme)

        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 1_000) {
            transition.progress.value == 1.0f
        }
        assertSame(selected, transition.colorScheme)
    }

    @Test
    fun interruptionRetargetsAndAlternatesRecordedLayers() {
        composeRule.mainClock.autoAdvance = false
        val initial = lightColorScheme()
        val selected = darkColorScheme()
        var target by mutableStateOf(initial)
        lateinit var transition: ThemeTransitionState
        composeRule.setContent {
            MotionTheme {
                transition = rememberThemeTransition(target)
            }
        }
        composeRule.waitForIdle()
        assertEquals(0, transition.activeLayer)

        target = selected
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 1_000) {
            transition.activeLayer == 1 && transition.colorScheme === selected
        }
        composeRule.mainClock.advanceTimeBy(250)
        assertTrue(transition.progress.value > 0.0f && transition.progress.value < 1.0f)
        assertEquals(1, transition.activeLayer)
        target = initial
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 1_000) {
            transition.activeLayer == 0 && transition.colorScheme === initial
        }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 1_000) {
            transition.progress.value == 1.0f
        }
        assertSame(initial, transition.colorScheme)
        assertEquals(0, transition.activeLayer)
    }

    @Test
    fun reducedMotionInstallsTargetWithoutReveal() {
        composeRule.mainClock.autoAdvance = false
        val initial = lightColorScheme()
        val selected = darkColorScheme()
        var target by mutableStateOf(initial)
        lateinit var transition: ThemeTransitionState
        composeRule.setContent {
            MotionTheme(theme = MotionTheme(reduction = ReducedMotionStrategy.ForceOn)) {
                transition = rememberThemeTransition(target)
            }
        }
        composeRule.waitForIdle()

        target = selected
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 1_000) {
            transition.colorScheme === selected && transition.progress.value == 1.0f
        }
        assertEquals(1.0f, transition.progress.value, 0.0f)
        assertSame(selected, transition.colorScheme)
    }

    @Test
    fun disposalStopsRevealProgress() {
        composeRule.mainClock.autoAdvance = false
        val initial = lightColorScheme()
        val selected = darkColorScheme()
        var target by mutableStateOf(selected)
        var mounted by mutableStateOf(true)
        lateinit var transition: ThemeTransitionState
        composeRule.setContent {
            MotionTheme {
                if (mounted) {
                    transition = rememberThemeTransition(target)
                }
            }
        }
        composeRule.waitForIdle()

        target = initial
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 1_000) {
            transition.progress.isRunning
        }
        composeRule.mainClock.advanceTimeBy(375)
        assertTrue(transition.progress.isRunning)
        mounted = false
        composeRule.mainClock.advanceTimeByFrame()
        val stoppedAt = transition.progress.value
        composeRule.mainClock.advanceTimeBy(1_000)
        assertEquals(stoppedAt, transition.progress.value, 0.0f)
    }
}
