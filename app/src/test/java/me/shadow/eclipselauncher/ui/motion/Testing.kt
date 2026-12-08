/* Compose-test helpers for deterministic reduced-motion states. */
package me.shadow.eclipselauncher.ui.motion

import androidx.compose.runtime.Composable

object TestMotionTheme {
    val reduced = MotionTheme(reduction = ReducedMotionStrategy.ForceOn)
}

@Composable
fun TestMotionThemeProvider(
    theme: MotionTheme = TestMotionTheme.reduced,
    content: @Composable () -> Unit,
) {
    MotionTheme(
        theme = theme,
        reducedMotion = shouldReduceMotion(theme.reduction, 1.0f),
        content = content,
    )
}
