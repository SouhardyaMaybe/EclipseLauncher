/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 */
@file:OptIn(ExperimentalTextApi::class)

package me.shadow.eclipselauncher.ui.theme

import android.content.Context
import android.content.res.Configuration
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.LocalIndication
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import me.shadow.eclipselauncher.R
import me.shadow.eclipselauncher.data.ThemeMode
import me.shadow.eclipselauncher.ui.motion.rememberLivelyIndication
import me.shadow.eclipselauncher.ui.motion.MotionTheme
import me.shadow.eclipselauncher.ui.motion.rememberReducedMotion

/**
 * Geist — Vercel's minimal grotesque (OFL 1.1) — is the whole UI's face. It
 * ships as a single variable font with a weight axis, so each weight the type
 * scale asks for is a real instance on that axis rather than the platform's
 * synthetic bold.
 */
private val EclipseFontFamily: FontFamily by lazy {
    fun variation(weight: Int) = FontVariation.Settings(FontVariation.weight(weight))
    FontFamily(
        Font(R.font.geist, weight = FontWeight.Normal, variationSettings = variation(400)),
        Font(R.font.geist, weight = FontWeight.Medium, variationSettings = variation(500)),
        Font(R.font.geist, weight = FontWeight.SemiBold, variationSettings = variation(600)),
        Font(R.font.geist, weight = FontWeight.Bold, variationSettings = variation(700)),
    )
}

/**
 * Light is Urban ash in daylight: warm porcelain surfaces, graphite accents,
 * and explicit roles for every M3 container. Not a photo-negative dark theme.
 */
internal val EclipseLightColorScheme = lightColorScheme(
    primary = Color(0xFF5E5E5F),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFAEAEAE),
    onPrimaryContainer = Color(0xFF222324),
    secondary = Color(0xFF5F5E5E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE8E6E5),
    onSecondaryContainer = Color(0xFF4A4A4A),
    tertiary = Color(0xFF615D5F),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFB2ADAF),
    onTertiaryContainer = Color(0xFF252324),
    background = Color(0xFFFCF8F8),
    onBackground = Color(0xFF1C1B1B),
    surface = Color(0xFFFCF8F8),
    onSurface = Color(0xFF1C1B1B),
    surfaceVariant = Color(0xFFE0E3E3),
    onSurfaceVariant = Color(0xFF444748),
    surfaceTint = Color(0xFF5E5E5F),
    inverseSurface = Color(0xFF313030),
    inverseOnSurface = Color(0xFFF4EFEF),
    inversePrimary = Color(0xFFC7C6C6),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    outline = Color(0xFF747878),
    outlineVariant = Color(0xFFC4C7C7),
    scrim = Color.Black,
    surfaceBright = Color(0xFFFCF8F8),
    surfaceDim = Color(0xFFDCD8D8),
    surfaceContainer = Color(0xFFF0ECEC),
    surfaceContainerHigh = Color(0xFFEBE7E7),
    surfaceContainerHighest = Color(0xFFE5E1E1),
    surfaceContainerLow = Color(0xFFF6F2F2),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    primaryFixed = Color(0xFFE5E2E1),
    primaryFixedDim = Color(0xFFC7C6C6),
    onPrimaryFixed = Color(0xFF1C1B1B),
    onPrimaryFixedVariant = Color(0xFF3B3B3C),
    secondaryFixed = Color(0xFFE8E6E5),
    secondaryFixedDim = Color(0xFFC8C6C6),
    onSecondaryFixed = Color(0xFF1C1B1B),
    onSecondaryFixedVariant = Color(0xFF403F40),
    tertiaryFixed = Color(0xFFEAE2E6),
    tertiaryFixedDim = Color(0xFFCBC5C7),
    onTertiaryFixed = Color(0xFF252324),
    onTertiaryFixedVariant = Color(0xFF403A3E),
)

