/* Thin Compose wiring test using the real SettingsStore -> Flow -> provider path. */
package me.shadow.eclipselauncher.ui.theme

import android.app.Application
import android.provider.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.printToString
import me.shadow.eclipselauncher.data.SettingsStorage
import me.shadow.eclipselauncher.data.SettingsStore
import me.shadow.eclipselauncher.data.ThemeMode
import me.shadow.eclipselauncher.ui.motion.MotionDuration
import me.shadow.eclipselauncher.ui.motion.MotionEasing
import me.shadow.eclipselauncher.ui.motion.MotionTheme
import me.shadow.eclipselauncher.ui.motion.ReducedMotionStrategy
import org.junit.Assert.assertEquals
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
    fun primitiveThemeIdReachesCompositionAndRevealCompletes() {
        composeRule.mainClock.autoAdvance = false
        val store = SettingsStore(context, InMemorySettingsStorage())
        val holderHash = System.identityHashCode(store)
        var writeHash = -1
        var readHash = -1
        var composedMode: ThemeMode? = null
        var reduction by mutableStateOf(ReducedMotionStrategy.ForceOff)
        lateinit var transition: ThemeTransitionState
        Settings.Global.putFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1.0f)

        fun diagnostics(): String {
            val merged = runCatching { composeRule.onRoot().printToString(maxDepth = 6) }
                .getOrElse { "merged-error=${it.message}" }
            val unmerged = runCatching {
                composeRule.onRoot(useUnmergedTree = true).printToString(maxDepth = 6)
            }.getOrElse { "unmerged-error=${it.message}" }
            return "store=${store.themeModeFlow().value}, composed=$composedMode, " +
                "holderHash=$holderHash, writeHash=$writeHash, readHash=$readHash, " +
                "progress=${transition.progress.value}, activeLayer=${transition.activeLayer}, " +
                "autoAdvance=${composeRule.mainClock.autoAdvance}, " +
                "testTime=${composeRule.mainClock.currentTime}ms\n" +
                "MERGED:\n$merged\nUNMERGED:\n$unmerged"
        }

        try {
            composeRule.setContent {
                readHash = System.identityHashCode(store)
                val themeMode by store.themeModeFlow().collectAsState()
                composedMode = themeMode
                MotionTheme(theme = MotionTheme(reduction = reduction)) {
                    transition = rememberThemeTransition(schemeFor(themeMode, systemDark = false))
                    MaterialTheme(colorScheme = transition.colorScheme) {
                        TerraformThemeContent(state = transition) {
                            ThemeModeProbe(themeMode)
                        }
                    }
                }
            }
            composeRule.waitForIdle()
            assertEquals(diagnostics(), ThemeMode.SYSTEM_DEFAULT, composedMode)

            composeRule.runOnIdle {
                writeHash = System.identityHashCode(store)
                store.setThemeMode(ThemeMode.URBAN)
            }
            composeRule.mainClock.advanceTimeByFrame()
            composeRule.mainClock.advanceTimeByFrame()
            val revealStartedAt = composeRule.mainClock.currentTime

            // Primitive identity must arrive before any animation assertion.
            assertEquals(diagnostics(), ThemeMode.URBAN, store.themeModeFlow().value)
            assertEquals(diagnostics(), ThemeMode.URBAN, composedMode)
            assertTrue(
                diagnostics(),
                composeRule.onAllNodesWithText("theme-probe:URBAN").fetchSemanticsNodes().isNotEmpty(),
            )
            assertEquals(diagnostics(), 0.0f, transition.progress.value, 0.0f)

            composeRule.mainClock.advanceTimeBy(500)
            val halfway = transition.progress.value
            val elapsedFraction = ((composeRule.mainClock.currentTime - revealStartedAt).toFloat() /
                MotionDuration.THEME_SWITCH.toFloat()).coerceIn(0.0f, 1.0f)
            val expectedHalfway = MotionEasing.standard.transform(elapsedFraction)
            assertEquals(diagnostics(), expectedHalfway, halfway, 0.001f)
            assertEquals(diagnostics(), ThemeMode.URBAN, composedMode)

            composeRule.mainClock.advanceTimeBy(500)
            assertEquals(diagnostics(), 1.0f, transition.progress.value, 0.0f)
            assertEquals(diagnostics(), ThemeMode.URBAN, composedMode)

            // Actual system scale 0: the next primitive id and final state are immediate.
            composeRule.runOnIdle {
                Settings.Global.putFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0.0f)
                reduction = ReducedMotionStrategy.System
                writeHash = System.identityHashCode(store)
                store.setThemeMode(ThemeMode.SYSTEM_DEFAULT)
            }
            composeRule.mainClock.advanceTimeByFrame()
            composeRule.mainClock.advanceTimeByFrame()
            assertEquals(diagnostics(), ThemeMode.SYSTEM_DEFAULT, composedMode)
            assertEquals(diagnostics(), 1.0f, transition.progress.value, 0.0f)
        } finally {
            Settings.Global.putFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1.0f)
        }
    }

    private class InMemorySettingsStorage : SettingsStorage {
        private val values = mutableMapOf<String, Any>()

        override fun getBoolean(key: String, defaultValue: Boolean): Boolean =
            values[key] as? Boolean ?: defaultValue

        override fun getInt(key: String, defaultValue: Int): Int =
            values[key] as? Int ?: defaultValue

        override fun getString(key: String, defaultValue: String): String =
            values[key] as? String ?: defaultValue

        override fun put(key: String, value: Any) {
            values[key] = value
        }

        override fun contains(key: String): Boolean = values.containsKey(key)
    }
}

@Composable
private fun ThemeModeProbe(mode: ThemeMode) {
    Text("theme-probe:${mode.name}")
}
