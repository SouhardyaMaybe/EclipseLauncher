package me.shadow.eclipselauncher.ui.screens

import android.app.Application
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import me.shadow.eclipselauncher.R
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class ContentManagerDownloadBadgeTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun downloadsAccumulateAcrossContentTypesButNotUpdates() {
        var count = 0
        repeat(4) { count = nextDownloadBadgeCount(count, isUpdate = false) }
        repeat(2) { count = nextDownloadBadgeCount(count, isUpdate = false) }
        count = nextDownloadBadgeCount(count, isUpdate = false)
        assertEquals(7, count)
        assertEquals(7, nextDownloadBadgeCount(count, isUpdate = true))
        assertEquals(0, clearDownloadBadge())
    }

    @Test
    fun installedBadgeClearsWhenInstalledIsTapped() {
        val context = RuntimeEnvironment.getApplication()
        var selected by mutableIntStateOf(1)
        var badge by mutableIntStateOf(7)
        composeRule.setContent {
            MaterialTheme {
                ContentSegmentedControl(
                    selectedIndex = selected,
                    onTabSelected = { selectedTab ->
                        selected = selectedTab
                        if (selectedTab == 0) badge = clearDownloadBadge()
                    },
                    installedBadgeCount = badge,
                )
            }
        }

        composeRule.onNodeWithContentDescription("7 new downloads").assertExists()
        composeRule.onNodeWithText(context.getString(R.string.manage_content_installed)).performClick()
        assertEquals(0, selected)
        assertEquals(0, badge)
        composeRule.onNodeWithContentDescription("7 new downloads").assertDoesNotExist()
    }
}
