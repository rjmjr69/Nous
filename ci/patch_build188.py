from pathlib import Path
import sys
r=Path(sys.argv[1])
def change(rel, fn):
 p=r/rel; p.parent.mkdir(parents=True,exist_ok=True); old=p.read_text() if p.exists() else ""; new=fn(old)
 if old!=new: p.write_text(new); print("UPDATED",rel)
def main(s):
 s=s.replace('versionCode = 187','versionCode = 188',1).replace('versionName = "1.10.141"','versionName = "1.10.142"',1)
 a=s.index('            if (selectedTab == "Chat" && chatFocusMode) {')
 b=s.index('            if (flashlightEnabled) {',a)
 s=s[:a]+'''            if (selectedTab == "Chat") {
                ChatTopBar(
                    title = currentChatTitle, hasMessages = messages.isNotEmpty(), isExpanded = chatFocusMode,
                    onNewChat = { if (busy) interruptThinking(); openChat(null) }, onHistory = { navigateToTab("History") },
                    onSettings = { showSettings = true },
                    onCopyChat = { copyText(messages.joinToString("\\n\\n") { (if (it.fromUser) "You: " else "NOUS: ") + it.text }) },
                    onExport = { exportTarget = currentChatTitle to messages.toList() },
                    onToggleExpand = { chatFocusMode = !chatFocusMode; if (chatFocusMode) { showPhoneShortcuts = false; showSystemShortcuts = false } }
                )
            } else {
                Header(onSettings = { showSettings = true }, canExport = messages.isNotEmpty(),
                    onExport = { exportTarget = currentChatTitle to messages.toList() },
                    onCopyChat = { copyText(messages.joinToString("\\n\\n") { (if (it.fromUser) "You: " else "NOUS: ") + it.text }) })
            }
'''+s[b:]
 s=s.replace('.padding(horizontal = if (chatFocusMode) 10.dp else 16.dp),\n                contentPadding = PaddingValues(vertical = if (chatFocusMode) 8.dp else 14.dp),','.padding(horizontal = if (chatFocusMode) 12.dp else 18.dp),\n                contentPadding = PaddingValues(vertical = if (chatFocusMode) 10.dp else 18.dp),',1)
 s=s.replace('''                        onCopy = { copyText(m.text) },
                        onCopyDiagnostics = {''','''                        onCopy = { copyText(m.text) },
                        onFeedback = { positive ->
                            val fp = context.getSharedPreferences("nous_response_feedback", android.content.Context.MODE_PRIVATE)
                            val key = if (positive) "helpful_count" else "not_helpful_count"
                            fp.edit().putInt(key, fp.getInt(key, 0) + 1).apply()
                            android.widget.Toast.makeText(context, "Feedback saved on this device", android.widget.Toast.LENGTH_SHORT).show()
                        },
                        onCopyDiagnostics = {''',1)
 return s
