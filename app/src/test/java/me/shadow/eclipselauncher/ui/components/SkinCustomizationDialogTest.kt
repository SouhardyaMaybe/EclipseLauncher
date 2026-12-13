/* Production dialog tests for fullscreen, emote controls, and customization. */
package me.shadow.eclipselauncher.ui.components

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import me.shadow.eclipselauncher.ui.system.LocalSystemBarsOwner
import me.shadow.eclipselauncher.ui.system.SystemBarsController
import me.shadow.eclipselauncher.ui.system.SystemBarsOwner
import me.shadow.eclipselauncher.R
import me.shadow.eclipselauncher.data.Account
import me.shadow.eclipselauncher.data.AccountKind
import me.shadow.eclipselauncher.data.MediaStorage
import me.shadow.eclipselauncher.data.ThemeMode
import me.shadow.eclipselauncher.skinwalker.EMOTE_BUTTON_TAG
import me.shadow.eclipselauncher.skinwalker.EMOTE_PICKER_LIST_TAG
import me.shadow.eclipselauncher.skinwalker.FULLSCREEN_BUTTON_TAG
import me.shadow.eclipselauncher.skinwalker.SKIN_MODEL_CANVAS_TAG
import me.shadow.eclipselauncher.ui.theme.EclipseTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.xmlpull.v1.XmlPullParser

