package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NavigationCrashTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun openSettingsAndRemindersAndAllSubScreens_doesNotCrash() {
        composeRule.waitForIdle()

        // 0. Verify developer credit text appears on home screen
        composeRule.onNodeWithTag("home_developer_credit", useUnmergedTree = true).assertIsDisplayed()

        // 1. Open Settings via hero gear button
        composeRule.onNodeWithTag("app_info_button").performClick()
        composeRule.waitForIdle()

        // 2. Switch language to English and verify UI updates without crash, then back to Arabic
        composeRule.onNodeWithTag("lang_chip_en").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Settings").assertIsDisplayed()
        composeRule.onNodeWithTag("lang_chip_ar").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("الإعدادات").assertIsDisplayed()

        // 3. Scroll inside Settings LazyColumn to open Step Config and Privacy dialogs
        composeRule.onAllNodes(hasScrollToNodeAction()).onFirst()
            .performScrollToNode(hasTestTag("settings_edit_steps_config_button"))
        composeRule.onNodeWithTag("settings_edit_steps_config_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(composeRule.activity.getString(R.string.action_cancel), useUnmergedTree = true).performClick()
        composeRule.waitForIdle()

        composeRule.onAllNodes(hasScrollToNodeAction()).onFirst()
            .performScrollToNode(hasTestTag("settings_privacy_button"))
        composeRule.onNodeWithTag("settings_privacy_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(composeRule.activity.getString(R.string.action_close), useUnmergedTree = true).performClick()
        composeRule.waitForIdle()

        // 4. Open Reminders from Settings
        composeRule.onAllNodes(hasScrollToNodeAction()).onFirst()
            .performScrollToNode(hasTestTag("settings_open_reminders_button"))
        composeRule.onNodeWithTag("settings_open_reminders_button").performClick()
        composeRule.waitForIdle()

        // 5. Back to Settings, then open Subscription page
        composeRule.onNodeWithTag("reminders_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onAllNodes(hasScrollToNodeAction()).onFirst()
            .performScrollToNode(hasTestTag("settings_open_sub_page_button"))
        composeRule.onNodeWithTag("settings_open_sub_page_button").performClick()
        composeRule.waitForIdle()

        // 6. Back to Home
        composeRule.onNodeWithTag("sub_back_button").performClick()
        composeRule.waitForIdle()

        // 7. Visit all main tabs (Activity uses rememberLauncherForActivityResult)
        composeRule.onNodeWithTag("nav_tasks").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_activity").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_habits").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_journal").performClick()
        composeRule.waitForIdle()

        // 8. Back to Today and verify tool chips work (Tips, Facts, Exercises, Notes, Weekly, AI)
        composeRule.onNodeWithTag("nav_today").performClick()
        composeRule.waitForIdle()
        val horizontalList = androidx.compose.ui.test.SemanticsMatcher.keyIsDefined(
            androidx.compose.ui.semantics.SemanticsProperties.HorizontalScrollAxisRange
        ) and hasScrollToNodeAction()
        listOf(
            "tool_chip_tips" to "tips_back_button",
            "tool_chip_facts" to "facts_back_button",
            "tool_chip_exercises" to "exercises_back_button",
            "tool_chip_notes" to "notes_back_button",
            "tool_chip_weekly" to "weekly_back_button",
            "tool_chip_ai" to "ai_back_button"
        ).forEach { (chipTag, backTag) ->
            composeRule.onAllNodes(hasScrollToNodeAction()).onFirst()
                .performScrollToNode(horizontalList)
            composeRule.onNode(horizontalList).performScrollToNode(hasTestTag(chipTag))
            composeRule.onNodeWithTag(chipTag).performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag(backTag).performClick()
            composeRule.waitForIdle()
        }
    }
}
