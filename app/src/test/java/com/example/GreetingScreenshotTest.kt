package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {
  @get:Rule val composeTestRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun welcomeScreenOpensDemoDashboard() {
    val signIn = composeTestRule.onNodeWithText("Sign in as Demo")
    signIn.assertIsDisplayed()
    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")

    signIn.performClick()
    composeTestRule.onNodeWithTag("dashboard_screen").assertIsDisplayed()
  }
  @Test
  fun vendorDirectoryDisplaysRealListingsWithBundledPhotos() {
    composeTestRule.onNodeWithText("Sign in as Demo").performClick()
    composeTestRule.onNodeWithTag("nav_vendors").performClick()
    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule.onAllNodesWithTag("vendor_photo_mumbai-foodlink").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithTag("vendor_photo_mumbai-foodlink").assertIsDisplayed()
    composeTestRule.onNodeWithText("Foodlink").assertIsDisplayed()
  }
}
