/* Tests for complete Material 3 color-scheme interpolation. */
package me.shadow.eclipselauncher.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.lerp
import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeColorSchemeTest {
    private val start = lightColorScheme()
    private val target = darkColorScheme()

    @Test
    fun midpointInterpolatesEveryColorRole() {
        assertInterpolated(0.5f)
    }

    @Test
    fun endpointsMatchTheirExactSchemes() {
        assertInterpolated(0.0f)
        assertInterpolated(1.0f)
    }

    private fun assertInterpolated(fraction: Float) {
        val actual = lerpColorScheme(start, target, fraction)
        val checks = listOf(
            "primary" to Pair(lerp(start.primary, target.primary, fraction), actual.primary),
            "onPrimary" to Pair(lerp(start.onPrimary, target.onPrimary, fraction), actual.onPrimary),
            "primaryContainer" to Pair(lerp(start.primaryContainer, target.primaryContainer, fraction), actual.primaryContainer),
            "onPrimaryContainer" to Pair(lerp(start.onPrimaryContainer, target.onPrimaryContainer, fraction), actual.onPrimaryContainer),
            "inversePrimary" to Pair(lerp(start.inversePrimary, target.inversePrimary, fraction), actual.inversePrimary),
            "secondary" to Pair(lerp(start.secondary, target.secondary, fraction), actual.secondary),
            "onSecondary" to Pair(lerp(start.onSecondary, target.onSecondary, fraction), actual.onSecondary),
            "secondaryContainer" to Pair(lerp(start.secondaryContainer, target.secondaryContainer, fraction), actual.secondaryContainer),
            "onSecondaryContainer" to Pair(lerp(start.onSecondaryContainer, target.onSecondaryContainer, fraction), actual.onSecondaryContainer),
            "tertiary" to Pair(lerp(start.tertiary, target.tertiary, fraction), actual.tertiary),
            "onTertiary" to Pair(lerp(start.onTertiary, target.onTertiary, fraction), actual.onTertiary),
            "tertiaryContainer" to Pair(lerp(start.tertiaryContainer, target.tertiaryContainer, fraction), actual.tertiaryContainer),
            "onTertiaryContainer" to Pair(lerp(start.onTertiaryContainer, target.onTertiaryContainer, fraction), actual.onTertiaryContainer),
            "background" to Pair(lerp(start.background, target.background, fraction), actual.background),
            "onBackground" to Pair(lerp(start.onBackground, target.onBackground, fraction), actual.onBackground),
            "surface" to Pair(lerp(start.surface, target.surface, fraction), actual.surface),
            "onSurface" to Pair(lerp(start.onSurface, target.onSurface, fraction), actual.onSurface),
            "surfaceVariant" to Pair(lerp(start.surfaceVariant, target.surfaceVariant, fraction), actual.surfaceVariant),
            "onSurfaceVariant" to Pair(lerp(start.onSurfaceVariant, target.onSurfaceVariant, fraction), actual.onSurfaceVariant),
            "surfaceTint" to Pair(lerp(start.surfaceTint, target.surfaceTint, fraction), actual.surfaceTint),
            "inverseSurface" to Pair(lerp(start.inverseSurface, target.inverseSurface, fraction), actual.inverseSurface),
            "inverseOnSurface" to Pair(lerp(start.inverseOnSurface, target.inverseOnSurface, fraction), actual.inverseOnSurface),
            "error" to Pair(lerp(start.error, target.error, fraction), actual.error),
            "onError" to Pair(lerp(start.onError, target.onError, fraction), actual.onError),
            "errorContainer" to Pair(lerp(start.errorContainer, target.errorContainer, fraction), actual.errorContainer),
            "onErrorContainer" to Pair(lerp(start.onErrorContainer, target.onErrorContainer, fraction), actual.onErrorContainer),
            "outline" to Pair(lerp(start.outline, target.outline, fraction), actual.outline),
            "outlineVariant" to Pair(lerp(start.outlineVariant, target.outlineVariant, fraction), actual.outlineVariant),
            "scrim" to Pair(lerp(start.scrim, target.scrim, fraction), actual.scrim),
            "surfaceBright" to Pair(lerp(start.surfaceBright, target.surfaceBright, fraction), actual.surfaceBright),
            "surfaceDim" to Pair(lerp(start.surfaceDim, target.surfaceDim, fraction), actual.surfaceDim),
            "surfaceContainer" to Pair(lerp(start.surfaceContainer, target.surfaceContainer, fraction), actual.surfaceContainer),
            "surfaceContainerHigh" to Pair(lerp(start.surfaceContainerHigh, target.surfaceContainerHigh, fraction), actual.surfaceContainerHigh),
            "surfaceContainerHighest" to Pair(lerp(start.surfaceContainerHighest, target.surfaceContainerHighest, fraction), actual.surfaceContainerHighest),
            "surfaceContainerLow" to Pair(lerp(start.surfaceContainerLow, target.surfaceContainerLow, fraction), actual.surfaceContainerLow),
            "surfaceContainerLowest" to Pair(lerp(start.surfaceContainerLowest, target.surfaceContainerLowest, fraction), actual.surfaceContainerLowest),
            "primaryFixed" to Pair(lerp(start.primaryFixed, target.primaryFixed, fraction), actual.primaryFixed),
            "primaryFixedDim" to Pair(lerp(start.primaryFixedDim, target.primaryFixedDim, fraction), actual.primaryFixedDim),
            "onPrimaryFixed" to Pair(lerp(start.onPrimaryFixed, target.onPrimaryFixed, fraction), actual.onPrimaryFixed),
            "onPrimaryFixedVariant" to Pair(lerp(start.onPrimaryFixedVariant, target.onPrimaryFixedVariant, fraction), actual.onPrimaryFixedVariant),
            "secondaryFixed" to Pair(lerp(start.secondaryFixed, target.secondaryFixed, fraction), actual.secondaryFixed),
            "secondaryFixedDim" to Pair(lerp(start.secondaryFixedDim, target.secondaryFixedDim, fraction), actual.secondaryFixedDim),
            "onSecondaryFixed" to Pair(lerp(start.onSecondaryFixed, target.onSecondaryFixed, fraction), actual.onSecondaryFixed),
            "onSecondaryFixedVariant" to Pair(lerp(start.onSecondaryFixedVariant, target.onSecondaryFixedVariant, fraction), actual.onSecondaryFixedVariant),
            "tertiaryFixed" to Pair(lerp(start.tertiaryFixed, target.tertiaryFixed, fraction), actual.tertiaryFixed),
            "tertiaryFixedDim" to Pair(lerp(start.tertiaryFixedDim, target.tertiaryFixedDim, fraction), actual.tertiaryFixedDim),
            "onTertiaryFixed" to Pair(lerp(start.onTertiaryFixed, target.onTertiaryFixed, fraction), actual.onTertiaryFixed),
            "onTertiaryFixedVariant" to Pair(lerp(start.onTertiaryFixedVariant, target.onTertiaryFixedVariant, fraction), actual.onTertiaryFixedVariant),
        )
        assertEquals("color role count", 47, checks.size)
        checks.forEach { (name, values) ->
            assertEquals("$name at fraction $fraction", values.first, values.second)
        }
    }
}
