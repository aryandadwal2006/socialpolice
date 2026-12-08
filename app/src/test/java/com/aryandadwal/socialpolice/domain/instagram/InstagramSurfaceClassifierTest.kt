package com.aryandadwal.socialpolice.domain.instagram

import com.aryandadwal.socialpolice.data.AppSettings
import com.aryandadwal.socialpolice.data.ModePreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InstagramSurfaceClassifierTest {

    private val classifier = InstagramSurfaceClassifier()

    @Test
    fun knownReelsResourceIsHighConfidenceAndBlockedInFriendsMode() {
        val match = classifier.classify(
            InstagramUiSignals(
                packageName = InstagramSurfaceClassifier.INSTAGRAM_PACKAGE,
                navigationResourceIds = setOf("com.instagram.android:id/home_tab", "com.instagram.android:id/reels_tab"),
                selectedNavigationResourceIds = setOf("com.instagram.android:id/reels_tab")
            )
        )

        assertEquals(InstagramSurface.REELS, match.surface)
        assertTrue(match.safeToEnforce)
        assertTrue(classifier.shouldBlock(match, AppSettings.forPreset(ModePreset.FRIENDS)))
    }


    @Test
    fun visibleUnselectedTabsDoNotMakeClassificationAmbiguous() {
        val match = classifier.classify(
            InstagramUiSignals(
                packageName = InstagramSurfaceClassifier.INSTAGRAM_PACKAGE,
                navigationResourceIds = setOf(
                    "home_tab",
                    "reels_tab",
                    "explore_tab",
                    "direct_tab",
                    "profile_tab"
                ),
                selectedNavigationResourceIds = setOf("reels_tab")
            )
        )

        assertEquals(InstagramSurface.REELS, match.surface)
        assertTrue(match.safeToEnforce)
    }

    @Test
    fun ambiguousSelectedTabsFailOpen() {
        val match = classifier.classify(
            InstagramUiSignals(
                packageName = InstagramSurfaceClassifier.INSTAGRAM_PACKAGE,
                selectedNavigationResourceIds = setOf("reels_tab", "direct_tab")
            )
        )

        assertEquals(InstagramSurface.UNKNOWN, match.surface)
        assertFalse(match.safeToEnforce)
    }

    @Test
    fun aLabelAloneIsNotEnoughToBlock() {
        val match = classifier.classify(
            InstagramUiSignals(
                packageName = InstagramSurfaceClassifier.INSTAGRAM_PACKAGE,
                navigationLabels = setOf("Reels")
            )
        )

        assertEquals(InstagramSurface.REELS, match.surface)
        assertFalse(match.safeToEnforce)
        assertFalse(classifier.shouldBlock(match, AppSettings.forPreset(ModePreset.FRIENDS)))
    }

    @Test
    fun directMessagesAreNeverBlockedByFeedRules() {
        val match = classifier.classify(
            InstagramUiSignals(
                packageName = InstagramSurfaceClassifier.INSTAGRAM_PACKAGE,
                navigationResourceIds = setOf("home_tab", "reels_tab", "direct_tab"),
                selectedNavigationResourceIds = setOf("direct_tab")
            )
        )

        assertEquals(InstagramSurface.DM_INBOX, match.surface)
        assertFalse(classifier.shouldBlock(match, AppSettings.forPreset(ModePreset.MESSAGES_ONLY)))
    }

    @Test
    fun messagesOnlyAndStrictBlockProfilesButKeepDirectMessages() {
        val profile = classifier.classify(
            InstagramUiSignals(
                packageName = InstagramSurfaceClassifier.INSTAGRAM_PACKAGE,
                navigationResourceIds = setOf("profile_tab"),
                selectedNavigationResourceIds = setOf("profile_tab")
            )
        )
        val directMessages = classifier.classify(
            InstagramUiSignals(
                packageName = InstagramSurfaceClassifier.INSTAGRAM_PACKAGE,
                navigationResourceIds = setOf("direct_tab"),
                selectedNavigationResourceIds = setOf("direct_tab")
            )
        )

        assertTrue(classifier.shouldBlock(profile, AppSettings.forPreset(ModePreset.MESSAGES_ONLY)))
        assertTrue(classifier.shouldBlock(profile, AppSettings.forPreset(ModePreset.STRICT)))
        assertFalse(classifier.shouldBlock(profile, AppSettings.forPreset(ModePreset.FRIENDS)))
        assertFalse(classifier.shouldBlock(directMessages, AppSettings.forPreset(ModePreset.MESSAGES_ONLY)))
        assertFalse(classifier.shouldBlock(directMessages, AppSettings.forPreset(ModePreset.STRICT)))
    }

    @Test
    fun selectedSearchTabClassifiesAsExplore() {
        val match = classifier.classify(
            InstagramUiSignals(
                packageName = InstagramSurfaceClassifier.INSTAGRAM_PACKAGE,
                navigationResourceIds = setOf("home_tab", "search_tab"),
                selectedNavigationLabels = setOf("search_and_explore")
            )
        )

        assertEquals(InstagramSurface.EXPLORE, match.surface)
        assertTrue(match.safeToEnforce)
        assertTrue(classifier.shouldBlock(match, AppSettings.forPreset(ModePreset.FRIENDS)))
    }

    @Test
    fun conflictingSignalsFailOpen() {
        val match = classifier.classify(
            InstagramUiSignals(
                packageName = InstagramSurfaceClassifier.INSTAGRAM_PACKAGE,
                navigationResourceIds = setOf("home_tab", "reels_tab", "direct_tab"),
                selectedNavigationResourceIds = setOf("reels_tab", "direct_tab")
            )
        )

        assertEquals(InstagramSurface.UNKNOWN, match.surface)
        assertFalse(match.safeToEnforce)
    }

    @Test
    fun nonInstagramPackagesAreIgnored() {
        val match = classifier.classify(
            InstagramUiSignals(
                packageName = "com.google.android.youtube",
                navigationResourceIds = setOf("home_tab", "reels_tab"),
                selectedNavigationResourceIds = setOf("reels_tab")
            )
        )

        assertEquals(InstagramSurface.UNKNOWN, match.surface)
        assertFalse(match.safeToEnforce)
    }
}
