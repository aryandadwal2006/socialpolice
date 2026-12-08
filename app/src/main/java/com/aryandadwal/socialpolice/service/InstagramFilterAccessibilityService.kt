package com.aryandadwal.socialpolice.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.accessibilityservice.GestureDescription
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.aryandadwal.socialpolice.MainActivity
import com.aryandadwal.socialpolice.data.AppSettings
import com.aryandadwal.socialpolice.data.SettingsRepository
import com.aryandadwal.socialpolice.domain.instagram.InstagramSurface
import com.aryandadwal.socialpolice.domain.instagram.InstagramSurfaceClassifier
import com.aryandadwal.socialpolice.domain.instagram.InstagramUiSignals
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min

/**
 * Applies user-selected Instagram rules locally.
 *
 * App-transition events are used only to dismiss overlays when the user
 * leaves Instagram. The accessibility tree is traversed only when the
 * active package is Instagram. No node text is persisted.
 */
class InstagramFilterAccessibilityService : AccessibilityService() {

    private val mainHandler = Handler(Looper.getMainLooper())
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val classifier = InstagramSurfaceClassifier()
    private val markerDetector = InstagramContentMarkerDetector()
    private val overlayViews = mutableListOf<View>()

    private var currentSettings = AppSettings()
    private var overlaySignature = ""
    private var lastDiagnosticSignature = ""

    private val inspectRunnable = Runnable { inspectAndApply() }

    private val windowManager: WindowManager
        get() = getSystemService(WINDOW_SERVICE) as WindowManager

