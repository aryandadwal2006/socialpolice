package com.aryandadwal.socialpolice.domain.instagram

import com.aryandadwal.socialpolice.data.AppSettings

enum class InstagramSurface {
    HOME_FEED,
    REELS,
    EXPLORE,
    STORY_VIEWER,
    DM_INBOX,
    DM_THREAD,
    PROFILE,
    UNKNOWN
}

/**
 * Normalized signals extracted from the Instagram navigation chrome only.
 *
 * Do not populate these sets from arbitrary post captions, message bodies,
 * usernames, OCR, screenshots, or other user-generated content.
 */
data class InstagramUiSignals(
    val packageName: String,
    val navigationResourceIds: Set<String> = emptySet(),
    val navigationLabels: Set<String> = emptySet()
)

data class SurfaceClassification(
    val surface: InstagramSurface,
    val confidence: Float,
    val reason: String
) {
    val safeToEnforce: Boolean
        get() = surface != InstagramSurface.UNKNOWN && confidence >= ENFORCEMENT_THRESHOLD

    companion object {
        const val ENFORCEMENT_THRESHOLD = 0.90f
    }
}

/**
 * This is a conservative first-pass classifier, not a claim that the
 * candidate resource identifiers are stable across Instagram releases.
 * Validate identifiers against real app versions before connecting it to
 * an AccessibilityService. Unknown and ambiguous surfaces fail open.
 */
class InstagramSurfaceClassifier(
    private val targetPackage: String = INSTAGRAM_PACKAGE
) {
    fun classify(signals: InstagramUiSignals): SurfaceClassification {
        if (signals.packageName != targetPackage) {
            return unknown("not_target_package")
        }

        val ids = signals.navigationResourceIds.map(::normalize).toSet()
        val labels = signals.navigationLabels.map(::normalize).toSet()

        val resourceMatches = RESOURCE_SIGNATURES
            .filterValues { candidates -> candidates.any { normalize(it) in ids } }
            .keys

        if (resourceMatches.size == 1) {
            return SurfaceClassification(
                surface = resourceMatches.first(),
                confidence = 0.99f,
                reason = "known_navigation_resource_id"
            )
        }

        if (resourceMatches.size > 1) {
            return unknown("conflicting_navigation_resource_ids")
        }

        val labelMatches = LABEL_SIGNATURES
            .filterValues { candidates -> candidates.any { normalize(it) in labels } }
            .keys

        if (labelMatches.size == 1) {
            return SurfaceClassification(
                surface = labelMatches.first(),
                confidence = 0.72f,
                reason = "navigation_label_only"
            )
        }

        if (labelMatches.size > 1) {
            return unknown("ambiguous_navigation_labels")
        }

        return unknown("no_known_signature")
    }

    fun shouldBlock(classification: SurfaceClassification, settings: AppSettings): Boolean {
        if (!classification.safeToEnforce) return false

        return when (classification.surface) {
            InstagramSurface.HOME_FEED -> settings.hideHomeFeed
            InstagramSurface.REELS -> settings.blockReels
            InstagramSurface.EXPLORE -> settings.blockExplore
            InstagramSurface.STORY_VIEWER -> settings.hideStories
            InstagramSurface.DM_INBOX,
            InstagramSurface.DM_THREAD,
            InstagramSurface.PROFILE,
            InstagramSurface.UNKNOWN -> false
        }
    }

    private fun unknown(reason: String) = SurfaceClassification(
        surface = InstagramSurface.UNKNOWN,
        confidence = 0f,
        reason = reason
    )

    private fun normalize(value: String): String =
        value.lowercase().substringAfterLast('/').replace("-", "_").replace(" ", "_")

    companion object {
        const val INSTAGRAM_PACKAGE = "com.instagram.android"

        // Candidate IDs only. Confirm them on actual supported builds before enforcement.
        private val RESOURCE_SIGNATURES = mapOf(
            InstagramSurface.REELS to setOf("reels_tab", "tab_reels", "clips_tab", "tab_clips"),
            InstagramSurface.EXPLORE to setOf("explore_tab", "tab_explore", "search_discover_tab"),
            InstagramSurface.HOME_FEED to setOf("home_tab", "tab_home", "feed_tab"),
            InstagramSurface.DM_INBOX to setOf("direct_tab", "tab_direct", "direct_inbox_tab"),
            InstagramSurface.STORY_VIEWER to setOf("story_viewer", "story_viewer_container"),
            InstagramSurface.DM_THREAD to setOf("direct_thread", "message_thread"),
            InstagramSurface.PROFILE to setOf("profile_tab", "tab_profile")
        )

        // Labels are useful for diagnostics, but never sufficient for blocking.
        private val LABEL_SIGNATURES = mapOf(
            InstagramSurface.REELS to setOf("reels"),
            InstagramSurface.EXPLORE to setOf("explore"),
            InstagramSurface.HOME_FEED to setOf("home"),
            InstagramSurface.DM_INBOX to setOf("messages", "direct"),
            InstagramSurface.STORY_VIEWER to setOf("stories", "story"),
            InstagramSurface.PROFILE to setOf("profile")
        )
    }
}
