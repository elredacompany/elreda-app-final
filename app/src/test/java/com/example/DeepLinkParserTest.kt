package com.example

import com.example.data.api.DeepLinkParser
import com.example.data.api.TrafficSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DeepLinkParserTest {

    @Test
    fun `parses https app link with designId and shareId`() {
        val url = "https://elreda-paints.web.app/d/paint-breeze-finish-0552?shareId=shr_abc123&src=whatsapp"
        val parsed = DeepLinkParser.parseUri(url)

        assertNotNull(parsed)
        assertEquals("paint-breeze-finish-0552", parsed?.designId)
        assertNull(parsed?.colorCode)
        assertEquals("shr_abc123", parsed?.shareId)
        assertEquals(TrafficSource.WHATSAPP, parsed?.source)
        assertFalse(parsed!!.isDeferredInstall)
        assertTrue(parsed.hasDirectContentTarget)
    }

    @Test
    fun `parses custom scheme deep link for jotun color`() {
        val url = "elreda://color/0552?shareId=shr_color1&src=ig"
        val parsed = DeepLinkParser.parseUri(url)

        assertNotNull(parsed)
        assertEquals("0552", parsed?.colorCode)
        assertNull(parsed?.designId)
        assertEquals("shr_color1", parsed?.shareId)
        assertEquals(TrafficSource.INSTAGRAM, parsed?.source)
    }

    @Test
    fun `detects facebook tiktok and google click ids automatically`() {
        val fb = DeepLinkParser.parseUri("https://elreda-paints.web.app/?design=wood-marble-combo-reda-1&fbclid=IwAR123")
        val tt = DeepLinkParser.parseUri("https://elreda-paints.web.app/?design=wood-marble-combo-reda-1&ttclid=TT999")
        val gg = DeepLinkParser.parseUri("https://elreda-paints.web.app/?design=wood-marble-combo-reda-1&gclid=Cj0KC")

        assertEquals(TrafficSource.FACEBOOK, fb?.source)
        assertEquals(TrafficSource.TIKTOK, tt?.source)
        assertEquals(TrafficSource.GOOGLE, gg?.source)
    }

    @Test
    fun `parses url encoded play install referrer for deferred routing`() {
        val encodedReferrer = "designId%3Dpaint-reception-breeze-0552%26shareId%3Dshr_999%26src%3Dfacebook"
        val parsed = DeepLinkParser.parseInstallReferrer(encodedReferrer)

        assertNotNull(parsed)
        assertEquals("paint-reception-breeze-0552", parsed?.designId)
        assertEquals("shr_999", parsed?.shareId)
        assertEquals(TrafficSource.FACEBOOK, parsed?.source)
        assertTrue(parsed!!.isDeferredInstall)
    }

    @Test
    fun `ignores generic google play organic install referrer`() {
        val organic = "utm_source=google-play&utm_medium=organic"
        assertNull(DeepLinkParser.parseInstallReferrer(organic))
    }

    @Test
    fun `rejects unsafe script or path traversal ids`() {
        assertNull(DeepLinkParser.sanitizeId("../etc/passwd"))
        assertNull(DeepLinkParser.sanitizeId("<script>alert(1)</script>"))
        assertEquals("paint-room-breeze-0552", DeepLinkParser.sanitizeId(" paint-room-breeze-0552 "))
    }

    @Test
    fun `builds unified campaign link with source and optional design`() {
        val general = DeepLinkParser.buildCampaignLink(TrafficSource.TIKTOK, campaign = "ramadan")
        val designLink = DeepLinkParser.buildCampaignLink(TrafficSource.FACEBOOK, designId = "wood-warmth-elegance-reda")

        assertEquals("https://elreda-paints.web.app?src=tiktok&utm_campaign=ramadan", general)
        assertEquals("https://elreda-paints.web.app/d/wood-warmth-elegance-reda?src=facebook", designLink)
    }
}
