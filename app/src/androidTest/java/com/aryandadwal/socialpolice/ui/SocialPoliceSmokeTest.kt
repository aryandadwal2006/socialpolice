package com.aryandadwal.socialpolice.ui

import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.aryandadwal.socialpolice.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SocialPoliceSmokeTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun homeDashboardRenders() {
        composeRule.onNodeWithText("Your social life,").assertExists()
        composeRule.onNodeWithText("without the scroll.").assertExists()
        composeRule.onNodeWithText("Instagram").assertExists()
    }

    @Test
    fun modesScreenOpensAndShowsFriendsProfiles() {
        composeRule.onNodeWithText("Modes").performClick()

        composeRule.onNodeWithText("Choose your mode").assertExists()
        composeRule.onNodeWithText("Friends").assertExists()
        composeRule.onNodeWithText("Messages only").assertExists()
        composeRule.onNodeWithText("Following only").assertExists()
        composeRule.onNodeWithText("Strict").assertExists()
    }
}
