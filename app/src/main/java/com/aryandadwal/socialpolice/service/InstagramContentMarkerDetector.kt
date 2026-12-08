package com.aryandadwal.socialpolice.service

enum class InstagramContentMarker {
    SUGGESTED_POST,
    SPONSORED_POST
}

/**
 * Matches only explicit Instagram UI labels. The caller runs this detector
 * only after the navigation classifier has identified the home feed.
 */
class InstagramContentMarkerDetector {

    fun classify(rawLabel: String): InstagramContentMarker? {
        val label = rawLabel
            .trim()
            .lowercase()
            .replace(Regex("\\s+"), " ")
            .trimEnd('.', ':', ' ')

        if (
            label == "sponsored" ||
            label.startsWith("sponsored ·") ||
            label.startsWith("sponsored by ") ||
            label == "paid partnership" ||
            label.startsWith("paid partnership with ")
        ) {
            return InstagramContentMarker.SPONSORED_POST
        }

        if (
            label == "suggested for you" ||
            label == "suggested posts" ||
            label == "because you follow" ||
            label == "recommended for you" ||
            label == "you might like" ||
            label == "posts you might like"
        ) {
            return InstagramContentMarker.SUGGESTED_POST
        }

        return null
    }
}