change("app/build.gradle.kts",lambda s:s.replace('versionCode = 187','versionCode = 188',1).replace('versionName = "1.10.141"','versionName = "1.10.142"',1))
def chat(s):
 a=s.index('            if (selectedTab == "Chat" && chatFocusMode) {'); b=s.index('            if (flashlightEnabled) {',a)
 block='''            if (selectedTab == "Chat") {
                ChatTopBar(title=currentChatTitle, hasMessages=messages.isNotEmpty(), isExpanded=chatFocusMode,
                    onNewChat={ if(busy) interruptThinking(); openChat(null) }, onHistory={ navigateToTab("History") }, onSettings={ showSettings=true },
                    onCopyChat={ copyText(messages.joinToString("\\n\\n") { (if(it.fromUser) "You: " else "NOUS: ")+it.text }) },
                    onExport={ exportTarget=currentChatTitle to messages.toList() },
                    onToggleExpand={ chatFocusMode=!chatFocusMode; if(chatFocusMode){showPhoneShortcuts=false;showSystemShortcuts=false} })
            } else {
                Header(onSettings={showSettings=true}, canExport=messages.isNotEmpty(),
                    onExport={exportTarget=currentChatTitle to messages.toList()},
                    onCopyChat={copyText(messages.joinToString("\\n\\n") { (if(it.fromUser) "You: " else "NOUS: ")+it.text })})
            }
'''
 s=s[:a]+block+s[b:]
 s=s.replace('.padding(horizontal = if (chatFocusMode) 10.dp else 16.dp),\n                contentPadding = PaddingValues(vertical = if (chatFocusMode) 8.dp else 14.dp),','.padding(horizontal = if (chatFocusMode) 12.dp else 18.dp),\n                contentPadding = PaddingValues(vertical = if (chatFocusMode) 10.dp else 18.dp),',1)
 s=s.replace('''                        onCopy = { copyText(m.text) },
                        onCopyDiagnostics = {''','''                        onCopy = { copyText(m.text) },
                        onFeedback = { positive ->
                            val fp=context.getSharedPreferences("nous_response_feedback",android.content.Context.MODE_PRIVATE)
                            val key=if(positive) "helpful_count" else "not_helpful_count"
                            fp.edit().putInt(key,fp.getInt(key,0)+1).apply()
                            android.widget.Toast.makeText(context,"Feedback saved on this device",android.widget.Toast.LENGTH_SHORT).show()
                        },
                        onCopyDiagnostics = {''',1)
 return s
change("app/src/main/java/com/aetherai/app/MainActivity.kt",chat)
def add_top(s):
 marker='@Composable\nprivate fun Header('
 if 'private fun ChatTopBar(' in s:return s
 code='''@Composable
private fun ChatTopBar(title:String,hasMessages:Boolean,isExpanded:Boolean,onNewChat:()->Unit,onHistory:()->Unit,onSettings:()->Unit,onCopyChat:()->Unit,onExport:()->Unit,onToggleExpand:()->Unit) {
 val ui=LocalNousUi.current
 var menu by remember { mutableStateOf(false) }
 Row(Modifier.fillMaxWidth().background(ui.bgColor).padding(horizontal=12.dp,vertical=7.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
  IconButton(onClick=onHistory,modifier=Modifier.size(42.dp)){Icon(Icons.Default.Menu,contentDescription="Conversation history",tint=OnInk)}
  NousLogoMark(size=32.dp)
  Column(Modifier.weight(1f)){Text("NOUS",color=OnInk,fontWeight=FontWeight.ExtraBold,fontSize=16.sp,letterSpacing=1.1.sp);Text(title,color=Muted,fontSize=10.sp,maxLines=1,overflow=TextOverflow.Ellipsis)}
  IconButton(onClick=onNewChat,modifier=Modifier.size(42.dp)){Icon(Icons.Default.Add,contentDescription="New chat",tint=Cyan)}
  Box { IconButton(onClick={menu=true},modifier=Modifier.size(42.dp)){Icon(Icons.Default.MoreVert,contentDescription="Chat options",tint=OnInk)}
   DropdownMenu(expanded=menu,onDismissRequest={menu=false}) {
    DropdownMenuItem(text={Text("Conversation history")},leadingIcon={Icon(Icons.Default.History,null)},onClick={menu=false;onHistory()})
    DropdownMenuItem(text={Text(if(isExpanded) "Exit full screen" else "Full-screen chat")},leadingIcon={Icon(Icons.Default.Fullscreen,null)},onClick={menu=false;onToggleExpand()})
    if(hasMessages){
     DropdownMenuItem(text={Text("Copy conversation")},leadingIcon={Icon(Icons.Default.ContentCopy,null)},onClick={menu=false;onCopyChat()})
     DropdownMenuItem(text={Text("Export conversation")},leadingIcon={Icon(Icons.Default.FileDownload,null)},onClick={menu=false;onExport()})
    }
    DropdownMenuItem(text={Text("Settings & models")},leadingIcon={Icon(Icons.Default.Tune,null)},onClick={menu=false;onSettings()})
   }
  }
 }
 HorizontalDivider(color=Color(0xFF202B43))
}

'''
 if marker not in s:raise Exception("Header marker missing")
 return s.replace(marker,code+marker,1)
