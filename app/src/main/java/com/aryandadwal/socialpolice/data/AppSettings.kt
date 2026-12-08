package com.aryandadwal.socialpolice.data

enum class ModePreset(
    val title: String,
    val subtitle: String
) {
    FRIENDS(
        title = "Friends",
        subtitle = "People you follow, stories and messages"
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
    val hideStories: Boolean = false,
    val hideHomeFeed: Boolean = false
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
            ModePreset.FRIENDS,
            ModePreset.FRIENDS_AND_STORIES -> AppSettings(
                preset = preset,
                blockReels = true,
                blockExplore = true,
                blockSuggestedPosts = true,
                blockSponsoredContent = true,
                hideStories = false,
                hideHomeFeed = false
            )

            ModePreset.MESSAGES_ONLY -> AppSettings(
                preset = preset,
                blockReels = true,
                blockExplore = true,
                blockSuggestedPosts = true,
                blockSponsoredContent = true,
                hideStories = true,
                hideHomeFeed = true
            )

            ModePreset.STRICT -> AppSettings(
                preset = preset,
                blockReels = true,
                blockExplore = true,
                blockSuggestedPosts = true,
                blockSponsoredContent = true,
                hideStories = true,
                hideHomeFeed = true
            )

            ModePreset.CUSTOM -> AppSettings(preset = ModePreset.CUSTOM)
        }
    }
}
