package com.riftrunner.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.riftrunner.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LogRunValidationTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun testInvalidDistance_showsError() {
        // Navigate to Log Run screen
        composeTestRule.onNodeWithText("Log Run").performClick()

        // Enter invalid distance
        composeTestRule.onNodeWithText("Distance (km)").performTextInput("0")
        // Enter valid duration to isolate the error
        composeTestRule.onNodeWithText("Duration (hh:mm:ss)").performTextInput("10:00")
        
        // Attempt to save
        composeTestRule.onNodeWithText("Save Run").performClick()

        // Verify error message is shown
        composeTestRule.onNodeWithText("Distance must be a positive number.").assertIsDisplayed()

        // Verify we are still on the Log Run screen
        composeTestRule.onNodeWithText("Log a New Run").assertIsDisplayed()
    }

    @Test
    fun testInvalidDuration_showsError() {
        // Navigate to Log Run screen
        composeTestRule.onNodeWithText("Log Run").performClick()

        // Enter valid distance
        composeTestRule.onNodeWithText("Distance (km)").performTextInput("5.0")
        // Enter invalid duration
        composeTestRule.onNodeWithText("Duration (hh:mm:ss)").performTextInput("0:0")

        // Attempt to save
        composeTestRule.onNodeWithText("Save Run").performClick()
        
        // Verify error message is shown
        composeTestRule.onNodeWithText("Duration must be a positive time.").assertIsDisplayed()

        // Verify we are still on the Log Run screen
        composeTestRule.onNodeWithText("Log a New Run").assertIsDisplayed()
    }

    @Test
    fun testValidRun_savesAndAppearsInHistory() {
        // Navigate to Log Run screen
        composeTestRule.onNodeWithText("Log Run").performClick()
        
        // Use unique values for the test run to avoid conflicts
        val testDistance = "12.3"
        val testLocation = "Validation Test Location"

        // Enter valid data
        composeTestRule.onNodeWithText("Distance (km)").performTextInput(testDistance)
        composeTestRule.onNodeWithText("Duration (hh:mm:ss)").performTextInput("01:05:30")
        composeTestRule.onNodeWithText("Location").performTextInput(testLocation)
        
        // Save the run
        composeTestRule.onNodeWithText("Save Run").performClick()

        // Wait for navigation to Home screen
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Weekly Summary").assertIsDisplayed()

        // Navigate to History screen
        composeTestRule.onNodeWithText("History").performClick()
        composeTestRule.waitForIdle()

        // Verify the new run is displayed in the history list
        // Note: The HistoryScreen formats distance as "%.2f km"
        val expectedDistanceText = String.format("%.2f km", testDistance.toDouble())
        composeTestRule.onNodeWithText(expectedDistanceText).assertIsDisplayed()
        composeTestRule.onNodeWithText(testLocation).assertIsDisplayed()
    }
}
