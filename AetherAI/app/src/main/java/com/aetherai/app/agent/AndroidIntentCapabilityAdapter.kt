package com.aetherai.app.agent

/** Strict input and result policy for the first Android intent adapters. */
object AndroidIntentCapabilityPolicy {
    const val AndroidIntentCapabilityPolicy.MAX_MAP_QUERY_CHARS = 160

    fun normalizeMapsQuery(value: String?): String? {
        val query = value?.trim() ?: return null
        if (query.isEmpty() || query.length > AndroidIntentCapabilityPolicy.MAX_MAP_QUERY_CHARS || query.any { it.isISOControl() }) return null
        return query
    }

    fun normalizeDialerNumber(value: String?): String? {
        val raw = value?.trim() ?: return null
        if (raw.isEmpty() || raw.length > 32) return null
        if (raw.any { !it.isDigit() && it !in "+-(). " }) return null
        val normalized = raw.filter { it.isDigit() || it == '+' }
        val digitCount = normalized.count { it.isDigit() }
        if (digitCount !in 3..20) return null
        if (normalized.count { it == '+' } > 1 || (normalized.contains('+') && !normalized.startsWith("+"))) return null
        return normalized
    }

    /** Confirms Android accepted the exact host-selected action, not that the user completed it. */
    fun isVerifiedLaunch(toolName: String, result: AgentToolResult): Boolean {
        if (result.status != AgentToolResultStatus.SUCCEEDED || result.output["intentAccepted"] != true) return false
        val expectedAction = when (toolName) {
            "nous.android.maps.open" -> "android.intent.action.VIEW"
            "nous.android.dialer.open" -> "android.intent.action.DIAL"
            "nous.android.clock.open" -> "android.intent.action.SHOW_ALARMS"
            else -> return false
        }
        return result.output["action"] == expectedAction
    }
}

/** Registers only host-owned, narrow Android UI handoffs; no arbitrary Intent input is accepted. */
object AndroidIntentCapabilityAdapter {
    fun register(
        registry: AgentToolRegistry,
        openMapsSearch: (String) -> Boolean,
        openDialer: (String) -> Boolean,
        openClock: () -> Boolean
    ) {
        registry.register(
            AgentToolSpec(
                name = "nous.android.maps.open",
                description = "Open Android Maps search for a plain-text place or address. This does not start navigation or share device location.",
                argumentTypes = mapOf("query" to AgentArgumentType.STRING),
                requiredArguments = setOf("query"),
                risk = AgentActionRisk.READ_ONLY,
                availability = AgentToolAvailability.AVAILABLE,
                capabilityTags = setOf("android", "maps", "navigation", "read_only"),
                cost = CapabilityCost.FREE,
                estimatedCostMicros = 0L,
                argumentMaxLengths = mapOf("query" to AndroidIntentCapabilityPolicy.MAX_MAP_QUERY_CHARS)
            ),
            AgentToolHandler { arguments ->
                val query = AndroidIntentCapabilityPolicy.normalizeMapsQuery(arguments["query"] as? String)
                    ?: return@AgentToolHandler AgentToolResult(
                        AgentToolResultStatus.INVALID_ARGUMENTS,
                        "Enter a place or address using no more than $AndroidIntentCapabilityPolicy.MAX_MAP_QUERY_CHARS characters."
                    )
                if (!openMapsSearch(query)) {
                    AgentToolResult(AgentToolResultStatus.FAILED, "Android could not open a Maps search.")
                } else {
                    AgentToolResult(
                        AgentToolResultStatus.SUCCEEDED,
                        "Android accepted the Maps search handoff.",
                        mapOf("intentAccepted" to true, "action" to "android.intent.action.VIEW")
                    )
                }
            }
        )

        registry.register(
            AgentToolSpec(
                name = "nous.android.dialer.open",
                description = "Open the Android dialer with a validated phone number filled in. This does not place a call.",
                argumentTypes = mapOf("phoneNumber" to AgentArgumentType.STRING),
                requiredArguments = setOf("phoneNumber"),
                risk = AgentActionRisk.READ_ONLY,
                availability = AgentToolAvailability.AVAILABLE,
                capabilityTags = setOf("android", "dialer", "phone", "read_only"),
                cost = CapabilityCost.FREE,
                estimatedCostMicros = 0L,
                argumentMaxLengths = mapOf("phoneNumber" to 32)
            ),
            AgentToolHandler { arguments ->
                val number = AndroidIntentCapabilityPolicy.normalizeDialerNumber(arguments["phoneNumber"] as? String)
                    ?: return@AgentToolHandler AgentToolResult(
                        AgentToolResultStatus.INVALID_ARGUMENTS,
                        "Enter a valid phone number using digits and standard phone punctuation."
                    )
                if (!openDialer(number)) {
                    AgentToolResult(AgentToolResultStatus.FAILED, "Android could not open the dialer.")
                } else {
                    AgentToolResult(
                        AgentToolResultStatus.SUCCEEDED,
                        "Android accepted the dialer handoff. No call was placed.",
                        mapOf("intentAccepted" to true, "action" to "android.intent.action.DIAL")
                    )
                }
            }
        )

        registry.register(
            AgentToolSpec(
                name = "nous.android.clock.open",
                description = "Open the Android Clock alarm list. This does not create, change or delete alarms.",
                risk = AgentActionRisk.READ_ONLY,
                availability = AgentToolAvailability.AVAILABLE,
                capabilityTags = setOf("android", "clock", "alarms", "read_only"),
                cost = CapabilityCost.FREE,
                estimatedCostMicros = 0L
            ),
            AgentToolHandler {
                if (!openClock()) {
                    AgentToolResult(AgentToolResultStatus.FAILED, "Android could not open the Clock app.")
                } else {
                    AgentToolResult(
                        AgentToolResultStatus.SUCCEEDED,
                        "Android accepted the Clock handoff.",
                        mapOf("intentAccepted" to true, "action" to "android.intent.action.SHOW_ALARMS")
                    )
                }
            }
        )
    }
}