@RunWith(RobolectricTestRunner::class)
@Config(
    sdk = [34],
    qualifiers = "w360dp-h640dp-xxhdpi",
    // The real app initializes MMKV/Hilt in onCreate; these tests need a plain
    // Application so Robolectric can run them on the JVM.
    application = Application::class,
)
class SkinCustomizationDialogTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val context = RuntimeEnvironment.getApplication()
    private val media = MediaStorage(context)
    private val enterDescription = context.getString(R.string.cd_enter_fullscreen)
    private val exitDescription = context.getString(R.string.cd_exit_fullscreen)
    private val displayMetrics = context.resources.displayMetrics
    private val screenWidthDp = displayMetrics.widthPixels / displayMetrics.density
    private val screenHeightDp = displayMetrics.heightPixels / displayMetrics.density

    @Test
    fun microsoftDialog_iconHasNonZeroBounds() = assertIconBounds(AccountKind.MICROSOFT)

    @Test
    fun localDialog_iconHasNonZeroBounds() = assertIconBounds(AccountKind.LOCAL)

    @Test
    fun localDialog_showsCapeCustomizationActions() {
        showAccount(localAccount("local-cape-actions"))
        composeRule.onNodeWithText(context.getString(R.string.action_pick_cape)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.action_clear_cape)).assertIsDisplayed()
    }

    @Test
    fun microsoftDialog_hidesCapeCustomizationActions() {
        showAccount(
            Account(
                id = "microsoft-cape-actions",
                kind = AccountKind.MICROSOFT,
                username = "MicrosoftTest",
                capeFileName = "stored-cape.png",
            ),
        )
        composeRule.onNodeWithText(context.getString(R.string.action_pick_cape)).assertDoesNotExist()
        composeRule.onNodeWithText(context.getString(R.string.action_clear_cape)).assertDoesNotExist()
    }

    @Test
    fun microsoftDialog_enterFullscreenFillsScreenAndExitRestores() =
        assertFullscreenToggle(AccountKind.MICROSOFT)

    @Test
    fun localDialog_enterFullscreenFillsScreenAndExitRestores() =
        assertFullscreenToggle(AccountKind.LOCAL)

    @Test
    fun fullscreenStateSurvivesSaveRestore() {
        composeRule.mainClock.autoAdvance = false
        val restorer = StateRestorationTester(composeRule)
        restorer.setContent {
            EclipseTheme(themeMode = ThemeMode.URBAN) {
                SkinCustomizationDialog(
                    account = localAccount("local-restore"),
                    media = media,
                    onUpdate = {},
                    onDismiss = {},
                    canCustomize = true,
                )
            }
        }
        advanceFrame()

        composeRule.onNodeWithTag(FULLSCREEN_BUTTON_TAG).performClick()
        advanceFrame()
        composeRule.onNodeWithContentDescription(exitDescription, useUnmergedTree = true)
            .assertExists()

        restorer.emulateSavedInstanceStateRestore()
        advanceFrame()

        composeRule.onNodeWithContentDescription(exitDescription, useUnmergedTree = true)
            .assertExists()
        val canvas = composeRule.onNodeWithTag(SKIN_MODEL_CANVAS_TAG).getUnclippedBoundsInRoot()
        assertEquals("restored full-screen width", screenWidthDp.toDouble(), canvas.width.value.toDouble(), 1.5)
        assertEquals("restored full-screen height", screenHeightDp.toDouble(), canvas.height.value.toDouble(), 1.5)
    }

    @Test
    fun fullscreenLifecycleUsesSingleBarOwner() {
        composeRule.mainClock.autoAdvance = false
        val controller = RecordingSystemBarsController()
        val owner = SystemBarsOwner(controller)
        owner.onResume()
        controller.calls.clear()
        composeRule.setContent {
            CompositionLocalProvider(LocalSystemBarsOwner provides owner) {
                EclipseTheme(themeMode = ThemeMode.URBAN) {
                    SkinCustomizationDialog(
                        account = localAccount("local-system-bars"),
                        media = media,
                        onUpdate = {},
                        onDismiss = {},
                        canCustomize = true,
                    )
                }
            }
        }
        advanceFrame()

        composeRule.onNodeWithTag(FULLSCREEN_BUTTON_TAG).performClick()
        advanceFrame()
        assertTrue("fullscreen must request hidden bars", controller.calls.lastOrNull() == false)

        composeRule.onNodeWithContentDescription(exitDescription, useUnmergedTree = true)
            .performClick()
        advanceFrame()
        assertTrue("exit must request visible bars", controller.calls.lastOrNull() == true)
    }

    @Test
    fun fullscreenDrawables_haveNonZeroIntrinsicSizeAndRealPathData() {
        val enterPaths = pathData(R.drawable.ic_fullscreen_24)
        val exitPaths = pathData(R.drawable.ic_fullscreen_exit_24)

        assertTrue("fullscreen drawable has no <path> data", enterPaths.isNotEmpty())
        assertTrue("fullscreen exit drawable has no <path> data", exitPaths.isNotEmpty())
        assertTrue(
            "fullscreen path data is blank",
            enterPaths.all { it.isNotBlank() && it.contains("M") },
        )
        assertTrue(
            "fullscreen exit path data is blank",
            exitPaths.all { it.isNotBlank() && it.contains("M") },
        )

        var enterIntrinsic: Size? = null
        var exitIntrinsic: Size? = null
        composeRule.setContent {
            val enterPainter = painterResource(R.drawable.ic_fullscreen_24)
            val exitPainter = painterResource(R.drawable.ic_fullscreen_exit_24)
            SideEffect {
                enterIntrinsic = enterPainter.intrinsicSize
                exitIntrinsic = exitPainter.intrinsicSize
            }
        }
        composeRule.waitForIdle()

        val enterSize = requireNotNull(enterIntrinsic) { "fullscreen painter was not composed" }
        val exitSize = requireNotNull(exitIntrinsic) { "fullscreen exit painter was not composed" }
        assertTrue("fullscreen painter width is zero", enterSize.width > 0f)
        assertTrue("fullscreen painter height is zero", enterSize.height > 0f)
        assertTrue("fullscreen exit painter width is zero", exitSize.width > 0f)
        assertTrue("fullscreen exit painter height is zero", exitSize.height > 0f)
    }

    @Test
    fun fullscreenIconTint_hasAtLeast3To1ContrastWithCanvas() {
        var contrast = 0.0
        composeRule.setContent {
            EclipseTheme(themeMode = ThemeMode.URBAN) {
                val scheme = MaterialTheme.colorScheme
                SideEffect {
                    val canvas =
                        compositeOver(scheme.surfaceVariant.copy(alpha = 0.45f), scheme.surface)
                    contrast = contrastRatio(scheme.onSurface, canvas)
                }
            }
        }
        composeRule.waitForIdle()
        assertTrue("icon tint contrast was $contrast, expected >= 3.0", contrast >= 3.0)
    }

    @Test
    fun emotePicker_isBottomLeftAndToggleStaysLeading() {
        composeRule.mainClock.autoAdvance = false
        showDialog(AccountKind.LOCAL)
        val canvas = composeRule.onNodeWithTag(SKIN_MODEL_CANVAS_TAG).getUnclippedBoundsInRoot()
        val toggle = composeRule.onNodeWithTag(EMOTE_BUTTON_TAG)
        val collapsed = toggle.getUnclippedBoundsInRoot()

        assertTrue(
            "collapsed emote toggle is not in the left half of the model stage",
            collapsed.left < canvas.left + canvas.width / 2,
        )
        assertTrue(
            "collapsed emote toggle is not in the bottom half of the model stage",
            collapsed.top > canvas.top + canvas.height / 2,
        )

        toggle.performClick()
        advanceEmoteFrame()

        val expanded = toggle.getUnclippedBoundsInRoot()
        val firstEmote = composeRule.onNodeWithContentDescription("Idle", useUnmergedTree = true)
            .getUnclippedBoundsInRoot()
        assertEquals(
            "the leading toggle moved when the pill expanded",
            collapsed.left.value.toDouble(),
            expanded.left.value.toDouble(),
            0.5,
        )
        assertTrue(
            "the first emote is not after the leading toggle",
            expanded.right <= firstEmote.left,
        )
        assertEquals("emote button width", 40.0, firstEmote.width.value.toDouble(), 0.5)
        assertEquals("emote button height", 40.0, firstEmote.height.value.toDouble(), 0.5)
    }

    @Test
    fun emotePicker_reopenSnapsBackToSelectedEmote() {
        composeRule.mainClock.autoAdvance = false
        showDialog(AccountKind.LOCAL)
        composeRule.onNodeWithTag(EMOTE_BUTTON_TAG).performClick()
        advanceEmoteFrame()

        val list = composeRule.onNodeWithTag(EMOTE_PICKER_LIST_TAG)
        list.performScrollToNode(hasContentDescription("Walk"))
        composeRule.onNodeWithContentDescription("Walk", useUnmergedTree = true).performClick()
        advanceEmoteFrame()

        composeRule.onNodeWithTag(EMOTE_BUTTON_TAG).performClick()
        advanceEmoteFrame()

        val selected = composeRule.onNodeWithContentDescription("Walk", useUnmergedTree = true)
        selected.assertIsDisplayed()
        val selectedBounds = selected.getUnclippedBoundsInRoot()
        val listBounds = list.getUnclippedBoundsInRoot()
        assertTrue(
            "selected emote did not snap inside the visible list: $selectedBounds vs $listBounds",
            selectedBounds.left >= listBounds.left &&
                selectedBounds.right <= listBounds.right,
        )
    }

    private fun advanceEmoteFrame() {
        composeRule.mainClock.scheduler.runCurrent()
        composeRule.mainClock.advanceTimeBy(16)
    }

    private fun assertIconBounds(kind: AccountKind) {
        showDialog(kind)
        val icon = composeRule.onNodeWithContentDescription(
            enterDescription,
            useUnmergedTree = true,
        )
        icon.assertExists()
        val bounds = icon.getUnclippedBoundsInRoot()
        assertTrue("icon width was ${bounds.width}", bounds.width > 0.dp)
        assertTrue("icon height was ${bounds.height}", bounds.height > 0.dp)
    }

    private fun assertFullscreenToggle(kind: AccountKind) {
        composeRule.mainClock.autoAdvance = false
        showDialog(kind)

        val canvasBefore = composeRule.onNodeWithTag(SKIN_MODEL_CANVAS_TAG)
            .getUnclippedBoundsInRoot()
        assertTrue("normal canvas width was ${canvasBefore.width}", canvasBefore.width > 0.dp)
        assertTrue("normal canvas height was ${canvasBefore.height}", canvasBefore.height > 0.dp)

        val buttonBefore = composeRule.onNodeWithTag(FULLSCREEN_BUTTON_TAG)
        buttonBefore.assertExists()
        buttonBefore.assertWidthIsAtLeast(48.dp)
        buttonBefore.assertHeightIsAtLeast(48.dp)

        buttonBefore.performClick()
        advanceFrame()

        composeRule.onNodeWithContentDescription(exitDescription, useUnmergedTree = true)
            .assertExists()
        val canvasFull = composeRule.onNodeWithTag(SKIN_MODEL_CANVAS_TAG)
            .getUnclippedBoundsInRoot()
        assertEquals("full-screen width", screenWidthDp.toDouble(), canvasFull.width.value.toDouble(), 1.5)
        assertEquals("full-screen height", screenHeightDp.toDouble(), canvasFull.height.value.toDouble(), 1.5)

        val buttonFull = composeRule.onNodeWithTag(FULLSCREEN_BUTTON_TAG)
        buttonFull.assertExists()
        buttonFull.assertWidthIsAtLeast(48.dp)
        buttonFull.assertHeightIsAtLeast(48.dp)

        composeRule.onNodeWithTag(FULLSCREEN_BUTTON_TAG).performClick()
        advanceFrame()

        composeRule.onNodeWithContentDescription(enterDescription, useUnmergedTree = true)
            .assertExists()
        val canvasAfter = composeRule.onNodeWithTag(SKIN_MODEL_CANVAS_TAG)
            .getUnclippedBoundsInRoot()
        assertEquals(
            "canvas width was not restored",
            canvasBefore.width.value.toDouble(),
            canvasAfter.width.value.toDouble(),
            1.0,
        )
        assertEquals(
            "canvas height was not restored",
            canvasBefore.height.value.toDouble(),
            canvasAfter.height.value.toDouble(),
            1.0,
        )
    }

    private fun advanceFrame() {
        composeRule.mainClock.scheduler.runCurrent()
        composeRule.mainClock.advanceTimeBy(500)
    }

    private fun advanceEmoteFrame() {
        composeRule.mainClock.scheduler.runCurrent()
        composeRule.mainClock.advanceTimeBy(16)
    }

    private fun assertIconBounds(kind: AccountKind) {
        showDialog(kind)
        val icon = composeRule.onNodeWithContentDescription(
            enterDescription,
            useUnmergedTree = true,
        )
        icon.assertExists()
        val bounds = icon.getUnclippedBoundsInRoot()
        assertTrue("icon width was ${bounds.width}", bounds.width > 0.dp)
        assertTrue("icon height was ${bounds.height}", bounds.height > 0.dp)
    }

    private fun assertFullscreenToggle(kind: AccountKind) {
        composeRule.mainClock.autoAdvance = false
        showDialog(kind)

        val canvasBefore = composeRule.onNodeWithTag(SKIN_MODEL_CANVAS_TAG)
            .getUnclippedBoundsInRoot()
        assertTrue("normal canvas width was ${canvasBefore.width}", canvasBefore.width > 0.dp)
        assertTrue("normal canvas height was ${canvasBefore.height}", canvasBefore.height > 0.dp)

        val buttonBefore = composeRule.onNodeWithTag(FULLSCREEN_BUTTON_TAG)
        buttonBefore.assertExists()
        buttonBefore.assertWidthIsAtLeast(48.dp)
        buttonBefore.assertHeightIsAtLeast(48.dp)

        buttonBefore.performClick()
        advanceFrame()

        composeRule.onNodeWithContentDescription(exitDescription, useUnmergedTree = true)
            .assertExists()
        val canvasFull = composeRule.onNodeWithTag(SKIN_MODEL_CANVAS_TAG)
            .getUnclippedBoundsInRoot()
        assertEquals("full-screen width", screenWidthDp.toDouble(), canvasFull.width.value.toDouble(), 1.5)
        assertEquals("full-screen height", screenHeightDp.toDouble(), canvasFull.height.value.toDouble(), 1.5)

        val buttonFull = composeRule.onNodeWithTag(FULLSCREEN_BUTTON_TAG)
        buttonFull.assertExists()
        buttonFull.assertWidthIsAtLeast(48.dp)
        buttonFull.assertHeightIsAtLeast(48.dp)

        composeRule.onNodeWithTag(FULLSCREEN_BUTTON_TAG).performClick()
        advanceFrame()

        composeRule.onNodeWithContentDescription(enterDescription, useUnmergedTree = true)
            .assertExists()
        val canvasAfter = composeRule.onNodeWithTag(SKIN_MODEL_CANVAS_TAG)
            .getUnclippedBoundsInRoot()
        assertEquals(
            "canvas width was not restored",
            canvasBefore.width.value.toDouble(),
            canvasAfter.width.value.toDouble(),
            1.0,
        )
        assertEquals(
            "canvas height was not restored",
            canvasBefore.height.value.toDouble(),
            canvasAfter.height.value.toDouble(),
            1.0,
        )
    }

    private fun showDialog(kind: AccountKind) {
        val account =
            if (kind == AccountKind.LOCAL) {
                localAccount("local-fullscreen")
            } else {
                Account(
                    id = "microsoft-fullscreen",
                    kind = AccountKind.MICROSOFT,
                    username = "MicrosoftTest",
                )
            }
        showAccount(account)
    }

    private fun showAccount(account: Account) {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            EclipseTheme(themeMode = ThemeMode.URBAN) {
                SkinCustomizationDialog(
                    account = account,
                    media = media,
                    onUpdate = {},
                    onDismiss = {},
                    canCustomize = account.kind == AccountKind.LOCAL,
                )
            }
        }
        composeRule.mainClock.scheduler.runCurrent()
        composeRule.mainClock.advanceTimeBy(100)
    }

    private class RecordingSystemBarsController : SystemBarsController {
        val calls = mutableListOf<Boolean>()
        override fun setVisible(visible: Boolean) {
            calls += visible
        }
    }

    private fun localAccount(id: String) = Account(
        id = id,
        kind = AccountKind.LOCAL,
        username = "LocalTest",
    )

    /** Reads `android:pathData` from the compiled vector drawable resource. */
    private fun pathData(resId: Int): List<String> {
        val parser = context.resources.getXml(resId)
        val androidNamespace = "http://schemas.android.com/apk/res/android"
        val paths = mutableListOf<String>()
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && parser.name == "path") {
                val data = parser.getAttributeValue(androidNamespace, "pathData")
                    ?: parser.getAttributeValue(null, "pathData")
                if (!data.isNullOrBlank()) paths += data
            }
            event = parser.next()
        }
        return paths
    }

    private fun compositeOver(foreground: Color, background: Color): Color {
        val alpha = foreground.alpha
        return Color(
            red = foreground.red * alpha + background.red * (1f - alpha),
            green = foreground.green * alpha + background.green * (1f - alpha),
            blue = foreground.blue * alpha + background.blue * (1f - alpha),
            alpha = 1f,
        )
    }

    private fun contrastRatio(a: Color, b: Color): Double {
        val first = a.luminance().toDouble() + 0.05
        val second = b.luminance().toDouble() + 0.05
        return if (first > second) first / second else second / first
    }
}