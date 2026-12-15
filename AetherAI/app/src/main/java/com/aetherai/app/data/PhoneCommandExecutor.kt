package com.aetherai.app.data

import android.Manifest
import android.content.Context

data class PhoneCommandOutcome(
    val handled: Boolean,
    val replyText: String = "",
    val modelId: String = "phone",
    val updatedFlashlightState: Boolean? = null,
    val requestContactsPermission: Boolean = false,
    val requestLocationPermission: Boolean = false,
    val shouldSpeak: Boolean = true,
    /** Set when a real call is ready and must be confirmed by the user before it is placed. */
    val confirmCallNumber: String? = null,
    val confirmCallLabel: String = "",
    val confirmSmsNumber: String? = null,
    val confirmSmsLabel: String = "",
    val confirmSmsBody: String = "",
    val confirmSmsAlertId: String? = null,
    val requestSmsReadPermission: Boolean = false
)

internal fun dispatchPhonePermissionRequests(
    outcome: PhoneCommandOutcome,
    requestContacts: () -> Unit,
    requestSmsRead: () -> Unit
) {
    if (outcome.requestContactsPermission) requestContacts()
    if (outcome.requestSmsReadPermission) requestSmsRead()
}

/** Canonicalizes Unicode decimal digits only after strict validation of the original SMS recipient and body; lossy filtering is forbidden. */
internal fun normalizedSmsConfirmationRecipient(recipient: String, messageBody: String): String? {
    if (messageBody.isBlank() || messageBody.length > 10_000) return null
    // Validate the original value before normalization. Never strip letters or punctuation
    // into a different number (for example, "Customer 555 1234" -> "5551234").
    return SmsComposerGateway.normalizedRecipient(recipient)
}

internal fun matchingInboxMessageForNumericNotificationSender(
    notificationSender: String,
    inboxMessages: List<SmsInboxMessage>
): SmsInboxMessage? {
    val normalizedSender = SmsComposerGateway.normalizedRecipient(notificationSender) ?: return null
    return inboxMessages.firstOrNull { message ->
        SmsComposerGateway.normalizedRecipient(message.address) == normalizedSender
    }
}

object PhoneCommandExecutor {
    private fun maskedPhoneForAudit(raw: String): String {
        val normalized = SmsComposerGateway.normalizedRecipient(raw) ?: return "unverified"
        return "••••" + normalized.filter(Char::isDigit).takeLast(4)
    }

    private fun auditTagFor(command: PhoneActionCommand): Pair<String, String> = when (command) {
        is PhoneActionCommand.SetFlashlight -> "FLASHLIGHT" to "Set enabled=${command.enabled}"
        PhoneActionCommand.ToggleFlashlight -> "FLASHLIGHT" to "Toggle flashlight"
        is PhoneActionCommand.DialNumber -> "PHONE_CALL" to "Dial target=${maskedPhoneForAudit(command.phoneNumber)}"
        is PhoneActionCommand.ReadTexts -> "SMS_READ" to "Read texts filter=${command.filterQuery.ifBlank { "*" }}"
        is PhoneActionCommand.ReplyToText -> "SMS_REPLY" to "Prepare reply to=${if (command.targetSenderOrNumber.isBlank()) "latest" else maskedPhoneForAudit(command.targetSenderOrNumber)}"
        is PhoneActionCommand.SendSms -> "SMS_SEND" to "Prepare SMS to=${maskedPhoneForAudit(command.recipient)}"
        is PhoneActionCommand.OpenMaps -> "MAPS_OPEN" to "Maps query=${command.query}"
        PhoneActionCommand.OpenClock -> "CLOCK_OPEN" to "Open clock"
        is PhoneActionCommand.PostToSocial -> "SOCIAL_SHARE" to "Share to=${command.platform}"
        is PhoneActionCommand.OpenSocialSession -> "SOCIAL_SESSION" to "Open social session"
        is PhoneActionCommand.OpenEmail -> "EMAIL_OPEN" to "Open email app"
        is PhoneActionCommand.OpenSystemSettings -> "SETTINGS_OPEN" to "Open ${command.label}"
        is PhoneActionCommand.SetVolumeAction -> "AUDIO_VOLUME" to command.label
        PhoneActionCommand.CheckSystemStatus -> "SYSTEM_STATUS" to "Read device status"
        PhoneActionCommand.CheckLocation -> "GPS_LOCATION" to "Read current coordinates"
        PhoneActionCommand.CheckClock -> "CLOCK_READ" to "Read device time"
        is PhoneActionCommand.MediaControl -> "MEDIA_CONTROL" to command.action.label
        PhoneActionCommand.NowPlayingStatus -> "MEDIA_STATUS" to "Read now playing"
        PhoneActionCommand.ReadActiveScreen -> "SCREEN_READ" to "Capture active screen"
        is PhoneActionCommand.ClickScreenLabel -> "UI_CLICK" to "Click label=${command.label}"
        is PhoneActionCommand.TypeIntoFocusedField -> "UI_TYPE" to "Type ${command.text.length} chars"
        is PhoneActionCommand.ScrollScreen -> "UI_SCROLL" to "Scroll forward=${command.forward}"
        is PhoneActionCommand.RunUiSequence -> "UI_SEQ" to "Sequence (${command.steps.size} steps)"
        is PhoneActionCommand.GlobalNavAction -> "UI_GLOBAL_NAV" to command.label
    }

