/* One thin Compose wiring test; reveal math and color roles have pure JVM coverage. */
package me.shadow.eclipselauncher.ui.theme

import android.app.Application
import android.provider.Settings
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import kotlin.math.hypot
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
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class ThemeTransitionTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val context = RuntimeEnvironment.getApplication()

    @Test
    fun circularRevealWiresProgressContentAndReducedMotion() {
        composeRule.mainClock.autoAdvance = false
        val initial = lightColorScheme()
        val selected = darkColorScheme()
        var target by mutableStateOf(initial)
        var reduction by mutableStateOf(ReducedMotionStrategy.ForceOff)
        lateinit var transition: ThemeTransitionState
        var background by mutableStateOf<Color?>(null)
        var token by mutableStateOf<Any?>(null)
        var composedTarget: ColorScheme? = null
        Settings.Global.putFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1.0f,
        )

        try {
            composeRule.setContent {
                MotionTheme(theme = MotionTheme(reduction = reduction)) {
                    composedTarget = target
                    transition = rememberThemeTransition(target)
                    MaterialTheme(colorScheme = transition.colorScheme) {
                        TerraformThemeContent(state = transition) {
                            Text(text = target.background.toString())
                            val rememberedToken = remember { Any() }
                            val scheme = MaterialTheme.colorScheme
                            SideEffect {
                                background = scheme.background
                                token = rememberedToken
                            }
                        }
                    }
                }
            }
            composeRule.waitForIdle()
            val initialToken = token
            assertEquals(1.0f, transition.progress.value, 0.0f)

            composeRule.runOnIdle { target = selected }
            composeRule.mainClock.advanceTimeByFrame()
            composeRule.mainClock.advanceTimeByFrame()

            // t=0: exact selected content, old layer outside a zero-radius reveal.
            composeRule.onNodeWithText(selected.background.toString()).assertExists()
            assertEquals(
                "progress=${transition.progress.value}, selected=${transition.colorScheme === selected}, " +
                    "composedSelected=${composedTarget === selected}, activeLayer=${transition.activeLayer}, " +
                    "clock=${composeRule.mainClock.currentTime}ms",
                0.0f,
                transition.progress.value,
                0.0f,
            )
            assertSame(selected, transition.colorScheme)
            assertEquals(selected.background, background)
            assertEquals(1, transition.activeLayer)
            assertEquals(
                androidx.compose.ui.geometry.Offset(540.0f, 1200.0f),
                terraformRevealCenter(1080.0f, 2400.0f),
            )
            assertEquals(0.0f, terraformRevealRadius(1080.0f, 2400.0f, transition.progress.value))

            composeRule.mainClock.advanceTimeBy(375)
            val halfway = transition.progress.value
            val fullRadius = hypot(1080.0f, 2400.0f) / 2.0f
            assertTrue("expected about half progress, was $halfway", halfway in 0.30f..0.70f)
            assertEquals(
                fullRadius * halfway,
                terraformRevealRadius(1080.0f, 2400.0f, halfway),
                0.001f,
            )
            assertSame(selected, transition.colorScheme)

            composeRule.mainClock.advanceTimeBy(375)
            assertEquals(1.0f, transition.progress.value, 0.0f)
            assertEquals(fullRadius, terraformRevealRadius(1080.0f, 2400.0f, transition.progress.value))
            assertSame(selected, transition.colorScheme)
            assertSame("theme transition recreated content", initialToken, token)
            assertNotEquals(initial.background, background)

            // Actual system animator scale 0 must install the next target immediately.
            composeRule.runOnIdle {
                Settings.Global.putFloat(
                    context.contentResolver,
                    Settings.Global.ANIMATOR_DURATION_SCALE,
                    0.0f,
                )
                reduction = ReducedMotionStrategy.System
                target = initial
            }
            composeRule.mainClock.advanceTimeByFrame()
            composeRule.mainClock.advanceTimeByFrame()
            assertEquals(1.0f, transition.progress.value, 0.0f)
            assertSame(initial, transition.colorScheme)
            assertEquals(initial.background, background)
            assertEquals(0, transition.activeLayer)
            assertSame("reduced motion recreated content", initialToken, token)
        } finally {
            Settings.Global.putFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1.0f,
            )
        }
    }
}
