package me.shadow.eclipselauncher.ui.motion

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class MotionListItemTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun removalInsertionAndReorderingSettleAtStablePositions() {
        var rows by mutableStateOf(listOf("A", "B", "C"))
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            TestRows(rows)
        }
        composeRule.mainClock.advanceTimeBy(2_000)

        composeRule.runOnIdle { rows = listOf("C", "A") }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            nodeCount("row-B") == 0 && top("row-C") < top("row-A")
        }
        assertTrue(top("row-C") < top("row-A"))

        composeRule.runOnIdle { rows = listOf("C", "D", "A") }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            nodeCount("row-D") == 1 && top("row-C") < top("row-D") && top("row-D") < top("row-A")
        }
        assertTrue(top("row-C") < top("row-D"))
        assertTrue(top("row-D") < top("row-A"))
    }

    @Test
    fun reducedListChangesReachTheSameStableState() {
        var rows by mutableStateOf(listOf("A", "B", "C"))
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            TestMotionThemeProvider {
                TestRows(rows)
            }
        }

        composeRule.runOnIdle { rows = listOf("C", "A") }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            nodeCount("row-B") == 0 && top("row-C") < top("row-A")
        }
        assertTrue(top("row-C") < top("row-A"))
    }

    @androidx.compose.runtime.Composable
    private fun TestRows(rows: List<String>) {
        LazyColumn {
            items(rows, key = { it }) { row ->
                Box(
                    Modifier
                        .motionListItem()
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("row-$row"),
                )
            }
        }
    }

    private fun nodeCount(tag: String): Int =
        composeRule.onAllNodesWithTag(tag).fetchSemanticsNodes().size

    private fun top(tag: String) = composeRule.onNodeWithTag(tag)
        .getUnclippedBoundsInRoot().top
}
