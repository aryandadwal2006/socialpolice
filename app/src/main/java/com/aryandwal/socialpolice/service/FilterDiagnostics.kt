package com.aryandadwal.socialpolice.service

import android.content.Context

data class FilterDiagnosticsSnapshot(
    val serviceConnected: Boolean = false,
    val lastSurface: String = "Not detected yet",
    val lastAction: String = "No filter action yet",
    val blockedEvents: Int = 0,
    val lastUpdatedMillis: Long = 0L
)

/**
 * Stores only coarse local diagnostics. No screen text, account identifiers,
 * captions, message bodies, or screenshots are persisted.
 */
object FilterDiagnostics {
    private const val PREFS = "socialpolice_filter_diagnostics"
    private const val KEY_CONNECTED = "service_connected"
    private const val KEY_SURFACE = "last_surface"
    private const val KEY_ACTION = "last_action"
    private const val KEY_BLOCKED_EVENTS = "blocked_events"
    private const val KEY_UPDATED_AT = "last_updated_at"
    private const val KEY_LAST_BLOCK_SIGNATURE = "last_block_signature"

    fun setServiceConnected(context: Context, connected: Boolean) {
        preferences(context).edit()
            .putBoolean(KEY_CONNECTED, connected)
            .putLong(KEY_UPDATED_AT, System.currentTimeMillis())
            .apply()
    }

    fun recordInspection(context: Context, surface: String, action: String) {
        val prefs = preferences(context)
        val previousSignature = prefs.getString(KEY_LAST_BLOCK_SIGNATURE, "").orEmpty()
        val currentSignature = surface + "|" + action
        val isBlocking = action != "No filter applied" && !action.startsWith("Not enforced:")

        val editor = prefs.edit()
            .putString(KEY_SURFACE, surface)
            .putString(KEY_ACTION, action)
            .putLong(KEY_UPDATED_AT, System.currentTimeMillis())

        if (isBlocking && currentSignature != previousSignature) {
            editor.putInt(KEY_BLOCKED_EVENTS, prefs.getInt(KEY_BLOCKED_EVENTS, 0) + 1)
            editor.putString(KEY_LAST_BLOCK_SIGNATURE, currentSignature)
        } else if (!isBlocking) {
            editor.putString(KEY_LAST_BLOCK_SIGNATURE, "")
        }

        editor.apply()
    }

    fun snapshot(context: Context): FilterDiagnosticsSnapshot {
        val prefs = preferences(context)
        return FilterDiagnosticsSnapshot(
            serviceConnected = prefs.getBoolean(KEY_CONNECTED, false),
            lastSurface = prefs.getString(KEY_SURFACE, "Not detected yet") ?: "Not detected yet",
            lastAction = prefs.getString(KEY_ACTION, "No filter action yet") ?: "No filter action yet",
            blockedEvents = prefs.getInt(KEY_BLOCKED_EVENTS, 0),
            lastUpdatedMillis = prefs.getLong(KEY_UPDATED_AT, 0L)
        )
    }

    private fun preferences(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
