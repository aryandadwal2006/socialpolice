package com.aryandadwal.socialpolice.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppSettingsTest {

    @Test
    fun friendsModeKeepsFollowedFeedAndHidesDiscoveryAndStories() {
        val settings = AppSettings.forPreset(ModePreset.FRIENDS)

        assertTrue(settings.blockReels)
        assertTrue(settings.blockExplore)
        assertTrue(settings.blockSuggestedPosts)
        assertTrue(settings.blockSponsoredContent)
        assertTrue(settings.hideStories)
        assertFalse(settings.hideHomeFeed)
        assertTrue(settings.allowDirectShares)
    }

    @Test
    fun friendsAndStoriesKeepsStoriesButHidesDiscovery() {
        val settings = AppSettings.forPreset(ModePreset.FRIENDS_AND_STORIES)

        assertTrue(settings.blockReels)
        assertTrue(settings.blockExplore)
        assertTrue(settings.blockSuggestedPosts)
        assertFalse(settings.hideStories)
        assertFalse(settings.hideHomeFeed)
    }

    @Test
    fun messagesOnlyHidesAllFeedsAndDisallowsDirectSharePlayback() {
        val settings = AppSettings.forPreset(ModePreset.MESSAGES_ONLY)

        assertTrue(settings.hideHomeFeed)
        assertTrue(settings.hideStories)
        assertTrue(settings.blockReels)
        assertTrue(settings.blockExplore)
        assertFalse(settings.allowDirectShares)
    }

    @Test
    fun strictModeKeepsDirectSharesButHidesFeeds() {
        val settings = AppSettings.forPreset(ModePreset.STRICT)

        assertTrue(settings.hideHomeFeed)
        assertTrue(settings.hideStories)
        assertTrue(settings.blockReels)
        assertTrue(settings.blockExplore)
        assertTrue(settings.allowDirectShares)
    }
}
