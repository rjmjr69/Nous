package com.aetherai.app.data
object ChatScreenPolicy {
 fun shouldShowWelcome(messageCount:Int,isBusy:Boolean=false):Boolean = messageCount<=0 && !isBusy
 fun shouldShowConversation(messageCount:Int,isBusy:Boolean=false):Boolean = messageCount>0 || isBusy
 fun scaleResponseText(currentScale:Float,zoomFactor:Float):Float {
  val safeCurrent=if(currentScale.isFinite()&&currentScale>0f) currentScale else 1f
  if(!zoomFactor.isFinite()||zoomFactor<=0f) return safeCurrent.coerceIn(0.8f,2.4f)
  return (safeCurrent*zoomFactor).coerceIn(0.8f,2.4f)
 }
}
