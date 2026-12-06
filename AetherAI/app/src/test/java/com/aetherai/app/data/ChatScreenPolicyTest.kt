package com.aetherai.app.data
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
class ChatScreenPolicyTest {
 @Test fun welcomeOnlyAppearsForEmptyConversation(){assertTrue(ChatScreenPolicy.shouldShowWelcome(0));assertFalse(ChatScreenPolicy.shouldShowWelcome(0,true));assertFalse(ChatScreenPolicy.shouldShowWelcome(1));assertFalse(ChatScreenPolicy.shouldShowWelcome(20))}
 @Test fun messagesUseConversationSurface(){assertFalse(ChatScreenPolicy.shouldShowConversation(0));assertTrue(ChatScreenPolicy.shouldShowConversation(0,true));assertTrue(ChatScreenPolicy.shouldShowConversation(1));assertTrue(ChatScreenPolicy.shouldShowConversation(20))}
 @Test fun responseZoomIsClampedAndIndependentOfChatLayout(){
  assertEquals(1.5f,ChatScreenPolicy.scaleResponseText(1f,1.5f),0.0001f)
  assertEquals(2.4f,ChatScreenPolicy.scaleResponseText(2f,2f),0.0001f)
  assertEquals(0.8f,ChatScreenPolicy.scaleResponseText(1f,0.1f),0.0001f)
 }
 @Test fun invalidZoomDoesNotChangeSafeScale(){
  assertEquals(1.2f,ChatScreenPolicy.scaleResponseText(1.2f,Float.NaN),0.0001f)
  assertEquals(1f,ChatScreenPolicy.scaleResponseText(Float.NaN,Float.NaN),0.0001f)
 }

}
