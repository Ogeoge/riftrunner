package com.riftrunner.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.riftrunner.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumentation test for the main navigation flow of the app.
 * Verifies that the bottom navigation bar correctly switches between screens.
 */
@RunWith(AndroidJUnit4::class)
class ComposeNavigationTest {

    /**
     * Use the Android-specific compose test rule that launches the app's main activity.
     */
    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun bottomNavigation_switchesScreensCorrectly() {
        // 1. Verify the app starts on the Home screen.
        // The HomeScreen should display the title "Weekly Summary".
        composeTestRule.onNodeWithText("Weekly Summary").assertIsDisplayed()

        // 2. Click on the "Log Run" item in the bottom navigation bar.
        // The content description or text for the navigation item is "Log Run".
        composeTestRule.onNodeWithText("Log Run").performClick()

        // Wait for the UI to settle after navigation.
        composeTestRule.waitForIdle()

        // 3. Verify that the Log Run screen is now displayed.
        // The LogRunScreen should have a title "Log a New Run".
        composeTestRule.onNodeWithText("Log a New Run").assertIsDisplayed()

        // 4. Click on the "History" item in the bottom navigation bar.
        composeTestRule.onNodeWithText("History").performClick()

        // Wait for the UI to settle.
        composeTestRule.waitForIdle()

        // 5. Verify that the History screen is now displayed.
        // The HistoryScreen will have a title "Run History".
        composeTestRule.onNodeWithText("Run History").assertIsDisplayed()

        // 6. Click on the "Home" item to navigate back to the start destination.
        composeTestRule.onNodeWithText("Home").performClick()

        // Wait for the UI to settle.
        composeTestRule.waitForIdle()

        // 7. Verify that we are back on the Home screen.
        composeTestRule.onNodeWithText("Weekly Summary").assertIsDisplayed()
    }
}
