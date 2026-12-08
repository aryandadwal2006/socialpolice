package com.aryandadwal.socialpolice.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.socialPoliceDataStore by preferencesDataStore(name = "socialpolice_settings")

class SettingsRepository(context: Context) {
    private val dataStore = context.socialPoliceDataStore

    val settings: Flow<AppSettings> = dataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences())
            else throw error
        }
        .map { preferences ->
            AppSettings(
                preset = ModePreset.fromName(preferences[PRESET]),
                blockReels = preferences[BLOCK_REELS] ?: true,
                blockExplore = preferences[BLOCK_EXPLORE] ?: true,
                blockSuggestedPosts = preferences[BLOCK_SUGGESTED] ?: true,
                blockSponsoredContent = preferences[BLOCK_SPONSORED] ?: true,
                hideStories = preferences[HIDE_STORIES] ?: false,
                hideHomeFeed = preferences[HIDE_HOME_FEED] ?: false,
                allowDirectShares = preferences[ALLOW_DIRECT_SHARES] ?: true
            )
        }

    suspend fun selectPreset(preset: ModePreset) {
        val values = AppSettings.forPreset(preset)
        dataStore.edit { preferences ->
            preferences[PRESET] = preset.name
            preferences[BLOCK_REELS] = values.blockReels
            preferences[BLOCK_EXPLORE] = values.blockExplore
            preferences[BLOCK_SUGGESTED] = values.blockSuggestedPosts
            preferences[BLOCK_SPONSORED] = values.blockSponsoredContent
            preferences[HIDE_STORIES] = values.hideStories
            preferences[HIDE_HOME_FEED] = values.hideHomeFeed
            preferences[ALLOW_DIRECT_SHARES] = values.allowDirectShares
        }
    }

    suspend fun setFilter(control: FilterControl, enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PRESET] = ModePreset.CUSTOM.name
            when (control) {
                FilterControl.REELS -> preferences[BLOCK_REELS] = enabled
                FilterControl.EXPLORE -> preferences[BLOCK_EXPLORE] = enabled
                FilterControl.SUGGESTED_POSTS -> preferences[BLOCK_SUGGESTED] = enabled
                FilterControl.SPONSORED_CONTENT -> preferences[BLOCK_SPONSORED] = enabled
                FilterControl.STORIES -> preferences[HIDE_STORIES] = enabled
                FilterControl.HOME_FEED -> preferences[HIDE_HOME_FEED] = enabled
            }
        }
    }

    companion object {
        private val PRESET = stringPreferencesKey("instagram_preset")
        private val BLOCK_REELS = booleanPreferencesKey("block_reels")
        private val BLOCK_EXPLORE = booleanPreferencesKey("block_explore")
        private val BLOCK_SUGGESTED = booleanPreferencesKey("block_suggested_posts")
        private val BLOCK_SPONSORED = booleanPreferencesKey("block_sponsored_content")
        private val HIDE_STORIES = booleanPreferencesKey("hide_stories")
        private val HIDE_HOME_FEED = booleanPreferencesKey("hide_home_feed")
        private val ALLOW_DIRECT_SHARES = booleanPreferencesKey("allow_direct_shares")
    }
}
