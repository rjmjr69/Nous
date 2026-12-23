package com.aetherai.app.data
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
class ChatScreenPolicyTest {
 @Test fun welcomeOnlyAppearsForEmptyConversation(){assertTrue(ChatScreenPolicy.shouldShowWelcome(0));assertFalse(ChatScreenPolicy.shouldShowWelcome(0,true));assertFalse(ChatScreenPolicy.shouldShowWelcome(1));assertFalse(ChatScreenPolicy.shouldShowWelcome(20))}
 @Test fun messagesUseConversationSurface(){assertFalse(ChatScreenPolicy.shouldShowConversation(0));assertTrue(ChatScreenPolicy.shouldShowConversation(0,true));assertTrue(ChatScreenPolicy.shouldShowConversation(1));assertTrue(ChatScreenPolicy.shouldShowConversation(20))}
 @Test fun responseScalePreferenceNormalizesBoundsAndInvalidValues(){
  assertTrue(ChatScreenPolicy.normalizeResponseTextScale(Float.NaN)==1f)
  assertTrue(ChatScreenPolicy.normalizeResponseTextScale(Float.POSITIVE_INFINITY)==1f)
  assertTrue(ChatScreenPolicy.normalizeResponseTextScale(0.1f)==0.8f)
  assertTrue(ChatScreenPolicy.normalizeResponseTextScale(3f)==2.4f)
  assertTrue(ChatScreenPolicy.normalizeResponseTextScale(1.25f)==1.25f)
 }
}