change("app/src/main/java/com/aetherai/app/MainActivity.kt",add_top)
def bubble(s):
 s=s.replace('''    onCopy: () -> Unit = {},
    onCopyDiagnostics: () -> Unit = {},''','''    onCopy: () -> Unit = {},
    onFeedback: (Boolean) -> Unit = {},
    onCopyDiagnostics: () -> Unit = {},''',1)
 old='''    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start) {
        val bubbleMod = if (expandedWidth) {
            Modifier.fillMaxWidth(if (message.fromUser) 0.92f else 0.98f)
        } else {
            Modifier.widthIn(max = 340.dp)
        }
        Surface(color = if (message.fromUser) LocalNousUi.current.userBubbleColor else Panel, shape = RoundedCornerShape(18.dp), modifier = bubbleMod) {
            Column(Modifier.padding(14.dp)) {'''
 new='''    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start) {
        val bubbleMod = Modifier.fillMaxWidth(if (message.fromUser) 0.90f else 1f).widthIn(max = 780.dp)
        Surface(color = if (message.fromUser) LocalNousUi.current.userBubbleColor else Color.Transparent,
            shape = RoundedCornerShape(if(message.fromUser) 20.dp else 12.dp), modifier = bubbleMod) {
            Column(Modifier.padding(horizontal=if(message.fromUser) 15.dp else 7.dp,vertical=if(message.fromUser) 12.dp else 8.dp)) {'''
 if old not in s:raise Exception("MessageBubble wrapper missing")
 s=s.replace(old,new,1)
 old2='''                    Text(
                        text = if (message.fromUser) "YOU" else "NOUS",
                        color = if (message.fromUser) LocalNousUi.current.userBubbleHeaderColor else Cyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )'''
 new2='''                    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(7.dp)) {
                        if(!message.fromUser) NousLogoMark(size=21.dp)
                        Text(text=if(message.fromUser) "YOU" else "NOUS",
                            color=if(message.fromUser) LocalNousUi.current.userBubbleHeaderColor else Cyan,
                            fontSize=11.sp,fontWeight=FontWeight.Bold,letterSpacing=1.sp)
                    }'''
 if old2 not in s:raise Exception("Bubble identity missing")
 s=s.replace(old2,new2,1)
 old3='''                            IconButton(onClick = onSpeak, modifier = Modifier.size(34.dp)) { NousCustomIcon(type = NousIconType.SPEAK, tint = Muted, size = 17.dp) }
                            IconButton(onClick = onShare, modifier = Modifier.size(34.dp)) { NousCustomIcon(type = NousIconType.SHARE, tint = Muted, size = 17.dp) }
                            if (onRetry != null) IconButton(onClick = onRetry, modifier = Modifier.size(34.dp)) { NousCustomIcon(type = NousIconType.RETRY, tint = Muted, size = 17.dp) }'''
 new3='''                            IconButton(onClick=onSpeak,modifier=Modifier.size(34.dp)){NousCustomIcon(type=NousIconType.SPEAK,tint=Muted,size=17.dp)}
                            IconButton(onClick=onShare,modifier=Modifier.size(34.dp)){NousCustomIcon(type=NousIconType.SHARE,tint=Muted,size=17.dp)}
                            IconButton(onClick={onFeedback(true)},modifier=Modifier.size(34.dp)){Icon(Icons.Default.ThumbUp,contentDescription="Helpful response",tint=Muted,modifier=Modifier.size(16.dp))}
                            IconButton(onClick={onFeedback(false)},modifier=Modifier.size(34.dp)){Icon(Icons.Default.ThumbDown,contentDescription="Not helpful response",tint=Muted,modifier=Modifier.size(16.dp))}
                            if(onRetry!=null) IconButton(onClick=onRetry,modifier=Modifier.size(34.dp)){NousCustomIcon(type=NousIconType.RETRY,tint=Muted,size=17.dp)}'''
 if old3 not in s:raise Exception("Assistant action row missing")
 return s.replace(old3,new3,1)
