package me.shadow.eclipselauncher.ui.screens

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import kotlinx.coroutines.CompletableDeferred
import me.shadow.eclipselauncher.R
import me.shadow.eclipselauncher.data.Account
import me.shadow.eclipselauncher.data.AccountKind
import me.shadow.eclipselauncher.data.AccountRefreshResult
import me.shadow.eclipselauncher.data.AccountState
import me.shadow.eclipselauncher.data.MediaStorage
import me.shadow.eclipselauncher.data.ThemeMode
import me.shadow.eclipselauncher.ui.theme.EclipseTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(
    sdk = [34],
    qualifiers = "w360dp-h640dp-xxhdpi",
    application = Application::class,
)
class AccountsScreenRefreshTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val context = RuntimeEnvironment.getApplication()
    private val media = MediaStorage(context)
    private val refreshDesc = context.getString(R.string.cd_refresh_account)
    private val customizeDesc = context.getString(R.string.cd_customize_skin)
    private val deleteDesc = context.getString(R.string.action_delete_account)
    private val selectedDesc = context.getString(R.string.cd_selected_account)
    private val microsoft = Account(
        id = "ms-1",
        kind = AccountKind.MICROSOFT,
        username = "MicrosoftUser",
        refreshToken = "token123",
    )

    @Test
    fun refreshIconExistsAndFollowsSelectedTick() {
        showAccountsScreen(listOf(microsoft))
        composeRule.onNodeWithContentDescription(refreshDesc, useUnmergedTree = true).assertExists()
        assertIconOrder(microsoft.id)
    }

    @Test
    fun refreshIconExistsOnLocalAccountRow() {
        val local = Account(id = "local-1", kind = AccountKind.LOCAL, username = "LocalUser")
        showAccountsScreen(listOf(local))
        composeRule.onNodeWithContentDescription(refreshDesc, useUnmergedTree = true).assertExists()
        assertIconOrder(local.id)
    }

    @Test
    fun refreshInProgressBlocksDoubleTaps() {
        var calls = 0
        val gate = CompletableDeferred<Unit>()
        composeRule.mainClock.autoAdvance = false
        showAccountsScreen(
            listOf(microsoft),
            onRefresh = {
                calls++
                gate.await()
                AccountRefreshResult.Success
            },
        )
        composeRule.mainClock.advanceTimeByFrame()
        val refreshButton = composeRule.onNodeWithTag("account_refresh_ms-1")
        refreshButton.performClick()
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) { calls == 1 }
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 2_000) { refreshingNodeCount() == 1 }

        refreshButton.performTouchInput { click() }
        composeRule.mainClock.advanceTimeByFrame()
        assertEquals(1, calls)

        composeRule.mainClock.scheduler.runCurrent()
        gate.complete(Unit)
        composeRule.mainClock.advanceTimeUntil(timeoutMillis = 5_000) { refreshingNodeCount() == 0 }
    }

    @Test
    fun offlineFailureShowsClearMessage() {
        showAccountsScreen(listOf(microsoft), onRefresh = { AccountRefreshResult.Offline })
        composeRule.onNodeWithTag("account_refresh_ms-1").performClick()
        advanceFrame()
        composeRule.onNodeWithText(context.getString(R.string.account_refresh_offline)).assertIsDisplayed()
    }

    @Test
    fun expiredSessionAsksForSignIn() {
        showAccountsScreen(listOf(microsoft), onRefresh = { AccountRefreshResult.SignInRequired })
        composeRule.onNodeWithTag("account_refresh_ms-1").performClick()
        advanceFrame()
        composeRule.onNodeWithText(context.getString(R.string.account_refresh_sign_in)).assertIsDisplayed()
    }

    private fun refreshingNodeCount(): Int =
        composeRule.onAllNodesWithTag("account_refreshing_ms-1", useUnmergedTree = true)
            .fetchSemanticsNodes()
            .size

    private fun assertIconOrder(accountId: String) {
        composeRule.onNode(hasTestTag("account_row_$accountId"), useUnmergedTree = true).assertExists()
        val selected = composeRule.onNodeWithContentDescription(selectedDesc, useUnmergedTree = true)
            .getUnclippedBoundsInRoot()
        val refresh = composeRule.onNodeWithContentDescription(refreshDesc, useUnmergedTree = true)
            .getUnclippedBoundsInRoot()
        val customize = composeRule.onNodeWithContentDescription(customizeDesc, useUnmergedTree = true)
            .getUnclippedBoundsInRoot()
        val delete = composeRule.onNodeWithContentDescription(deleteDesc, useUnmergedTree = true)
            .getUnclippedBoundsInRoot()
        assertTrue(selected.right <= refresh.left)
        assertTrue(refresh.left < customize.left)
        assertTrue(customize.left < delete.left)
    }

    private fun showAccountsScreen(
        accounts: List<Account>,
        onRefresh: suspend (String) -> AccountRefreshResult = { AccountRefreshResult.Success },
    ) {
        composeRule.setContent {
            EclipseTheme(themeMode = ThemeMode.URBAN) {
                AccountsScreen(
                    accountState = AccountState(accounts, accounts.firstOrNull()?.id),
                    media = media,
                    onBack = {},
                    onAddMicrosoft = {},
                    onSelect = {},
                    onCreateLocal = {},
                    onUpdate = {},
                    onRemove = {},
                    onRefresh = onRefresh,
                )
            }
        }
        advanceFrame()
    }

    private fun advanceFrame() {
        composeRule.mainClock.scheduler.runCurrent()
        composeRule.mainClock.advanceTimeBy(500)
    }
}
