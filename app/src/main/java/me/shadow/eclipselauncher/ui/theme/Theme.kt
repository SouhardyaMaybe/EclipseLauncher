/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 */
@file:OptIn(ExperimentalTextApi::class)

package me.shadow.eclipselauncher.ui.theme

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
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
import me.shadow.eclipselauncher.ui.motion.MotionTheme
import me.shadow.eclipselauncher.ui.motion.ReducedMotionStrategy
import me.shadow.eclipselauncher.ui.motion.isReducedMotion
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
 * Eclipse dark palette — pure black canvas with deep blue primary. Neither
 * violet nor purple.
 */
private val EclipseDarkColorScheme = darkColorScheme(
    primary = Color(0xFF1565C0),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF0D47A1),
    onPrimaryContainer = Color(0xFFFFFFFF),
    secondary = Color(0xFF64B5F6),
    onSecondary = Color(0xFF000000),
    secondaryContainer = Color(0xFF121212),
    onSecondaryContainer = Color(0xFFBBBBBB),
    tertiary = Color(0xFF64B5F6),
    onTertiary = Color(0xFF000000),
    tertiaryContainer = Color(0xFF121212),
    onTertiaryContainer = Color(0xFF64B5F6),
    background = Color(0xFF000000),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF121212),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF1E1E1E),
    onSurfaceVariant = Color(0xFFBBBBBB),
    surfaceTint = Color(0xFF1565C0),
    outline = Color(0xFF2C2C2C),
    outlineVariant = Color(0xFF3A3A3A),
    error = Color(0xFFFF8A80),
    onError = Color(0xFF000000),
    errorContainer = Color(0xFFC93636),
    onErrorContainer = Color(0xFFFFFFFF),
    scrim = Color.Black,
)

/**
 * Eclipse light palette — white canvas with deep blue primary.
 */
private val EclipseLightColorScheme = lightColorScheme(
    primary = Color(0xFF1565C0),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE3F2FD),
    onPrimaryContainer = Color(0xFF003366),
    secondary = Color(0xFF64B5F6),
    onSecondary = Color(0xFF000000),
    secondaryContainer = Color(0xFFE3F2FD),
    onSecondaryContainer = Color(0xFF000000),
    tertiary = Color(0xFF64B5F6),
    onTertiary = Color(0xFF000000),
    tertiaryContainer = Color(0xFFE3F2FD),
    onTertiaryContainer = Color(0xFF000000),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF000000),
    surface = Color(0xFFF5F5F5),
    onSurface = Color(0xFF000000),
    surfaceVariant = Color(0xFFE0E0E0),
    onSurfaceVariant = Color(0xFF424242),
    surfaceTint = Color(0xFF1565C0),
    outline = Color(0xFFBDBDBD),
    outlineVariant = Color(0xFFCFD8DC),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFFB3261E),
    scrim = Color.Black,
)

/**
 * Urban theme — copied from Zalith Launcher 2's urbanAsh palette.
 * Dark variant uses dark gray surfaces; light variant uses light gray surfaces.
 */
private val UrbanDarkColorScheme = darkColorScheme(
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
    outline = Color(0xFF8E9192),
    outlineVariant = Color(0xFF444748),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    scrim = Color.Black,
)

private val UrbanLightColorScheme = lightColorScheme(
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
    outline = Color(0xFF747878),
    outlineVariant = Color(0xFFC4C7C7),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    scrim = Color.Black,
)

/** Returns true when the system is currently in dark mode. */
private fun isSystemDarkMode(context: Context): Boolean {
    val uiMode = context.resources.configuration.uiMode
    return (uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
}

/**
 * Resolves the active color scheme for [themeMode].
 *
 * - DYNAMIC: Material You wallpaper-derived colors on Android 12+, falling back
 *   to the matching static scheme on older versions.
 * - URBAN: the fixed dark/gray palette copied from Zalith Launcher 2.
 */
private fun eclipseColorScheme(context: Context, themeMode: ThemeMode): androidx.compose.material3.ColorScheme =
    when (themeMode) {
        ThemeMode.DYNAMIC -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (isSystemDarkMode(context)) dynamicDarkColorScheme(context)
                else dynamicLightColorScheme(context)
            } else if (isSystemDarkMode(context)) EclipseDarkColorScheme
            else EclipseLightColorScheme
        }
        ThemeMode.URBAN -> {
            if (isSystemDarkMode(context)) UrbanDarkColorScheme
            else UrbanLightColorScheme
        }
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

