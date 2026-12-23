package com.aetherai.app.data
import org.junit.Assert.assertEquals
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
 @Test fun responsePinchZoomIsBoundedAndComposesWithSharedPreference(){
  assertTrue(ChatScreenPolicy.scaleResponseText(1f,1.12f)>1f)
  assertTrue(ChatScreenPolicy.scaleResponseText(1f,1f/1.12f)<1f)
  assertTrue(ChatScreenPolicy.scaleResponseText(2.39f,1.12f)<=2.4f)
  assertTrue(ChatScreenPolicy.scaleResponseText(0.81f,0.5f)>=0.8f)
  assertTrue(ChatScreenPolicy.scaleResponseText(1.4f,Float.NaN)==1.4f)
  assertTrue(ChatScreenPolicy.scaleResponseText(1.4f,0f)==1.4f)
  val shared=ChatScreenPolicy.normalizeResponseTextScale(1.4f)
  val pinch=ChatScreenPolicy.scaleResponseText(1f,1.2f)
  assertTrue(kotlin.math.abs(ChatScreenPolicy.normalizeResponseTextScale(shared*pinch)-1.68f)<0.001f)
 }

 @Test fun sharedResponseScaleAppliesOnlyToAssistantMessages(){
  assertTrue(ChatScreenPolicy.sharedScaleForMessage(1.8f,true)==1f)
  assertTrue(ChatScreenPolicy.sharedScaleForMessage(1.8f,false)==1.8f)
  assertTrue(ChatScreenPolicy.sharedScaleForMessage(Float.NaN,false)==1f)
 }


    @Test
    fun routingModeLabelsRemainCompactAndUnknownModesDefaultToSmart() {
        assertEquals("Smart", ChatScreenPolicy.routingModeLabel("auto"))
        assertEquals("Free Only", ChatScreenPolicy.routingModeLabel("free_only"))
        assertEquals("Fastest", ChatScreenPolicy.routingModeLabel("speed"))
        assertEquals("Reasoning", ChatScreenPolicy.routingModeLabel("reasoning"))
        assertEquals("Smart", ChatScreenPolicy.routingModeLabel("unknown"))
        assertEquals("auto", ChatScreenPolicy.normalizeRoutingMode("unknown"))
    } 
 @Test fun routingModeRestoresPersistedSelectionAndHonorsFreeOnlyToggle(){
  assertEquals("reasoning",ChatScreenPolicy.initialRoutingMode("reasoning",false))
  assertEquals("speed",ChatScreenPolicy.initialRoutingMode("speed",true))
  assertEquals("free_only",ChatScreenPolicy.initialRoutingMode(null,true))
  assertEquals("auto",ChatScreenPolicy.initialRoutingMode("free_only",false))
  assertEquals("auto",ChatScreenPolicy.effectiveRoutingMode("free_only",false))
  assertEquals("free_only",ChatScreenPolicy.effectiveRoutingMode("auto",true))
  assertEquals("speed",ChatScreenPolicy.effectiveRoutingMode("speed",true))
  assertEquals("free_only",ChatScreenPolicy.effectiveRoutingMode("reasoning",true,true))
 }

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
