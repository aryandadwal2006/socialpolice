package com.aryandadwal.socialpolice.service

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InstagramContentMarkerDetectorTest {

    private val detector = InstagramContentMarkerDetector()

    @Test
    fun detectsExactSponsoredUiMarkers() {
        assertEquals(InstagramContentMarker.SPONSORED_POST, detector.classify("Sponsored"))
        assertEquals(InstagramContentMarker.SPONSORED_POST, detector.classify("Paid partnership"))
        assertEquals(
            InstagramContentMarker.SPONSORED_POST,
            detector.classify("Sponsored by Example")
        )
    }

    @Test
    fun detectsExactSuggestedUiMarkers() {
        assertEquals(
            InstagramContentMarker.SUGGESTED_POST,
            detector.classify("Suggested for you")
        )
        assertEquals(
            InstagramContentMarker.SUGGESTED_POST,
            detector.classify("Suggested posts")
        )
        assertEquals(
            InstagramContentMarker.SUGGESTED_POST,
            detector.classify("Recommended for you")
        )
    }

    @Test
    fun doesNotTreatOrdinaryTextAsFeedMarkers() {
        assertNull(detector.classify("I was sponsored to do this"))
        assertNull(detector.classify("A suggested idea for lunch"))
        assertNull(detector.classify("Hey, are you free tomorrow?"))
        assertNull(detector.classify("Sponsored content is annoying"))
    }
}
