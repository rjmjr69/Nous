package com.aetherai.app

import com.aetherai.app.data.SocialHubHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class SocialHubHelperTest {
    @Test
    fun parsesExplicitAndGenericSocialShareCommands() {
        val parsedX = SocialHubHelper.parseSocialPostCommand("post to X: Hello from NOUS!")
        assertEquals("X", parsedX?.first)
        assertEquals("Hello from NOUS!", parsedX?.second)

        val parsedGeneric = SocialHubHelper.parseSocialPostCommand(
            "post to social media: Launching our new build today"
        )
        assertEquals(null, parsedGeneric?.first)
        assertEquals("Launching our new build today", parsedGeneric?.second)
    }

    @Test
    fun resolvesKnownPlatformsWithoutEmbeddedLoginSessions() {
        assertEquals("x", SocialHubHelper.findPlatform("twitter")?.id)
        assertEquals("reddit", SocialHubHelper.findPlatform("Reddit")?.id)
        assertEquals("linkedin", SocialHubHelper.findPlatform("LinkedIn")?.id)
        assertNull(SocialHubHelper.findPlatform("unknown-network"))
    }

    @Test
    fun rejectsBlankSocialShareCommands() {
        assertNull(SocialHubHelper.parseSocialPostCommand("post to X:"))
        assertNull(SocialHubHelper.parseSocialPostCommand("open social login"))
    }
}
