package me.shadow.eclipselauncher.ui.motion

import android.app.Application
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class RubberBandMotionTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun dragMathResistsBothEdgesAndRelaxesBeforeScrolling() {
        val first = rubberBandDragOffset(0.0f, 100.0f, 72.0f)
        val second = rubberBandDragOffset(first, 100.0f, 72.0f)
        assertTrue(first > 0.0f && first < 100.0f)
        assertTrue(second - first < first)

        var positive = 0.0f
        var negative = 0.0f
        repeat(20) {
            positive = rubberBandDragOffset(positive, 500.0f, 72.0f)
            negative = rubberBandDragOffset(negative, -500.0f, 72.0f)
        }
        assertTrue(positive in 0.0f..72.0f)
        assertTrue(negative in -72.0f..0.0f)

        val partial = relaxRubberBand(45.0f, -20.0f)
        assertEquals(25.0f, partial.offset, 0.001f)
        assertEquals(-20.0f, partial.consumed, 0.001f)
        val crossing = relaxRubberBand(25.0f, -50.0f)
        assertEquals(0.0f, crossing.offset, 0.001f)
        assertEquals(-25.0f, crossing.consumed, 0.001f)
        assertEquals(25.0f, relaxRubberBand(-25.0f, 50.0f).consumed, 0.001f)
    }

    @Test
    fun topEdgeDragResistsAndReleaseSettles() {
        lateinit var state: RubberBandState
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            state = rememberRubberBandState()
            RubberBandTestList(state)
        }

        drag(Offset(0.0f, 100.0f))
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) { state.offset != 0.0f }
        assertTrue(abs(state.offset) < 100.0f)
        assertTrue(abs(state.offset) <= state.maxOffsetPx)

        composeRule.onNodeWithTag(LIST_TAG).performTouchInput { up() }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            state.offset == 0.0f && !state.isRunning
        }
        assertEquals(0.0f, state.offset, 0.001f)
    }

    @Test
    fun bottomEdgeDragResistsAndReleaseSettles() {
        lateinit var state: RubberBandState
        lateinit var listState: LazyListState
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            state = rememberRubberBandState()
            listState = rememberLazyListState()
            LaunchedEffect(listState) { listState.scrollToItem(19) }
            RubberBandTestList(state, listState)
        }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            !listState.canScrollForward
        }
        assertFalse(listState.canScrollForward)

        drag(Offset(0.0f, -100.0f))
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) { state.offset != 0.0f }
        assertTrue(abs(state.offset) < 100.0f)
        assertTrue(abs(state.offset) <= state.maxOffsetPx)

        composeRule.onNodeWithTag(LIST_TAG).performTouchInput { up() }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            state.offset == 0.0f && !state.isRunning
        }
        assertEquals(0.0f, state.offset, 0.001f)
    }

    @Test
    fun reducedMotionKeepsDirectDragAndSnapsBackOnRelease() {
        lateinit var state: RubberBandState
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            MotionTheme(
                theme = MotionTheme(reduction = ReducedMotionStrategy.ForceOn),
                reducedMotion = true,
            ) {
                state = rememberRubberBandState()
                RubberBandTestList(state)
            }
        }

        drag(Offset(0.0f, 100.0f))
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) { state.offset != 0.0f }
        assertTrue(state.offset != 0.0f)
        composeRule.onNodeWithTag(LIST_TAG).performTouchInput { up() }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) {
            state.offset == 0.0f && !state.isRunning
        }
        assertFalse(state.isRunning)
        assertEquals(0.0f, state.offset, 0.001f)
    }

    @Test
    fun disposalCancelsReleaseSettling() {
        var mounted by mutableStateOf(true)
        lateinit var state: RubberBandState
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            MotionTheme(theme = MotionTheme(speedScale = 0.1f)) {
                if (mounted) {
                    state = rememberRubberBandState()
                    RubberBandTestList(state)
                }
            }
        }

        drag(Offset(0.0f, 100.0f))
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) { state.offset != 0.0f }
        composeRule.onNodeWithTag(LIST_TAG).performTouchInput { up() }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) { state.isRunning }
        composeRule.runOnIdle { mounted = false }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) { !state.isRunning }
        assertFalse(state.isRunning)
    }

    private fun drag(delta: Offset) {
        composeRule.onNodeWithTag(LIST_TAG).performTouchInput {
            down(center)
            moveBy(delta)
        }
    }

    @Composable
    private fun RubberBandTestList(
        state: RubberBandState,
        listState: LazyListState = rememberLazyListState(),
    ) {
        CompositionLocalProvider(LocalOverscrollFactory provides null) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .size(width = 200.dp, height = 240.dp)
                    .testTag(LIST_TAG)
                    .rubberBandOverscroll(state),
            ) {
                items(20) { index ->
                    Text(text = "Item $index", modifier = Modifier.height(40.dp))
                }
            }
        }
    }

    private companion object {
        const val LIST_TAG = "rubber-band-list"
    }
}
