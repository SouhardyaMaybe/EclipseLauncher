import re

# Read the original file
with open('app/src/test/java/me/shadow/eclipselauncher/ui/components/SkinCustomizationDialogTest.kt', 'r') as f:
    content = f.read()

# 1. Replace waitForIdle() with advanceFrame() in fullscreenStateSurvivesSaveRestore
content = content.replace(
    '''        composeRule.waitForIdle()

        composeRule.onNodeWithTag(FULLSCREEN_BUTTON_TAG).performClick()
        composeRule.waitForIdle()''',
    '''        advanceFrame()

        composeRule.onNodeWithTag(FULLSCREEN_BUTTON_TAG).performClick()
        advanceFrame()''')

# 2. Replace waitForIdle() with advanceFrame() in fullscreenLifecycleUsesSingleBarOwner
content = content.replace(
'''        composeRule.onNodeWithTag(FULLSCREEN_BUTTON_TAG).performClick()
        composeRule.waitForIdle()
        assertTrue("fullscreen must request hidden bars", controller.calls.lastOrNull() == false)

        composeRule.onNodeWithContentDescription(exitDescription, useUnmergedTree = true)
            .performClick()
        composeRule.waitForIdle()''',
'''        advanceFrame()

        composeRule.onNodeWithTag(FULLSCREEN_BUTTON_TAG).performClick()
        advanceFrame()
        assertTrue("fullscreen must request hidden bars", controller.calls.lastOrNull() == false)

        composeRule.onNodeWithContentDescription(exitDescription, useUnmergedTree = true)
            .performClick()
        advanceFrame()''')

# 3. In emotePicker_isBottomLeftAndToggleStaysLeading, replace waitForIdle with advanceEmoteFrame
content = content.replace(
'''        toggle.performClick()
        settleEmoteAnimation()

        val expanded = toggle.getUnclippedBoundsInRoot()''',
'''        toggle.performClick()
        advanceEmoteFrame()

        val expanded = toggle.getUnclippedBoundsInRoot()''')

# 4. In emotePicker_reopenSnapsBackToSelectedEmote, replace waitForIdle with advanceEmoteFrame
content = content.replace(
'''        composeRule.onNodeWithTag(EMOTE_BUTTON_TAG).performClick()
        settleEmoteAnimation()

        val list = composeRule.onNodeWithTag(EMOTE_PICKER_LIST_TAG)
        list.performScrollToNode(hasContentDescription("Walk"))
        composeRule.onNodeWithContentDescription("Walk", useUnmergedTree = true).performClick()
        settleEmoteAnimation()

        composeRule.onNodeWithTag(EMOTE_BUTTON_TAG).performClick()
        settleEmoteAnimation()

        val selected = composeRule.onNodeWithContentDescription("Walk", useUnmergedTree = true)''',
'''        composeRule.mainClock.autoAdvance = false
        showDialog(AccountKind.LOCAL)
        composeRule.onNodeWithTag(EMOTE_BUTTON_TAG).performClick()
        advanceEmoteFrame()

        val list = composeRule.onNodeWithTag(EMOTE_PICKER_LIST_TAG)
        list.performScrollToNode(hasContentDescription("Walk"))
        composeRule.onNodeWithContentDescription("Walk", useUnmergedTree = true).performClick()
        advanceEmoteFrame()

        composeRule.onNodeWithTag(EMOTE_BUTTON_TAG).performClick()
        advanceEmoteFrame()

        val selected = composeRule.onNodeWithContentDescription("Walk", useUnmergedTree = true)''')

# 5. Remove old settleEmoteAnimation and advanceFrame functions, add new ones
content = content.replace(
'''    private fun settleEmoteAnimation() {
        composeRule.mainClock.scheduler.runCurrent()
        composeRule.mainClock.advanceTimeBy(1_000)
    }

    private fun assertIconBounds(kind: AccountKind)''',
'''    private fun advanceEmoteFrame() {
        composeRule.mainClock.scheduler.runCurrent()
        composeRule.mainClock.advanceTimeBy(16)
    }

    private fun assertIconBounds(kind: AccountKind)''')

# 5b. Replace advanceFrame with new version
content = content.replace(
'''    private fun advanceFrame() {
        composeRule.waitForIdle()
    }''',
'''    private fun advanceFrame() {
        composeRule.mainClock.scheduler.runCurrent()
        composeRule.mainClock.advanceTimeBy(500)
    }

    private fun advanceEmoteFrame() {
        composeRule.mainClock.scheduler.runCurrent()
        composeRule.mainClock.advanceTimeBy(16)
    }''')

# 6. In assertFullscreenToggle, replace waitForIdle with advanceFrame
content = content.replace(
'''        buttonBefore.performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithContentDescription(exitDescription, useUnmergedTree = true)
            .assertExists()''',
'''        buttonBefore.performClick()
        advanceFrame()

        composeRule.onNodeWithContentDescription(exitDescription, useUnmergedTree = true)
            .assertExists()''')

content = content.replace(
'''        composeRule.onNodeWithTag(FULLSCREEN_BUTTON_TAG).performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithContentDescription(enterDescription, useUnmergedTree = true)
            .assertExists()''',
'''        composeRule.onNodeWithTag(FULLSCREEN_BUTTON_TAG).performClick()
        advanceFrame()

        composeRule.onNodeWithContentDescription(enterDescription, useUnmergedTree = true)
            .assertExists()''')

# 7. In showAccount, replace waitForIdle with manual advance
content = content.replace(
'''    private fun showAccount(account: Account) {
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
        composeRule.waitForIdle()
    }''',
'''    private fun showAccount(account: Account) {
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
    }''')

# Write the modified content
with open('app/src/test/java/me/shadow/eclipselauncher/ui/components/SkinCustomizationDialogTest.kt', 'w') as f:
    f.write(content)
print('Done')