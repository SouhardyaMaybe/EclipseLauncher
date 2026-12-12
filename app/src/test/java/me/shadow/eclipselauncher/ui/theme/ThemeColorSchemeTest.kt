/* Pure JVM tests for ThemeMode -> exact Material 3 color scheme mapping. */
package me.shadow.eclipselauncher.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import me.shadow.eclipselauncher.data.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeColorSchemeTest {

    @Test
    fun dynamicLightUsesEclipseLightScheme() {
        assertExactScheme(EclipseLightColorScheme, schemeFor(ThemeMode.DYNAMIC, systemDark = false))
    }

    @Test
    fun dynamicDarkUsesEclipseDarkScheme() {
        assertExactScheme(EclipseDarkColorScheme, schemeFor(ThemeMode.DYNAMIC, systemDark = true))
    }

    @Test
    fun urbanLightUsesUrbanLightScheme() {
        assertExactScheme(UrbanLightColorScheme, schemeFor(ThemeMode.URBAN, systemDark = false))
    }

    @Test
    fun urbanDarkUsesUrbanDarkScheme() {
        assertExactScheme(UrbanDarkColorScheme, schemeFor(ThemeMode.URBAN, systemDark = true))
    }

    @Test
    fun dynamicOverrideUsesSuppliedWallpaperScheme() {
        val dynamic = lightColorScheme()
        assertExactScheme(
            dynamic,
            schemeFor(ThemeMode.DYNAMIC, systemDark = true, dynamicScheme = dynamic, apiLevel = 31),
        )
    }

    @Test
    fun systemDynamicSchemeWinsOverWallpaperFallback() {
        val system = lightColorScheme()
        val wallpaper = schemeFromSeed(Color.Red, systemDark = false)
        assertExactScheme(
            system,
            schemeFor(ThemeMode.DYNAMIC, false, system, wallpaper, apiLevel = 31),
        )
    }

    @Test
    fun unchangedSystemAccentsUseWallpaperSeedFallback() {
        val wallpaper = schemeFromSeed(Color.Red, systemDark = false)
        assertExactScheme(
            wallpaper,
            schemeFor(ThemeMode.DYNAMIC, false, null, wallpaper, apiLevel = 30),
        )
    }

    @Test
    fun preWallpaperApiUsesStaticFallback() {
        val wallpaper = schemeFromSeed(Color.Red, systemDark = false)
        assertExactScheme(
            EclipseLightColorScheme,
            schemeFor(ThemeMode.DYNAMIC, false, null, wallpaper, apiLevel = 26),
        )
    }

    @Test
    fun seedSchemeUsesReadableAccentContrast() {
        assertEquals(Color.Black, schemeFromSeed(Color.White, systemDark = true).onPrimary)
        assertEquals(Color.White, schemeFromSeed(Color.Black, systemDark = false).onPrimary)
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
