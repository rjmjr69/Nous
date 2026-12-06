package com.aetherai.app

import com.aetherai.app.data.SocialHubHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SocialHubHelperTest {
    @Test
    fun parsesSocialPostCommandsAndPlatforms() {
        val parsedX = SocialHubHelper.parseSocialPostCommand("post to X: Hello from NOUS!")
        assertNotNull(parsedX)
        assertEquals("X", parsedX?.first)
        assertEquals("Hello from NOUS!", parsedX?.second)

        val parsedGeneric = SocialHubHelper.parseSocialPostCommand("post to social media: Launching our new build today")
        assertNotNull(parsedGeneric)
        assertEquals(null, parsedGeneric?.first)
        assertEquals("Launching our new build today", parsedGeneric?.second)
    }

    @Test
    fun buildsComposeUrlsForSupportedPlatforms() {
        val xSpec = SocialHubHelper.findPlatform("twitter")
        assertNotNull(xSpec)
        val url = SocialHubHelper.buildComposeUrl(xSpec!!, "Testing NOUS")
        assertTrue(url.startsWith("https://x.com/intent/post?text=Testing"))
    }

    @Test
    fun socialBrowserNavigationRequiresHttpsAndKnownHosts() {
        assertTrue(SocialHubHelper.isAllowedBrowserNavigation("https://x.com/i/flow/login"))
        assertTrue(SocialHubHelper.isAllowedBrowserNavigation("https://m.facebook.com/login/"))
        assertTrue(SocialHubHelper.isAllowedBrowserNavigation("https://accounts.google.com/"))
        assertFalse(SocialHubHelper.isAllowedBrowserNavigation("http://x.com/"))
        assertFalse(SocialHubHelper.isAllowedBrowserNavigation("javascript:alert(1)"))
        assertFalse(SocialHubHelper.isAllowedBrowserNavigation("https://evil.example/"))
        assertFalse(SocialHubHelper.isAllowedBrowserNavigation("https://user@x.com/"))
        assertFalse(SocialHubHelper.isAllowedBrowserNavigation("https://x.com:8443/"))
    }

}
