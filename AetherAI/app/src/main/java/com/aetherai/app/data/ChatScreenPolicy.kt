package com.aetherai.app.data
object ChatScreenPolicy {
 fun shouldShowWelcome(messageCount:Int,isBusy:Boolean=false):Boolean = messageCount<=0 && !isBusy
 fun shouldShowConversation(messageCount:Int,isBusy:Boolean=false):Boolean = messageCount>0 || isBusy
 fun normalizeResponseTextScale(scale:Float):Float =
  if(scale.isFinite()) scale.coerceIn(0.8f,2.4f) else 1f
 fun scaleResponseText(currentScale:Float,zoomFactor:Float):Float {
  val safeCurrent=normalizeResponseTextScale(currentScale)
  if(!zoomFactor.isFinite()||zoomFactor<=0f) return safeCurrent
  return normalizeResponseTextScale(safeCurrent*zoomFactor)
 }
 fun sharedScaleForMessage(sharedScale:Float,isFromUser:Boolean):Float =
  if(isFromUser) 1f else normalizeResponseTextScale(sharedScale)
 fun normalizeRoutingMode(mode:String):String = when(mode) {
  "free_only", "speed", "reasoning" -> mode
  else -> "auto"
 }
 fun routingModeLabel(mode:String):String = when(normalizeRoutingMode(mode)) {
  "free_only" -> "Free Only"
  "speed" -> "Fastest"
  "reasoning" -> "Reasoning"
  else -> "Smart"
 }
}
