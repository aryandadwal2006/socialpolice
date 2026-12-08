package com.aryandadwal.socialpolice.data

enum class ModePreset(
    val title: String,
    val subtitle: String
) {
    FRIENDS(
        title = "Friends",
        subtitle = "Followed posts and messages. No story tray."
    ),
    MESSAGES_ONLY(
        title = "Messages only",
        subtitle = "Open Instagram to conversations"
    ),
    FRIENDS_AND_STORIES(
        title = "Friends + Stories",
        subtitle = "Keep followed posts, stories and messages"
    ),
    STRICT(
        title = "Strict",
        subtitle = "Messages and directly opened shared content"
    ),
    CUSTOM(
        title = "Custom",
        subtitle = "Your own combination of filters"
    );

    companion object {
        fun fromName(value: String?): ModePreset =
            entries.firstOrNull { it.name == value } ?: FRIENDS
    }
}

enum class FilterControl {
    REELS,
    EXPLORE,
    SUGGESTED_POSTS,
    SPONSORED_CONTENT,
    STORIES,
    HOME_FEED
}

data class AppSettings(
    val preset: ModePreset = ModePreset.FRIENDS,
    val blockReels: Boolean = true,
    val blockExplore: Boolean = true,
    val blockSuggestedPosts: Boolean = true,
    val blockSponsoredContent: Boolean = true,
    val hideStories: Boolean = true,
    val hideHomeFeed: Boolean = false,
    val allowDirectShares: Boolean = true
) {
    fun isEnabled(control: FilterControl): Boolean = when (control) {
        FilterControl.REELS -> blockReels
        FilterControl.EXPLORE -> blockExplore
        FilterControl.SUGGESTED_POSTS -> blockSuggestedPosts
        FilterControl.SPONSORED_CONTENT -> blockSponsoredContent
        FilterControl.STORIES -> hideStories
        FilterControl.HOME_FEED -> hideHomeFeed
    }

    companion object {
        fun forPreset(preset: ModePreset): AppSettings = when (preset) {
            ModePreset.FRIENDS -> AppSettings(
                preset = preset,
                blockReels = true,
                blockExplore = true,
                blockSuggestedPosts = true,
                blockSponsoredContent = true,
                hideStories = true,
                hideHomeFeed = false,
                allowDirectShares = true
            )

            ModePreset.FRIENDS_AND_STORIES -> AppSettings(
                preset = preset,
                blockReels = true,
                blockExplore = true,
                blockSuggestedPosts = true,
                blockSponsoredContent = true,
                hideStories = false,
                hideHomeFeed = false,
                allowDirectShares = true
            )

            ModePreset.MESSAGES_ONLY -> AppSettings(
                preset = preset,
                blockReels = true,
                blockExplore = true,
                blockSuggestedPosts = true,
                blockSponsoredContent = true,
                hideStories = true,
                hideHomeFeed = true,
                allowDirectShares = false
            )

            ModePreset.STRICT -> AppSettings(
                preset = preset,
                blockReels = true,
                blockExplore = true,
                blockSuggestedPosts = true,
                blockSponsoredContent = true,
                hideStories = true,
                hideHomeFeed = true,
                allowDirectShares = true
            )

            ModePreset.CUSTOM -> AppSettings(preset = ModePreset.CUSTOM, hideStories = false)
        }
    }
}
