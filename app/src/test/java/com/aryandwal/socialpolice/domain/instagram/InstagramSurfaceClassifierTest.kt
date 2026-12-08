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
                navigationResourceIds = setOf("com.instagram.android:id/reels_tab")
            )
        )

        assertEquals(InstagramSurface.REELS, match.surface)
        assertTrue(match.safeToEnforce)
        assertTrue(classifier.shouldBlock(match, AppSettings.forPreset(ModePreset.FRIENDS)))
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
    fun selectedNavigationLabelIsHighConfidence() {
        val match = classifier.classify(
            InstagramUiSignals(
                packageName = InstagramSurfaceClassifier.INSTAGRAM_PACKAGE,
                navigationLabels = setOf("Reels"),
                selectedNavigationLabels = setOf("Reels")
            )
        )

        assertEquals(InstagramSurface.REELS, match.surface)
        assertTrue(match.safeToEnforce)
        assertTrue(classifier.shouldBlock(match, AppSettings.forPreset(ModePreset.FRIENDS)))
    }

    @Test
    fun storyViewerResourceCanBeDetectedOutsideBottomNavigation() {
        val match = classifier.classify(
            InstagramUiSignals(
                packageName = InstagramSurfaceClassifier.INSTAGRAM_PACKAGE,
                surfaceResourceIds = setOf("story_viewer_root")
            )
        )

        assertEquals(InstagramSurface.STORY_VIEWER, match.surface)
        assertTrue(match.safeToEnforce)
        assertTrue(classifier.shouldBlock(match, AppSettings.forPreset(ModePreset.FRIENDS)))
    }

    @Test
    fun directMessagesAreNeverBlockedByFeedRules() {
        val match = classifier.classify(
            InstagramUiSignals(
                packageName = InstagramSurfaceClassifier.INSTAGRAM_PACKAGE,
                navigationResourceIds = setOf("direct_tab")
            )
        )

        assertEquals(InstagramSurface.DM_INBOX, match.surface)
        assertFalse(classifier.shouldBlock(match, AppSettings.forPreset(ModePreset.MESSAGES_ONLY)))
    }

    @Test
    fun conflictingSignalsFailOpen() {
        val match = classifier.classify(
            InstagramUiSignals(
                packageName = InstagramSurfaceClassifier.INSTAGRAM_PACKAGE,
                navigationResourceIds = setOf("reels_tab", "direct_tab")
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
                navigationResourceIds = setOf("reels_tab")
            )
        )

        assertEquals(InstagramSurface.UNKNOWN, match.surface)
        assertFalse(match.safeToEnforce)
    }
}
