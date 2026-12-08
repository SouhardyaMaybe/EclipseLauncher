/* Pure JVM verification for tokens, role resolution, and override precedence. */
package me.shadow.eclipselauncher.ui.motion

import androidx.compose.animation.core.SnapSpec
import androidx.compose.animation.core.TweenSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MotionThemeTest {
    @Test
    fun semanticDurationsResolveFromTokens() {
        val durations = MotionDurations()

        assertEquals(MotionDuration.THEME_SWITCH, durations.get(DurationRole.ThemeSwitch))
        assertEquals(MotionDuration.STAGGER_ITEM, durations.get(DurationRole.StaggerItem))
        assertEquals(MotionDuration.STAGGER_CAP, durations.get(DurationRole.StaggerCap))
        assertEquals(MotionDuration.AUTO_ROTATION, durations.get(DurationRole.AutoRotation))
    }

    @Test
    fun springRolesResolveFromRealComposeConstants() {
        val springs = MotionSprings()

        assertEquals(MotionSpring.press, springs.get(SpringRole.Press))
        assertEquals(MotionSpring.expand, springs.get(SpringRole.Expand))
        assertEquals(MotionSpring.settle, springs.get(SpringRole.Settle))
        assertEquals(MotionSpring.emphasized, springs.get(SpringRole.Emphasized))
    }

    @Test
    fun overridesComposeWithoutMutatingTheParent() {
        val parent = MotionTheme()
        val subtree = parent.copy(speedScale = 2.0f)
        val perCall = subtree.withOverrides(
            MotionValues(distances = MotionDistances(pressScale = 0.90f)),
        )

        assertEquals(1.0f, parent.speedScale, 0.0001f)
        assertEquals(2.0f, perCall.speedScale, 0.0001f)
        assertEquals(0.90f, perCall.distances.pressScale, 0.0001f)
        assertEquals(parent.scheme, perCall.scheme)
        assertEquals(parent.durations, perCall.durations)
    }

    @Test
    fun roleSpecsComeDirectlyFromTheMaterialScheme() {
        val theme = MotionTheme()

        assertEquals(
            theme.scheme.defaultSpatialSpec<Any>(),
            MotionSpecResolver.specForRole<Any>(theme, MotionRole.ENTER),
        )
        assertEquals(
            theme.scheme.fastEffectsSpec<Any>(),
            MotionSpecResolver.specForRole<Any>(theme, MotionRole.FOCUS),
        )
        assertEquals(
            theme.scheme.defaultEffectsSpec<Any>(),
            MotionSpecResolver.specForRole<Any>(theme, MotionRole.COLOR),
        )
    }

    @Test
    fun themeRolePreservesTheDocumentedTransitionDuration() {
        val spec = MotionSpecResolver.specForRole<Float>(MotionTheme(), MotionRole.THEME)

        assertTrue(spec is TweenSpec)
        assertEquals(MotionDuration.THEME_SWITCH, (spec as TweenSpec).durationMillis)
        assertEquals(MotionEasing.standard, spec.easing)
    }

    @Test
    fun reducedMotionAndZeroSystemScaleResolveToSnap() {
        val forced = MotionTheme(reduction = ReducedMotionStrategy.ForceOn)

        assertTrue(MotionSpecResolver.specForRole<Float>(forced, MotionRole.ENTER) is SnapSpec)
        assertTrue(
            MotionSpecResolver.specForRole<Float>(
                theme = MotionTheme(),
                role = MotionRole.ENTER,
                animatorDurationScale = 0.0f,
            ) is SnapSpec,
        )
    }

    @Test
    fun speedOverrideChangesTheResolvedSpec() {
        val normal = MotionSpecResolver.specForRole<Float>(MotionTheme(), MotionRole.THEME)
        val faster = MotionSpecResolver.specForRole<Float>(
            MotionTheme(speedScale = 2.0f),
            MotionRole.THEME,
        )

        assertNotEquals(normal, faster)
        assertEquals(
            MotionDuration.THEME_SWITCH / 2,
            (faster as TweenSpec).durationMillis,
        )
    }
}