change("app/src/main/java/com/aetherai/app/MainActivity.kt",bubble)
def welcome(s):
 a=s.index('@Composable\nprivate fun WelcomeScreen('); b=s.index('\n@Composable\nprivate fun MessageBubble(',a)
 code='''@Composable
private fun WelcomeScreen(onPrompt:(String)->Unit,onFocusSearch:()->Unit={},onOpenTools:()->Unit={},toolsExpanded:Boolean=false,onOpenVoice:()->Unit={},onOpenAttachments:()->Unit={},modifier:Modifier=Modifier) {
 val context=LocalContext.current
 val usage=com.aetherai.app.data.AdaptiveInterfaceIntelligence.snapshot(context)
 val recommendation=remember(usage){com.aetherai.app.data.AdaptiveInterfaceIntelligence.recommendation(context)}
 Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal=20.dp,vertical=24.dp),
  horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(18.dp)) {
  Spacer(Modifier.height(18.dp));NousLogoMark(size=62.dp)
  Text("How can I help?",color=OnInk,fontSize=29.sp,lineHeight=35.sp,fontWeight=FontWeight.Bold,textAlign=androidx.compose.ui.text.style.TextAlign.Center)
  Text("Your personal AI workspace",color=Muted,fontSize=14.sp,textAlign=androidx.compose.ui.text.style.TextAlign.Center)
  if(recommendation!=null) Surface(color=Panel,shape=RoundedCornerShape(14.dp),border=BorderStroke(1.dp,Cyan.copy(alpha=.28f)),modifier=Modifier.fillMaxWidth().widthIn(max=680.dp)){
   Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(4.dp)){
    Text("Adaptive interface",color=Cyan,fontSize=11.sp,fontWeight=FontWeight.Bold)
    Text(recommendation,color=OnInk,fontSize=12.sp,lineHeight=17.sp)
    Text("Quick actions are prioritized using private, on-device usage counts.",color=Muted,fontSize=10.sp)
   }
  }
  Text("Start with a task",color=Muted,fontSize=12.sp,fontWeight=FontWeight.SemiBold,modifier=Modifier.fillMaxWidth().widthIn(max=680.dp))
  val actions=listOf(Triple("research","Research","Search the web for the latest information and summarize key findings"),
   Triple("writing","Write or edit","Help me write a clear, professional message"),
   Triple("image","Create an image","Generate an image of a futuristic cybernetic wolf under neon aurora lights"),
   Triple("code","Code","Help me write or debug code"),Triple("tools","Phone tools","__TOOLS__"),
   Triple("voice","Voice","__VOICE__"),Triple("attachments","Attach a file","__ATTACHMENTS__"))
  val order=com.aetherai.app.data.AdaptiveInterfaceIntelligence.orderedQuickActions(context,actions.map{it.first})
  Column(Modifier.fillMaxWidth().widthIn(max=680.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){
   actions.sortedBy{order.indexOf(it.first)}.chunked(2).forEach { group ->
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(9.dp)){
     group.forEach { (_,label,action) ->
      val active=action=="__TOOLS__"&&toolsExpanded
      Surface(onClick={when(action){"__TOOLS__"->onOpenTools();"__VOICE__"->onOpenVoice();"__ATTACHMENTS__"->onOpenAttachments();else->onPrompt(action)}},
       color=if(active) NousPalette.MidnightPearlHighlight else Panel,
       border=BorderStroke(1.dp,if(active) Cyan.copy(alpha=.7f) else Color(0xFF26334B)),
       shape=RoundedCornerShape(14.dp),modifier=Modifier.weight(1f)){
       Text(label,color=if(active) Cyan else OnInk,fontSize=13.sp,fontWeight=FontWeight.Medium,modifier=Modifier.padding(horizontal=12.dp,vertical=13.dp))
      }
     }
     if(group.size==1) Spacer(Modifier.weight(1f))
    }
   }
  }
  Spacer(Modifier.height(12.dp))
 }
}
'''
 return s[:a]+code+s[b:]