/** Interpolates every Material 3 color role so no part of the scheme jumps. */
internal fun lerpColorScheme(
    start: ColorScheme,
    target: ColorScheme,
    fraction: Float,
): ColorScheme {
    val progress = fraction.coerceIn(0f, 1f)
    fun color(startValue: Color, targetValue: Color): Color =
        lerp(startValue, targetValue, progress)

    return target.copy(
        primary = color(start.primary, target.primary),
        onPrimary = color(start.onPrimary, target.onPrimary),
        primaryContainer = color(start.primaryContainer, target.primaryContainer),
        onPrimaryContainer = color(start.onPrimaryContainer, target.onPrimaryContainer),
        inversePrimary = color(start.inversePrimary, target.inversePrimary),
        secondary = color(start.secondary, target.secondary),
        onSecondary = color(start.onSecondary, target.onSecondary),
        secondaryContainer = color(start.secondaryContainer, target.secondaryContainer),
        onSecondaryContainer = color(start.onSecondaryContainer, target.onSecondaryContainer),
        tertiary = color(start.tertiary, target.tertiary),
        onTertiary = color(start.onTertiary, target.onTertiary),
        tertiaryContainer = color(start.tertiaryContainer, target.tertiaryContainer),
        onTertiaryContainer = color(start.onTertiaryContainer, target.onTertiaryContainer),
        background = color(start.background, target.background),
        onBackground = color(start.onBackground, target.onBackground),
        surface = color(start.surface, target.surface),
        onSurface = color(start.onSurface, target.onSurface),
        surfaceVariant = color(start.surfaceVariant, target.surfaceVariant),
        onSurfaceVariant = color(start.onSurfaceVariant, target.onSurfaceVariant),
        surfaceTint = color(start.surfaceTint, target.surfaceTint),
        inverseSurface = color(start.inverseSurface, target.inverseSurface),
        inverseOnSurface = color(start.inverseOnSurface, target.inverseOnSurface),
        error = color(start.error, target.error),
        onError = color(start.onError, target.onError),
        errorContainer = color(start.errorContainer, target.errorContainer),
        onErrorContainer = color(start.onErrorContainer, target.onErrorContainer),
        outline = color(start.outline, target.outline),
        outlineVariant = color(start.outlineVariant, target.outlineVariant),
        scrim = color(start.scrim, target.scrim),
        surfaceBright = color(start.surfaceBright, target.surfaceBright),
        surfaceDim = color(start.surfaceDim, target.surfaceDim),
        surfaceContainer = color(start.surfaceContainer, target.surfaceContainer),
        surfaceContainerHigh = color(start.surfaceContainerHigh, target.surfaceContainerHigh),
        surfaceContainerHighest = color(start.surfaceContainerHighest, target.surfaceContainerHighest),
        surfaceContainerLow = color(start.surfaceContainerLow, target.surfaceContainerLow),
        surfaceContainerLowest = color(start.surfaceContainerLowest, target.surfaceContainerLowest),
        primaryFixed = color(start.primaryFixed, target.primaryFixed),
        primaryFixedDim = color(start.primaryFixedDim, target.primaryFixedDim),
        onPrimaryFixed = color(start.onPrimaryFixed, target.onPrimaryFixed),
        onPrimaryFixedVariant = color(start.onPrimaryFixedVariant, target.onPrimaryFixedVariant),
        secondaryFixed = color(start.secondaryFixed, target.secondaryFixed),
        secondaryFixedDim = color(start.secondaryFixedDim, target.secondaryFixedDim),
        onSecondaryFixed = color(start.onSecondaryFixed, target.onSecondaryFixed),
        onSecondaryFixedVariant = color(start.onSecondaryFixedVariant, target.onSecondaryFixedVariant),
        tertiaryFixed = color(start.tertiaryFixed, target.tertiaryFixed),
        tertiaryFixedDim = color(start.tertiaryFixedDim, target.tertiaryFixedDim),
        onTertiaryFixed = color(start.onTertiaryFixed, target.onTertiaryFixed),
        onTertiaryFixedVariant = color(start.onTertiaryFixedVariant, target.onTertiaryFixedVariant),
    )
}

@Composable
private fun animateColorScheme(target: ColorScheme): ColorScheme {
    var start by remember { mutableStateOf(target) }
    var current by remember { mutableStateOf(target) }
    val progress = remember { Animatable(1f) }

    // Use motion token for theme switch duration
    val themeSwitchDuration = rememberMotionTheme().durations.get(
        me.shadow.eclipselauncher.ui.motion.DurationRole.PageTransition
    )

    LaunchedEffect(target) {
        // Resume from the latest intermediate colors if selection changes mid-animation.
        start = current
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = if (isReducedMotion()) {
                me.shadow.eclipselauncher.ui.motion.ReducedMotionFallbacks.snap
            } else {
                tween(durationMillis = themeSwitchDuration, easing = FastOutSlowInEasing)
            },
        ) {
            current = lerpColorScheme(start, target, this.value)
        }
        current = target
    }
    return current
}

@Composable
fun EclipseTheme(
    themeMode: ThemeMode = ThemeMode.DYNAMIC,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val targetScheme = remember(themeMode, configuration) {
        eclipseColorScheme(context, themeMode)
    }

    // Detect system reduced motion and create motion theme
    val systemReducedMotion = rememberReducedMotion()
    val motionTheme = MotionTheme.fromMaterial3()

    MotionTheme(
        theme = motionTheme,
        reducedMotion = systemReducedMotion,
    ) {
        MaterialTheme(
            colorScheme = animateColorScheme(targetScheme),
            typography = EclipseTypography,
            shapes = EclipseShapes,
            content = content,
        )
    }
}

/**
 * Reads the system animator duration scale to determine if reduced motion
 * should be applied. Returns true when animations are disabled in Accessibility.
 */
@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current

    // Check system setting via configuration (API 26+) and Settings.Global fallback
    val configScale = configuration.animatorDurationScale
    val systemScale = if (configScale > 0f) {
        configScale
    } else {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1.0f,
        )
    }

    return systemScale == 0f
}
