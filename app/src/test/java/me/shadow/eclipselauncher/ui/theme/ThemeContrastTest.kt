package me.shadow.eclipselauncher.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

/** Stock M3 containers must not play hide-and-seek with their own text. */
class ThemeContrastTest {
    @Test
    fun lightAndUrbanTextRolesMeetWcagAa() {
        listOf(
            "Light" to EclipseLightColorScheme,
            "Urban" to UrbanDarkColorScheme,
        ).forEach { (name, scheme) ->
            scheme.textPairs().forEach { (role, colors) ->
                val ratio = contrastRatio(colors.first, colors.second)
                assertTrue("$name $role contrast was $ratio:1", ratio >= 4.5f)
            }
        }
    }

    private fun ColorScheme.textPairs(): Map<String, Pair<Color, Color>> = mapOf(
        "primary/onPrimary" to (primary to onPrimary),
        "primaryContainer/onPrimaryContainer" to (primaryContainer to onPrimaryContainer),
        "secondary/onSecondary" to (secondary to onSecondary),
        "secondaryContainer/onSecondaryContainer" to (secondaryContainer to onSecondaryContainer),
        "tertiary/onTertiary" to (tertiary to onTertiary),
        "tertiaryContainer/onTertiaryContainer" to (tertiaryContainer to onTertiaryContainer),
        "background/onBackground" to (background to onBackground),
        "surface/onSurface" to (surface to onSurface),
        "surfaceVariant/onSurfaceVariant" to (surfaceVariant to onSurfaceVariant),
        "surfaceContainerLowest/onSurface" to (surfaceContainerLowest to onSurface),
        "surfaceContainerLow/onSurface" to (surfaceContainerLow to onSurface),
        "surfaceContainer/onSurface" to (surfaceContainer to onSurface),
        "surfaceContainerHigh/onSurface" to (surfaceContainerHigh to onSurface),
        "surfaceContainerHighest/onSurface" to (surfaceContainerHighest to onSurface),
        "inverseSurface/inverseOnSurface" to (inverseSurface to inverseOnSurface),
        "error/onError" to (error to onError),
        "errorContainer/onErrorContainer" to (errorContainer to onErrorContainer),
        "primaryFixed/onPrimaryFixed" to (primaryFixed to onPrimaryFixed),
        "primaryFixedDim/onPrimaryFixed" to (primaryFixedDim to onPrimaryFixed),
        "primaryFixed/onPrimaryFixedVariant" to (primaryFixed to onPrimaryFixedVariant),
        "primaryFixedDim/onPrimaryFixedVariant" to (primaryFixedDim to onPrimaryFixedVariant),
        "secondaryFixed/onSecondaryFixed" to (secondaryFixed to onSecondaryFixed),
        "secondaryFixedDim/onSecondaryFixed" to (secondaryFixedDim to onSecondaryFixed),
        "secondaryFixed/onSecondaryFixedVariant" to (secondaryFixed to onSecondaryFixedVariant),
        "secondaryFixedDim/onSecondaryFixedVariant" to (secondaryFixedDim to onSecondaryFixedVariant),
        "tertiaryFixed/onTertiaryFixed" to (tertiaryFixed to onTertiaryFixed),
        "tertiaryFixedDim/onTertiaryFixed" to (tertiaryFixedDim to onTertiaryFixed),
        "tertiaryFixed/onTertiaryFixedVariant" to (tertiaryFixed to onTertiaryFixedVariant),
        "tertiaryFixedDim/onTertiaryFixedVariant" to (tertiaryFixedDim to onTertiaryFixedVariant),
    )

    private fun contrastRatio(first: Color, second: Color): Float {
        val lighter = maxOf(first.luminance(), second.luminance())
        val darker = minOf(first.luminance(), second.luminance())
        return (lighter + 0.05f) / (darker + 0.05f)
    }
}