    fun execute(
        context: Context,
        command: PhoneActionCommand,
        currentFlashlightState: Boolean
    ): PhoneCommandOutcome {
        if (!OwnerAccessController.isOwnerSessionActive(context)) {
            return PhoneCommandOutcome(handled = true, replyText = "Phone actions are locked until the NOUS owner unlocks this app.", modelId = "owner-lock", shouldSpeak = false)
        }
        val (auditCap, auditTarget) = auditTagFor(command)
        val requiresArmed = command is PhoneActionCommand.ClickScreenLabel ||
            command is PhoneActionCommand.TypeIntoFocusedField ||
            command is PhoneActionCommand.ScrollScreen ||
            command is PhoneActionCommand.RunUiSequence ||
            command is PhoneActionCommand.GlobalNavAction
        val authorization = runCatching {
            NousDeepControlGuard.authorizeAndRecord(
                context = context,
                capability = auditCap,
                target = auditTarget,
                requiresArmedSession = requiresArmed
            )
        }.getOrElse { error ->
            return PhoneCommandOutcome(
                handled = true,
                replyText = "Phone action blocked because the security audit could not be persisted: ${error.message ?: "storage unavailable"}",
                modelId = "screen-ui",
                shouldSpeak = false
            )
        }
        val (authorized, authReason) = authorization
        if (!authorized) {
            return PhoneCommandOutcome(
                handled = true,
                replyText = "Action blocked by NOUS security policy: $authReason Open Tools -> Deep Phone Control to arm a timed session.",
                modelId = "screen-ui",
                shouldSpeak = false
            )
        }
        return when (command) {
            is PhoneActionCommand.SetFlashlight, PhoneActionCommand.ToggleFlashlight -> {
                val targetState = when (command) {
                    is PhoneActionCommand.SetFlashlight -> command.enabled
                    else -> !currentFlashlightState
                }
                DeviceCapabilities.setFlashlight(context, targetState).fold(
                    onSuccess = { applied ->
                        DeviceCapabilities.vibratePulse(context, 70L)
                        PhoneCommandOutcome(
                            handled = true,
                            replyText = if (applied) "Turned ON your phone flashlight." else "Turned OFF your phone flashlight.",
                            modelId = "flashlight",
                            updatedFlashlightState = applied,
                            shouldSpeak = true
                        )
                    },
                    onFailure = { err ->
                        PhoneCommandOutcome(
                            handled = true,
                            replyText = "Could not update flashlight: ${err.message ?: "Hardware unavailable"}",
                            modelId = "flashlight",
                            shouldSpeak = false
                        )
                    }
                )
            }

            is PhoneActionCommand.DialNumber -> {
                var callLabel = ""
                val resolvedNumber = if (command.phoneNumber.startsWith("CONTACT:")) {
                    val nameQuery = command.phoneNumber.removePrefix("CONTACT:")
                    if (!DeviceCapabilities.hasContactsPermission(context)) {
                        return PhoneCommandOutcome(
                            handled = true,
                            replyText = "Requesting Contacts permission so I can look up $nameQuery.",
                            modelId = "contacts",
                            requestContactsPermission = true,
                            shouldSpeak = false
                        )
                    }
                    val match = DeviceCapabilities.resolveContactPhone(context, nameQuery)
                        ?: return PhoneCommandOutcome(
                            handled = true,
                            replyText = "Could not find a contact matching \"$nameQuery\".",
                            modelId = "dialer",
                            shouldSpeak = true
                        )
                    callLabel = match.first
                    match.second
                } else {
                    command.phoneNumber
                }
                if (resolvedNumber.filter { it.isDigit() }.length >= 3) {
                    return PhoneCommandOutcome(
                        handled = true,
                        replyText = "Ready to call ${callLabel.ifBlank { resolvedNumber }}. Confirm on screen to place the call.",
                        modelId = "dialer",
                        shouldSpeak = true,
                        confirmCallNumber = resolvedNumber,
                        confirmCallLabel = callLabel.ifBlank { resolvedNumber }
                    )
                }
                val opened = DeviceCapabilities.openDialer(context, resolvedNumber)
                val targetLabel = resolvedNumber.ifBlank { "phone dialer" }
                PhoneCommandOutcome(
                    handled = true,
                    replyText = if (opened) "Opened your phone dialer for $targetLabel." else "Could not open the phone dialer.",
                    modelId = "dialer",
                    shouldSpeak = true
                )
            }

            is PhoneActionCommand.ReadTexts -> {
                val liveAlerts = TextNotificationListenerService.searchAlerts(command.filterQuery, 10)
                val inboxMsgs = if (DeviceCapabilities.hasReadSmsPermission(context)) {
                    DeviceCapabilities.readSmsInbox(context, limit = 10, filterQuery = command.filterQuery)
                } else {
                    emptyList()
                }
                val filteredAlerts = if (command.filterQuery.isBlank()) {
                    liveAlerts
                } else {
                    val q = command.filterQuery.lowercase()
                    liveAlerts.filter { it.sender.lowercase().contains(q) || it.message.lowercase().contains(q) }
                }
                val summary = buildString {
                    if (filteredAlerts.isNotEmpty()) {
                        appendLine("Recent Live Message & Email Notifications:")
                        filteredAlerts.take(6).forEach { a ->
                            val replyTag = if (a.hasDirectReply) " [Direct-Reply Ready]" else ""
                            appendLine("• ${a.sender}$replyTag: ${a.message}")
                        }
                    }
                    if (inboxMsgs.isNotEmpty()) {
                        if (isNotEmpty()) appendLine()
                        appendLine("SMS Inbox:")
                        inboxMsgs.take(6).forEach { m ->
                            val tag = if (m.read) "" else " [Unread]"
                            appendLine("• ${m.address.ifBlank { "Unknown" }}$tag: ${m.body}")
                        }
                    }
                    if (isEmpty()) {
                        if (!DeviceCapabilities.hasReadSmsPermission(context) && !TextNotificationListenerService.isNotificationAccessEnabled(context)) {
                            append("No text messages available yet. Grant SMS permission (and enable Notification Access in Settings for live incoming texts) to read messages.")
                        } else {
                            append("No matching text messages found.")
                        }
                    }
                }.trim()
                PhoneCommandOutcome(
                    handled = true,
                    replyText = summary,
                    modelId = "sms",
                    requestSmsReadPermission = !DeviceCapabilities.hasReadSmsPermission(context),
                    shouldSpeak = true
                )
            }

            is PhoneActionCommand.ReplyToText -> {
                val target = command.targetSenderOrNumber.trim()
                // Select a notification by sender, never by matching arbitrary message text.
                // A notification sender label and an inbox number are independent records; do
                // not combine them unless the notification itself contains the same numeric sender.
                val liveMatch = TextNotificationListenerService.recentAlerts(15).firstOrNull {
                    target.isBlank() || it.sender.contains(target, ignoreCase = true)
                }
                val inboxCandidates = if (DeviceCapabilities.hasReadSmsPermission(context)) {
                    DeviceCapabilities.readSmsInbox(
                        context,
                        limit = 15,
                        filterQuery = if (liveMatch == null) target else ""
                    )
                } else {
                    emptyList()
                }
                val notificationReplyId = liveMatch?.takeIf { it.hasDirectReply }?.id
                val inboxMatch = when {
                    liveMatch == null -> inboxCandidates.firstOrNull()
                    notificationReplyId != null -> null
                    else -> matchingInboxMessageForNumericNotificationSender(
                        liveMatch.sender,
                        inboxCandidates
                    )
                }
                val label = liveMatch?.sender ?: inboxMatch?.address ?: target.ifBlank { "latest text" }
                val phoneNum = inboxMatch?.address?.trim().orEmpty()
                val draftBody = command.replyBody.ifBlank { "Got your message, thanks!" }
                val smsNumber = phoneNum.takeIf {
                    it.isNotBlank() && SmsComposerGateway.normalizedRecipient(it) != null &&
                        notificationReplyId == null
                }
                val canSend = notificationReplyId != null || smsNumber != null
                PhoneCommandOutcome(
                    handled = true,
                    replyText = if (canSend) {
                        "Prepared reply to $label: \"$draftBody\". Review the exact message and confirm before sending."
                    } else {
                        "I found $label, but there is no active notification reply action or verified phone number. No message was sent."
                    },
                    modelId = "sms",
                    shouldSpeak = true,
                    confirmSmsNumber = smsNumber,
                    confirmSmsLabel = label,
                    confirmSmsBody = draftBody,
                    confirmSmsAlertId = notificationReplyId
                )
            }

            is PhoneActionCommand.SendSms -> {
                var resolvedRecipient = command.recipient
                var resolvedLabel = command.recipient
                var resolvedBody = command.body
                if (command.recipient.startsWith("CONTACT_RAW:")) {
                    val rawPayload = command.recipient.removePrefix("CONTACT_RAW:")
                    if (!DeviceCapabilities.hasContactsPermission(context)) {
                        return PhoneCommandOutcome(
                            handled = true,
                            replyText = "Requesting Contacts permission so I can look up your contact.",
                            modelId = "contacts",
                            requestContactsPermission = true,
                            shouldSpeak = false
                        )
                    }
                    val resolvedPair = DeviceCapabilities.resolveContactAndBodyFromRaw(context, rawPayload)
                        ?: return PhoneCommandOutcome(
                            handled = true,
                            replyText = "Could not find a matching contact for \"$rawPayload\".",
                            modelId = "sms",
                            shouldSpeak = true
                        )
                    resolvedLabel = resolvedPair.first.first
                    resolvedRecipient = resolvedPair.first.second
                    resolvedBody = resolvedPair.second
                } else if (command.recipient.startsWith("CONTACT:")) {
                    val nameQuery = command.recipient.removePrefix("CONTACT:")
                    if (!DeviceCapabilities.hasContactsPermission(context)) {
                        return PhoneCommandOutcome(
                            handled = true,
                            replyText = "Requesting Contacts permission so I can look up $nameQuery.",
                            modelId = "contacts",
                            requestContactsPermission = true,
                            shouldSpeak = false
                        )
                    }
                    val match = DeviceCapabilities.resolveContactPhone(context, nameQuery)
                        ?: return PhoneCommandOutcome(
                            handled = true,
                            replyText = "Could not find a contact matching \"$nameQuery\".",
                            modelId = "sms",
                            shouldSpeak = true
                        )
                    resolvedLabel = match.first
                    resolvedRecipient = match.second
                }
                val verifiedRecipient = normalizedSmsConfirmationRecipient(resolvedRecipient, resolvedBody)
                    ?: return PhoneCommandOutcome(
                        handled = true,
                        replyText = "I couldn't verify a valid phone number and message. No SMS was prepared or sent.",
                        modelId = "sms",
                        shouldSpeak = true
                    )
                PhoneCommandOutcome(
                    handled = true,
                    replyText = "Ready to send SMS to $resolvedLabel ($verifiedRecipient): \"$resolvedBody\". Confirm on screen to send.",
                    modelId = "sms",
                    shouldSpeak = true,
                    confirmSmsNumber = verifiedRecipient,
                    confirmSmsLabel = resolvedLabel,
                    confirmSmsBody = resolvedBody
                )
            }

            is PhoneActionCommand.OpenMaps -> {
                val opened = DeviceCapabilities.openMapsSearch(context, command.query)
                PhoneCommandOutcome(
                    handled = true,
                    replyText = if (opened) "Opened Maps for ${command.query}." else "Could not open Maps.",
                    modelId = "maps",
                    shouldSpeak = true
                )
            }

            PhoneActionCommand.OpenClock -> {
                val opened = DeviceCapabilities.openClockApp(context)
                PhoneCommandOutcome(
                    handled = true,
                    replyText = if (opened) "Opened your Alarms & Clock app." else "Could not open the Clock app.",
                    modelId = "clock",
                    shouldSpeak = true
                )
            }

            is PhoneActionCommand.PostToSocial -> {
                val (ok, msg) = SocialHubHelper.shareToSocialPlatform(context, command.platform, command.postText)
                PhoneCommandOutcome(
                    handled = true,
                    replyText = msg,
                    modelId = "social",
                    shouldSpeak = ok
                )
            }

            is PhoneActionCommand.OpenSocialSession -> {
                PhoneCommandOutcome(
                    handled = true,
                    replyText = "Tap 'Social Session & Post' in the + shortcuts bar to sign into your social accounts inside NOUS's session browser, scrape logged-in pages, or publish posts.",
                    modelId = "social",
                    shouldSpeak = true
                )
            }

            is PhoneActionCommand.OpenEmail -> {
                val opened = DeviceCapabilities.openEmailApp(context)
                PhoneCommandOutcome(
                    handled = true,
                    replyText = if (opened) {
                        "Opened your email app. Android isolates third-party mail inboxes (such as Gmail) for app privacy, so you can read messages directly in your mail app or attach a saved .eml or text email file here for NOUS to read and summarize."
                    } else {
                        "Could not open an email client on this device."
                    },
                    modelId = "email",
                    shouldSpeak = true
                )
            }

            is PhoneActionCommand.OpenSystemSettings -> {
                val opened = DeviceCapabilities.openSystemSettings(context, command.action)
                PhoneCommandOutcome(
                    handled = true,
                    replyText = if (opened) "Opened ${command.label}." else "Could not open ${command.label}.",
                    modelId = "settings",
                    shouldSpeak = true
                )
            }

            is PhoneActionCommand.SetVolumeAction -> {
                val mode = DeviceCapabilities.adjustVolume(context, command.direction)
                PhoneCommandOutcome(
                    handled = true,
                    replyText = "${command.label} (Ringer mode: $mode).",
                    modelId = "audio",
                    shouldSpeak = true
                )
            }

            PhoneActionCommand.CheckSystemStatus -> {
                val statusSummary = DeviceCapabilities.readSystemStatus(context).formattedSummary()
                PhoneCommandOutcome(
                    handled = true,
                    replyText = statusSummary,
                    modelId = "system-status",
                    shouldSpeak = true
                )
            }

            PhoneActionCommand.CheckLocation -> {
                if (!DeviceCapabilities.hasLocationPermission(context)) {
                    PhoneCommandOutcome(
                        handled = true,
                        replyText = "Requesting GPS location permission so I can read your coordinates.",
                        modelId = "gps",
                        requestLocationPermission = true,
                        shouldSpeak = false
                    )
                } else {
                    val loc = DeviceCapabilities.readCurrentLocation(context)
                    val reply = loc?.let { "Your current GPS coordinates are ${it.formattedLine()}." }
                        ?: "GPS location fix is currently unavailable."
                    PhoneCommandOutcome(
                        handled = true,
                        replyText = reply,
                        modelId = "gps",
                        shouldSpeak = true
                    )
                }
            }

            PhoneActionCommand.CheckClock -> {
                val clockReply = "Current device time is ${DeviceCapabilities.formatCurrentClock()}."
                PhoneCommandOutcome(
                    handled = true,
                    replyText = clockReply,
                    modelId = "clock",
                    shouldSpeak = true
                )
            }

            is PhoneActionCommand.MediaControl -> {
                val res = NousMediaControlHelper.dispatchMediaAction(context, command.action)
                PhoneCommandOutcome(
                    handled = true,
                    replyText = res.getOrElse { it.message ?: "Media control unavailable." },
                    modelId = "media-control",
                    shouldSpeak = true
                )
            }

            PhoneActionCommand.NowPlayingStatus -> {
                PhoneCommandOutcome(
                    handled = true,
                    replyText = NousMediaControlHelper.getNowPlayingSummary(context),
                    modelId = "media-control",
                    shouldSpeak = true
                )
            }

            PhoneActionCommand.ReadActiveScreen -> {
                val svc = NousAccessibilityControlService.instance
                if (svc == null) {
                    PhoneCommandOutcome(
                        handled = true,
                        replyText = "Screen UI Service is not active. Enable NOUS Opt-In Screen Control in Android Accessibility Settings and arm a session in Tools -> Deep Phone Control.",
                        modelId = "screen-ui",
                        shouldSpeak = false
                    )
                } else {
                    val reply = svc.captureScreenElements(25).fold(
                        onSuccess = { (pkg, elements) ->
                            if (elements.isEmpty()) "Screen ($pkg) has no readable interactive elements."
                            else "Screen ($pkg) elements:\n" + elements.joinToString("\n") { el ->
                                "${el.index}. ${el.label} [${el.className}${if (el.clickable) ", clickable" else ""}${if (el.editable) ", editable" else ""}]"
                            }
                        },
                        onFailure = { it.message ?: "Unable to read active screen." }
                    )
                    PhoneCommandOutcome(handled = true, replyText = reply, modelId = "screen-ui", shouldSpeak = false)
                }
            }

            is PhoneActionCommand.ClickScreenLabel -> {
                val policy = NousDeepControlGuard.loadPolicy(context)
                if (!policy.isArmedNow()) {
                    PhoneCommandOutcome(
                        handled = true,
                        replyText = "Screen UI Control is locked or disarmed. Open Tools -> Deep Phone Control to arm a timed session before clicking on screen.",
                        modelId = "screen-ui",
                        shouldSpeak = false
                    )
                } else if (DeepControlActionConfirmationPolicy.requiresOwnerConfirmation(policy, DeepControlUiAction.CLICK)) {
                    val queued = NousTriggerEngine.enqueuePendingAction(
                        context = context,
                        action = PendingTriggerAction(
                            id = "ui_click_" + java.util.UUID.randomUUID().toString(),
                            ruleName = "UI Click Confirmation",
                            summary = "Tap on-screen element \"" + command.label + "\"",
                            draftReply = "UI_CLICK:" + command.label
                        )
                    )
                    PhoneCommandOutcome(
                        handled = true,
                        replyText = if (queued) {
                            "Queued tap on \"" + command.label + "\" for your explicit approval above the composer (Per-Action Confirmation lock is ON)."
                        } else {
                            "Could not persist the approval request; no tap was executed. Please retry."
                        },
                        modelId = "screen-ui",
                        shouldSpeak = true
                    )
                } else {
                    val svc = NousAccessibilityControlService.instance
                    val reply = svc?.clickElementByLabel(command.label)?.getOrElse { it.message ?: "Click failed." }
                        ?: "Accessibility service is not connected."
                    PhoneCommandOutcome(handled = true, replyText = reply, modelId = "screen-ui", shouldSpeak = true)
                }
            }

            is PhoneActionCommand.TypeIntoFocusedField -> {
                val policy = NousDeepControlGuard.loadPolicy(context)
                if (!policy.isArmedNow()) {
                    PhoneCommandOutcome(
                        handled = true,
                        replyText = "Screen UI Control is locked or disarmed. Arm a timed session in Tools -> Deep Phone Control first.",
                        modelId = "screen-ui",
                        shouldSpeak = false
                    )
                } else if (DeepControlActionConfirmationPolicy.requiresOwnerConfirmation(policy, DeepControlUiAction.TYPE)) {
                    val queued = NousTriggerEngine.enqueuePendingAction(
                        context = context,
                        action = PendingTriggerAction(
                            id = "ui_type_${java.util.UUID.randomUUID()}",
                            ruleName = "UI Text Input Confirmation",
                            summary = "Type ${command.text.length} chars into focused screen field",
                            draftReply = "UI_TYPE:${command.text}"
                        )
                    )
                    PhoneCommandOutcome(
                        handled = true,
                        replyText = if (queued) {
                            "Queued text entry for your explicit approval above the composer (Per-Action Confirmation lock is ON)."
                        } else {
                            "Could not persist the approval request; no text was entered. Please retry."
                        },
                        modelId = "screen-ui",
                        shouldSpeak = true
                    )
                } else {
                    val svc = NousAccessibilityControlService.instance
                    val reply = svc?.inputTextIntoFocusedField(command.text)?.getOrElse { it.message ?: "Text entry failed." }
                        ?: "Accessibility service is not connected."
                    PhoneCommandOutcome(handled = true, replyText = reply, modelId = "screen-ui", shouldSpeak = true)
                }
            }

            is PhoneActionCommand.ScrollScreen -> {
                val policy = NousDeepControlGuard.loadPolicy(context)
                if (!policy.isArmedNow()) {
                    PhoneCommandOutcome(handled = true, replyText = "Screen UI Control is locked or disarmed. Arm a timed session in Tools -> Deep Phone Control first.", modelId = "screen-ui", shouldSpeak = false)
                } else if (DeepControlActionConfirmationPolicy.requiresOwnerConfirmation(policy, DeepControlUiAction.SCROLL)) {
                    val direction = if (command.forward) "forward" else "backward"
                    val queued = NousTriggerEngine.enqueuePendingAction(
                        context = context,
                        action = PendingTriggerAction(
                            id = "ui_scroll_" + java.util.UUID.randomUUID().toString(),
                            ruleName = "UI Scroll Confirmation",
                            summary = "Scroll screen " + direction,
                            draftReply = "UI_SCROLL:" + direction
                        )
                    )
                    PhoneCommandOutcome(
                        handled = true,
                        replyText = if (queued) "Queued screen scroll for your explicit approval above the composer (Per-Action Confirmation lock is ON)." else "Could not persist the approval request; no scroll was executed. Please retry.",
                        modelId = "screen-ui",
                        shouldSpeak = true
                    )
                } else {
                    val svc = NousAccessibilityControlService.instance
                    val reply = svc?.scrollScreen(command.forward)?.getOrElse { it.message ?: "Scroll failed." }
                        ?: "Accessibility service is not connected or session is disarmed."
                    PhoneCommandOutcome(handled = true, replyText = reply, modelId = "screen-ui", shouldSpeak = true)
                }
            }

            is PhoneActionCommand.RunUiSequence -> {
                val policy = NousDeepControlGuard.loadPolicy(context)
                val joined = command.steps.joinToString(" -> ")
                if (!policy.isArmedNow()) {
                    PhoneCommandOutcome(
                        handled = true,
                        replyText = "Screen UI Control is locked or disarmed. Arm a timed session in Tools -> Deep Phone Control first.",
                        modelId = "screen-ui",
                        shouldSpeak = false
                    )
                } else if (DeepControlActionConfirmationPolicy.requiresOwnerConfirmation(policy, DeepControlUiAction.SEQUENCE)) {
                    val queued = NousTriggerEngine.enqueuePendingAction(
                        context = context,
                        action = PendingTriggerAction(
                            id = "ui_seq_${java.util.UUID.randomUUID()}",
                            ruleName = "UI Sequence Confirmation (${command.steps.size} steps)",
                            summary = "Run bounded sequence: $joined",
                            draftReply = "UI_SEQ:$joined"
                        )
                    )
                    PhoneCommandOutcome(
                        handled = true,
                        replyText = if (queued) {
                            "Queued ${command.steps.size}-step UI sequence for your explicit approval above the composer."
                        } else {
                            "Could not persist the approval request; no UI sequence was executed. Please retry."
                        },
                        modelId = "screen-ui",
                        shouldSpeak = true
                    )
                } else {
                    val svc = NousAccessibilityControlService.instance
                    val reply = svc?.executeBoundedSequence(command.steps)?.getOrElse { it.message ?: "Sequence failed." }
                        ?: "Accessibility service is not connected."
                    PhoneCommandOutcome(handled = true, replyText = reply, modelId = "screen-ui", shouldSpeak = true)
                }
            }

            is PhoneActionCommand.GlobalNavAction -> {
                val policy = NousDeepControlGuard.loadPolicy(context)
                if (!policy.isArmedNow()) {
                    PhoneCommandOutcome(handled = true, replyText = "Screen UI Control is locked or disarmed. Arm a timed session in Tools -> Deep Phone Control first.", modelId = "screen-ui", shouldSpeak = false)
                } else if (DeepControlActionConfirmationPolicy.requiresOwnerConfirmation(policy, DeepControlUiAction.GLOBAL_NAV)) {
                    val queued = NousTriggerEngine.enqueuePendingAction(
                        context = context,
                        action = PendingTriggerAction(
                            id = "ui_global_nav_" + java.util.UUID.randomUUID().toString(),
                            ruleName = "System Navigation Confirmation",
                            summary = "Run system navigation: " + command.label,
                            draftReply = "UI_GLOBAL_NAV:" + command.actionId + "|" + command.label
                        )
                    )
                    PhoneCommandOutcome(
                        handled = true,
                        replyText = if (queued) "Queued system navigation for your explicit approval above the composer (Per-Action Confirmation lock is ON)." else "Could not persist the approval request; no system navigation was executed. Please retry.",
                        modelId = "screen-ui",
                        shouldSpeak = true
                    )
                } else {
                    val svc = NousAccessibilityControlService.instance
                    val reply = svc?.performGlobalNav(command.actionId, command.label)?.getOrElse { it.message ?: "Navigation failed." }
                        ?: "Accessibility service is not connected or session is disarmed."
                    PhoneCommandOutcome(handled = true, replyText = reply, modelId = "screen-ui", shouldSpeak = true)
                }
            }
        }
    }

