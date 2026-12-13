package me.shadow.eclipselauncher.ui.motion

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import kotlinx.serialization.Serializable
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@Serializable
private data object NavigationHome : NavKey

@Serializable
private data object NavigationDetail : NavKey

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class MotionNavigationTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun forwardAndPopPreserveOutgoingContentDuringTransitions() {
        val backStack = NavBackStack<NavKey>(NavigationHome)
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            TestNavigationHost(backStack)
        }

        composeRule.runOnIdle { backStack.add(NavigationDetail) }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            nodeCount("nav-detail") == 1
        }
        composeRule.onNodeWithTag("nav-home").assertIsDisplayed()
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            nodeCount("nav-home") == 0
        }
        composeRule.onNodeWithTag("nav-detail").assertIsDisplayed()

        composeRule.runOnIdle { backStack.removeLastOrNull() }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            nodeCount("nav-home") == 1
        }
        composeRule.onNodeWithTag("nav-detail").assertIsDisplayed()
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            nodeCount("nav-detail") == 0
        }
        composeRule.onNodeWithTag("nav-home").assertIsDisplayed()
    }

    @Test
    fun idleBeforePopNeverProducesBlankIntermediateContent() {
        val backStack = NavBackStack<NavKey>(NavigationHome)
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            TestNavigationHost(backStack)
        }

        composeRule.runOnIdle { backStack.add(NavigationDetail) }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            nodeCount("nav-home") == 0
        }
        composeRule.mainClock.advanceTimeBy(20_000)

        composeRule.runOnIdle { backStack.removeLastOrNull() }
        repeat(8) {
            composeRule.mainClock.advanceTimeByFrame()
            assertEquals(
                "blank screen during idle back transition",
                true,
                nodeCount("nav-home") + nodeCount("nav-detail") > 0,
            )
        }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            nodeCount("nav-detail") == 0
        }
        composeRule.onNodeWithTag("nav-home").assertIsDisplayed()
    }

    @Test
    fun reducedNavigationCompletesWithoutRetainingOutgoingContent() {
        val backStack = NavBackStack<NavKey>(NavigationHome)
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            TestMotionThemeProvider {
                TestNavigationHost(backStack)
            }
        }

        composeRule.runOnIdle { backStack.add(NavigationDetail) }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            nodeCount("nav-home") == 0 && nodeCount("nav-detail") == 1
        }
        assertEquals(0, nodeCount("nav-home"))
        assertEquals(1, nodeCount("nav-detail"))

        composeRule.runOnIdle { backStack.removeLastOrNull() }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            nodeCount("nav-detail") == 0 && nodeCount("nav-home") == 1
        }
        assertEquals(0, nodeCount("nav-detail"))
        assertEquals(1, nodeCount("nav-home"))
    }

    @Composable
    private fun TestNavigationHost(backStack: NavBackStack<NavKey>) {
        val specs = rememberMotionNavigationSpecs()
        NavDisplay(
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            transitionSpec = { forwardMotionTransform(specs) },
            popTransitionSpec = { popMotionTransform(specs) },
            predictivePopTransitionSpec = { popMotionTransform(specs) },
            entryProvider = entryProvider {
                entry<NavigationHome> {
                    Box(Modifier.size(200.dp).testTag("nav-home"))
                }
                entry<NavigationDetail> {
                    Box(Modifier.size(200.dp).testTag("nav-detail"))
                }
            },
        )
    }

    private fun nodeCount(tag: String): Int =
        composeRule.onAllNodesWithTag(tag).fetchSemanticsNodes().size
}