change("app/src/main/java/com/aetherai/app/MainActivity.kt",welcome)
def composer(s):
 s=s.replace('''        border = BorderStroke(1.2.dp, Cyan.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = if (compactMode) 10.dp else 14.dp, vertical = if (compactMode) 6.dp else 10.dp)''','''        border = BorderStroke(1.dp, Color(0xFF34425D)),
        modifier = Modifier.fillMaxWidth().padding(horizontal = if (compactMode) 10.dp else 16.dp, vertical = if (compactMode) 6.dp else 9.dp)''',1)
 s=s.replace('Text("Search or message NOUS…", color = Muted','Text("Message NOUS…", color = Muted',1)
 return s
change("app/src/main/java/com/aetherai/app/MainActivity.kt",composer)
policy='''package com.aetherai.app.data
object ChatScreenPolicy {
 fun shouldShowWelcome(messageCount:Int,isBusy:Boolean=false):Boolean = messageCount<=0 && !isBusy
 fun shouldShowConversation(messageCount:Int,isBusy:Boolean=false):Boolean = messageCount>0 || isBusy
}
'''
change("app/src/main/java/com/aetherai/app/data/ChatScreenPolicy.kt",lambda s:policy)
test='''package com.aetherai.app.data
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
class ChatScreenPolicyTest {
 @Test fun welcomeOnlyAppearsForEmptyConversation(){assertTrue(ChatScreenPolicy.shouldShowWelcome(0));assertFalse(ChatScreenPolicy.shouldShowWelcome(0,true));assertFalse(ChatScreenPolicy.shouldShowWelcome(1));assertFalse(ChatScreenPolicy.shouldShowWelcome(20))}
 @Test fun messagesUseConversationSurface(){assertFalse(ChatScreenPolicy.shouldShowConversation(0));assertTrue(ChatScreenPolicy.shouldShowConversation(0,true));assertTrue(ChatScreenPolicy.shouldShowConversation(1));assertTrue(ChatScreenPolicy.shouldShowConversation(20))}
}
'''
change("app/src/test/java/com/aetherai/app/data/ChatScreenPolicyTest.kt",lambda s:test)
change("app/src/main/java/com/aetherai/app/MainActivity.kt",lambda s:s.replace('if (messages.isEmpty()) {\n            WelcomeScreen(','if (com.aetherai.app.data.ChatScreenPolicy.shouldShowWelcome(messages.size,busy)) {\n            WelcomeScreen(',1))
changelog='''# Build188 / NOUS 1.10.142

## Main chat experience redesign
- Dedicated NOUS chat navigation with conversation history, new chat, full-screen, copy, export, and settings.
- Reworked empty state with NOUS identity, greeting, purpose line, and adaptive task shortcuts.
- Tested welcome rule: appears only for a zero-message conversation and disappears after the first message.
- Centered readable message widths, distinct user/assistant styling, assistant identity, and local response feedback controls.
- Retained Markdown, code actions, images, routing diagnostics, copy diagnostics, pinch zoom, voice, tools, attachments, Tips, and history.
- Composer remains pinned in the conversation layout with existing attachment, tools, voice, send, and stop behavior.
- No new runtime dependencies. Existing Compose stack retained pending compatibility-qualified dependency upgrade.

## Verification
- Automated tests cover empty-state transitions.
- Full CI build and full unit-test suite required before delivery.
- Device acceptance remains required for keyboard, scrolling, full-screen mode, and navigation.
'''
change("BUILD188_CHANGELOG.md",lambda s:changelog)
print("Build188 patch applied")
