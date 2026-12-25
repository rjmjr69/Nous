package com.aetherai.app.data
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
class ChatScreenPolicyTest {
 @Test fun welcomeOnlyAppearsForEmptyConversation(){assertTrue(ChatScreenPolicy.shouldShowWelcome(0));assertFalse(ChatScreenPolicy.shouldShowWelcome(0,true));assertFalse(ChatScreenPolicy.shouldShowWelcome(1));assertFalse(ChatScreenPolicy.shouldShowWelcome(20))}
 @Test fun messagesUseConversationSurface(){assertFalse(ChatScreenPolicy.shouldShowConversation(0));assertTrue(ChatScreenPolicy.shouldShowConversation(0,true));assertTrue(ChatScreenPolicy.shouldShowConversation(1));assertTrue(ChatScreenPolicy.shouldShowConversation(20))}
 @Test fun responseTextZoomClampsToReadableBounds(){
  assertTrue(ChatScreenPolicy.scaleResponseText(1f,0.5f)==0.8f)
  assertTrue(ChatScreenPolicy.scaleResponseText(2f,2f)==2.4f)
  assertTrue(ChatScreenPolicy.scaleResponseText(1f,1.25f)==1.25f)
 }
 @Test fun responseTextZoomIgnoresInvalidFactors(){
  assertTrue(ChatScreenPolicy.scaleResponseText(1.2f,Float.NaN)==1.2f)
  assertTrue(ChatScreenPolicy.scaleResponseText(1.2f,0f)==1.2f)
  assertTrue(ChatScreenPolicy.scaleResponseText(3f,Float.POSITIVE_INFINITY)==2.4f)
 }
}
