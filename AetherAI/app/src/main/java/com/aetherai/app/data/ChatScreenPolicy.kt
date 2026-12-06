package com.aetherai.app.data
object ChatScreenPolicy {
 fun shouldShowWelcome(messageCount:Int,isBusy:Boolean=false):Boolean = messageCount<=0 && !isBusy
 fun shouldShowConversation(messageCount:Int,isBusy:Boolean=false):Boolean = messageCount>0 || isBusy
}
