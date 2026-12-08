package com.aryandadwal.socialpolice.domain.instagram

import com.aryandadwal.socialpolice.data.AppSettings
import com.aryandadwal.socialpolice.data.ModePreset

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

data class InstagramUiSignals(
    val packageName: String,
    val navigationResourceIds: Set<String> = emptySet(),
    val navigationLabels: Set<String> = emptySet(),
    val selectedNavigationLabels: Set<String> = emptySet(),
    val selectedNavigationResourceIds: Set<String> = emptySet(),
    val surfaceResourceIds: Set<String> = emptySet()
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
 * Conservative navigation classifier. Resource IDs are considered only after
 * the service has restricted them to the bottom navigation region. A selected
 * accessibility label can also identify a tab. Unselected labels alone fail open.
 */
class InstagramSurfaceClassifier(
    private val targetPackage: String = INSTAGRAM_PACKAGE
) {
    fun classify(signals: InstagramUiSignals): SurfaceClassification {
        if (signals.packageName != targetPackage) return unknown("not_target_package")

        val surfaceIds = signals.surfaceResourceIds.map(::normalize).toSet()
        if (STORY_VIEWER_IDS.any { normalize(it) in surfaceIds }) {
            return SurfaceClassification(
                InstagramSurface.STORY_VIEWER,
                0.98f,
                "story_viewer_resource_id"
            )
        }

        // All bottom-navigation tabs are visible together. Only IDs carried
        // by a selected node can identify the active tab.
        val selectedIds = signals.selectedNavigationResourceIds.map(::normalize).toSet()
        val resourceMatches = RESOURCE_SIGNATURES
            .filterValues { candidates -> candidates.any { normalize(it) in selectedIds } }
            .keys

        if (resourceMatches.size == 1) {
            return SurfaceClassification(
                resourceMatches.first(),
                0.99f,
                "selected_navigation_resource_id"
            )
        }
        if (resourceMatches.size > 1) return unknown("conflicting_selected_navigation_resource_ids")

        val selectedLabels = signals.selectedNavigationLabels.map(::normalize).toSet()
        val selectedMatches = LABEL_SIGNATURES
            .filterValues { candidates -> candidates.any { normalize(it) in selectedLabels } }
            .keys

        if (selectedMatches.size == 1) {
            return SurfaceClassification(
                selectedMatches.first(),
                0.96f,
                "selected_navigation_label"
            )
        }
        if (selectedMatches.size > 1) return unknown("conflicting_selected_navigation_labels")

        val labels = signals.navigationLabels.map(::normalize).toSet()
        val labelMatches = LABEL_SIGNATURES
            .filterValues { candidates -> candidates.any { normalize(it) in labels } }
            .keys

        if (labelMatches.size == 1) {
            return SurfaceClassification(
                labelMatches.first(),
                0.72f,
                "unselected_navigation_label"
            )
        }
        if (labelMatches.size > 1) return unknown("ambiguous_navigation_labels")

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
            InstagramSurface.UNKNOWN -> false
            InstagramSurface.PROFILE ->
                settings.preset == ModePreset.MESSAGES_ONLY ||
                settings.preset == ModePreset.STRICT
        }
    }

    private fun unknown(reason: String) =
        SurfaceClassification(InstagramSurface.UNKNOWN, 0f, reason)

    private fun normalize(value: String): String =
        value.lowercase().substringAfterLast('/').replace("-", "_").replace(" ", "_")

    companion object {
        const val INSTAGRAM_PACKAGE = "com.instagram.android"

        private val STORY_VIEWER_IDS = setOf(
            "story_viewer",
            "story_viewer_container",
            "story_viewer_root"
        )

        private val RESOURCE_SIGNATURES = mapOf(
            InstagramSurface.REELS to setOf("reels_tab", "tab_reels", "clips_tab", "tab_clips"),
            InstagramSurface.EXPLORE to setOf("explore_tab", "tab_explore", "search_discover_tab", "search_tab", "tab_search", "search_and_explore_tab"),
            InstagramSurface.HOME_FEED to setOf("home_tab", "tab_home", "feed_tab"),
            InstagramSurface.DM_INBOX to setOf("direct_tab", "tab_direct", "direct_inbox_tab"),
            InstagramSurface.DM_THREAD to setOf("direct_thread", "message_thread"),
            InstagramSurface.PROFILE to setOf("profile_tab", "tab_profile")
        )

        private val LABEL_SIGNATURES = mapOf(
            InstagramSurface.REELS to setOf("reels", "clips"),
            InstagramSurface.EXPLORE to setOf("explore", "search", "search_and_explore"),
            InstagramSurface.HOME_FEED to setOf("home"),
            InstagramSurface.DM_INBOX to setOf("messages", "direct", "messenger"),
            InstagramSurface.PROFILE to setOf("profile")
        )
    }
}
