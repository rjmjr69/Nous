package com.aetherai.app

import com.aetherai.app.data.ApiKeyClipboard
import com.aetherai.app.data.PollinationsDeviceAuth
import com.aetherai.app.data.PollinationsDeviceAuth.PollOutcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PollinationsSignInTest {

    @Test
    fun parsesDeviceCodeResponse() {
        val body = """{"device_code":"dev123","user_code":"ABCD-1234","verification_uri":"https://enter.pollinations.ai/device","verification_uri_complete":"https://enter.pollinations.ai/device?user_code=ABCD-1234","expires_in":1800,"interval":5}"""
        val code = PollinationsDeviceAuth.parseDeviceCode(body)
        assertNotNull(code)
        assertEquals("dev123", code!!.deviceCode)
        assertEquals("ABCD-1234", code.userCode)
        assertEquals(5, code.intervalSec)
        assertEquals(1800, code.expiresInSec)
    }

    @Test
    fun rejectsDeviceCodeResponseWithoutCodes() {
        assertNull(PollinationsDeviceAuth.parseDeviceCode("""{"error":"nope"}"""))
        assertNull(PollinationsDeviceAuth.parseDeviceCode("not json"))
    }

    @Test
    fun treatsAuthorizationPendingAsNormalWaiting() {
        val outcome = PollinationsDeviceAuth.classifyPollOutcome(400, """{"error":"authorization_pending"}""")
        assertEquals(PollOutcome.Pending, outcome)
        assertEquals(PollOutcome.SlowDown, PollinationsDeviceAuth.classifyPollOutcome(400, """{"error":"slow_down"}"""))
    }

    @Test
    fun reportsDeniedAndExpiredCodes() {
        assertTrue(PollinationsDeviceAuth.classifyPollOutcome(400, """{"error":"access_denied"}""") is PollOutcome.Failed)
        assertTrue(PollinationsDeviceAuth.classifyPollOutcome(400, """{"error":"expired_token"}""") is PollOutcome.Failed)
        assertTrue(PollinationsDeviceAuth.classifyPollOutcome(500, "oops") is PollOutcome.Failed)
    }

    @Test
    fun findsIssuedKeyInSeveralResponseShapes() {
        val a = PollinationsDeviceAuth.classifyPollOutcome(200, """{"access_token":"sk_abc123","token_type":"Bearer"}""")
        assertEquals(PollOutcome.Granted("sk_abc123"), a)
        val b = PollinationsDeviceAuth.classifyPollOutcome(200, """{"something_else":"sk_xyz789"}""")
        assertEquals(PollOutcome.Granted("sk_xyz789"), b)
    }

    @Test
    fun pollinationsDeviceFlowRejectsPublishableKeysAndArbitraryTokens() {
        assertNull(PollinationsDeviceAuth.extractKey(org.json.JSONObject("""{"access_token":"pk_app123"}""")))
        assertNull(PollinationsDeviceAuth.extractKey(org.json.JSONObject("""{"api_key":"not-a-secret"}""")))
        assertEquals(
            PollOutcome.Failed("Unexpected response from Pollinations (HTTP 200)."),
            PollinationsDeviceAuth.classifyPollOutcome(200, """{"access_token":"pk_app123"}""")
        )
    }

    @Test
    fun extractsGeminiKeyFromClipboardText() {
        val key = "AIzaSyA1b2C3d4E5f6G7h8I9j0K1l2M3n4O5p6Q"
        assertEquals(key, ApiKeyClipboard.extractGeminiKey(key))
        assertEquals(key, ApiKeyClipboard.extractGeminiKey("My key: $key  "))
        assertNull(ApiKeyClipboard.extractGeminiKey("hello world"))
        assertNull(ApiKeyClipboard.extractGeminiKey(null))
    }
}
