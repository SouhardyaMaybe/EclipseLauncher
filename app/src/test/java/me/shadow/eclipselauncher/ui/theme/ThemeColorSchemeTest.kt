/* Tests for exact Material 3 color schemes before and during circular reveal. */
package me.shadow.eclipselauncher.ui.theme

import android.app.Application
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import me.shadow.eclipselauncher.ui.motion.MotionTheme
import me.shadow.eclipselauncher.ui.motion.ReducedMotionStrategy
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class ThemeColorSchemeTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val start = lightColorScheme()
    private val target = darkColorScheme()

    @Test
    fun initialSchemeIsExactBeforeReveal() {
        val state = ThemeTransitionState(start)
        assertEquals(1.0f, state.progress.value, 0.0f)
        assertExactScheme(start, state.colorScheme)
    }

    @Test
    fun selectedSchemeIsExactForEveryRoleDuringReveal() {
        composeRule.mainClock.autoAdvance = false
        var selected by mutableStateOf(start)
        lateinit var state: ThemeTransitionState
        composeRule.setContent {
            MotionTheme(theme = MotionTheme(reduction = ReducedMotionStrategy.ForceOn)) {
                state = rememberThemeTransition(selected)
            }
        }
        composeRule.waitForIdle()

        selected = target
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 1_000) {
            state.colorScheme === target && state.progress.value == 1.0f
        }
        assertEquals(1.0f, state.progress.value, 0.0f)
        assertExactScheme(target, state.colorScheme)
    }

    private fun assertExactScheme(expected: ColorScheme, actual: ColorScheme) {
        val checks = listOf(
            "primary" to Pair(expected.primary, actual.primary),
            "onPrimary" to Pair(expected.onPrimary, actual.onPrimary),
            "primaryContainer" to Pair(expected.primaryContainer, actual.primaryContainer),
            "onPrimaryContainer" to Pair(expected.onPrimaryContainer, actual.onPrimaryContainer),
            "inversePrimary" to Pair(expected.inversePrimary, actual.inversePrimary),
            "secondary" to Pair(expected.secondary, actual.secondary),
            "onSecondary" to Pair(expected.onSecondary, actual.onSecondary),
            "secondaryContainer" to Pair(expected.secondaryContainer, actual.secondaryContainer),
            "onSecondaryContainer" to Pair(expected.onSecondaryContainer, actual.onSecondaryContainer),
            "tertiary" to Pair(expected.tertiary, actual.tertiary),
            "onTertiary" to Pair(expected.onTertiary, actual.onTertiary),
            "tertiaryContainer" to Pair(expected.tertiaryContainer, actual.tertiaryContainer),
            "onTertiaryContainer" to Pair(expected.onTertiaryContainer, actual.onTertiaryContainer),
            "background" to Pair(expected.background, actual.background),
            "onBackground" to Pair(expected.onBackground, actual.onBackground),
            "surface" to Pair(expected.surface, actual.surface),
            "onSurface" to Pair(expected.onSurface, actual.onSurface),
            "surfaceVariant" to Pair(expected.surfaceVariant, actual.surfaceVariant),
            "onSurfaceVariant" to Pair(expected.onSurfaceVariant, actual.onSurfaceVariant),
            "surfaceTint" to Pair(expected.surfaceTint, actual.surfaceTint),
            "inverseSurface" to Pair(expected.inverseSurface, actual.inverseSurface),
            "inverseOnSurface" to Pair(expected.inverseOnSurface, actual.inverseOnSurface),
            "error" to Pair(expected.error, actual.error),
            "onError" to Pair(expected.onError, actual.onError),
            "errorContainer" to Pair(expected.errorContainer, actual.errorContainer),
            "onErrorContainer" to Pair(expected.onErrorContainer, actual.onErrorContainer),
            "outline" to Pair(expected.outline, actual.outline),
            "outlineVariant" to Pair(expected.outlineVariant, actual.outlineVariant),
            "scrim" to Pair(expected.scrim, actual.scrim),
            "surfaceBright" to Pair(expected.surfaceBright, actual.surfaceBright),
            "surfaceDim" to Pair(expected.surfaceDim, actual.surfaceDim),
            "surfaceContainer" to Pair(expected.surfaceContainer, actual.surfaceContainer),
            "surfaceContainerHigh" to Pair(expected.surfaceContainerHigh, actual.surfaceContainerHigh),
            "surfaceContainerHighest" to Pair(expected.surfaceContainerHighest, actual.surfaceContainerHighest),
            "surfaceContainerLow" to Pair(expected.surfaceContainerLow, actual.surfaceContainerLow),
            "surfaceContainerLowest" to Pair(expected.surfaceContainerLowest, actual.surfaceContainerLowest),
            "primaryFixed" to Pair(expected.primaryFixed, actual.primaryFixed),
            "primaryFixedDim" to Pair(expected.primaryFixedDim, actual.primaryFixedDim),
            "onPrimaryFixed" to Pair(expected.onPrimaryFixed, actual.onPrimaryFixed),
            "onPrimaryFixedVariant" to Pair(expected.onPrimaryFixedVariant, actual.onPrimaryFixedVariant),
            "secondaryFixed" to Pair(expected.secondaryFixed, actual.secondaryFixed),
            "secondaryFixedDim" to Pair(expected.secondaryFixedDim, actual.secondaryFixedDim),
            "onSecondaryFixed" to Pair(expected.onSecondaryFixed, actual.onSecondaryFixed),
            "onSecondaryFixedVariant" to Pair(expected.onSecondaryFixedVariant, actual.onSecondaryFixedVariant),
            "tertiaryFixed" to Pair(expected.tertiaryFixed, actual.tertiaryFixed),
            "tertiaryFixedDim" to Pair(expected.tertiaryFixedDim, actual.tertiaryFixedDim),
            "onTertiaryFixed" to Pair(expected.onTertiaryFixed, actual.onTertiaryFixed),
            "onTertiaryFixedVariant" to Pair(expected.onTertiaryFixedVariant, actual.onTertiaryFixedVariant),
        )
        assertEquals("color role count", 48, checks.size)
        checks.forEach { (name, values) ->
            assertEquals("$name must match exactly", values.first, values.second)
        }
    }
}
