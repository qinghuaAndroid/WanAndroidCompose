package com.wan.android.ui.splash

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class SplashScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun verifySplashScreenRendersWithoutCrash() {
        composeTestRule.setContent {
            SplashScreenTheme {
                SplashScreen()
            }
        }
        composeTestRule.onNodeWithText("WanAndroid").assertIsDisplayed()
        composeTestRule.onNodeWithText("一个专业的Android社区").assertIsDisplayed()
    }
}