    override fun onServiceConnected() {
        super.onServiceConnected()

        serviceInfo = serviceInfo.apply {
            eventTypes =
                AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or
                AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED or
                AccessibilityEvent.TYPE_VIEW_SCROLLED or
                AccessibilityEvent.TYPE_VIEW_SELECTED or
                AccessibilityEvent.TYPE_VIEW_CLICKED
            // Receive package transition events so blockers are removed when
            // the user switches apps. Only Instagram content is traversed.
            packageNames = null
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            notificationTimeout = 150
            flags = flags or
                AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS or
                AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
        }

        FilterDiagnostics.setServiceConnected(this, true)

        serviceScope.launch {
            SettingsRepository(applicationContext).settings.collect { updated ->
                currentSettings = updated
                scheduleInspection(0)
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        if (event.packageName?.toString() != InstagramSurfaceClassifier.INSTAGRAM_PACKAGE) {
            // Accessibility overlays must never remain over a different app.
            val activePackage = rootInActiveWindow?.packageName?.toString()
            if (activePackage != InstagramSurfaceClassifier.INSTAGRAM_PACKAGE) {
                clearOverlays()
            }
            return
        }

        scheduleInspection(180)
    }

    override fun onInterrupt() {
        clearOverlays()
    }

    override fun onDestroy() {
        mainHandler.removeCallbacks(inspectRunnable)
        clearOverlays()
        FilterDiagnostics.setServiceConnected(this, false)
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun scheduleInspection(delayMillis: Long) {
        mainHandler.removeCallbacks(inspectRunnable)
        mainHandler.postDelayed(inspectRunnable, delayMillis)
    }

    private fun inspectAndApply() {
        val root = rootInActiveWindow
        if (
            root == null ||
            root.packageName?.toString() != InstagramSurfaceClassifier.INSTAGRAM_PACKAGE
        ) {
            clearOverlays()
            return
        }

        val screenWidth = resources.displayMetrics.widthPixels
        val screenHeight = resources.displayMetrics.heightPixels
        val snapshot = collectSnapshot(root, screenWidth, screenHeight)
        val classification = classifier.classify(snapshot.signals)
        val targets = mutableListOf<OverlayTarget>()

        if (classifier.shouldBlock(classification, currentSettings)) {
            val title = when (classification.surface) {
                InstagramSurface.REELS -> "Reels are turned off"
                InstagramSurface.EXPLORE -> "Explore is turned off"
                InstagramSurface.HOME_FEED -> "The home feed is turned off"
                InstagramSurface.STORY_VIEWER -> "Stories are turned off"
                else -> "This Instagram surface is hidden"
            }
            targets += OverlayTarget(
                key = "surface:" + classification.surface.name,
                title = title,
                description = "Your selected SocialPolice mode keeps this surface out of reach.",
                bounds = null,
                fullScreen = true
            )
        } else if (classification.surface == InstagramSurface.HOME_FEED) {
            // Only inspect feed labels after the navigation controls identify
            // the Home surface. DM/profile/story-viewer node text is not scanned.
            val homeFeedMarkers = collectFeedMarkers(root, screenWidth, screenHeight)

            if (currentSettings.hideStories) {
                snapshot.storiesTrayBounds?.let { bounds ->
                    targets += OverlayTarget(
                        key = "stories-tray",
                        title = "Stories are hidden",
                        description = "Stories are disabled in your current mode.",
                        bounds = bounds,
                        fullScreen = false
                    )
                }
            }

            homeFeedMarkers.forEach { marker ->
                val shouldBlock = when (marker.kind) {
                    InstagramContentMarker.SUGGESTED_POST ->
                        currentSettings.blockSuggestedPosts
                    InstagramContentMarker.SPONSORED_POST ->
                        currentSettings.blockSponsoredContent
                }

                if (shouldBlock && marker.bounds != null) {
                    val markerTitle = when (marker.kind) {
                        InstagramContentMarker.SUGGESTED_POST -> "Suggested post hidden"
                        InstagramContentMarker.SPONSORED_POST -> "Sponsored post hidden"
                    }
                    targets += OverlayTarget(
                        key = marker.kind.name + ":" + marker.bounds.flattenToString(),
                        title = markerTitle,
                        description = "This post matches a filter you enabled.",
                        bounds = marker.bounds,
                        fullScreen = false
                    )
                }
            }
        }

        val finalTargets = targets.distinctBy { it.key }.take(MAX_SIMULTANEOUS_BLOCKERS)
        val action = if (finalTargets.isEmpty()) {
            "No filter applied"
        } else {
            finalTargets.joinToString { it.title }
        }

        val diagnosticSignature = classification.surface.name + "|" + action
        if (diagnosticSignature != lastDiagnosticSignature) {
            FilterDiagnostics.recordInspection(
                context = this,
                surface = classification.surface.name,
                action = action
            )
            lastDiagnosticSignature = diagnosticSignature
        }

        syncOverlays(finalTargets)
    }

    private fun collectSnapshot(
        root: AccessibilityNodeInfo,
        screenWidth: Int,
        screenHeight: Int
    ): UiSnapshot {
        val navigationIds = linkedSetOf<String>()
        val navigationLabels = linkedSetOf<String>()
        val selectedNavigationLabels = linkedSetOf<String>()
        val selectedNavigationIds = linkedSetOf<String>()
        val surfaceIds = linkedSetOf<String>()
        val feedMarkers = mutableListOf<FeedMarkerCandidate>()
        var storiesTrayBounds: Rect? = null
        var visitedNodes = 0

        fun visit(node: AccessibilityNodeInfo, depth: Int, inheritedSelected: Boolean) {
            if (depth > MAX_TREE_DEPTH || visitedNodes >= MAX_TREE_NODES) return
            visitedNodes += 1

            val bounds = Rect()
            node.getBoundsInScreen(bounds)
            val rawId = node.viewIdResourceName.orEmpty()
            val normalizedId = rawId.substringAfterLast(":id/").substringAfterLast('/').lowercase()
            val nodeValue = if (bounds.width() > 0 && bounds.height() > 0 &&
                bounds.top >= (screenHeight * NAVIGATION_ZONE_TOP_FRACTION).toInt() &&
                bounds.top <= screenHeight
            ) {
                node.contentDescription?.toString()?.takeIf { it.isNotBlank() }
                    ?: node.text?.toString()?.takeIf { it.isNotBlank() }
            } else {
                null
            }

            val selected = inheritedSelected || node.isSelected || (node.isCheckable && node.isChecked)
            val bottomNavigationZone =
                bounds.width() > 0 &&
                bounds.height() > 0 &&
                bounds.top >= (screenHeight * NAVIGATION_ZONE_TOP_FRACTION).toInt() &&
                bounds.top <= screenHeight

            if (bottomNavigationZone) {
                if (normalizedId.isNotBlank()) {
                    navigationIds += normalizedId
                    if (selected) selectedNavigationIds += normalizedId
                }
                if (!nodeValue.isNullOrBlank()) {
                    val label = nodeValue.trim()
                    navigationLabels += label
                    if (selected) selectedNavigationLabels += label
                }
            }

            if (normalizedId.contains("story_viewer")) {
                surfaceIds += normalizedId
            }

            if (currentSettings.hideStories && storiesTrayBounds == null) {
                val isStoriesId = normalizedId.contains("stories_tray") ||
                    normalizedId.contains("story_tray") ||
                    normalizedId.contains("row_feed_stories") ||
                    normalizedId.contains("stories_container")
                if (isStoriesId && bounds.top >= 0 &&
                    bounds.top < (screenHeight * STORIES_ZONE_BOTTOM_FRACTION).toInt()
                ) {
                    storiesTrayBounds = findStoriesTrayBounds(node, screenWidth, screenHeight)
                }
            }

            for (index in 0 until node.childCount) {
                val child = node.getChild(index) ?: continue
                visit(child, depth + 1, selected)
            }
        }

        visit(root, 0, false)

        return UiSnapshot(
            signals = InstagramUiSignals(
                packageName = root.packageName?.toString().orEmpty(),
                navigationResourceIds = navigationIds,
                navigationLabels = navigationLabels,
                selectedNavigationLabels = selectedNavigationLabels,
                selectedNavigationResourceIds = selectedNavigationIds,
                surfaceResourceIds = surfaceIds
            ),
            feedMarkers = emptyList(),
            storiesTrayBounds = storiesTrayBounds
        )
    }

    /**
     * Run only for a screen already classified as Instagram HOME_FEED.
     * Text is compared transiently against exact UI markers and never retained.
     */
    private fun collectFeedMarkers(
        root: AccessibilityNodeInfo,
        screenWidth: Int,
        screenHeight: Int
    ): List<FeedMarkerCandidate> {
        val matches = mutableListOf<FeedMarkerCandidate>()
        var visitedNodes = 0

        fun visit(node: AccessibilityNodeInfo, depth: Int) {
            if (depth > MAX_TREE_DEPTH || visitedNodes >= MAX_TREE_NODES ||
                matches.size >= MAX_FEED_MARKERS
            ) return

            visitedNodes += 1
            val text = node.contentDescription?.toString()
                ?.takeIf { it.isNotBlank() }
                ?: node.text?.toString()?.takeIf { it.isNotBlank() }

            if (text != null) {
                val marker = markerDetector.classify(text)
                if (marker != null) {
                    val cardBounds = findFeedCardBounds(node, screenWidth, screenHeight)
                    if (cardBounds != null) matches += FeedMarkerCandidate(marker, cardBounds)
                }
            }

            for (index in 0 until node.childCount) {
                val child = node.getChild(index) ?: continue
                visit(child, depth + 1)
            }
        }

        visit(root, 0)
        return matches
    }

    private fun findFeedCardBounds(
        markerNode: AccessibilityNodeInfo,
        screenWidth: Int,
        screenHeight: Int
    ): Rect? {
        var candidate: AccessibilityNodeInfo? = markerNode.parent
        repeat(MAX_ANCESTOR_SEARCH) {
            val node = candidate ?: return null
            val rect = Rect()
            node.getBoundsInScreen(rect)

            val largeEnough = rect.width() >= (screenWidth * MIN_CARD_WIDTH_FRACTION).toInt()
            val plausibleHeight = rect.height() >= dp(MIN_CARD_HEIGHT_DP) &&
                rect.height() <= (screenHeight * MAX_CARD_HEIGHT_FRACTION).toInt()
            val inFeedArea = rect.top >= (screenHeight * FEED_AREA_TOP_FRACTION).toInt()

            if (largeEnough && plausibleHeight && inFeedArea) {
                return clampToScreen(rect, screenWidth, screenHeight)
            }
            candidate = node.parent
        }
        return null
    }

    private fun findStoriesTrayBounds(
        node: AccessibilityNodeInfo,
        screenWidth: Int,
        screenHeight: Int
    ): Rect? {
        var candidate: AccessibilityNodeInfo? = node
        repeat(MAX_ANCESTOR_SEARCH) {
            val current = candidate ?: return null
            val rect = Rect()
            current.getBoundsInScreen(rect)

            val wideEnough = rect.width() >= (screenWidth * MIN_STORIES_WIDTH_FRACTION).toInt()
            val plausibleHeight = rect.height() >= dp(MIN_STORIES_HEIGHT_DP) &&
                rect.height() <= dp(MAX_STORIES_HEIGHT_DP)
            val inTopArea = rect.top >= 0 &&
                rect.top < (screenHeight * STORIES_ZONE_BOTTOM_FRACTION).toInt()

            if (wideEnough && plausibleHeight && inTopArea) {
                return clampToScreen(rect, screenWidth, screenHeight)
            }
            candidate = current.parent
        }
        return null
    }

    private fun clampToScreen(rect: Rect, screenWidth: Int, screenHeight: Int): Rect {
        val left = rect.left.coerceIn(0, screenWidth)
        val top = rect.top.coerceIn(0, screenHeight)
        val right = rect.right.coerceIn(left, screenWidth)
        val bottom = rect.bottom.coerceIn(top, screenHeight)
        return Rect(left, top, right, bottom)
    }

    private fun syncOverlays(targets: List<OverlayTarget>) {
        val nextSignature = targets.joinToString("||") { target ->
            target.key + ":" + (target.bounds?.flattenToString() ?: "full")
        }

        if (nextSignature == overlaySignature) return

        clearOverlays()
        overlaySignature = nextSignature
        if (targets.isEmpty()) return

        targets.forEach { target ->
            val view = if (target.fullScreen) {
                createFullScreenOverlay(target)
            } else {
                createCardOverlay(target)
            }

            val params = if (target.fullScreen) {
                WindowManager.LayoutParams(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                    PixelFormat.TRANSLUCENT
                ).apply {
                    gravity = Gravity.TOP or Gravity.START
                    title = "SocialPolice filter"
                }
            } else {
                val rect = target.bounds ?: return@forEach
                if (rect.width() <= 0 || rect.height() <= 0) return@forEach
                WindowManager.LayoutParams(
                    rect.width(),
                    rect.height(),
                    WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                    PixelFormat.TRANSLUCENT
                ).apply {
                    gravity = Gravity.TOP or Gravity.START
                    x = rect.left
                    y = rect.top
                    title = "SocialPolice post filter"
                }
            }

            try {
                windowManager.addView(view, params)
                overlayViews += view
            } catch (_: RuntimeException) {
                // If Android rejects an overlay, fail open instead of disrupting Instagram.
            }
        }
    }

    private fun createFullScreenOverlay(target: OverlayTarget): View {
        val root = FrameLayout(this).apply {
            setBackgroundColor(Color.argb(246, 10, 18, 15))
            isClickable = true
            isFocusable = false
        }

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(26), dp(24), dp(22))
            background = roundedBackground(Color.rgb(24, 49, 39), dp(26))
        }

        val eyebrow = textView("SOCIALPOLICE", 11f, Color.rgb(177, 213, 190), true)
        val title = textView(target.title, 23f, Color.WHITE, true).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(8))
        }
        val description = textView(
            target.description,
            14f,
            Color.rgb(220, 231, 223),
            false
        ).apply {
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(20))
        }

        val backButton = actionButton("Go back") {
            performGlobalAction(GLOBAL_ACTION_BACK)
            mainHandler.postDelayed({ scheduleInspection(0) }, 350)
        }
        val settingsButton = actionButton("Change filtering rules") {
            clearOverlays()
            val intent = Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(intent)
        }

        panel.addView(eyebrow)
        panel.addView(title)
        panel.addView(description)
        panel.addView(backButton)
        panel.addView(settingsButton)

        val panelParams = FrameLayout.LayoutParams(
            dp(330),
            FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.CENTER
        ).apply {
            leftMargin = dp(24)
            rightMargin = dp(24)
        }
        root.addView(panel, panelParams)
        return root
    }

    private fun createCardOverlay(target: OverlayTarget): View {
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = roundedBackground(Color.rgb(24, 49, 39), dp(16))
            isClickable = true
            isFocusable = false
        }

        val title = textView(target.title, 14f, Color.WHITE, true).apply {
            gravity = Gravity.CENTER
        }
        val description = textView(
            "Hidden by your current SocialPolice rules.",
            11f,
            Color.rgb(220, 231, 223),
            false
        ).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(5), 0, dp(8))
        }
        val skipButton = actionButton("Skip this post") {
            removeSingleOverlay(panel)
            overlaySignature = ""
            mainHandler.postDelayed({ performUserRequestedSwipe() }, 90)
        }

        panel.addView(title)
        panel.addView(description)
        panel.addView(skipButton)
        return panel
    }

    private fun performUserRequestedSwipe() {
        val width = resources.displayMetrics.widthPixels.toFloat()
        val height = resources.displayMetrics.heightPixels.toFloat()
        val startY = min(height - dp(80).toFloat(), height * 0.78f)
        val endY = max(dp(90).toFloat(), startY - dp(360).toFloat())
        val path = Path().apply {
            moveTo(width * 0.5f, startY)
            lineTo(width * 0.5f, endY)
        }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 260))
            .build()

        dispatchGesture(
            gesture,
            object : GestureResultCallback() {
                override fun onCompleted(gestureDescription: GestureDescription?) {
                    scheduleInspection(250)
                }

                override fun onCancelled(gestureDescription: GestureDescription?) {
                    scheduleInspection(250)
                }
            },
            mainHandler
        )
    }

    private fun actionButton(label: String, action: () -> Unit): Button {
        return Button(this).apply {
            text = label
            textSize = 13f
            setTextColor(Color.WHITE)
            isAllCaps = false
            backgroundTintList = android.content.res.ColorStateList.valueOf(Color.rgb(55, 112, 83))
            setOnClickListener { action() }
        }
    }

    private fun textView(text: String, sizeSp: Float, color: Int, bold: Boolean): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = sizeSp
            setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
    }

    private fun roundedBackground(color: Int, radius: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius.toFloat()
            setStroke(dp(1), Color.argb(45, 220, 245, 228))
        }
    }

    private fun removeSingleOverlay(view: View) {
        try {
            if (view.parent != null) windowManager.removeViewImmediate(view)
        } catch (_: RuntimeException) {
            // The system may already have removed the window.
        }
        overlayViews.remove(view)
    }

    private fun clearOverlays() {
        overlayViews.toList().forEach(::removeSingleOverlay)
        overlayViews.clear()
        overlaySignature = ""
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private data class UiSnapshot(
        val signals: InstagramUiSignals,
        val feedMarkers: List<FeedMarkerCandidate>,
        val storiesTrayBounds: Rect?
    )

    private data class FeedMarkerCandidate(
        val kind: InstagramContentMarker,
        val bounds: Rect?
    )

    private data class OverlayTarget(
        val key: String,
        val title: String,
        val description: String,
        val bounds: Rect?,
        val fullScreen: Boolean
    )

    companion object {
        private const val MAX_TREE_DEPTH = 24
        private const val MAX_TREE_NODES = 900
        private const val MAX_ANCESTOR_SEARCH = 6
        private const val MAX_FEED_MARKERS = 6
        private const val MAX_SIMULTANEOUS_BLOCKERS = 3

        private const val NAVIGATION_ZONE_TOP_FRACTION = 0.72f
        private const val STORIES_ZONE_BOTTOM_FRACTION = 0.42f
        private const val FEED_AREA_TOP_FRACTION = 0.18f
        private const val MIN_CARD_WIDTH_FRACTION = 0.78f
        private const val MAX_CARD_HEIGHT_FRACTION = 0.72f
        private const val MIN_STORIES_WIDTH_FRACTION = 0.64f
        private const val MIN_CARD_HEIGHT_DP = 145
        private const val MIN_STORIES_HEIGHT_DP = 54
        private const val MAX_STORIES_HEIGHT_DP = 300

        fun isEnabled(context: Context): Boolean {
            val expected = ComponentName(
                context,
                InstagramFilterAccessibilityService::class.java
            ).flattenToString()

            val enabledServices = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ).orEmpty()

            return enabledServices.split(':').any { it.equals(expected, ignoreCase = true) }
        }
    }
}