    /**
     * Final side-effect boundary for an owner-confirmed SMS draft. Re-check the owner session
     * and Deep Control policy immediately before opening the system messaging composer.
     * NOUS does not request SEND_SMS or send a message outside the owner's messaging app.
     */
    fun openConfirmedSmsComposer(
        context: Context,
        phoneNumber: String,
        messageBody: String,
        expectedOwnerSessionId: String
    ): Result<String> {
        val (appContext, cleaned) = runCatching {
            val app = context.applicationContext
            val recipient = SmsComposerGateway.normalizedRecipient(phoneNumber)
                ?: throw IllegalArgumentException("A valid phone-number recipient is required.")
            if (messageBody.isBlank() || messageBody.length > 10_000) {
                throw IllegalArgumentException("A non-empty message of at most 10,000 characters is required.")
            }
            if (expectedOwnerSessionId.isBlank() ||
                !OwnerAccessController.isOwnerSessionActive(app) ||
                OwnerAccessController.currentOwnerSessionId(app) != expectedOwnerSessionId
            ) {
                throw SecurityException("The NOUS owner session changed before SMS confirmation.")
            }
            // Audit persistence is part of authorization. Contain storage failures at this
            // Result boundary so the confirmation UI can report failure without launching.
            val (authorized, reason) = NousDeepControlGuard.authorizeAndRecord(
                context = app,
                capability = "SMS_SEND",
                target = "recipient=${maskedPhoneForAudit(recipient)}",
                requiresArmedSession = false
            )
            if (!authorized) {
                throw SecurityException("SMS composer launch blocked by NOUS security policy: $reason")
            }
            if (!OwnerAccessController.isOwnerSessionActive(app) ||
                OwnerAccessController.currentOwnerSessionId(app) != expectedOwnerSessionId
            ) {
                throw SecurityException("The NOUS owner session changed immediately before opening the SMS composer.")
            }
            app to recipient
        }.getOrElse { error ->
            return Result.failure(error)
        }
        return SmsComposerGateway.openSystemComposer(appContext, cleaned, messageBody)
    }

    val contactsPermission: String = Manifest.permission.READ_CONTACTS
}
