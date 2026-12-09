package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun demoOpensDashboardAndCanSignOutAndBackIn() {
        compose.onNodeWithText("Sign in as Demo").performClick()
        compose.onNodeWithTag("dashboard_screen").assertIsDisplayed()

        compose.onNodeWithTag("nav_profile").performClick()
        compose.onNodeWithTag("sign_out_button").performClick()

        compose.onNodeWithText("Sign in as Demo").performClick()
        compose.onNodeWithTag("dashboard_screen").assertIsDisplayed()
    }
}
