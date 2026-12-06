package com.aetherai.app.data

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Path
import android.graphics.Rect
import android.os.Bundle
import android.provider.Settings
import android.text.TextUtils
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

data class ScreenUiElement(
    val index: Int,
    val label: String,
    val className: String,
    val clickable: Boolean,
    val editable: Boolean,
    val bounds: Rect
)

class NousAccessibilityControlService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val pkg = event?.packageName?.toString().orEmpty()
        if (pkg.isNotBlank()) {
            lastForegroundPackage = pkg
        }
    }

    override fun onInterrupt() {
        // System interrupted service
    }

    override fun onDestroy() {
        if (instance === this) {
            instance = null
        }
        super.onDestroy()
    }

    fun captureScreenElements(maxItems: Int = 35): Result<Pair<String, List<ScreenUiElement>>> {
        val policy = NousDeepControlGuard.loadPolicy(this)
        if (!policy.accessibilityUiEnabled) {
            return Result.failure(IllegalStateException("Screen UI Control is locked OFF. Enable & arm it in Tools -> Deep Phone Control."))
        }
        if (!policy.isArmedNow()) {
            return Result.failure(IllegalStateException("UI Control session timer expired. Re-arm a timed session in Tools -> Deep Phone Control."))
        }
        val root = rootInActiveWindow ?: return Result.failure(IllegalStateException("No active screen window available."))
        val pkg = root.packageName?.toString().orEmpty().ifBlank { lastForegroundPackage }
        val (allowed, reason) = NousDeepControlGuard.isPackagePermitted(policy, pkg)
        if (!allowed) {
            NousDeepControlGuard.recordAudit(this, "SCREEN_READ", pkg, "BLOCKED: $reason")
            return Result.failure(SecurityException(reason))
        }

        val items = mutableListOf<ScreenUiElement>()
        fun traverse(node: AccessibilityNodeInfo?) {
            if (node == null || items.size >= maxItems) return
            val text = node.text?.toString()?.trim().orEmpty()
            val desc = node.contentDescription?.toString()?.trim().orEmpty()
            val label = when {
                text.isNotEmpty() && desc.isNotEmpty() && !text.equals(desc, ignoreCase = true) -> "$text ($desc)"
                text.isNotEmpty() -> text
                desc.isNotEmpty() -> desc
                else -> ""
            }
            if (label.isNotEmpty() || node.isClickable || node.isEditable) {
                val bounds = Rect()
                node.getBoundsInScreen(bounds)
                if (!bounds.isEmpty) {
                    items.add(
                        ScreenUiElement(
                            index = items.size + 1,
                            label = label.ifEmpty { node.className?.toString()?.substringAfterLast('.') ?: "Control" },
                            className = node.className?.toString()?.substringAfterLast('.') ?: "View",
                            clickable = node.isClickable,
                            editable = node.isEditable,
                            bounds = bounds
                        )
                    )
                }
            }
            for (i in 0 until node.childCount) {
                traverse(node.getChild(i))
            }
        }
        traverse(root)
        NousDeepControlGuard.recordAudit(this, "SCREEN_READ", "$pkg (${items.size} elements)", "SUCCESS")
        return Result.success(pkg to items)
    }

    fun clickElementByLabel(query: String): Result<String> {
        val policy = NousDeepControlGuard.loadPolicy(this)
        if (!policy.isArmedNow()) {
            return Result.failure(IllegalStateException("UI Control session is disarmed or expired. Re-arm it in Deep Phone Control."))
        }
        val root = rootInActiveWindow ?: return Result.failure(IllegalStateException("No active screen window."))
        val pkg = root.packageName?.toString().orEmpty().ifBlank { lastForegroundPackage }
        val (allowed, reason) = NousDeepControlGuard.isPackagePermitted(policy, pkg)
        if (!allowed) {
            NousDeepControlGuard.recordAudit(this, "UI_CLICK", "$pkg -> $query", "BLOCKED: $reason")
            return Result.failure(SecurityException(reason))
        }

        val q = query.trim().lowercase()
        fun findMatch(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
            if (node == null) return null
            val text = node.text?.toString()?.lowercase().orEmpty()
            val desc = node.contentDescription?.toString()?.lowercase().orEmpty()
            if ((text.contains(q) || desc.contains(q)) && (node.isClickable || node.parent?.isClickable == true)) {
                return if (node.isClickable) node else node.parent
            }
            for (i in 0 until node.childCount) {
                val hit = findMatch(node.getChild(i))
                if (hit != null) return hit
            }
            return null
        }

        val target = findMatch(root)
            ?: return Result.failure(IllegalArgumentException("Could not find clickable element matching \"$query\" on $pkg."))

        val clicked = target.performAction(AccessibilityNodeInfo.ACTION_CLICK)
        if (clicked) {
            NousDeepControlGuard.recordAudit(this, "UI_CLICK", "$pkg -> \"$query\"", "CLICKED")
            return Result.success("Clicked \"$query\" in $pkg.")
        }

        val rect = Rect()
        target.getBoundsInScreen(rect)
        if (!rect.isEmpty) {
            val tapPath = Path().apply { moveTo(rect.exactCenterX(), rect.exactCenterY()) }
            val stroke = GestureDescription.StrokeDescription(tapPath, 0L, 60L)
            val gesture = GestureDescription.Builder().addStroke(stroke).build()
            val dispatched = dispatchGesture(gesture, null, null)
            if (dispatched) {
                NousDeepControlGuard.recordAudit(this, "UI_TAP_GESTURE", "$pkg -> \"$query\"", "DISPATCHED")
                return Result.success("Tapped \"$query\" on screen in $pkg.")
            }
        }
        return Result.failure(IllegalStateException("Element \"$query\" rejected click action."))
    }

    fun inputTextIntoFocusedField(textToType: String): Result<String> {
        val policy = NousDeepControlGuard.loadPolicy(this)
        if (!policy.isArmedNow()) {
            return Result.failure(IllegalStateException("UI Control session is disarmed or expired."))
        }
        val root = rootInActiveWindow ?: return Result.failure(IllegalStateException("No active screen window."))
        val pkg = root.packageName?.toString().orEmpty().ifBlank { lastForegroundPackage }
        val (allowed, reason) = NousDeepControlGuard.isPackagePermitted(policy, pkg)
        if (!allowed) {
            NousDeepControlGuard.recordAudit(this, "UI_INPUT", pkg, "BLOCKED: $reason")
            return Result.failure(SecurityException(reason))
        }

        fun findEditable(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
            if (node == null) return null
            if (node.isEditable && node.isFocused) return node
            for (i in 0 until node.childCount) {
                val hit = findEditable(node.getChild(i))
                if (hit != null) return hit
            }
            return null
        }

        val field = findEditable(root)
            ?: return Result.failure(IllegalStateException("No focused editable text box found on $pkg."))
        val args = Bundle().apply {
            putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, textToType)
        }
        val ok = field.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
        return if (ok) {
            NousDeepControlGuard.recordAudit(this, "UI_INPUT", "$pkg (${textToType.length} chars)", "TYPED")
            Result.success("Entered text into focused field in $pkg.")
        } else {
            Result.failure(IllegalStateException("Could not set text in $pkg."))
        }
    }

    fun scrollScreen(forward: Boolean = true): Result<String> {
        val policy = NousDeepControlGuard.loadPolicy(this)
        if (!policy.isArmedNow()) {
            return Result.failure(IllegalStateException("UI Control session is disarmed or expired. Arm a timed session in Tools -> Deep Phone Control."))
        }
        val root = rootInActiveWindow ?: return Result.failure(IllegalStateException("No active screen window."))
        val pkg = root.packageName?.toString().orEmpty().ifBlank { lastForegroundPackage }
        val (allowed, reason) = NousDeepControlGuard.isPackagePermitted(policy, pkg)
        if (!allowed) {
            NousDeepControlGuard.recordAudit(this, "UI_SCROLL", pkg, "BLOCKED: $reason")
            return Result.failure(SecurityException(reason))
        }

        val action = if (forward) {
            AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD.id
        } else {
            AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD.id
        }

        fun findScrollable(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
            if (node == null) return null
            val supportsAction = node.actionList.any { it.id == action }
            if (node.isScrollable && supportsAction) return node
            for (i in 0 until node.childCount) {
                val hit = findScrollable(node.getChild(i))
                if (hit != null) return hit
            }
            return null
        }

        val scrollable = findScrollable(root)
        if (scrollable != null && scrollable.performAction(action)) {
            val dirLabel = if (forward) "down/forward" else "up/backward"
            NousDeepControlGuard.recordAudit(this, "UI_SCROLL", "$pkg ($dirLabel)", "SCROLLED")
            return Result.success("Scrolled $dirLabel in $pkg.")
        }

        val metrics = resources.displayMetrics
        val centerX = metrics.widthPixels * 0.5f
        val startY = if (forward) metrics.heightPixels * 0.72f else metrics.heightPixels * 0.28f
        val endY = if (forward) metrics.heightPixels * 0.28f else metrics.heightPixels * 0.72f
        val swipePath = Path().apply {
            moveTo(centerX, startY)
            lineTo(centerX, endY)
        }
        val stroke = GestureDescription.StrokeDescription(swipePath, 0L, 220L)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        val dispatched = dispatchGesture(gesture, null, null)
        return if (dispatched) {
            val dirLabel = if (forward) "down" else "up"
            NousDeepControlGuard.recordAudit(this, "UI_SWIPE", "$pkg ($dirLabel)", "DISPATCHED")
            Result.success("Swiped $dirLabel on screen in $pkg.")
        } else {
            Result.failure(IllegalStateException("Could not scroll or swipe in $pkg."))
        }
    }

    fun executeBoundedSequence(steps: List<String>): Result<String> {
        val policy = NousDeepControlGuard.loadPolicy(this)
        if (!policy.isArmedNow()) {
            return Result.failure(IllegalStateException("UI Control session is disarmed or expired."))
        }
        val boundedSteps = steps.map { it.trim() }.filter { it.isNotEmpty() }.take(4)
        if (boundedSteps.isEmpty()) {
            return Result.failure(IllegalArgumentException("No valid UI sequence steps provided."))
        }
        val results = mutableListOf<String>()
        for (rawStep in boundedSteps) {
            val lowerStep = rawStep.lowercase()
            val stepOutcome = when {
                lowerStep == "scroll down" || lowerStep == "scroll forward" -> scrollScreen(true)
                lowerStep == "scroll up" || lowerStep == "scroll backward" -> scrollScreen(false)
                lowerStep.startsWith("type:") -> inputTextIntoFocusedField(rawStep.substringAfter(":").trim())
                lowerStep.startsWith("tap:") || lowerStep.startsWith("click:") -> clickElementByLabel(rawStep.substringAfter(":").trim())
                else -> clickElementByLabel(rawStep)
            }
            stepOutcome.fold(
                onSuccess = { msg -> results.add(msg) },
                onFailure = { err ->
                    NousDeepControlGuard.recordAudit(this, "UI_SEQUENCE", rawStep, "STOPPED: ${err.message}")
                    return Result.failure(IllegalStateException("Stopped after ${results.size} step(s): ${err.message}"))
                }
            )
        }
        NousDeepControlGuard.recordAudit(this, "UI_SEQUENCE", "${results.size} steps", "COMPLETED")
        return Result.success(results.joinToString(" | "))
    }

    fun performGlobalNav(actionId: Int, label: String): Result<String> {
        val policy = NousDeepControlGuard.loadPolicy(this)
        if (!policy.isArmedNow()) {
            return Result.failure(IllegalStateException("UI Control session is disarmed or expired."))
        }
        val ok = performGlobalAction(actionId)
        return if (ok) {
            NousDeepControlGuard.recordAudit(this, "GLOBAL_NAV", label, "EXECUTED")
            Result.success("Executed system navigation: $label.")
        } else {
            Result.failure(IllegalStateException("System navigation $label failed."))
        }
    }

    companion object {
        @Volatile
        var instance: NousAccessibilityControlService? = null
            private set

        @Volatile
        var lastForegroundPackage: String = ""
            private set

        fun isAccessibilityServiceEnabled(context: Context): Boolean {
            val expected = ComponentName(context, NousAccessibilityControlService::class.java).flattenToString()
            val enabled = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ).orEmpty()
            val splitter = TextUtils.SimpleStringSplitter(':')
            splitter.setString(enabled)
            while (splitter.hasNext()) {
                if (splitter.next().equals(expected, ignoreCase = true)) return true
            }
            return false
        }

        fun openAccessibilitySettings(context: Context) {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        }
    }
}