/** Urban is the fixed dark theme, based on Zalith Launcher 2's urbanAsh palette. */
internal val UrbanDarkColorScheme = darkColorScheme(
    primary = Color(0xFFC7C6C6),
    onPrimary = Color(0xFF2F3131),
    primaryContainer = Color(0xFF9B9B9B),
    onPrimaryContainer = Color(0xFF0B0C0D),
    secondary = Color(0xFFC8C6C6),
    onSecondary = Color(0xFF303030),
    secondaryContainer = Color(0xFF3D3D3D),
    onSecondaryContainer = Color(0xFFD3D0D0),
    tertiary = Color(0xFFCBC5C7),
    onTertiary = Color(0xFF323031),
    tertiaryContainer = Color(0xFFA09B9D),
    onTertiaryContainer = Color(0xFF0F0D0F),
    background = Color(0xFF141313),
    onBackground = Color(0xFFE5E2E1),
    surface = Color(0xFF141313),
    onSurface = Color(0xFFE5E2E1),
    surfaceVariant = Color(0xFF444748),
    onSurfaceVariant = Color(0xFFC4C7C7),
    surfaceTint = Color(0xFFC7C6C6),
    inverseSurface = Color(0xFFE5E2E1),
    inverseOnSurface = Color(0xFF323030),
    inversePrimary = Color(0xFF5E5E5F),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    outline = Color(0xFF8E9192),
    outlineVariant = Color(0xFF444748),
    scrim = Color.Black,
    surfaceBright = Color(0xFF3A3838),
    surfaceDim = Color(0xFF141313),
    surfaceContainer = Color(0xFF201F1F),
    surfaceContainerHigh = Color(0xFF2B2929),
    surfaceContainerHighest = Color(0xFF363434),
    surfaceContainerLow = Color(0xFF1C1B1B),
    surfaceContainerLowest = Color(0xFF0E0D0D),
    primaryFixed = Color(0xFFE5E2E1),
    primaryFixedDim = Color(0xFFC7C6C6),
    onPrimaryFixed = Color(0xFF1C1B1B),
    onPrimaryFixedVariant = Color(0xFF3B3B3C),
    secondaryFixed = Color(0xFFE8E6E5),
    secondaryFixedDim = Color(0xFFC8C6C6),
    onSecondaryFixed = Color(0xFF1C1B1B),
    onSecondaryFixedVariant = Color(0xFF403F40),
    tertiaryFixed = Color(0xFFEAE2E6),
    tertiaryFixedDim = Color(0xFFCBC5C7),
    onTertiaryFixed = Color(0xFF252324),
    onTertiaryFixedVariant = Color(0xFF403A3E),
)

/** Returns true when the system is currently in dark mode. */
internal fun isSystemDarkMode(context: Context): Boolean {
    val uiMode = context.resources.configuration.uiMode
    return (uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
}

/** Explicit choices stay put; only System default consults the phone's night mode. */
internal fun schemeFor(
    themeMode: ThemeMode,
    systemDark: Boolean,
): ColorScheme = when (themeMode) {
    ThemeMode.SYSTEM_DEFAULT -> if (systemDark) UrbanDarkColorScheme else EclipseLightColorScheme
    ThemeMode.LIGHT -> EclipseLightColorScheme
    ThemeMode.URBAN -> UrbanDarkColorScheme
}

/**
 * Material 3's default type scale with Geist applied to every text style.
 * Geist is a tight, precise grotesque with a small x-height relative to the
 * old pixel face, so M3's stock sizes read correctly without adjustment.
 */
private val EclipseTypography: Typography by lazy {
    val defaults = Typography()
    fun withFont(style: TextStyle): TextStyle =
        style.copy(fontFamily = EclipseFontFamily)
    Typography(
        displayLarge = withFont(defaults.displayLarge),
        displayMedium = withFont(defaults.displayMedium),
        displaySmall = withFont(defaults.displaySmall),
        headlineLarge = withFont(defaults.headlineLarge),
        headlineMedium = withFont(defaults.headlineMedium),
        headlineSmall = withFont(defaults.headlineSmall),
        titleLarge = withFont(defaults.titleLarge),
        titleMedium = withFont(defaults.titleMedium),
        titleSmall = withFont(defaults.titleSmall),
        bodyLarge = withFont(defaults.bodyLarge),
        bodyMedium = withFont(defaults.bodyMedium),
        bodySmall = withFont(defaults.bodySmall),
        labelLarge = withFont(defaults.labelLarge),
        labelMedium = withFont(defaults.labelMedium),
        labelSmall = withFont(defaults.labelSmall),
    )
}

@Composable
fun EclipseTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM_DEFAULT,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val targetScheme = remember(themeMode, configuration) {
        schemeFor(themeMode, isSystemDarkMode(context))
    }
    val motionTheme = MotionTheme()
    val systemReducedMotion = rememberReducedMotion()

    MotionTheme(
        theme = motionTheme,
        reducedMotion = systemReducedMotion,
    ) {
        val transition = rememberThemeTransition(targetScheme)
        CompositionLocalProvider(LocalIndication provides rememberLivelyIndication()) {
            MaterialTheme(
                colorScheme = transition.colorScheme,
                typography = EclipseTypography,
                shapes = EclipseShapes,
                motionScheme = motionTheme.scheme,
            ) {
                TerraformThemeContent(state = transition, content = content)
            }
        }
    }
}
